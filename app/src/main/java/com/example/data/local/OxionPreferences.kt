package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.MediaType
import com.example.data.model.OxionConnectionConfig
import com.example.data.model.OxionModelInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.oxionDataStore: DataStore<Preferences> by preferencesDataStore(name = "oxion_prefs")

class OxionPreferences(private val context: Context) {

  private object Keys {
    val BASE_URL = stringPreferencesKey("oxion_base_url")
    val API_KEY = stringPreferencesKey("oxion_api_key")
    val IS_CONNECTED = booleanPreferencesKey("oxion_is_connected")
    val LAST_VERIFIED_AT = longPreferencesKey("oxion_last_verified_at")
    val CACHED_MODELS_JSON = stringPreferencesKey("oxion_cached_models_json")
  }

  val configFlow: Flow<OxionConnectionConfig> = context.oxionDataStore.data.map { prefs ->
    OxionConnectionConfig(
      baseUrl = prefs[Keys.BASE_URL]?.takeIf { it.isNotBlank() }
        ?: OxionConnectionConfig.DEFAULT_OXION_BASE_URL,
      apiKey = prefs[Keys.API_KEY] ?: "",
      isConnected = prefs[Keys.IS_CONNECTED] ?: false,
      lastVerifiedAt = prefs[Keys.LAST_VERIFIED_AT],
      cachedModels = parseModelsJson(prefs[Keys.CACHED_MODELS_JSON])
    )
  }

  suspend fun saveConnection(
    baseUrl: String,
    apiKey: String,
    models: List<OxionModelInfo>
  ) {
    context.oxionDataStore.edit { prefs ->
      prefs[Keys.BASE_URL] = baseUrl.trim().trimEnd('/')
      prefs[Keys.API_KEY] = apiKey.trim()
      prefs[Keys.IS_CONNECTED] = true
      prefs[Keys.LAST_VERIFIED_AT] = System.currentTimeMillis()
      prefs[Keys.CACHED_MODELS_JSON] = serializeModelsJson(models)
    }
  }

  suspend fun disconnect() {
    context.oxionDataStore.edit { prefs ->
      prefs[Keys.API_KEY] = ""
      prefs[Keys.IS_CONNECTED] = false
      prefs.remove(Keys.LAST_VERIFIED_AT)
      prefs.remove(Keys.CACHED_MODELS_JSON)
    }
  }

  private fun serializeModelsJson(models: List<OxionModelInfo>): String {
    val array = JSONArray()
    models.forEach { model ->
      val obj = JSONObject()
      obj.put("id", model.id)
      obj.put("ownedBy", model.ownedBy)
      obj.put("category", model.category?.dbValue ?: "")
      array.put(obj)
    }
    return array.toString()
  }

  private fun parseModelsJson(json: String?): List<OxionModelInfo> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(json)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          val catRaw = obj.optString("category", "")
          val category = if (catRaw.isNotBlank()) MediaType.fromDb(catRaw) else null
          add(
            OxionModelInfo(
              id = obj.getString("id"),
              ownedBy = obj.optString("ownedBy", ""),
              category = category
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }
}
