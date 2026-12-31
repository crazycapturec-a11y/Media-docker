package com.luna.app

import android.content.Context

/**
 * Stores the Gemini API key on the device.
 * TODO: move to EncryptedSharedPreferences / Android Keystore before a public release.
 */
object LunaPrefs {
    private const val FILE = "luna_prefs"
    private const val KEY_API = "gemini_api_key"

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun apiKey(context: Context): String? =
        prefs(context).getString(KEY_API, null)?.takeIf { it.isNotBlank() }

    fun saveApiKey(context: Context, key: String) {
        prefs(context).edit().putString(KEY_API, key.trim()).apply()
    }
}
