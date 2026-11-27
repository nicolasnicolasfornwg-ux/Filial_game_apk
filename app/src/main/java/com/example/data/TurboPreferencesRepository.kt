package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CrosshairColorOption
import com.example.model.CrosshairConfig
import com.example.model.CrosshairStyle
import com.example.model.FilterAdjustments
import com.example.model.FiltroCacaMode
import com.example.model.GameProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.turboDataStore: DataStore<Preferences> by preferencesDataStore(name = "filtro_caca_prefs")

data class PersistedTurboState(
    val activeMode: FiltroCacaMode = FiltroCacaMode.OLHO_DE_AGUIA,
    val adjustments: FilterAdjustments = FilterAdjustments(),
    val crosshair: CrosshairConfig = CrosshairConfig(),
    val keepScreenOn: Boolean = true,
    val tacticalBrightnessEnabled: Boolean = false,
    val tacticalBrightnessLevel: Float = 0.85f,
    val profiles: List<GameProfile> = emptyList()
)

class TurboPreferencesRepository(private val context: Context) {

    private object Keys {
        val ACTIVE_MODE = stringPreferencesKey("active_mode")
        val INTENSITY = floatPreferencesKey("intensity")
        val CONTRAST = floatPreferencesKey("contrast")
        val SATURATION = floatPreferencesKey("saturation")
        val BRIGHTNESS_BOOST = floatPreferencesKey("brightness_boost")

        val CROSSHAIR_ENABLED = booleanPreferencesKey("crosshair_enabled")
        val CROSSHAIR_STYLE = stringPreferencesKey("crosshair_style")
        val CROSSHAIR_COLOR = stringPreferencesKey("crosshair_color")
        val CROSSHAIR_SIZE = floatPreferencesKey("crosshair_size")
        val CROSSHAIR_OPACITY = floatPreferencesKey("crosshair_opacity")

        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val TACTICAL_BRIGHTNESS_ENABLED = booleanPreferencesKey("tactical_brightness_enabled")
        val TACTICAL_BRIGHTNESS_LEVEL = floatPreferencesKey("tactical_brightness_level")

        val SAVED_PROFILES_JSON = stringPreferencesKey("saved_profiles_json")
    }

    val stateFlow: Flow<PersistedTurboState> = context.turboDataStore.data.map { prefs ->
        PersistedTurboState(
            activeMode = FiltroCacaMode.fromId(prefs[Keys.ACTIVE_MODE]),
            adjustments = FilterAdjustments(
                intensity = prefs[Keys.INTENSITY] ?: 1.0f,
                contrast = prefs[Keys.CONTRAST] ?: 1.0f,
                saturation = prefs[Keys.SATURATION] ?: 1.0f,
                brightnessBoost = prefs[Keys.BRIGHTNESS_BOOST] ?: 0.0f
            ),
            crosshair = CrosshairConfig(
                enabled = prefs[Keys.CROSSHAIR_ENABLED] ?: true,
                style = CrosshairStyle.fromId(prefs[Keys.CROSSHAIR_STYLE]),
                colorOption = CrosshairColorOption.fromId(prefs[Keys.CROSSHAIR_COLOR]),
                sizeDp = prefs[Keys.CROSSHAIR_SIZE] ?: 24f,
                opacity = prefs[Keys.CROSSHAIR_OPACITY] ?: 0.9f
            ),
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            tacticalBrightnessEnabled = prefs[Keys.TACTICAL_BRIGHTNESS_ENABLED] ?: false,
            tacticalBrightnessLevel = prefs[Keys.TACTICAL_BRIGHTNESS_LEVEL] ?: 0.85f,
            profiles = decodeProfiles(prefs[Keys.SAVED_PROFILES_JSON])
        )
    }

    suspend fun setMode(mode: FiltroCacaMode) {
        context.turboDataStore.edit { it[Keys.ACTIVE_MODE] = mode.id }
    }

    suspend fun setAdjustments(adjustments: FilterAdjustments) {
        context.turboDataStore.edit { prefs ->
            prefs[Keys.INTENSITY] = adjustments.intensity
            prefs[Keys.CONTRAST] = adjustments.contrast
            prefs[Keys.SATURATION] = adjustments.saturation
            prefs[Keys.BRIGHTNESS_BOOST] = adjustments.brightnessBoost
        }
    }

