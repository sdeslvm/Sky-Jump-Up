package com.example.doodlejump.config

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class SiteChecker(context: Context) {
    private val appConfig = AppConfig(context)

    suspend fun checkSiteAndDecide(): DecisionResult = withContext(Dispatchers.IO) {
        try {
            val targetUrl = appConfig.getTargetUrl()
            Log.d("SiteChecker", "Checking URL: $targetUrl")

            val connection = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                instanceFollowRedirects = false
            }

            val responseCode = connection.responseCode
            Log.d("SiteChecker", "Response code: $responseCode")

            val result = if (responseCode in 300..399) {
                Log.d("SiteChecker", "Redirect to: ${connection.getHeaderField("Location")}")
                DecisionResult.SHOW_WEBVIEW
            } else {
                DecisionResult.SHOW_GAME
            }

            connection.disconnect()
            result
        } catch (e: Exception) {
            Log.e("SiteChecker", "Error checking site", e)
            DecisionResult.SHOW_GAME
        }
    }
}

enum class DecisionResult {
    SHOW_GAME,
    SHOW_WEBVIEW
}
