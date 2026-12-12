package com.chat.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ServiceInfo
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.text.TextUtils
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import android.graphics.Matrix
import android.view.ViewOutlineProvider
import android.widget.ImageView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Th(val bg: Int, val card: Int, val tx: Int, val mute: Int, val a: Int,
         val b: Int, val mine: Int, val their: Int, val onA: Int)

val THEMES = listOf(
    Th(0xF20D0F2B.toInt(), 0x1AFFFFFF, 0xFFEAF0FF.toInt(), 0xFF9AA6D6.toInt(), 0xFF5CE1E6.toInt(), 0xFFB388FF.toInt(), 0xFF2B2F7A.toInt(), 0xFF1A1E4F.toInt(), 0xFF06102A.toInt()),
    Th(0xF2062A24.toInt(), 0x1AFFFFFF, 0xFFE8FFF6.toInt(), 0xFF8FC9B5.toInt(), 0xFF6DFFB0.toInt(), 0xFF3FD0C9.toInt(), 0xFF0E5B4C.toInt(), 0xFF0B3F36.toInt(), 0xFF03211B.toInt()),
    Th(0xF22A0B26.toInt(), 0x1AFFFFFF, 0xFFFFEAFB.toInt(), 0xFFD59ACB.toInt(), 0xFFFF7AC6.toInt(), 0xFFFFB86B.toInt(), 0xFF6B1F5E.toInt(), 0xFF43153B.toInt(), 0xFF2A0B26.toInt()),
    Th(0xF5F4F7FF.toInt(), 0x14000000, 0xFF14183A.toInt(), 0xFF5B6490.toInt(), 0xFF3D5AFE.toInt(), 0xFF8E5CFF.toInt(), 0xFFD8E0FF.toInt(), 0xFFFFFFFF.toInt(), 0xFFFFFFFF.toInt())
)
val THEME_NAMES = listOf("Néon", "Aurore", "Rose", "Clair")

class Ico(c: Context, private val k: String, var col: Int) : View(c) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND; strokeWidth = 2f
    }

    override fun onDraw(cv: Canvas) {
        val s = (width - paddingLeft - paddingRight) / 24f
        cv.translate(paddingLeft.toFloat(), paddingTop.toFloat())
        cv.scale(s, s)
        p.color = col
        p.style = Paint.Style.STROKE
        val q = Path()
        when (k) {
            "back" -> { q.moveTo(15f, 5f); q.lineTo(8f, 12f); q.lineTo(15f, 19f); cv.drawPath(q, p) }
            "close" -> { cv.drawLine(6f, 6f, 18f, 18f, p); cv.drawLine(18f, 6f, 6f, 18f, p) }
            "refresh" -> {
                cv.drawArc(RectF(5f, 5f, 19f, 19f), -60f, 270f, false, p)
                q.moveTo(5f, 4f); q.lineTo(5.9f, 8.5f); q.lineTo(10f, 7f); cv.drawPath(q, p)
            }
            "globe" -> {
                cv.drawCircle(12f, 12f, 9f, p); cv.drawOval(RectF(8f, 3f, 16f, 21f), p)
                cv.drawLine(3f, 12f, 21f, 12f, p)
            }
            "tr" -> {
                q.moveTo(3f, 19f); q.lineTo(8.5f, 5f); q.lineTo(14f, 19f); cv.drawPath(q, p)
                cv.drawLine(5.2f, 14f, 11.8f, 14f, p)
                val r = Path(); r.moveTo(15f, 20f); r.lineTo(18f, 13f); r.lineTo(21f, 20f)
                cv.drawPath(r, p); cv.drawLine(16f, 18f, 20f, 18f, p)
            }
            "chat" -> {
                cv.drawRoundRect(RectF(3f, 4f, 21f, 17f), 4f, 4f, p)
                q.moveTo(8f, 17f); q.lineTo(8f, 21f); q.lineTo(12f, 17f); cv.drawPath(q, p)
            }
            "ask" -> {
                cv.drawCircle(12f, 12f, 9f, p)
                cv.drawArc(RectF(9f, 7f, 15f, 13f), 180f, 270f, false, p)
                cv.drawLine(12f, 13f, 12f, 14.5f, p)
                p.style = Paint.Style.FILL; cv.drawCircle(12f, 17.2f, 1f, p)
            }
            "gear" -> {
                cv.drawCircle(12f, 12f, 3f, p); cv.drawCircle(12f, 12f, 7f, p)
                for (i in 0 until 8) {
                    val a = Math.toRadians(i * 45.0)
                    cv.drawLine((12 + 7 * Math.cos(a)).toFloat(), (12 + 7 * Math.sin(a)).toFloat(),
                        (12 + 10 * Math.cos(a)).toFloat(), (12 + 10 * Math.sin(a)).toFloat(), p)
                }
            }
            "spark" -> {
                q.moveTo(12f, 3f); q.lineTo(14f, 10f); q.lineTo(21f, 12f); q.lineTo(14f, 14f)
                q.lineTo(12f, 21f); q.lineTo(10f, 14f); q.lineTo(3f, 12f); q.lineTo(10f, 10f)
                q.close(); cv.drawPath(q, p)
            }
            "copy" -> {
                cv.drawRoundRect(RectF(9f, 9f, 20f, 20f), 2f, 2f, p)
                q.moveTo(15f, 9f); q.lineTo(15f, 4f); q.lineTo(4f, 4f); q.lineTo(4f, 15f); q.lineTo(9f, 15f)
                cv.drawPath(q, p)
            }
        }
    }
}

