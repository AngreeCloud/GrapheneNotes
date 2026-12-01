package com.angreecloud.theclosedscroll.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AppTheme(val label: String) {
    Dark("Dark"),
    Light("Light"),
    Parchment("Parchment"),
    Slate("Slate"),
    Graphite("Graphite"),
}

enum class EditorFont(val label: String) {
    Serif("Parchment Serif"),
    Sans("Clean Sans"),
    Mono("Typewriter"),
    Comic("Comic"),
}

enum class HomeLayout(val label: String) {
    Grid("Grid · 2 columns"),
    List("List"),
}

data class AppSettings(
    val theme: AppTheme = AppTheme.Dark,
    val font: EditorFont = EditorFont.Serif,
    val layout: HomeLayout = HomeLayout.Grid,
    val autoLockMinutes: Int = 1,
    val telemetry: Boolean = false,
    val biometricEnabled: Boolean = false,
    val checkForUpdates: Boolean = false,
    val preReleaseNotifications: Boolean = false,
)

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("tcs_settings", Context.MODE_PRIVATE)

    var settings by mutableStateOf(load())
        private set

    fun update(transform: (AppSettings) -> AppSettings) {
        settings = transform(settings)
        prefs.edit()
            .putString("theme", settings.theme.name)
            .putString("font", settings.font.name)
            .putString("layout", settings.layout.name)
            .putInt("autoLock", settings.autoLockMinutes)
            .putBoolean("telemetry", settings.telemetry)
            .putBoolean("biometric", settings.biometricEnabled)
            .putBoolean("checkUpdates", settings.checkForUpdates)
            .putBoolean("preRelease", settings.preReleaseNotifications)
            .apply()
    }

    private fun load(): AppSettings = AppSettings(
        theme = prefs.getString("theme", null).toEnum(AppTheme.Dark),
        font = prefs.getString("font", null).toEnum(EditorFont.Serif),
        layout = prefs.getString("layout", null).toEnum(HomeLayout.Grid),
        autoLockMinutes = prefs.getInt("autoLock", 1),
        telemetry = prefs.getBoolean("telemetry", false),
        biometricEnabled = prefs.getBoolean("biometric", false),
        checkForUpdates = prefs.getBoolean("checkUpdates", false),
        preReleaseNotifications = prefs.getBoolean("preRelease", false),
    )

    private inline fun <reified T : Enum<T>> String?.toEnum(fallback: T): T =
        this?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: fallback
}
