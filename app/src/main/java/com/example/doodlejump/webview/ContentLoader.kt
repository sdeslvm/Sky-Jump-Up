package com.example.doodlejump.webview

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ProgressBar
import java.util.Stack

class ContentLoader(private val context: Context) {
    private val viewStack = Stack<WebView>()
    private var progressIndicator: ProgressBar? = null
    private var onPageFinishedCallback: ((String) -> Unit)? = null
    private var onPageStartedCallback: ((String) -> Unit)? = null
    private var onNewWindowCallback: ((WebView) -> Unit)? = null
    private var onCloseWindowCallback: ((WebView) -> Unit)? = null

    companion object {
        private val UA_LIST = listOf(
            "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36",
            "Mozilla/5.0 (Linux; Android 14; SM-S918B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/121.0.0.0 Mobile Safari/537.36",
            "Mozilla/5.0 (Linux; Android 13; SM-A536B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Mobile Safari/537.36",
            "Mozilla/5.0 (Linux; Android 12; moto g52) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/118.0.0.0 Mobile Safari/537.36"
        )
    }

    val currentView: WebView?
        get() = viewStack.lastOrNull()

    fun setProgressIndicator(indicator: ProgressBar) {
        progressIndicator = indicator
    }

    fun setOnPageFinishedCallback(callback: (String) -> Unit) {
        onPageFinishedCallback = callback
    }

    fun setOnPageStartedCallback(callback: (String) -> Unit) {
        onPageStartedCallback = callback
    }

    fun setOnNewWindowCallback(callback: (WebView) -> Unit) {
        onNewWindowCallback = callback
    }

    fun setOnCloseWindowCallback(callback: (WebView) -> Unit) {
        onCloseWindowCallback = callback
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun createContentView(): WebView {
        return WebView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )

            settings.apply {
                javaScriptEnabled = true
                javaScriptCanOpenWindowsAutomatically = true
                domStorageEnabled = true
                databaseEnabled = true
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                allowFileAccess = true
                allowContentAccess = true
                setSupportMultipleWindows(true)
                userAgentString = UA_LIST.random()
                cacheMode = WebSettings.LOAD_DEFAULT
                builtInZoomControls = true
                displayZoomControls = false
                useWideViewPort = true
                loadWithOverviewMode = true
                mediaPlaybackRequiresUserGesture = false
            }

            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            webViewClient = createViewClient()
            webChromeClient = createChromeClient()
        }
    }

    private fun createViewClient(): WebViewClient {
        return object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return false
                view?.loadUrl(url)
                return true
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                progressIndicator?.visibility = View.VISIBLE
                progressIndicator?.progress = 0
                url?.let { onPageStartedCallback?.invoke(it) }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                progressIndicator?.visibility = View.GONE
                CookieManager.getInstance().flush()
                url?.let { onPageFinishedCallback?.invoke(it) }
            }
        }
    }

    private fun createChromeClient(): WebChromeClient {
        return object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                progressIndicator?.progress = newProgress
                progressIndicator?.visibility = if (newProgress < 100) View.VISIBLE else View.GONE
            }

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?
            ): Boolean {
                val newView = createContentView()
                addToStack(newView)
                onNewWindowCallback?.invoke(newView)

                val transport = resultMsg?.obj as? WebView.WebViewTransport
                transport?.webView = newView
                resultMsg?.sendToTarget()
                return true
            }

            override fun onCloseWindow(window: WebView?) {
                window ?: return
                if (removeSpecific(window)) {
                    onCloseWindowCallback?.invoke(window)
                }
            }
        }
    }

    fun addToStack(view: WebView) {
        viewStack.push(view)
    }

    fun removeFromStack(): WebView? {
        return if (viewStack.size > 1) viewStack.pop() else null
    }

    fun canGoBack(): Boolean = currentView?.canGoBack() == true

    fun goBack() {
        currentView?.goBack()
    }

    fun hasMultipleViews(): Boolean = viewStack.size > 1

    fun loadContent(url: String) {
        currentView?.loadUrl(url)
    }

    fun pauseContent() {
        currentView?.onPause()
    }

    fun resumeContent() {
        currentView?.onResume()
    }

    fun destroyAll() {
        while (viewStack.isNotEmpty()) {
            viewStack.pop().destroy()
        }
    }

    fun setupCookies() {
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        currentView?.let { cookieManager.setAcceptThirdPartyCookies(it, true) }
    }

    private fun removeSpecific(view: WebView): Boolean {
        return viewStack.remove(view)
    }
}
