package com.chat.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class BubbleService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null

    override fun onBind(i: Intent?): IBinder? = null
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("bubble", "Bulle", NotificationManager.IMPORTANCE_MIN))
        val n = Notification.Builder(this, "bubble")
            .setContentTitle("Chat est actif")
            .setSmallIcon(android.R.drawable.ic_dialog_info).build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, n)
        }
        wm = getSystemService(WindowManager::class.java)
        if (bubble == null) addBubble()
        return START_STICKY
    }

    private fun params(w: Int, h: Int) = WindowManager.LayoutParams(
        w, h, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.START }

    private fun addBubble() {
        val b = TextView(this).apply {
            text = "IA"; gravity = Gravity.CENTER
            setTextColor(0xFF06102A.toInt()); textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                colors = intArrayOf(0xFF5CE1E6.toInt(), 0xFFB388FF.toInt())
            }
        }
        val p = params(dp(58), dp(58)).apply { x = dp(8); y = dp(300) }
        var dx = 0f; var dy = 0f; var sx = 0; var sy = 0; var moved = false
        b.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx = p.x; sy = p.y; dx = e.rawX; dy = e.rawY; moved = false }
                MotionEvent.ACTION_MOVE -> {
                    val mx = (e.rawX - dx).toInt(); val my = (e.rawY - dy).toInt()
                    if (Math.abs(mx) + Math.abs(my) > 10) moved = true
                    p.x = sx + mx; p.y = sy + my
                    wm.updateViewLayout(b, p)
                }
                MotionEvent.ACTION_UP -> if (!moved) togglePanel()
            }
            true
        }
        wm.addView(b, p)
        bubble = b
    }

    private fun label(t: String, color: Int, size: Float) = TextView(this).apply {
        text = t; setTextColor(color); textSize = size
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) }
    }

    private fun chip(s: String, from: String): TextView {
        val v = label(s, 0xFFEAF0FF.toInt(), 15f)
        v.setPadding(dp(12), dp(10), dp(12), dp(10))
        v.background = GradientDrawable().apply {
            setColor(0x1AFFFFFF); cornerRadius = dp(14).toFloat()
        }
        v.setOnClickListener {
            getSystemService(ClipboardManager::class.java)
                .setPrimaryClip(ClipData.newPlainText("chat", s))
            if (from.isNotEmpty()) Gemini.addMsg(getSharedPreferences("chat", 0), from, "me", s)
            Toast.makeText(this, "Copié", Toast.LENGTH_SHORT).show()
            togglePanel()
        }
        return v
    }

    private fun togglePanel() {
        panel?.let { wm.removeView(it); panel = null; return }
        val pr = getSharedPreferences("chat", 0)
        val from = pr.getString("from", "") ?: ""
        val text = pr.getString("text", "") ?: ""
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(14))
            background = GradientDrawable().apply {
                setColor(0xF2171A45.toInt()); cornerRadius = dp(22).toFloat()
                setStroke(dp(1), 0x555CE1E6)
            }
        }
        box.addView(label(
            if (text.isEmpty()) "Aucun message reçu pour l'instant." else "$from : $text",
            0xFF9AA6D6.toInt(), 13f))
        val ready = pr.getString("sug_for", "") == "$from|$text"
        val reps = if (ready) Gemini.list(pr.getString("sug_r", "[]") ?: "[]") else suggest(text)
        val qs = if (ready) Gemini.list(pr.getString("sug_q", "[]") ?: "[]") else emptyList()
        if (!ready && text.isNotEmpty() && Gemini.enabled(pr)) {
            box.addView(label("Gemini prépare des suggestions, rouvre la bulle dans un instant.",
                0xFF5CE1E6.toInt(), 12f))
        }
        if (reps.isNotEmpty()) {
            box.addView(label("Réponses", 0xFF5CE1E6.toInt(), 13f))
            reps.forEach { box.addView(chip(it, from)) }
        }
        if (qs.isNotEmpty()) {
            box.addView(label("Questions pour relancer", 0xFFB388FF.toInt(), 13f))
            qs.forEach { box.addView(chip(it, from)) }
        }
        val lp = params((resources.displayMetrics.widthPixels * 0.92).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT)
        lp.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        lp.y = dp(90)
        wm.addView(box, lp)
        panel = box
    }

    private fun suggest(t: String): List<String> {
        val l = t.lowercase()
        return when {
            Regex("bonjour|salut|bonsoir|coucou").containsMatchIn(l) -> listOf(
                "Bonjour ! J'espère que ta journée se passe bien.",
                "Salut ! Ravi(e) de te lire, comment vas-tu ?",
                "Bonsoir ! Comment s'est passée ta journée ?")
            l.contains("merci") -> listOf(
                "Avec plaisir !", "Je t'en prie, c'est naturel.",
                "Content(e) d'avoir pu aider.")
            l.contains("?") -> listOf(
                "Bonne question, je réfléchis et je te réponds.",
                "Je te réponds dès que possible, merci de ta patience.",
                "Bien sûr, dis-m'en un peu plus ?")
            else -> listOf(
                "Merci pour ton message, je te réponds très vite.",
                "C'est noté, merci de me l'avoir dit.",
                "Intéressant ! Raconte-moi en plus ?")
        }
    }

    override fun onDestroy() {
        panel?.let { wm.removeView(it) }
        bubble?.let { wm.removeView(it) }
        super.onDestroy()
    }
}