class BubbleService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private var root: LinearLayout? = null
    private var page = "home"
    private var tabApp = "a_wa"
    private var contact = ""
    private var mode = 0
    private val idx = intArrayOf(0, 0)
    private var sugR: List<String> = emptyList()
    private var sugQ: List<String> = emptyList()
    private var loading = false
    private var err = ""
    private val tr = HashMap<String, String>()
    private val ui = Handler(Looper.getMainLooper())
    private val codes = listOf("fr", "en", "es", "el", "zh", "ja")
    private val apps = listOf("a_wa" to "WhatsApp", "a_wab" to "Business", "a_tg" to "Telegram", "a_ms" to "Messenger")
    private val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    private val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

    private val pr: SharedPreferences get() = getSharedPreferences("chat", 0)
    private val th: Th get() = THEMES[pr.getInt("theme", 0).coerceIn(0, THEMES.size - 1)]
    private fun lang() = pr.getString("lang", "fr") ?: "fr"

    override fun onBind(i: Intent?): IBinder? = null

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

    // ---------- outils ----------
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun rr(c: Int, r: Int, sw: Int = 0, sc: Int = 0) = GradientDrawable().apply {
        setColor(c); cornerRadius = dp(r).toFloat()
        if (sw > 0) setStroke(dp(sw), sc)
    }

    private fun tv(t: String, c: Int, sz: Float, bold: Boolean = false) = TextView(this).apply {
        text = t; setTextColor(c); textSize = sz
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun one(s: String, c: Int, sz: Float, b: Boolean) = tv(s, c, sz, b).apply {
        maxLines = 1; isSingleLine = true; ellipsize = TextUtils.TruncateAt.END
    }

    private fun lp(w: Int, h: Int, wt: Float = 0f) = LinearLayout.LayoutParams(w, h, wt)

    private fun params(w: Int, h: Int) = WindowManager.LayoutParams(
        w, h, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.START }

    private fun ib(kind: String, size: Int = 40, sel: Boolean = false, f: () -> Unit): Ico {
        val t = th
        return Ico(this, kind, if (sel) t.onA else t.a).apply {
            setPadding(dp(9), dp(9), dp(9), dp(9))
            layoutParams = lp(dp(size), dp(size))
            background = if (sel) GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(t.a, t.b)).apply { shape = GradientDrawable.OVAL } else rr(t.card, 20)
            setOnClickListener { f() }
        }
    }

    private fun bar(lead: View, title: String, sub: String, vararg end: View): LinearLayout {
        val t = th
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(10))
            addView(lead)
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, dp(6), 0)
                addView(one(title, t.tx, 17f, true))
                if (sub.isNotEmpty()) addView(one(sub, t.mute, 12f, false))
            }, lp(0, WRAP, 1f))
            end.forEach {
                val l = (it.layoutParams as? LinearLayout.LayoutParams) ?: lp(dp(40), dp(40))
                l.leftMargin = dp(6)
                addView(it, l)
            }
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(row)
            addView(View(context).apply { setBackgroundColor((t.a and 0x00FFFFFF) or 0x22000000) },
                lp(MATCH, dp(1)).apply { setMargins(dp(14), 0, dp(14), 0) })
        }
    }

    private fun chipBg(on: Boolean): GradientDrawable {
        val t = th
        return if (on) GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(t.a, t.b))
            .apply { cornerRadius = dp(18).toFloat() } else rr(t.card, 18)
    }

    // ---------- bulle ----------
    private fun robotView(sz: Int, ring: Int = 2): ImageView {
        val v = ImageView(this)
        v.setImageResource(R.drawable.robot)
        v.scaleType = ImageView.ScaleType.MATRIX
        val intr = dp(108).toFloat()
        val sc = sz * 1.45f / intr
        v.imageMatrix = Matrix().apply {
            setScale(sc, sc)
            postTranslate(sz / 2f - intr * sc / 2f, sz / 2f - intr * sc / 2f)
        }
        v.background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
            intArrayOf(0xFF2A2F8F.toInt(), 0xFF0D0F2B.toInt())).apply {
            shape = GradientDrawable.OVAL; setStroke(dp(ring), 0xFF5CE1E6.toInt())
        }
        v.clipToOutline = true
        v.outlineProvider = ViewOutlineProvider.BACKGROUND
        v.layoutParams = lp(sz, sz)
        return v
    }

    private fun pill(kind: String, label: String, on: Boolean, f: () -> Unit): LinearLayout {
        val t = th
        return LinearLayout(this).apply {
            gravity = Gravity.CENTER; setPadding(dp(14), dp(8), dp(14), dp(8))
            background = if (on) chipBg(true) else rr(0x00000000, 18)
            addView(Ico(context, kind, if (on) t.onA else t.mute), lp(dp(18), dp(18)))
            addView(tv(label, if (on) t.onA else t.mute, 13f, on).apply { setPadding(dp(6), 0, 0, 0) })
            setOnClickListener { f() }
        }
    }

    private fun section(title: String): TextView =
        tv(title, th.mute, 13f, true).apply { setPadding(dp(4), dp(14), 0, dp(8)) }

    private fun addBubble() {
        val sz = dp(62)
        val b = robotView(sz, 2)
        val p = params(sz, sz).apply { x = dp(8); y = dp(300) }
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

    private fun togglePanel() {
        root?.let { wm.removeView(it); root = null; return }
        if (pr.getBoolean("win_off", false)) {
            Toast.makeText(this, "Fenêtre flottante désactivée dans les paramètres", Toast.LENGTH_SHORT).show()
            return
        }
        val r = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val m = resources.displayMetrics
        val w = params((m.widthPixels * 0.94).toInt(), (m.heightPixels * 0.74).toInt())
        w.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        w.y = dp(24)
        root = r; page = "home"; render()
        wm.addView(r, w)
    }

    private fun render() {
        val r = root ?: return
        r.removeAllViews()
        r.background = rr(th.bg, 26, 1, (th.a and 0x00FFFFFF) or 0x55000000)
        when (page) { "chat" -> chatPage(r); "set" -> setPage(r); else -> homePage(r) }
    }

    // ---------- page principale ----------
    private fun homePage(r: LinearLayout) {
        val t = th
        r.addView(bar(robotView(dp(44), 2), "Chat IA", "Assistant de messagerie",
            ib("gear") { page = "set"; render() }, ib("close") { togglePanel() }))
        val st = try { JSONObject(pr.getString("state", "{}") ?: "{}") } catch (e: Exception) { JSONObject() }
        val all = pr.all.keys.filter { it.startsWith("src_") }.map { it.removePrefix("src_") }
        val tabs = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val row = LinearLayout(this).apply { setPadding(dp(12), dp(10), dp(12), dp(8)) }
        apps.forEach { (k, n) ->
            val on = k == tabApp
            val c = all.count { pr.getString("src_$it", "") == k }
            row.addView(tv(if (c > 0) "$n  $c" else n, if (on) t.onA else t.mute, 14f, on).apply {
                setPadding(dp(16), dp(8), dp(16), dp(8))
                background = chipBg(on)
                setOnClickListener { tabApp = k; render() }
            }, lp(WRAP, WRAP).apply { rightMargin = dp(8) })
        }
        tabs.addView(row)
        r.addView(tabs, lp(MATCH, WRAP))
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(4), dp(12), dp(14))
        }
        val names = all.filter { pr.getString("src_$it", "") == tabApp }
            .sortedByDescending { pr.getLong("t_$it", 0L) }
        if (names.isEmpty()) {
            col.addView(LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                setPadding(dp(20), dp(28), dp(20), dp(10))
                addView(robotView(dp(84), 3))
                addView(tv("Aucune conversation", t.tx, 16f, true)
                    .apply { gravity = Gravity.CENTER; setPadding(0, dp(14), 0, dp(4)) })
                addView(tv(if (!st.optBoolean(tabApp)) "Active cette appli dans la page Applis de Chat."
                    else "Les messages reçus sur cette appli apparaîtront ici.", t.mute, 13f)
                    .apply { gravity = Gravity.CENTER })
            }, lp(MATCH, WRAP))
        }
        names.forEach { n -> col.addView(contactRow(n), lp(MATCH, WRAP).apply { bottomMargin = dp(8) }) }
        r.addView(ScrollView(this).apply { addView(col) }, lp(MATCH, 0, 1f))
    }

    private fun contactRow(n: String): LinearLayout {
        val t = th
        val h = Gemini.history(pr, n)
        var last = ""
        if (h.length() > 0) {
            val m = h.getJSONObject(h.length() - 1)
            last = (if (m.getString("r") == "me") "Toi : " else "") + m.getString("t")
        }
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(pr.getLong("t_$n", 0L)))
        return LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(11), dp(12), dp(11)); background = rr(t.card, 18)
            addView(tv(n.take(1).uppercase(), t.onA, 17f, true).apply {
                gravity = Gravity.CENTER
                background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(t.a, t.b))
                    .apply { shape = GradientDrawable.OVAL }
            }, lp(dp(44), dp(44)))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, dp(6), 0)
                addView(one(n, t.tx, 15f, true)); addView(one(last, t.mute, 13f, false))
            }, lp(0, WRAP, 1f))
            addView(tv(time, t.mute, 11f))
            setOnClickListener { openChat(n) }
        }
    }

    // ---------- page messagerie ----------
    private fun openChat(n: String) {
        contact = n; page = "chat"; mode = 0; err = ""
        sugR = emptyList(); sugQ = emptyList(); idx[0] = 0; idx[1] = 0
        loadSugg(); render()
    }

    private fun lastText(): String {
        val h = Gemini.history(pr, contact)
        return if (h.length() > 0) h.getJSONObject(h.length() - 1).getString("t") else ""
    }

    private fun loadSugg() {
        val p = pr
        if (p.getString("sug_for", "") == "$contact|${lastText()}|${lang()}") {
            sugR = Gemini.list(p.getString("sug_r", "[]") ?: "[]")
            sugQ = Gemini.list(p.getString("sug_q", "[]") ?: "[]")
        } else fetch(false)
    }

    private fun fetch(more: Boolean) {
        val p = pr
        val k = p.getString("key", "") ?: ""
        if (!Gemini.enabled(p)) {
            err = if (k.isBlank()) "Ajoute ta clé Gemini dans l'app, page IA."
            else "Les suggestions IA sont désactivées dans l'app."
            return
        }
        loading = true; err = ""
        val c = contact; val lg = lang(); val ln = Gemini.langName(lg)
        val hist = Gemini.history(p, c)
        val avoid = if (more) sugR + sugQ else emptyList()
        Thread {
            val res = Gemini.suggest(k, c, hist, ln, avoid)
            ui.post {
                loading = false
                if (c == contact && lg == lang()) {
                    if (res != null) { sugR = res.first; sugQ = res.second; idx[0] = 0; idx[1] = 0 }
                    else err = "Suggestion indisponible. Vérifie ta clé et ta connexion."
                    if (root != null && page == "chat") render()
                }
            }
        }.start()
    }

    private fun cur(): String? = (if (mode == 0) sugR else sugQ).getOrNull(idx[mode])

    private fun next() {
        if (loading) return
        val l = if (mode == 0) sugR else sugQ
        if (idx[mode] + 1 < l.size) idx[mode]++ else fetch(true)
        render()
    }

    private fun use(s: String?) {
        if (s == null) return
        getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("chat", s))
        Gemini.addMsg(pr, contact, "me", s)
        if (idx[mode] + 1 < (if (mode == 0) sugR else sugQ).size) idx[mode]++
        Toast.makeText(this, "Copié, colle-le dans la conversation", Toast.LENGTH_SHORT).show()
        render()
    }

    private fun cycleLang() {
        val i = codes.indexOf(lang())
        pr.edit().putString("lang", codes[(i + 1) % codes.size]).apply()
        sugR = emptyList(); sugQ = emptyList(); idx[0] = 0; idx[1] = 0; err = ""
        loadSugg(); render()
    }

    private fun translate(txt: String) {
        if (tr.remove(txt) != null) { render(); return }
        val k = pr.getString("key", "") ?: ""
        if (k.isBlank()) {
            Toast.makeText(this, "Ajoute ta clé Gemini dans l'app, page IA", Toast.LENGTH_SHORT).show()
            return
        }
        tr[txt] = "Traduction…"; render()
        Thread {
            val x = Gemini.translate(k, txt)
            ui.post {
                tr[txt] = x ?: "Traduction indisponible"
                if (root != null && page == "chat") render()
            }
        }.start()
    }

    private fun chatPage(r: LinearLayout) {
        val t = th
        val srcName = apps.firstOrNull { it.first == pr.getString("src_$contact", "") }?.second ?: ""
        val lead = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(ib("back") { page = "home"; render() })
            addView(tv(contact.take(1).uppercase(), t.onA, 16f, true).apply {
                gravity = Gravity.CENTER
                background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(t.a, t.b))
                    .apply { shape = GradientDrawable.OVAL }
            }, lp(dp(42), dp(42)).apply { leftMargin = dp(8) })
        }
        val lg = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL; setPadding(dp(10), 0, dp(12), 0)
            background = rr(t.card, 20)
            layoutParams = lp(WRAP, dp(40))
            addView(Ico(context, "globe", t.a), lp(dp(20), dp(20)))
            addView(tv(lang().uppercase(), t.a, 12f, true).apply { setPadding(dp(4), 0, 0, 0) })
            setOnClickListener { cycleLang() }
        }
        r.addView(bar(lead, contact,
            srcName + " · " + Gemini.langName(lang()).replaceFirstChar { it.uppercase() },
            lg, ib("close") { togglePanel() }))

        val h = Gemini.history(pr, contact)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(10), dp(12), dp(6))
        }
        val maxW = (resources.displayMetrics.widthPixels * 0.94 * 0.70).toInt()
        for (i in 0 until h.length()) {
            val m = h.getJSONObject(i)
            val mine = m.getString("r") == "me"
            val txt = m.getString("t")
            val b = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(13), dp(9), dp(10), dp(5))
                background = GradientDrawable().apply {
                    setColor(if (mine) t.mine else t.their)
                    val a = dp(18).toFloat(); val c = dp(5).toFloat()
                    cornerRadii = if (mine) floatArrayOf(a, a, a, a, c, c, a, a)
                        else floatArrayOf(a, a, a, a, a, a, c, c)
                }
                addView(tv(txt, t.tx, 15f).apply { maxWidth = maxW })
                tr[txt]?.let {
                    addView(tv(it, t.a, 13f).apply {
                        maxWidth = maxW; setTypeface(typeface, Typeface.ITALIC); setPadding(0, dp(6), 0, 0)
                    })
                }
                addView(Ico(context, "tr", t.mute).apply {
                    setPadding(dp(3), dp(3), dp(3), dp(3))
                    setOnClickListener { translate(txt) }
                }, lp(dp(26), dp(26)).apply { gravity = Gravity.END })
            }
            col.addView(LinearLayout(this).apply {
                gravity = if (mine) Gravity.END else Gravity.START
                addView(b)
            }, lp(MATCH, WRAP).apply { bottomMargin = dp(8) })
        }
        if (h.length() == 0) col.addView(tv("Pas encore de messages.", t.mute, 14f))
        val sv = ScrollView(this).apply { addView(col) }
        r.addView(sv, lp(MATCH, 0, 1f))
        sv.post { sv.fullScroll(View.FOCUS_DOWN) }

        val s = cur()
        val total = (if (mode == 0) sugR else sugQ).size
        val msg = when {
            loading -> "Gemini réfléchit…"
            s != null -> s
            err.isNotEmpty() -> err
            else -> "Touche l'icône d'actualisation pour obtenir une suggestion."
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = rr(t.card, 22, 1, (t.a and 0x00FFFFFF) or 0x44000000)
            addView(LinearLayout(context).apply {
                gravity = Gravity.CENTER_VERTICAL
                background = rr(0x33000000, 20)
                setPadding(dp(3), dp(3), dp(3), dp(3))
                addView(pill("chat", "Réponse", mode == 0) { mode = 0; render() })
                addView(pill("ask", "Question", mode == 1) { mode = 1; render() },
                    lp(WRAP, WRAP).apply { leftMargin = dp(4) })
                addView(View(context), lp(0, 1, 1f))
                addView(tv(if (total > 0 && s != null) "${idx[mode] + 1}/$total" else "", t.mute, 12f)
                    .apply { setPadding(dp(8), 0, dp(10), 0) })
            })
            addView(LinearLayout(context).apply {
                setPadding(0, dp(12), 0, dp(12))
                addView(View(context).apply { background = rr(t.a, 2) },
                    lp(dp(3), MATCH).apply { rightMargin = dp(10) })
                addView(tv(msg, if (s != null && !loading) t.tx else t.mute, 16f).apply { minLines = 2 },
                    lp(0, WRAP, 1f))
            })
            addView(LinearLayout(context).apply {
                gravity = Gravity.CENTER_VERTICAL
                addView(ib("refresh", 44) { next() })
                addView(LinearLayout(context).apply {
                    gravity = Gravity.CENTER
                    background = chipBg(true)
                    addView(Ico(context, "copy", t.onA), lp(dp(20), dp(20)))
                    addView(tv("Copier", t.onA, 15f, true).apply { setPadding(dp(8), 0, 0, 0) })
                    setOnClickListener { use(s) }
                }, lp(0, dp(44), 1f).apply { leftMargin = dp(10) })
            })
        }
        r.addView(card, lp(MATCH, WRAP).apply { setMargins(dp(10), dp(4), dp(10), dp(10)) })
    }

    // ---------- paramètres ----------
    private fun toggle(title: String, sub: String, on: Boolean, f: (Boolean) -> Unit): LinearLayout {
        val t = th
        return LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(12), dp(10), dp(12)); background = rr(t.card, 16)
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(tv(title, t.tx, 15f, true)); addView(tv(sub, t.mute, 12f))
            }, lp(0, WRAP, 1f))
            addView(Switch(context).apply { isChecked = on; setOnCheckedChangeListener { _, c -> f(c) } })
        }
    }

    private fun setPage(r: LinearLayout) {
        val t = th
        r.addView(bar(ib("back") { page = "home"; render() }, "Paramètres", "Personnalise ta fenêtre",
            ib("close") { togglePanel() }))
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(2), dp(14), dp(16))
        }
        col.addView(section("Thème"))
        val sw = LinearLayout(this).apply {
            gravity = Gravity.CENTER; setPadding(dp(8), dp(14), dp(8), dp(12)); background = rr(t.card, 18)
        }
        THEMES.forEachIndexed { i, x ->
            val on = pr.getInt("theme", 0) == i
            sw.addView(LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                addView(View(context).apply {
                    background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(x.a, x.b)).apply {
                        shape = GradientDrawable.OVAL
                        if (on) setStroke(dp(3), t.tx)
                    }
                }, lp(dp(46), dp(46)))
                addView(tv(THEME_NAMES[i], if (on) t.tx else t.mute, 12f, on).apply { setPadding(0, dp(6), 0, 0) })
                setOnClickListener { pr.edit().putInt("theme", i).apply(); render() }
            }, lp(0, WRAP, 1f))
        }
        col.addView(sw, lp(MATCH, WRAP))
        col.addView(section("Langue des suggestions"))
        val hs = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val lr = LinearLayout(this).apply { setPadding(0, 0, 0, dp(4)) }
        codes.forEach { c ->
            val on = c == lang()
            lr.addView(tv(Gemini.langName(c).replaceFirstChar { it.uppercase() },
                if (on) t.onA else t.mute, 14f, on).apply {
                setPadding(dp(14), dp(8), dp(14), dp(8)); background = chipBg(on)
                setOnClickListener {
                    pr.edit().putString("lang", c).apply()
                    sugR = emptyList(); sugQ = emptyList(); render()
                }
            }, lp(WRAP, WRAP).apply { rightMargin = dp(8) })
        }
        hs.addView(lr)
        col.addView(hs)
        col.addView(section("Fenêtre et bulle"))
        col.addView(toggle("Bulle flottante", "Éteinte, la bulle disparaît. Réactive-la depuis l'app.", true) { on ->
            if (!on) {
                val st = try { JSONObject(pr.getString("state", "{}") ?: "{}") } catch (e: Exception) { JSONObject() }
                pr.edit().putString("state", st.put("bubble", false).toString()).apply()
                stopSelf()
            }
        }, lp(MATCH, WRAP))
        col.addView(toggle("Fenêtre flottante", "Ouvre la fenêtre IA quand tu touches la bulle.",
            !pr.getBoolean("win_off", false)) { on ->
            pr.edit().putBoolean("win_off", !on).apply()
            if (!on) togglePanel()
        }, lp(MATCH, WRAP).apply { topMargin = dp(8) })
        r.addView(ScrollView(this).apply { addView(col) }, lp(MATCH, 0, 1f))
    }

    override fun onDestroy() {
        try { root?.let { wm.removeView(it) } } catch (e: Exception) {}
        try { bubble?.let { wm.removeView(it) } } catch (e: Exception) {}
        root = null; bubble = null
        super.onDestroy()
    }
}
