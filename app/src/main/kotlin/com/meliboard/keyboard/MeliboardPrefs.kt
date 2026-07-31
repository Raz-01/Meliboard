package com.meliboard.keyboard

import android.content.Context

/**
 * Thin wrapper around SharedPreferences so the keyboard (IME) and the
 * Settings activity agree on where configuration lives.
 */
object MeliboardPrefs {

    private const val PREFS_NAME = "meliboard_prefs"
    private const val KEY_BACKEND_URL = "backend_url"
    private const val KEY_API_TOKEN = "api_token"
    private const val KEY_DEFAULT_MODE = "default_mode"

    // 10.0.2.2 is how the Android emulator reaches the host machine's localhost.
    const val DEFAULT_BACKEND_URL = "http://10.0.2.2:8000"
    const val DEFAULT_MODE = "improve"
    val ENHANCE_MODES = listOf("improve", "grammar", "formal", "casual")

    fun getBackendUrl(context: Context): String =
        prefs(context).getString(KEY_BACKEND_URL, DEFAULT_BACKEND_URL) ?: DEFAULT_BACKEND_URL

    fun setBackendUrl(context: Context, url: String) {
        prefs(context).edit().putString(KEY_BACKEND_URL, url).apply()
    }

    fun getApiToken(context: Context): String =
        prefs(context).getString(KEY_API_TOKEN, "") ?: ""

    fun setApiToken(context: Context, token: String) {
        prefs(context).edit().putString(KEY_API_TOKEN, token).apply()
    }

    fun getDefaultMode(context: Context): String =
        prefs(context).getString(KEY_DEFAULT_MODE, DEFAULT_MODE) ?: DEFAULT_MODE

    fun setDefaultMode(context: Context, mode: String) {
        prefs(context).edit().putString(KEY_DEFAULT_MODE, mode).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
