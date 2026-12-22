package com.simple.extradimtile
import android.content.Context
import android.provider.Settings
object ExtraDim {
    private const val KEY_ACTIVATED = "reduce_bright_colors_activated"
    private const val KEY_LEVEL = "reduce_bright_colors_level"
    private const val PREFS_NAME = "extra_dim_state"
    private const val PREF_ACTIVATED = "activated"
    private const val PREF_LEVEL = "level"
    private const val LEVEL_MIN = 25
    private const val LEVEL_MAX = 90
    private const val LEVEL_SPAN = LEVEL_MAX - LEVEL_MIN
    private const val DEFAULT_LEVEL = 50
    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun isActivated(context: Context): Boolean =
        prefs(context).getBoolean(PREF_ACTIVATED, false)
    fun setActivated(context: Context, on: Boolean): Boolean {
        val ok = runCatching {
            Settings.Secure.putInt(
                context.contentResolver,
                KEY_ACTIVATED,
                if (on) 1 else 0,
            )
        }.getOrDefault(false)
        if (ok) {
            prefs(context).edit().putBoolean(PREF_ACTIVATED, on).apply()
        }
        return ok
    }
    fun localLevel(context: Context): Int =
        prefs(context).getInt(PREF_LEVEL, DEFAULT_LEVEL).coerceIn(LEVEL_MIN, LEVEL_MAX)
    fun setLevelAndActivate(context: Context, level: Int): Boolean {
        val clamped = level.coerceIn(LEVEL_MIN, LEVEL_MAX)
        val resolver = context.contentResolver
        val levelOk = runCatching {
            Settings.Secure.putInt(resolver, KEY_LEVEL, clamped)
        }.getOrDefault(false)
        if (!levelOk) return false
        val activatedOk = runCatching {
            Settings.Secure.putInt(resolver, KEY_ACTIVATED, 1)
        }.getOrDefault(false)
        if (activatedOk) {
            prefs(context).edit()
                .putInt(PREF_LEVEL, clamped)
                .putBoolean(PREF_ACTIVATED, true)
                .apply()
        }
        return activatedOk
    }
    fun sliderPosition(level: Int): Int =
        LEVEL_MAX - level.coerceIn(LEVEL_MIN, LEVEL_MAX)
    fun levelForSlider(position: Int): Int =
        LEVEL_MAX - position.coerceIn(0, LEVEL_SPAN)
}
