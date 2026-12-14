package com.example.data.network

import android.content.Context
import android.util.Base64
import com.example.data.model.GeneratedMediaPayload
import com.example.data.model.MediaType
import com.example.data.model.OxionModelInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class OxionApiClient(private val context: Context) {

  private val client = OkHttpClient.Builder()
    .connectTimeout(30, TimeUnit.SECONDS)
    .readTimeout(180, TimeUnit.SECONDS)
    .writeTimeout(60, TimeUnit.SECONDS)
    .build()

  private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

  fun normalizeBaseUrl(rawUrl: String): String {
    val trimmed = rawUrl.trim().trimEnd('/')
    if (trimmed.isEmpty()) return "https://oxionai.com/v1"
    return if (trimmed.endsWith("/v1")) trimmed else "$trimmed/v1"
  }

  suspend fun verifyAndFetchModels(
    rawBaseUrl: String,
    apiKey: String
  ): Result<List<OxionModelInfo>> = withContext(Dispatchers.IO) {
    val baseUrl = normalizeBaseUrl(rawBaseUrl)
    val cleanKey = apiKey.trim()
    if (cleanKey.isEmpty()) {
      return@withContext Result.failure(IllegalArgumentException("Veuillez saisir votre clé API Oxion AI."))
    }

    val request = Request.Builder()
      .url("$baseUrl/models")
      .header("Authorization", "Bearer $cleanKey")
      .header("Accept", "application/json")
      .get()
      .build()

    runCatching {
      client.newCall(request).execute().use { response ->
        val bodyText = response.body?.string().orEmpty()
        if (!response.isSuccessful) {
          throw IOException(extractApiError(response.code, bodyText))
        }
        val trimmedBody = bodyText.trim()
        val data = if (trimmedBody.startsWith("[")) {
          JSONArray(trimmedBody)
        } else {
          JSONObject(trimmedBody).optJSONArray("data") ?: JSONArray()
        }
        val parsed = buildList {
          for (i in 0 until data.length()) {
            val item = data.optJSONObject(i) ?: continue
            val id = item.optString("id", "").trim()
            if (id.isNotEmpty()) {
              add(
                OxionModelInfo(
                  id = id,
                  ownedBy = item.optString("owned_by", ""),
                  category = classifyModel(id)
                )
              )
            }
          }
        }.sortedBy { it.id.lowercase() }
        parsed
      }
    }
  }

  suspend fun generateImage(
    rawBaseUrl: String,
    apiKey: String,
    model: String,
    prompt: String,
    size: String,
    quality: String? = null,
    style: String? = null
  ): Result<GeneratedMediaPayload> = withContext(Dispatchers.IO) {
    val baseUrl = normalizeBaseUrl(rawBaseUrl)
    val cleanKey = apiKey.trim()

    val payload = JSONObject().apply {
      put("model", model.trim())
      put("prompt", prompt.trim())
      put("n", 1)
      put("size", size)
      if (!quality.isNullOrBlank() && quality != "standard") {
        put("quality", quality)
      }
      if (!style.isNullOrBlank() && style != "default") {
        put("style", style)
      }
    }

    val request = Request.Builder()
      .url("$baseUrl/images/generations")
      .header("Authorization", "Bearer $cleanKey")
      .header("Content-Type", "application/json")
      .post(payload.toString().toRequestBody(jsonMediaType))
      .build()

    runCatching {
      client.newCall(request).execute().use { response ->
        val bodyText = response.body?.string().orEmpty()
        if (!response.isSuccessful) {
          throw IOException(extractApiError(response.code, bodyText))
        }
        val json = JSONObject(bodyText)
        val firstItem = json.optJSONArray("data")?.optJSONObject(0)
          ?: throw IOException("Réponse Oxion AI invalide : aucune image retournée.")

        val revisedPrompt = firstItem.optString("revised_prompt", "").takeIf { it.isNotBlank() }
        val b64 = firstItem.optString("b64_json", "")
        val remoteUrl = firstItem.optString("url", "").takeIf { it.isNotBlank() }

        val targetFile = createMediaFile("images", "oxion_img_${System.currentTimeMillis()}.png")
        when {
          b64.isNotBlank() -> {
            val bytes = Base64.decode(b64, Base64.DEFAULT)
            targetFile.writeBytes(bytes)
          }
          remoteUrl != null -> {
            downloadFile(remoteUrl, targetFile, cleanKey)
          }
          else -> throw IOException("Format de réponse image non reconnu par l'application.")
        }

        GeneratedMediaPayload(
          localFilePath = targetFile.absolutePath,
          remoteUrl = remoteUrl,
          revisedPrompt = revisedPrompt
        )
      }
    }
  }

  suspend fun generateAudio(
    rawBaseUrl: String,
    apiKey: String,
    model: String,
    inputText: String,
    voice: String,
    format: String,
    speed: Float
  ): Result<GeneratedMediaPayload> = withContext(Dispatchers.IO) {
    val baseUrl = normalizeBaseUrl(rawBaseUrl)
    val cleanKey = apiKey.trim()

    val payload = JSONObject().apply {
      put("model", model.trim())
      put("input", inputText.trim())
      put("voice", voice.trim())
      put("response_format", format.lowercase())
      put("speed", speed.toDouble())
    }

    val request = Request.Builder()
      .url("$baseUrl/audio/speech")
      .header("Authorization", "Bearer $cleanKey")
      .header("Content-Type", "application/json")
      .post(payload.toString().toRequestBody(jsonMediaType))
      .build()

    runCatching {
      client.newCall(request).execute().use { response ->
        val contentType = response.header("Content-Type").orEmpty().lowercase()
        val bodyBytes = response.body?.bytes()
          ?: throw IOException("Réponse audio vide reçue depuis Oxion AI.")

        if (!response.isSuccessful) {
          throw IOException(extractApiError(response.code, bodyBytes.decodeToString()))
        }

        val targetFile = createMediaFile("audio", "oxion_aud_${System.currentTimeMillis()}.${format.lowercase()}")

        if (contentType.contains("application/json")) {
          val json = JSONObject(bodyBytes.decodeToString())
          val audioUrl = json.optString("url", "")
            .ifBlank { json.optString("audio_url", "") }
            .ifBlank { json.optJSONArray("data")?.optJSONObject(0)?.optString("url", "").orEmpty() }
          val b64 = json.optString("b64_json", "")
            .ifBlank { json.optJSONArray("data")?.optJSONObject(0)?.optString("b64_json", "").orEmpty() }

          when {
            b64.isNotBlank() -> targetFile.writeBytes(Base64.decode(b64, Base64.DEFAULT))
            audioUrl.isNotBlank() -> downloadFile(audioUrl, targetFile, cleanKey)
            else -> throw IOException(extractApiError(response.code, bodyBytes.decodeToString()))
          }

          GeneratedMediaPayload(
            localFilePath = targetFile.absolutePath,
            remoteUrl = audioUrl.takeIf { it.isNotBlank() }
          )
        } else {
          if (bodyBytes.isEmpty()) {
            throw IOException("Le fichier audio généré est vide.")
          }
          targetFile.writeBytes(bodyBytes)
          GeneratedMediaPayload(localFilePath = targetFile.absolutePath)
        }
      }
    }
  }

  suspend fun generateVideo(
    rawBaseUrl: String,
    apiKey: String,
    model: String,
    prompt: String,
    durationSeconds: Int,
    aspectRatio: String,
    onStatusUpdate: (String) -> Unit
  ): Result<GeneratedMediaPayload> = withContext(Dispatchers.IO) {
    val baseUrl = normalizeBaseUrl(rawBaseUrl)
    val cleanKey = apiKey.trim()

    val payload = JSONObject().apply {
      put("model", model.trim())
      put("prompt", prompt.trim())
      put("duration", durationSeconds)
      put("seconds", durationSeconds.toString())
      put("aspect_ratio", aspectRatio)
    }

    runCatching {
      val (endpointPrefix, initialJson) = postVideoWithFallback(baseUrl, cleanKey, payload)

      val immediateUrl = extractVideoUrl(initialJson)
      val immediateB64 = initialJson.optJSONArray("data")?.optJSONObject(0)?.optString("b64_json", "")
        ?.takeIf { it.isNotBlank() }

      val targetFile = createMediaFile("videos", "oxion_vid_${System.currentTimeMillis()}.mp4")

      if (immediateB64 != null) {
        onStatusUpdate("Décodage de la vidéo…")
        targetFile.writeBytes(Base64.decode(immediateB64, Base64.DEFAULT))
        return@runCatching GeneratedMediaPayload(localFilePath = targetFile.absolutePath)
      }

      if (immediateUrl != null) {
        onStatusUpdate("Téléchargement de la vidéo générée…")
        downloadFile(immediateUrl, targetFile, cleanKey)
        return@runCatching GeneratedMediaPayload(
          localFilePath = targetFile.absolutePath,
          remoteUrl = immediateUrl
        )
      }

      val jobId = initialJson.optString("id", "")
        .ifBlank { initialJson.optString("task_id", "") }
        .ifBlank { initialJson.optString("job_id", "") }

      if (jobId.isBlank()) {
        throw IOException("Oxion AI n'a retourné ni URL vidéo ni identifiant de tâche.")
      }

      var pollAttempts = 0
      val maxAttempts = 60
      var finalUrl: String? = null

      while (pollAttempts < maxAttempts) {
        pollAttempts++
        onStatusUpdate("Génération vidéo en cours (vérification $pollAttempts/$maxAttempts)…")
        delay(3000)

        val statusJson = fetchVideoJobStatus(baseUrl, endpointPrefix, jobId, cleanKey)
        val status = statusJson.optString("status", "").lowercase()

        val readyUrl = extractVideoUrl(statusJson)
        if (readyUrl != null && (status.isBlank() || status in setOf("completed", "succeeded", "done", "success"))) {
          finalUrl = readyUrl
          break
        }

        if (status in setOf("failed", "error", "cancelled", "canceled")) {
          val errMsg = statusJson.optJSONObject("error")?.optString("message", "")
            ?.ifBlank { statusJson.optString("message", "") }
            ?: "La génération vidéo a échoué (statut: $status)."
          throw IOException(errMsg)
        }
      }

      val resolvedUrl = finalUrl
        ?: "$baseUrl/$endpointPrefix/$jobId/content"

      onStatusUpdate("Téléchargement du fichier MP4…")
      downloadFile(resolvedUrl, targetFile, cleanKey)

      GeneratedMediaPayload(
        localFilePath = targetFile.absolutePath,
        remoteUrl = resolvedUrl
      )
    }
  }

  private fun postVideoWithFallback(
    baseUrl: String,
    apiKey: String,
    payload: JSONObject
  ): Pair<String, JSONObject> {
    val endpoints = listOf("videos/generations", "videos")
    var lastError: IOException? = null

    for (endpoint in endpoints) {
      val request = Request.Builder()
        .url("$baseUrl/$endpoint")
        .header("Authorization", "Bearer $apiKey")
        .header("Content-Type", "application/json")
        .post(payload.toString().toRequestBody(jsonMediaType))
        .build()

      client.newCall(request).execute().use { response ->
        val bodyText = response.body?.string().orEmpty()
        if (response.isSuccessful) {
          return endpoint to JSONObject(bodyText)
        }
        val err = IOException(extractApiError(response.code, bodyText))
        lastError = err
        if (response.code != 404 && response.code != 405) {
          throw err
        }
      }
    }
    throw lastError ?: IOException("Endpoint vidéo indisponible sur ce serveur Oxion AI.")
  }

  private fun fetchVideoJobStatus(
    baseUrl: String,
    endpointPrefix: String,
    jobId: String,
    apiKey: String
  ): JSONObject {
    val candidatePaths = listOf(
      "$baseUrl/$endpointPrefix/$jobId",
      "$baseUrl/videos/$jobId"
    ).distinct()

    var lastErr: IOException? = null
    for (url in candidatePaths) {
      val request = Request.Builder()
        .url(url)
        .header("Authorization", "Bearer $apiKey")
        .get()
        .build()
      client.newCall(request).execute().use { response ->
        val bodyText = response.body?.string().orEmpty()
        if (response.isSuccessful) {
          return JSONObject(bodyText)
        }
        lastErr = IOException(extractApiError(response.code, bodyText))
      }
    }
    throw lastErr ?: IOException("Impossible de vérifier le statut de la tâche vidéo $jobId.")
  }

  private fun extractVideoUrl(json: JSONObject): String? {
    val candidates = listOf(
      json.optString("video_url", ""),
      json.optString("url", ""),
      json.optJSONObject("output")?.optString("url", "").orEmpty(),
      json.optJSONObject("output")?.optString("video_url", "").orEmpty(),
      json.optJSONObject("result")?.optString("url", "").orEmpty(),
      json.optJSONObject("result")?.optString("video_url", "").orEmpty(),
      json.optJSONArray("data")?.optJSONObject(0)?.optString("url", "").orEmpty(),
      json.optJSONArray("data")?.optJSONObject(0)?.optString("video_url", "").orEmpty()
    )
    return candidates.firstOrNull { it.startsWith("http://") || it.startsWith("https://") }
  }

  private fun downloadFile(url: String, destination: File, apiKey: String) {
    val requestBuilder = Request.Builder().url(url).get()
    if (url.contains("oxion", ignoreCase = true)) {
      requestBuilder.header("Authorization", "Bearer $apiKey")
    }
    client.newCall(requestBuilder.build()).execute().use { response ->
      if (!response.isSuccessful) {
        throw IOException("Échec du téléchargement du média (${response.code}).")
      }
      val bytes = response.body?.bytes()
        ?: throw IOException("Fichier média téléchargé vide.")
      destination.writeBytes(bytes)
    }
  }

  private fun createMediaFile(subDir: String, fileName: String): File {
    val dir = File(context.filesDir, "oxion_media/$subDir")
    if (!dir.exists()) dir.mkdirs()
    return File(dir, fileName)
  }

  private fun extractApiError(statusCode: Int, bodyText: String): String {
    val parsedMsg = runCatching {
      val json = JSONObject(bodyText)
      json.optJSONObject("error")?.optString("message", "")
        ?.ifBlank { json.optString("message", "") }
        ?.ifBlank { json.optString("detail", "") }
    }.getOrNull()?.takeIf { it.isNotBlank() }

    return when (statusCode) {
      401 -> "Clé API Oxion AI invalide ou expirée (HTTP 401).${parsedMsg?.let { " $it" } ?: ""}"
      402 -> "Crédits ou tokens insuffisants sur Oxion AI (HTTP 402).${parsedMsg?.let { " $it" } ?: ""}"
      403 -> "Accès refusé par Oxion AI (HTTP 403).${parsedMsg?.let { " $it" } ?: ""}"
      404 -> "Endpoint ou modèle introuvable sur votre passerelle Oxion AI (HTTP 404).${parsedMsg?.let { " $it" } ?: ""}"
      429 -> "Limite de requêtes atteinte sur Oxion AI (HTTP 429).${parsedMsg?.let { " $it" } ?: ""}"
      else -> parsedMsg?.let { "Oxion AI (HTTP $statusCode) : $it" }
        ?: "Erreur Oxion AI (HTTP $statusCode)."
    }
  }

  private fun classifyModel(modelId: String): MediaType? {
    val lower = modelId.lowercase()
    return when {
      listOf(
        "veo", "sora", "kling", "runway", "luma", "minimax", "hailuo",
        "wan", "seedance", "ltx", "pika", "video", "vidu", "cogvideo"
      ).any { lower.contains(it) } -> MediaType.VIDEO

      listOf(
        "tts", "speech", "audio", "whisper", "eleven", "suno", "udio",
        "music", "lyria", "bark", "kokoro", "voice"
      ).any { lower.contains(it) } -> MediaType.AUDIO

      listOf(
        "dall-e", "gpt-image", "imagen", "flux", "sdxl", "stable-diffusion",
        "ideogram", "recraft", "midjourney", "image", "grok-2-image", "seedream"
      ).any { lower.contains(it) } -> MediaType.IMAGE

      else -> null
    }
  }
}
