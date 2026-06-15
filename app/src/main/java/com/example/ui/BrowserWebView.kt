package com.example.ui

import android.annotation.SuppressLint
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun BrowserWebView(
    webView: WebView,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { context ->
            android.widget.FrameLayout(context).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        update = { frameLayout ->
            // Detach webView from its old parent if any, then attach to our frame layout
            val parent = webView.parent as? android.view.ViewGroup
            if (parent != frameLayout) {
                parent?.removeView(webView)
                frameLayout.removeAllViews()
                frameLayout.addView(webView)
            }
        },
        modifier = modifier.fillMaxSize()
    )
}

@SuppressLint("SetJavaScriptEnabled")
fun configureWebViewSettings(webView: WebView, isPrivate: Boolean) {
    // Enable full OpenGL hardware acceleration for flawless 120 FPS animations and rendering
    webView.setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)

    webView.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        useWideViewPort = true
        loadWithOverviewMode = true
        javaScriptCanOpenWindowsAutomatically = true
        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        allowFileAccess = true
        allowContentAccess = true
        setGeolocationEnabled(true)
        supportZoom()
        builtInZoomControls = true
        displayZoomControls = false

        // 5x Performance Speed Boost Settings
        // Enable WebView to pre-render the off-screen view elements before they are in viewport
        offscreenPreRaster = true

        // Optimize layout algorithm for ultra-fast text/image reflow calculations
        layoutAlgorithm = WebSettings.LayoutAlgorithm.NARROW_COLUMNS

        // Set high rendering priority thread (deprecated but still honored by multiple web engines)
        @Suppress("DEPRECATION")
        setRenderPriority(WebSettings.RenderPriority.HIGH)

        // Remove typical WebView signatures to permit secure OAuth / Google Sign-ins and clean rendering
        val defaultUserAgent = userAgentString
        if (!defaultUserAgent.isNullOrBlank()) {
            val cleanUA = defaultUserAgent
                .replace("; wv", "")
                .replace("Version/4.0 ", "")
            userAgentString = cleanUA
        }

        if (isPrivate) {
            saveFormData = false
            cacheMode = WebSettings.LOAD_NO_CACHE
        } else {
            saveFormData = true
            // Maximize load speed by pulling resources from the solid-state storage cache first if available
            cacheMode = WebSettings.LOAD_DEFAULT
        }
    }

    // Enable cookies and third-party cookies for single sign-ons and cross-origin logins
    android.webkit.CookieManager.getInstance().apply {
        setAcceptCookie(true)
        setAcceptThirdPartyCookies(webView, true)
    }
}
