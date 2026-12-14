package com.example.ui

import android.app.Application
import android.media.MediaPlayer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CreationEntity
import com.example.data.local.MediaExportHelper
import com.example.data.local.OxionDatabase
import com.example.data.local.OxionPreferences
import com.example.data.model.MediaType
import com.example.data.model.OxionConnectionConfig
import com.example.data.model.OxionModelInfo
import com.example.data.network.OxionApiClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class StudioTab(val label: String) {
  STUDIO("Studio"),
  GALLERY("Galerie"),
  CONNECTION("Oxion AI")
}

data class AudioPlaybackState(
  val playingFilePath: String? = null,
  val isPlaying: Boolean = false,
  val currentPositionMs: Int = 0,
  val durationMs: Int = 0
)

data class StudioUiState(
  val selectedTab: StudioTab = StudioTab.STUDIO,
  val activeMediaMode: MediaType = MediaType.IMAGE,
  val isConnecting: Boolean = false,
  val connectionError: String? = null,
  val connectionSuccessMsg: String? = null,
  val isGenerating: Boolean = false,
  val generationStatus: String = "",
  val generationError: String? = null,
  val latestCreation: CreationEntity? = null,
  val galleryFilter: MediaType? = null,
  val selectedDetailCreation: CreationEntity? = null,
  val snackbarMessage: String? = null,

  // Prompt & Media Parameters
  val prompt: String = "",
  val imageModel: String = "dall-e-3",
  val imageSize: String = "1024x1024",
  val imageQuality: String = "standard",

  val videoModel: String = "veo-2",
  val videoDuration: Int = 5,
  val videoAspectRatio: String = "16:9",

  val audioModel: String = "tts-1",
  val audioVoice: String = "nova",
  val audioFormat: String = "mp3",
  val audioSpeed: Float = 1.0f
)

class OxionViewModel(application: Application) : AndroidViewModel(application) {

  private val preferences = OxionPreferences(application)
  private val apiClient = OxionApiClient(application)
  private val creationDao = OxionDatabase.getInstance(application).creationDao()

