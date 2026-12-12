package com.chat.app

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object Gemini {
    private const val MODEL = "gemini-2.5-flash"
    private const val SYS = "Tu aides une personne a repondre a ses messages. " +
        "Tu recois l'historique d'une conversation, le dernier message vient de l'interlocuteur. " +
        "Reste strictement sur le sujet de la conversation, sans rien inventer. " +
        "Ton amical, poli et respectueux, phrases courtes, meme langue que l'interlocuteur. " +
        "Donne 3 reponses possibles au dernier message et 3 questions de relance naturelles " +
        "qui prolongent ce qui vient d'etre dit. " +
        "Reponds uniquement en JSON : {\"replies\":[\"..\"],\"questions\":[\"..\"]}"

    fun enabled(p: SharedPreferences): Boolean {
        val k = p.getString("key", "") ?: ""
        val st = try { JSONObject(p.getString("state", "{}") ?: "{}") } catch (e: Exception) { JSONObject() }
        return k.isNotBlank() && st.optBoolean("ai", true)
    }

    @Synchronized
    fun addMsg(p: SharedPreferences, contact: String, role: String, text: String): Boolean {
        val k = "h_$contact"
        val arr = try { JSONArray(p.getString(k, "[]")) } catch (e: Exception) { JSONArray() }
        if (arr.length() > 0) {
            val last = arr.getJSONObject(arr.length() - 1)
            if (last.getString("r") == role && last.getString("t") == text) return false
        }
        arr.put(JSONObject().put("r", role).put("t", text))
        val out = JSONArray()
        for (i in maxOf(0, arr.length() - 20) until arr.length()) out.put(arr.get(i))
        p.edit().putString(k, out.toString()).apply()
        return true
    }

    fun history(p: SharedPreferences, contact: String): JSONArray =
        try { JSONArray(p.getString("h_$contact", "[]")) } catch (e: Exception) { JSONArray() }

    fun list(s: String): List<String> = try {
        val a = JSONArray(s)
        (0 until a.length()).map { a.getString(it) }
    } catch (e: Exception) { emptyList() }

    fun suggest(key: String, contact: String, hist: JSONArray): Pair<List<String>, List<String>>? {
        return try {
            val sb = StringBuilder("Conversation avec $contact :\n")
            for (i in 0 until hist.length()) {
                val h = hist.getJSONObject(i)
                sb.append(if (h.getString("r") == "me") "Moi : " else "$contact : ")
                    .append(h.getString("t")).append("\n")
            }
            val body = JSONObject()
                .put("systemInstruction", JSONObject().put("parts",
                    JSONArray().put(JSONObject().put("text", SYS))))
                .put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts",
                    JSONArray().put(JSONObject().put("text", sb.toString())))))
                .put("generationConfig", JSONObject()
                    .put("responseMimeType", "application/json").put("temperature", 0.8))
            val c = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent")
                .openConnection() as HttpURLConnection
            c.requestMethod = "POST"
            c.connectTimeout = 15000
            c.readTimeout = 30000
            c.doOutput = true
            c.setRequestProperty("Content-Type", "application/json")
            c.setRequestProperty("x-goog-api-key", key)
            c.outputStream.use { it.write(body.toString().toByteArray()) }
            if (c.responseCode != 200) return null
            val res = c.inputStream.bufferedReader().readText()
            val txt = JSONObject(res).getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
            val o = JSONObject(txt.trim().removePrefix("```json").removeSuffix("```").trim())
            val r = list(o.getJSONArray("replies").toString()).take(3)
            val q = list(o.getJSONArray("questions").toString()).take(3)
            if (r.isEmpty()) null else Pair(r, q)
        } catch (e: Exception) { null }
    }
}
