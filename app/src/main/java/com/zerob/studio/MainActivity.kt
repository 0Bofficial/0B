package com.zerob.studio

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject
import java.io.File

class MainActivity : Activity() {
    companion object {
        init { System.loadLibrary("zerob") }
    }

    private external fun getAppTitle(): String
    private external fun getVscodeHtml(): String
    private external fun runZeroBCode(code: String): String
    private lateinit var webView: WebView

    private fun getProjectDir(): File {
        val publicDir = File("/storage/emulated/0/0B_Projects")
        if (publicDir.exists() || publicDir.mkdirs()) {
            if (publicDir.canWrite()) return publicDir
        }
        val appDir = File(getExternalFilesDir(null), "0B_Projects")
        if (!appDir.exists()) appDir.mkdirs()
        return appDir
    }

    inner class AndroidBridge {
        @JavascriptInterface
        fun executeCode(code: String): String {
            return try {
                runZeroBCode(code)
            } catch (e: Exception) {
                "Runtime Error: ${e.message}"
            }
        }

        @JavascriptInterface
        fun openKeyboard() {
            runOnUiThread {
                webView.requestFocus()
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showSoftInput(webView, InputMethodManager.SHOW_IMPLICIT)
            }
        }

        @JavascriptInterface
        fun saveProjectFile(fileName: String, content: String): String {
            return try {
                val file = File(getProjectDir(), fileName)
                file.writeText(content, Charsets.UTF_8)
                "OK:${file.absolutePath}"
            } catch (e: Exception) {
                "ERR:${e.message}"
            }
        }

        @JavascriptInterface
        fun deleteProjectFile(fileName: String) {
            try {
                val file = File(getProjectDir(), fileName)
                if (file.exists()) file.delete()
            } catch (_: Exception) {}
        }

        @JavascriptInterface
        fun loadAllProjectFiles(): String {
            val json = JSONObject()
            try {
                val dir = getProjectDir()
                dir.listFiles()?.filter { it.isFile && it.name.endsWith(".0b") }?.forEach {
                    json.put(it.name, it.readText(Charsets.UTF_8))
                }
            } catch (_: Exception) {}
            return json.toString()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        title = getAppTitle()

        webView = WebView(this).apply {
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            isFocusable = true
            isFocusableInTouchMode = true
            addJavascriptInterface(AndroidBridge(), "AndroidNative")
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            loadDataWithBaseURL("https://zerob.local/", getVscodeHtml(), "text/html", "UTF-8", null)
        }
        setContentView(webView)
    }
}