  val connectionConfig: StateFlow<OxionConnectionConfig> = preferences.configFlow
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = OxionConnectionConfig()
    )

  val creations: StateFlow<List<CreationEntity>> = creationDao.getAllCreations()
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  private val _uiState = MutableStateFlow(StudioUiState())
  val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

  private val _audioState = MutableStateFlow(AudioPlaybackState())
  val audioState: StateFlow<AudioPlaybackState> = _audioState.asStateFlow()

  private var mediaPlayer: MediaPlayer? = null
  private var tickerJob: Job? = null

  init {
    viewModelScope.launch {
      val initialConfig = preferences.configFlow.first()
      if (!initialConfig.isConnected) {
        _uiState.update { it.copy(selectedTab = StudioTab.CONNECTION) }
      } else {
        applyPreferredModels(initialConfig.cachedModels)
      }
    }
  }

  fun selectTab(tab: StudioTab) {
    _uiState.update {
      it.copy(
        selectedTab = tab,
        connectionError = null,
        generationError = null
      )
    }
  }

  fun selectMediaMode(mode: MediaType) {
    _uiState.update {
      it.copy(
        activeMediaMode = mode,
        generationError = null
      )
    }
  }

  fun updatePrompt(value: String) {
    _uiState.update { it.copy(prompt = value, generationError = null) }
  }

  fun updateImageModel(model: String) = _uiState.update { it.copy(imageModel = model) }
  fun updateImageSize(size: String) = _uiState.update { it.copy(imageSize = size) }
  fun updateImageQuality(quality: String) = _uiState.update { it.copy(imageQuality = quality) }

  fun updateVideoModel(model: String) = _uiState.update { it.copy(videoModel = model) }
  fun updateVideoDuration(seconds: Int) = _uiState.update { it.copy(videoDuration = seconds) }
  fun updateVideoAspectRatio(ratio: String) = _uiState.update { it.copy(videoAspectRatio = ratio) }

  fun updateAudioModel(model: String) = _uiState.update { it.copy(audioModel = model) }
  fun updateAudioVoice(voice: String) = _uiState.update { it.copy(audioVoice = voice) }
  fun updateAudioFormat(format: String) = _uiState.update { it.copy(audioFormat = format) }
  fun updateAudioSpeed(speed: Float) = _uiState.update { it.copy(audioSpeed = speed) }

  fun setGalleryFilter(filter: MediaType?) {
    _uiState.update { it.copy(galleryFilter = filter) }
  }

  fun openCreationDetail(creation: CreationEntity?) {
    _uiState.update { it.copy(selectedDetailCreation = creation) }
  }

  fun clearSnackbar() {
    _uiState.update { it.copy(snackbarMessage = null) }
  }

  fun connectOxionAccount(baseUrlInput: String, apiKeyInput: String) {
    if (_uiState.value.isConnecting) return
    val normalizedUrl = apiClient.normalizeBaseUrl(baseUrlInput)
    val cleanKey = apiKeyInput.trim()

    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isConnecting = true,
          connectionError = null,
          connectionSuccessMsg = null
        )
      }

      val result = apiClient.verifyAndFetchModels(normalizedUrl, cleanKey)
      result.fold(
        onSuccess = { models ->
          preferences.saveConnection(normalizedUrl, cleanKey, models)
          applyPreferredModels(models)
          _uiState.update {
            it.copy(
              isConnecting = false,
              connectionSuccessMsg = "Connecté à Oxion AI (${models.size} modèles détectés)",
              selectedTab = StudioTab.STUDIO,
              snackbarMessage = "Compte Oxion AI connecté avec succès !"
            )
          }
        },
        onFailure = { error ->
          _uiState.update {
            it.copy(
              isConnecting = false,
              connectionError = error.message ?: "Impossible de se connecter à Oxion AI."
            )
          }
        }
      )
    }
  }

  fun refreshOxionModels() {
    val config = connectionConfig.value
    if (config.apiKey.isBlank()) return
    connectOxionAccount(config.baseUrl, config.apiKey)
  }

  fun disconnectOxionAccount() {
    viewModelScope.launch {
      stopAudio()
      preferences.disconnect()
      _uiState.update {
        it.copy(
          selectedTab = StudioTab.CONNECTION,
          connectionSuccessMsg = null,
          connectionError = null,
          snackbarMessage = "Déconnecté d'Oxion AI."
        )
      }
    }
  }

  fun generateCurrentMedia() {
    val state = _uiState.value
    val config = connectionConfig.value

    if (!config.isConnected || config.apiKey.isBlank()) {
      _uiState.update {
        it.copy(
          selectedTab = StudioTab.CONNECTION,
          connectionError = "Connectez d'abord votre clé API Oxion AI."
        )
      }
      return
    }

    val promptText = state.prompt.trim()
    if (promptText.isEmpty()) {
      _uiState.update {
        it.copy(generationError = "Veuillez décrire ce que vous souhaitez générer.")
      }
      return
    }

    if (state.isGenerating) return

    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isGenerating = true,
          generationError = null,
          generationStatus = when (state.activeMediaMode) {
            MediaType.IMAGE -> "Génération de l'image via Oxion AI…"
            MediaType.VIDEO -> "Envoi de la requête vidéo à Oxion AI…"
            MediaType.AUDIO -> "Synthèse audio en cours via Oxion AI…"
          }
        )
      }

      when (state.activeMediaMode) {
        MediaType.IMAGE -> {
          val model = state.imageModel.ifBlank { "dall-e-3" }
          val res = apiClient.generateImage(
            rawBaseUrl = config.baseUrl,
            apiKey = config.apiKey,
            model = model,
            prompt = promptText,
            size = state.imageSize,
            quality = state.imageQuality
          )
          handleGenerationResult(
            result = res,
            mediaType = MediaType.IMAGE,
            prompt = promptText,
            modelId = model,
            extraMeta = "${state.imageSize} • ${state.imageQuality}"
          )
        }

        MediaType.VIDEO -> {
          val model = state.videoModel.ifBlank { "veo-2" }
          val res = apiClient.generateVideo(
            rawBaseUrl = config.baseUrl,
            apiKey = config.apiKey,
            model = model,
            prompt = promptText,
            durationSeconds = state.videoDuration,
            aspectRatio = state.videoAspectRatio,
            onStatusUpdate = { statusMsg ->
              _uiState.update { it.copy(generationStatus = statusMsg) }
            }
          )
          handleGenerationResult(
            result = res,
            mediaType = MediaType.VIDEO,
            prompt = promptText,
            modelId = model,
            extraMeta = "${state.videoDuration}s • ${state.videoAspectRatio}"
          )
        }

        MediaType.AUDIO -> {
          val model = state.audioModel.ifBlank { "tts-1" }
          val res = apiClient.generateAudio(
            rawBaseUrl = config.baseUrl,
            apiKey = config.apiKey,
            model = model,
            inputText = promptText,
            voice = state.audioVoice,
            format = state.audioFormat,
            speed = state.audioSpeed
          )
          handleGenerationResult(
            result = res,
            mediaType = MediaType.AUDIO,
            prompt = promptText,
            modelId = model,
            extraMeta = "Voix: ${state.audioVoice} • ${state.audioFormat.uppercase()}"
          )
        }
      }
    }
  }

  private suspend fun handleGenerationResult(
    result: Result<com.example.data.model.GeneratedMediaPayload>,
    mediaType: MediaType,
    prompt: String,
    modelId: String,
    extraMeta: String
  ) {
    result.fold(
      onSuccess = { payload ->
        val entity = CreationEntity(
          mediaType = mediaType.dbValue,
          prompt = payload.revisedPrompt ?: prompt,
          modelId = modelId,
          localFilePath = payload.localFilePath,
          remoteUrl = payload.remoteUrl,
          extraMeta = extraMeta
        )
        val insertedId = creationDao.insert(entity)
        val savedEntity = entity.copy(id = insertedId)
        _uiState.update {
          it.copy(
            isGenerating = false,
            generationStatus = "",
            latestCreation = savedEntity,
            snackbarMessage = "${mediaType.labelFr} généré(e) avec succès !"
          )
        }
      },
      onFailure = { err ->
        _uiState.update {
          it.copy(
            isGenerating = false,
            generationStatus = "",
            generationError = err.message ?: "Erreur lors de la génération."
          )
        }
      }
    )
  }

  fun deleteCreation(creation: CreationEntity) {
    viewModelScope.launch {
      if (_audioState.value.playingFilePath == creation.localFilePath) {
        stopAudio()
      }
      runCatching { File(creation.localFilePath).delete() }
      creationDao.deleteById(creation.id)
      _uiState.update { state ->
        state.copy(
          latestCreation = if (state.latestCreation?.id == creation.id) null else state.latestCreation,
          selectedDetailCreation = if (state.selectedDetailCreation?.id == creation.id) null else state.selectedDetailCreation,
          snackbarMessage = "Création supprimée."
        )
      }
    }
  }

  fun saveToGallery(creation: CreationEntity) {
    viewModelScope.launch {
      val res = MediaExportHelper.saveToDeviceGallery(
        context = getApplication(),
        localFilePath = creation.localFilePath,
        mediaType = MediaType.fromDb(creation.mediaType)
      )
      res.fold(
        onSuccess = { msg -> _uiState.update { it.copy(snackbarMessage = msg) } },
        onFailure = { err ->
          _uiState.update {
            it.copy(snackbarMessage = err.message ?: "Erreur lors de l'enregistrement.")
          }
        }
      )
    }
  }

  fun shareCreation(creation: CreationEntity) {
    MediaExportHelper.shareMediaFile(
      context = getApplication(),
      localFilePath = creation.localFilePath,
      mediaType = MediaType.fromDb(creation.mediaType),
      prompt = creation.prompt
    )
  }

  fun toggleAudioPlayback(filePath: String) {
    val current = _audioState.value
    if (current.playingFilePath == filePath && mediaPlayer != null) {
      if (current.isPlaying) {
        mediaPlayer?.pause()
        tickerJob?.cancel()
        _audioState.update { it.copy(isPlaying = false) }
      } else {
        mediaPlayer?.start()
        _audioState.update { it.copy(isPlaying = true) }
        startPositionTicker()
      }
      return
    }

    stopAudio()
    val file = File(filePath)
    if (!file.exists()) {
      _uiState.update { it.copy(snackbarMessage = "Fichier audio introuvable.") }
      return
    }

    runCatching {
      val player = MediaPlayer().apply {
        setDataSource(filePath)
        prepare()
        setOnCompletionListener {
          tickerJob?.cancel()
          _audioState.update {
            it.copy(isPlaying = false, currentPositionMs = 0)
          }
        }
        start()
      }
      mediaPlayer = player
      _audioState.value = AudioPlaybackState(
        playingFilePath = filePath,
        isPlaying = true,
        currentPositionMs = 0,
        durationMs = player.duration.coerceAtLeast(1)
      )
      startPositionTicker()
    }.onFailure { err ->
      _uiState.update {
        it.copy(snackbarMessage = "Lecture audio impossible : ${err.localizedMessage}")
      }
    }
  }

  fun seekAudio(positionMs: Int) {
    mediaPlayer?.let { player ->
      runCatching {
        player.seekTo(positionMs)
        _audioState.update { it.copy(currentPositionMs = positionMs) }
      }
    }
  }

  fun stopAudio() {
    tickerJob?.cancel()
    tickerJob = null
    runCatching {
      mediaPlayer?.stop()
      mediaPlayer?.release()
    }
    mediaPlayer = null
    _audioState.value = AudioPlaybackState()
  }

  private fun startPositionTicker() {
    tickerJob?.cancel()
    tickerJob = viewModelScope.launch {
      while (true) {
        val player = mediaPlayer ?: break
        if (!player.isPlaying) break
        _audioState.update {
          it.copy(
            currentPositionMs = player.currentPosition,
            durationMs = player.duration.coerceAtLeast(1)
          )
        }
        delay(150)
      }
    }
  }

  private fun applyPreferredModels(models: List<OxionModelInfo>) {
    if (models.isEmpty()) return
    val firstImg = models.firstOrNull { it.category == MediaType.IMAGE }?.id
    val firstVid = models.firstOrNull { it.category == MediaType.VIDEO }?.id
    val firstAud = models.firstOrNull { it.category == MediaType.AUDIO }?.id

    _uiState.update { state ->
      state.copy(
        imageModel = firstImg ?: state.imageModel,
        videoModel = firstVid ?: state.videoModel,
        audioModel = firstAud ?: state.audioModel
      )
    }
  }

  override fun onCleared() {
    stopAudio()
    super.onCleared()
  }
}