    suspend fun setCrosshair(config: CrosshairConfig) {
        context.turboDataStore.edit { prefs ->
            prefs[Keys.CROSSHAIR_ENABLED] = config.enabled
            prefs[Keys.CROSSHAIR_STYLE] = config.style.id
            prefs[Keys.CROSSHAIR_COLOR] = config.colorOption.id
            prefs[Keys.CROSSHAIR_SIZE] = config.sizeDp
            prefs[Keys.CROSSHAIR_OPACITY] = config.opacity
        }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.turboDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setTacticalBrightness(enabled: Boolean, level: Float) {
        context.turboDataStore.edit { prefs ->
            prefs[Keys.TACTICAL_BRIGHTNESS_ENABLED] = enabled
            prefs[Keys.TACTICAL_BRIGHTNESS_LEVEL] = level.coerceIn(0.15f, 1.0f)
        }
    }

    suspend fun saveProfile(profile: GameProfile) {
        context.turboDataStore.edit { prefs ->
            val current = decodeProfiles(prefs[Keys.SAVED_PROFILES_JSON]).toMutableList()
            current.removeAll { it.id == profile.id }
            current.add(0, profile)
            prefs[Keys.SAVED_PROFILES_JSON] = encodeProfiles(current)
        }
    }

    suspend fun deleteProfile(profileId: String) {
        context.turboDataStore.edit { prefs ->
            val updated = decodeProfiles(prefs[Keys.SAVED_PROFILES_JSON]).filterNot { it.id == profileId }
            prefs[Keys.SAVED_PROFILES_JSON] = encodeProfiles(updated)
        }
    }

    suspend fun applyProfile(profile: GameProfile) {
        context.turboDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_MODE] = profile.mode.id
            prefs[Keys.INTENSITY] = profile.adjustments.intensity
            prefs[Keys.CONTRAST] = profile.adjustments.contrast
            prefs[Keys.SATURATION] = profile.adjustments.saturation
            prefs[Keys.BRIGHTNESS_BOOST] = profile.adjustments.brightnessBoost
            prefs[Keys.CROSSHAIR_ENABLED] = profile.crosshair.enabled
            prefs[Keys.CROSSHAIR_STYLE] = profile.crosshair.style.id
            prefs[Keys.CROSSHAIR_COLOR] = profile.crosshair.colorOption.id
            prefs[Keys.CROSSHAIR_SIZE] = profile.crosshair.sizeDp
            prefs[Keys.CROSSHAIR_OPACITY] = profile.crosshair.opacity
            prefs[Keys.KEEP_SCREEN_ON] = profile.keepScreenOn
            prefs[Keys.TACTICAL_BRIGHTNESS_ENABLED] = profile.tacticalBrightness
        }
    }

    private fun encodeProfiles(profiles: List<GameProfile>): String {
        val array = JSONArray()
        profiles.forEach { p ->
            val obj = JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("targetLabel", p.targetLabel)
                put("mode", p.mode.id)
                put("intensity", p.adjustments.intensity.toDouble())
                put("contrast", p.adjustments.contrast.toDouble())
                put("saturation", p.adjustments.saturation.toDouble())
                put("brightnessBoost", p.adjustments.brightnessBoost.toDouble())
                put("chEnabled", p.crosshair.enabled)
                put("chStyle", p.crosshair.style.id)
                put("chColor", p.crosshair.colorOption.id)
                put("chSize", p.crosshair.sizeDp.toDouble())
                put("chOpacity", p.crosshair.opacity.toDouble())
                put("keepScreenOn", p.keepScreenOn)
                put("tacticalBrightness", p.tacticalBrightness)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeProfiles(json: String?): List<GameProfile> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        GameProfile(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            targetLabel = obj.optString("targetLabel", "Geral"),
                            mode = FiltroCacaMode.fromId(obj.optString("mode")),
                            adjustments = FilterAdjustments(
                                intensity = obj.optDouble("intensity", 1.0).toFloat(),
                                contrast = obj.optDouble("contrast", 1.0).toFloat(),
                                saturation = obj.optDouble("saturation", 1.0).toFloat(),
                                brightnessBoost = obj.optDouble("brightnessBoost", 0.0).toFloat()
                            ),
                            crosshair = CrosshairConfig(
                                enabled = obj.optBoolean("chEnabled", true),
                                style = CrosshairStyle.fromId(obj.optString("chStyle")),
                                colorOption = CrosshairColorOption.fromId(obj.optString("chColor")),
                                sizeDp = obj.optDouble("chSize", 24.0).toFloat(),
                                opacity = obj.optDouble("chOpacity", 0.9).toFloat()
                            ),
                            keepScreenOn = obj.optBoolean("keepScreenOn", true),
                            tacticalBrightness = obj.optBoolean("tacticalBrightness", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
