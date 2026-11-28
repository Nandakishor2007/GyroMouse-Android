package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GyroSettings
import com.example.model.OrientationMapping
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.gyroDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gyromouse_settings"
)

class GyroPreferencesRepository(private val context: Context) {

    private object Keys {
        val HOST_IP = stringPreferencesKey("host_ip")
        val UDP_PORT = intPreferencesKey("udp_port")
        val HORIZONTAL_SENSITIVITY = floatPreferencesKey("horizontal_sensitivity")
        val VERTICAL_SENSITIVITY = floatPreferencesKey("vertical_sensitivity")
        val ORIENTATION_MAPPING = stringPreferencesKey("orientation_mapping")
    }

    val settingsFlow: Flow<GyroSettings> = context.gyroDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val mappingName = prefs[Keys.ORIENTATION_MAPPING]
            val mapping = runCatching {
                if (mappingName != null) OrientationMapping.valueOf(mappingName)
                else OrientationMapping.VR_LANDSCAPE
            }.getOrDefault(OrientationMapping.VR_LANDSCAPE)

            GyroSettings(
                hostIp = prefs[Keys.HOST_IP] ?: GyroSettings.DEFAULT_HOST_IP,
                port = prefs[Keys.UDP_PORT] ?: GyroSettings.DEFAULT_UDP_PORT,
                horizontalSensitivity = (prefs[Keys.HORIZONTAL_SENSITIVITY]
                    ?: GyroSettings.DEFAULT_SENSITIVITY)
                    .coerceIn(GyroSettings.MIN_SENSITIVITY, GyroSettings.MAX_SENSITIVITY),
                verticalSensitivity = (prefs[Keys.VERTICAL_SENSITIVITY]
                    ?: GyroSettings.DEFAULT_SENSITIVITY)
                    .coerceIn(GyroSettings.MIN_SENSITIVITY, GyroSettings.MAX_SENSITIVITY),
                orientationMapping = mapping,
            )
        }

    suspend fun saveEndpoint(hostIp: String, port: Int) {
        context.gyroDataStore.edit { prefs ->
            prefs[Keys.HOST_IP] = hostIp.trim()
            prefs[Keys.UDP_PORT] = port
        }
    }

    suspend fun saveSensitivity(horizontal: Float, vertical: Float) {
        context.gyroDataStore.edit { prefs ->
            prefs[Keys.HORIZONTAL_SENSITIVITY] =
                horizontal.coerceIn(GyroSettings.MIN_SENSITIVITY, GyroSettings.MAX_SENSITIVITY)
            prefs[Keys.VERTICAL_SENSITIVITY] =
                vertical.coerceIn(GyroSettings.MIN_SENSITIVITY, GyroSettings.MAX_SENSITIVITY)
        }
    }

    suspend fun saveOrientationMapping(mapping: OrientationMapping) {
        context.gyroDataStore.edit { prefs ->
            prefs[Keys.ORIENTATION_MAPPING] = mapping.name
        }
    }
}
