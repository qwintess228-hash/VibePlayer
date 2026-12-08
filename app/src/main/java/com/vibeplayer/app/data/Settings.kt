package com.vibeplayer.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

const val THEME_SYSTEM = 0
const val THEME_LIGHT = 1
const val THEME_DARK = 2
const val THEME_AMOLED = 3

const val COVER_SQUARE = 0
const val COVER_VINYL = 1
const val COVER_FULL = 2

data class AppSettings(
    val theme: Int = THEME_SYSTEM,
    val dynamicColor: Boolean = true,
    val accent: Int = 0xFF7C4DFF.toInt(),
    val coverStyle: Int = COVER_SQUARE,
    val radius: Int = 16
)

private val Context.vibeStore by preferencesDataStore(name = "vibe_settings")

class SettingsRepo(private val ctx: Context) {
    private val kTheme = intPreferencesKey("theme")
    private val kDynamic = booleanPreferencesKey("dynamic")
    private val kAccent = intPreferencesKey("accent")
    private val kCover = intPreferencesKey("cover")
    private val kRadius = intPreferencesKey("radius")

    val flow: Flow<AppSettings> = ctx.vibeStore.data.map { p ->
        val d = AppSettings()
        AppSettings(
            theme = p[kTheme] ?: d.theme,
            dynamicColor = p[kDynamic] ?: d.dynamicColor,
            accent = p[kAccent] ?: d.accent,
            coverStyle = p[kCover] ?: d.coverStyle,
            radius = p[kRadius] ?: d.radius
        )
    }

    suspend fun setTheme(v: Int) { ctx.vibeStore.edit { it[kTheme] = v } }
    suspend fun setDynamic(v: Boolean) { ctx.vibeStore.edit { it[kDynamic] = v } }
    suspend fun setAccent(v: Int) { ctx.vibeStore.edit { it[kAccent] = v } }
    suspend fun setCover(v: Int) { ctx.vibeStore.edit { it[kCover] = v } }
    suspend fun setRadius(v: Int) { ctx.vibeStore.edit { it[kRadius] = v } }
}
