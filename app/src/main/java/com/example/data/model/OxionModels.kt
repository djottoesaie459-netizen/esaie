package com.example.data.model

enum class MediaType(val labelFr: String, val dbValue: String) {
  IMAGE("Image", "IMAGE"),
  VIDEO("Vidéo", "VIDEO"),
  AUDIO("Audio", "AUDIO");

  companion object {
    fun fromDb(value: String): MediaType =
      entries.firstOrNull { it.dbValue == value } ?: IMAGE
  }
}

data class OxionModelInfo(
  val id: String,
  val ownedBy: String = "",
  val category: MediaType? = null
)

data class OxionConnectionConfig(
  val baseUrl: String = DEFAULT_OXION_BASE_URL,
  val apiKey: String = "",
  val isConnected: Boolean = false,
  val lastVerifiedAt: Long? = null,
  val cachedModels: List<OxionModelInfo> = emptyList()
) {
  companion object {
    const val DEFAULT_OXION_BASE_URL = "https://oxionai.com/v1"
    const val OXION_PORTAL_URL = "https://oxionai.com"
  }
}

data class GeneratedMediaPayload(
  val localFilePath: String,
  val remoteUrl: String? = null,
  val revisedPrompt: String? = null
)
