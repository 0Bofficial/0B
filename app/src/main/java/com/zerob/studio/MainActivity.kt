package com.zerob.studio

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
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
        private const val REQ_IMPORT_0B = 1001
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
        fun openKeyboard() {
            runOnUiThread {
                webView.requestFocus()
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showSoftInput(webView, InputMethodManager.SHOW_IMPLICIT)
            }
        }

        @JavascriptInterface
        fun hideSystemKeyboard() {
            runOnUiThread {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(webView.windowToken, 0)
            }
        }

        @JavascriptInterface
        fun executeCode(code: String): String {
            return try {
                runZeroBCode(code)
            } catch (e: Exception) {
                "Runtime Error: ${e.message}"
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

        @JavascriptInterface
        fun triggerImportFile() {
            runOnUiThread {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                }
                startActivityForResult(intent, REQ_IMPORT_0B)
            }
        }

        @JavascriptInterface
        fun checkAndBoostRam(): String {
            return try {
                val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                val mi = ActivityManager.MemoryInfo()
                am.getMemoryInfo(mi)
                val availMb = mi.availMem / (1024L * 1024L)
                var boosted = false
                if (availMb < 1024L) {
                    runOnUiThread {
                        webView.clearCache(false)
                        webView.clearHistory()
                    }
                    System.gc()
                    Runtime.getRuntime().gc()
                    boosted = true
                }
                "{\"availMb\":$availMb,\"boosted\":$boosted}"
            } catch (e: Exception) {
                "{\"availMb\":2048,\"boosted\":false}"
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_IMPORT_0B && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            try {
                val rawName = uri.lastPathSegment?.substringAfterLast('/') ?: "imported.0b"
                val cleanName = if (rawName.endsWith(".0b")) rawName else "$rawName.0b"
                val text = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                val safeName = JSONObject.quote(cleanName)
                val safeText = JSONObject.quote(text)
                webView.post {
                    webView.evaluateJavascript("window.onNativeFileImported($safeName, $safeText);", null)
                }
            } catch (_: Exception) {}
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
