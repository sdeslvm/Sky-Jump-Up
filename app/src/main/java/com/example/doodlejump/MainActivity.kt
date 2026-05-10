package com.example.doodlejump

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.example.doodlejump.config.AppConfig
import com.example.doodlejump.config.DecisionResult
import com.example.doodlejump.config.SiteChecker
import com.example.doodlejump.webview.WebViewActivity
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var appConfig: AppConfig
    private lateinit var siteChecker: SiteChecker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        appConfig = AppConfig(this)
        siteChecker = SiteChecker(this)

        setContent {
            LoadingScreen()
        }

        checkSiteAndDecide()
    }

    private fun checkSiteAndDecide() {
        lifecycleScope.launch {
            when (siteChecker.checkSiteAndDecide()) {
                DecisionResult.SHOW_GAME -> openGame()
                DecisionResult.SHOW_WEBVIEW -> openWebView()
            }
        }
    }

    private fun openWebView() {
        val intent = Intent(this, WebViewActivity::class.java).apply {
            putExtra(WebViewActivity.EXTRA_URL, appConfig.getTargetUrl())
        }
        startActivity(intent)
        finish()
    }

    private fun openGame() {
        startActivity(Intent(this, GameActivity::class.java))
        finish()
    }
}

@Composable
private fun LoadingScreen() {
    Scaffold(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator()
                Text("Loading...")
            }
        }
    }
}
