package com.chat.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val hook = """
(function(){
  var s=document.createElement('style');
  s.textContent='#bubble,#win{display:none!important}';
  document.head.appendChild(s);
  function push(){setTimeout(function(){try{Android.state(localStorage.getItem('chat')||'{}')}catch(e){}},60)}
  document.addEventListener('change',push);
  push();
})();
"""

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.statusBarColor = 0xFF0D0F2B.toInt()
        window.navigationBarColor = 0xFF0D0F2B.toInt()
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        web = WebView(this)
        setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.addJavascriptInterface(Bridge(), "Android")
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(v: WebView, r: WebResourceRequest): Boolean {
                val u = r.url.toString()
                if (u.startsWith("intent:")) {
                    try {
                        startActivity(Intent.parseUri(u, Intent.URI_INTENT_SCHEME))
                    } catch (e: Exception) {
                        startActivity(Intent(Settings.ACTION_SETTINGS))
                    }
                    return true
                }
                return false
            }
            override fun onPageFinished(v: WebView, url: String?) {
                v.evaluateJavascript(hook, null)
            }
        }
        web.loadUrl("file:///android_asset/index.html")
    }

    override fun onResume() {
        super.onResume()
        if (!::web.isInitialized) return
        val st = try {
            JSONObject(getSharedPreferences("chat", 0).getString("state", "{}") ?: "{}")
        } catch (e: Exception) { JSONObject() }
        if (!st.optBoolean("bubble")) {
            web.evaluateJavascript("try{st.bubble=false;save();document.querySelector('#bt').checked=false;document.querySelector('#bs').textContent='Désactivée'}catch(e){}", null)
        }
    }

    inner class Bridge {
        @JavascriptInterface
        fun saveKey(k: String) {
            getSharedPreferences("chat", 0).edit().putString("key", k).apply()
        }
        @JavascriptInterface
        fun clearHistory() {
            val p = getSharedPreferences("chat", 0)
            val e = p.edit()
            p.all.keys.filter { it.startsWith("h_") }.forEach { e.remove(it) }
            e.remove("sug_for").apply()
        }
        @JavascriptInterface
        fun state(json: String) {
            getSharedPreferences("chat", 0).edit().putString("state", json).apply()
            runOnUiThread { sync(json) }
        }
    }

    private fun sync(json: String) {
        val on = try { JSONObject(json).optBoolean("bubble") } catch (e: Exception) { false }
        val svc = Intent(this, BubbleService::class.java)
        if (on) {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            } else {
                startForegroundService(svc)
            }
        } else {
            stopService(svc)
        }
    }
}
