package com.example.data.local

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.MediaType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object MediaExportHelper {

  suspend fun saveToDeviceGallery(
    context: Context,
    localFilePath: String,
    mediaType: MediaType
  ): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
      val sourceFile = File(localFilePath)
      if (!sourceFile.exists()) {
        throw IllegalStateException("Le fichier local est introuvable.")
      }

      val (collectionUri, mimeType, relativeDir) = when (mediaType) {
        MediaType.IMAGE -> Triple(
          MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
          "image/png",
          "${Environment.DIRECTORY_PICTURES}/OxionStudio"
        )
        MediaType.VIDEO -> Triple(
          MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
          "video/mp4",
          "${Environment.DIRECTORY_MOVIES}/OxionStudio"
        )
        MediaType.AUDIO -> {
          val ext = sourceFile.extension.lowercase()
          val audioMime = when (ext) {
            "wav" -> "audio/wav"
            "aac" -> "audio/aac"
            "opus" -> "audio/opus"
            else -> "audio/mpeg"
          }
          Triple(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            audioMime,
            "${Environment.DIRECTORY_MUSIC}/OxionStudio"
          )
        }
      }

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
          put(MediaStore.MediaColumns.DISPLAY_NAME, sourceFile.name)
          put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
          put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir)
          put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val itemUri = resolver.insert(collectionUri, values)
          ?: throw IllegalStateException("Impossible de créer le fichier dans la médiathèque.")

        resolver.openOutputStream(itemUri)?.use { output ->
          sourceFile.inputStream().use { input -> input.copyTo(output) }
        }
        values.clear()
        values.put(MediaStore.MediaColumns.IS_PENDING, 0)
        resolver.update(itemUri, values, null, null)
        "Enregistré dans $relativeDir"
      } else {
        val fallbackDir = context.getExternalFilesDir(
          when (mediaType) {
            MediaType.IMAGE -> Environment.DIRECTORY_PICTURES
            MediaType.VIDEO -> Environment.DIRECTORY_MOVIES
            MediaType.AUDIO -> Environment.DIRECTORY_MUSIC
          }
        ) ?: context.filesDir
        val destFile = File(fallbackDir, sourceFile.name)
        sourceFile.copyTo(destFile, overwrite = true)
        "Enregistré dans ${destFile.name}"
      }
    }
  }

  fun shareMediaFile(
    context: Context,
    localFilePath: String,
    mediaType: MediaType,
    prompt: String
  ) {
    val file = File(localFilePath)
    if (!file.exists()) return
    val uri = FileProvider.getUriForFile(
      context,
      "${context.packageName}.fileprovider",
      file
    )
    val mimeType = when (mediaType) {
      MediaType.IMAGE -> "image/*"
      MediaType.VIDEO -> "video/*"
      MediaType.AUDIO -> "audio/*"
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = mimeType
      putExtra(Intent.EXTRA_STREAM, uri)
      putExtra(Intent.EXTRA_TEXT, "Créé avec Oxion Studio — $prompt")
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Partager cette création"))
  }
}
