package com.zerob.studio

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {
    companion object {
        init { System.loadLibrary("zerob") }
    }

    private external fun getAppTitle(): String
    private external fun getVscodeHtml(): String

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = getAppTitle()
        val webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            loadDataWithBaseURL("https://zerob.local/", getVscodeHtml(), "text/html", "UTF-8", null)
        }
        setContentView(webView)
    }
}
