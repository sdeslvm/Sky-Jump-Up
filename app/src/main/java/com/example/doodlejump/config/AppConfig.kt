package com.example.doodlejump.config

import android.content.Context

class AppConfig(context: Context) {
    private val prefs = context.getSharedPreferences("app_config", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TARGET_URL = "target_url"
        private const val DEFAULT_URL = "https://skyjumpup.pro/find"
    }

    fun getTargetUrl(): String {
        return prefs.getString(KEY_TARGET_URL, DEFAULT_URL) ?: DEFAULT_URL
    }

    fun setTargetUrl(url: String) {
        prefs.edit().putString(KEY_TARGET_URL, url).apply()
    }
}
