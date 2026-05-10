package com.example.doodlejump.webview

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ProgressBar
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.doodlejump.GameActivity

class WebViewActivity : ComponentActivity() {
    private lateinit var contentLoader: ContentLoader
    private lateinit var container: FrameLayout
    private lateinit var progressBar: ProgressBar
    private var initialUrl: String? = null
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private var destroyed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val url = intent.getStringExtra(EXTRA_URL) ?: run {
            finish()
            return
        }

        contentLoader = ContentLoader(this)
        container = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        progressBar = ProgressBar(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER
            }
            isIndeterminate = true
            visibility = View.GONE
        }

        setContentView(container)
        ViewCompat.setOnApplyWindowInsetsListener(container) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        contentLoader.setProgressIndicator(progressBar)
        contentLoader.setOnPageFinishedCallback(::checkFinalUrl)
        contentLoader.setOnNewWindowCallback { webView ->
            container.addView(webView, container.childCount - 1)
        }
        contentLoader.setOnCloseWindowCallback { webView ->
            container.removeView(webView)
            webView.destroy()
        }

        val mainView = contentLoader.createContentView()
        contentLoader.addToStack(mainView)
        container.addView(mainView)
        contentLoader.setupCookies()
        container.addView(progressBar)

        setupBackPressHandler()

        initialUrl = url
        contentLoader.loadContent(url)
    }

    private fun checkFinalUrl(finalUrl: String) {
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({
            if (destroyed || isFinishing) return@postDelayed

            val currentUrl = contentLoader.currentView?.url ?: finalUrl
            val hasRedirect = normalizeUrl(currentUrl) != normalizeUrl(initialUrl.orEmpty())

            if (!hasRedirect) {
                openGame()
            }
        }, REDIRECT_CHECK_DELAY_MS)
    }

    private fun normalizeUrl(url: String): String {
        return url
            .removePrefix("https://")
            .removePrefix("http://")
            .replace("/?", "?")
            .trimEnd('/')
    }

    private fun openGame() {
        startActivity(Intent(this, GameActivity::class.java))
        finish()
    }

    private fun setupBackPressHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    contentLoader.canGoBack() -> contentLoader.goBack()
                    contentLoader.hasMultipleViews() -> {
                        contentLoader.removeFromStack()?.let { view ->
                            container.removeView(view)
                            view.destroy()
                        }
                    }
                    else -> {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        contentLoader.resumeContent()
    }

    override fun onPause() {
        contentLoader.pauseContent()
        super.onPause()
    }

    override fun onDestroy() {
        destroyed = true
        handler.removeCallbacksAndMessages(null)
        contentLoader.destroyAll()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_URL = "extra_url"
        private const val REDIRECT_CHECK_DELAY_MS = 2_000L
    }
}
