package com.chat.app

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONArray
import org.json.JSONObject

class NotifService : NotificationListenerService() {
    private val keys = mapOf(
        "com.whatsapp" to "a_wa",
        "com.whatsapp.w4b" to "a_wab",
        "org.telegram.messenger" to "a_tg",
        "com.facebook.orca" to "a_ms"
    )

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val key = keys[sbn.packageName] ?: return
        val p = getSharedPreferences("chat", 0)
        val st = try { JSONObject(p.getString("state", "{}") ?: "{}") } catch (e: Exception) { JSONObject() }
        if (!st.optBoolean(key)) return
        val n = sbn.notification
        if ((n.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return
        val title = n.extras.getCharSequence("android.title")?.toString() ?: ""
        val text = n.extras.getCharSequence("android.text")?.toString() ?: ""
        if (text.isBlank() || title.isBlank()) return
        if (!Gemini.addMsg(p, title, "them", text)) return
        val lg = p.getString("lang", "fr") ?: "fr"
        p.edit().putString("from", title).putString("text", text)
            .putString("src_$title", key)
            .putLong("t_$title", System.currentTimeMillis()).apply()
        if (Gemini.enabled(p)) {
            val k = p.getString("key", "") ?: ""
            val hist = Gemini.history(p, title)
            Thread {
                val r = Gemini.suggest(k, title, hist, Gemini.langName(lg), emptyList())
                if (r != null) {
                    p.edit().putString("sug_for", "$title|$text|$lg")
                        .putString("sug_r", JSONArray(r.first).toString())
                        .putString("sug_q", JSONArray(r.second).toString()).apply()
                }
            }.start()
        }
    }
}
