package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class GameLanguage(val code: String, val label: String) {
    PT("pt", "Português"),
    EN("en", "English")
}

enum class GraphicsQuality(val drawDistanceZ: Float) {
    LOW(390f),
    MEDIUM(530f),
    HIGH(680f)
}

enum class TimeCycleSpeed(val multiplier: Float) {
    FROZEN(0f),
    SLOW(0.5f),
    NORMAL(1.0f)
}

data class GameSettings(
    val language: GameLanguage = GameLanguage.PT,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val cameraSensitivity: Float = 1.0f,
    val steeringSensitivity: Float = 1.0f,
    val invertCameraOrbit: Boolean = false,
    val showRadioTicker: Boolean = true,
    val timeCycleSpeed: TimeCycleSpeed = TimeCycleSpeed.NORMAL,
    val firstPersonDriving: Boolean = true
)

class GameSettingsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    private fun load(): GameSettings {
        val lang = GameLanguage.entries.firstOrNull {
            it.name == prefs.getString(KEY_LANGUAGE, GameLanguage.PT.name)
        } ?: GameLanguage.PT
        val quality = GraphicsQuality.entries.firstOrNull {
            it.name == prefs.getString(KEY_QUALITY, GraphicsQuality.HIGH.name)
        } ?: GraphicsQuality.HIGH
        val timeSpeed = TimeCycleSpeed.entries.firstOrNull {
            it.name == prefs.getString(KEY_TIME_SPEED, TimeCycleSpeed.NORMAL.name)
        } ?: TimeCycleSpeed.NORMAL
        return GameSettings(
            language = lang,
            graphicsQuality = quality,
            cameraSensitivity = prefs.getFloat(KEY_CAM_SENS, 1.0f).coerceIn(0.5f, 2.0f),
            steeringSensitivity = prefs.getFloat(KEY_STEER_SENS, 1.0f).coerceIn(0.5f, 2.0f),
            invertCameraOrbit = prefs.getBoolean(KEY_INVERT_CAM, false),
            showRadioTicker = prefs.getBoolean(KEY_RADIO_TICKER, true),
            timeCycleSpeed = timeSpeed,
            firstPersonDriving = prefs.getBoolean(KEY_FP_DRIVING, true)
        )
    }

    fun update(transform: (GameSettings) -> GameSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        prefs.edit()
            .putString(KEY_LANGUAGE, next.language.name)
            .putString(KEY_QUALITY, next.graphicsQuality.name)
            .putFloat(KEY_CAM_SENS, next.cameraSensitivity)
            .putFloat(KEY_STEER_SENS, next.steeringSensitivity)
            .putBoolean(KEY_INVERT_CAM, next.invertCameraOrbit)
            .putBoolean(KEY_RADIO_TICKER, next.showRadioTicker)
            .putString(KEY_TIME_SPEED, next.timeCycleSpeed.name)
            .putBoolean(KEY_FP_DRIVING, next.firstPersonDriving)
            .apply()
    }

    fun resetDefaults() {
        update { GameSettings() }
    }

    companion object {
        private const val PREFS_NAME = "dead_frequency_settings"
        private const val KEY_LANGUAGE = "game_language"
        private const val KEY_QUALITY = "graphics_quality"
        private const val KEY_CAM_SENS = "camera_sensitivity"
        private const val KEY_STEER_SENS = "steering_sensitivity"
        private const val KEY_INVERT_CAM = "invert_camera_orbit"
        private const val KEY_RADIO_TICKER = "show_radio_ticker"
        private const val KEY_TIME_SPEED = "time_cycle_speed"
        private const val KEY_FP_DRIVING = "first_person_driving"
    }
}
