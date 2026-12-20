package com.scorvex.akrex

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.*
import android.graphics.Typeface

class MainActivity : Activity() {
    private val gold = Color.rgb(218, 174, 83)
    private val black = Color.rgb(10, 10, 12)
    private val panel = Color.rgb(24, 24, 27)
    private lateinit var web: WebView
    private lateinit var address: EditText
    private lateinit var status: TextView
    private val blocked = listOf("doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "adservice.google.", "adnxs.com", " تبلیغ", "taboola.com", "outbrain.com",
        "scorecardresearch.com", "adsystem.com", "adserver.")
    private val history = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = black
        window.navigationBarColor = black
        buildUi()
        showHome()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(black)
            setPadding(12, 10, 12, 8)
        }
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val mark = TextView(this).apply {
            text = "♏"
            textSize = 30f
            setTextColor(gold)
            setPadding(2, 0, 10, 0)
        }
        val title = TextView(this).apply {
            text = "AKREX"
            textSize = 22f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(gold)
        }
        val subtitle = TextView(this).apply {
            text = "  BROWSER"
            textSize = 11f
            setTextColor(Color.LTGRAY)
        }
        brand.addView(mark)
        brand.addView(title)
        brand.addView(subtitle)
        root.addView(brand, LinearLayout.LayoutParams(-1, 48))

        val addressRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(panel)
            setPadding(12, 2, 8, 2)
        }
        address = EditText(this).apply {
            hint = "Ara veya adres gir"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 15f
            setSingleLine(true)
            setBackgroundColor(Color.TRANSPARENT)
            imeOptions = EditorInfo.IME_ACTION_GO
            setSelectAllOnFocus(false)
            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_GO || action == EditorInfo.IME_ACTION_DONE) {
                    openUrl(text.toString()); true
                } else false
            }
        }
        val go = button("Git") { openUrl(address.text.toString()) }
        addressRow.addView(address, LinearLayout.LayoutParams(0, 48, 1f))
        addressRow.addView(go)
        val addressParams = LinearLayout.LayoutParams(-1, 52)
        addressParams.topMargin = 8
        root.addView(addressRow, addressParams)

        status = TextView(this).apply {
            text = "●  Reklam filtresi etkin"
            textSize = 11f
            setTextColor(gold)
            setPadding(4, 6, 4, 6)
        }
        root.addView(status)

        web = WebView(this)
        web.setBackgroundColor(Color.WHITE)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.loadsImagesAutomatically = true
        web.settings.useWideViewPort = true
        web.settings.loadWithOverviewMode = true
        web.settings.setSupportZoom(true)
        web.settings.builtInZoomControls = true
        web.settings.displayZoomControls = false
        web.settings.mediaPlaybackRequiresUserGesture = true
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val u = request?.url?.toString() ?: return false
                if (u.startsWith("http://") || u.startsWith("https://")) return false
                return true
            }
            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                val host = request?.url?.host?.lowercase() ?: return null
                if (blocked.any { host.contains(it) }) {
                    return WebResourceResponse("text/plain", "utf-8", 204, "Blocked", emptyMap(), null)
                }
                return super.shouldInterceptRequest(view, request)
            }
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                address.setText(url ?: "")
                status.text = "●  Sayfa yükleniyor"
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                url?.let { if (history.lastOrNull() != it) history.add(it) }
                status.text = "●  Reklam filtresi etkin  •  Sayfa hazır"
            }
        }
        web.setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
            val path = Uri.parse(url).lastPathSegment?.lowercase() ?: ""
            val isMedia = path.endsWith(".mp4") || path.endsWith(".mp3") ||
                mimeType?.startsWith("video/") == true || mimeType?.startsWith("audio/") == true
            if (url.startsWith("https://") && isMedia) {
                val request = DownloadManager.Request(Uri.parse(url))
                    .setTitle(path.ifBlank { "AKREX medya dosyası" })
                    .setDescription("AKREX Browser indirmesi")
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setAllowedOverMetered(true)
                    .setAllowedOverRoaming(false)
                if (!userAgent.isNullOrBlank()) request.addRequestHeader("User-Agent", userAgent)
                try {
                    val filename = URLUtil.guessFileName(url, contentDisposition, mimeType)
                    request.setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, filename)
                    (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                    Toast.makeText(this, "İndirme başladı", Toast.LENGTH_SHORT).show()
                } catch (_: Exception) {
                    Toast.makeText(this, "Bu dosya indirilemedi", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Yalnızca doğrudan MP3/MP4 medya bağlantıları desteklenir", Toast.LENGTH_LONG).show()
            }
        }

        root.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 6, 0, 0)
        }
        nav.addView(button("‹") { if (web.canGoBack()) web.goBack() }, LinearLayout.LayoutParams(0, 46, 1f))
        nav.addView(button("›") { if (web.canGoForward()) web.goForward() }, LinearLayout.LayoutParams(0, 46, 1f))
        nav.addView(button("⌂") { showHome() }, LinearLayout.LayoutParams(0, 46, 1f))
        nav.addView(button("↻") { web.reload() }, LinearLayout.LayoutParams(0, 46, 1f))
        nav.addView(button("↓") { showDownloads() }, LinearLayout.LayoutParams(0, 46, 1f))
        root.addView(nav)
        val footer = TextView(this).apply {
            text = "SCORVEX STUDIO"
            textSize = 9f
            letterSpacing = 2f
            gravity = Gravity.CENTER
            setTextColor(gold)
            setPadding(0, 5, 0, 0)
        }
        root.addView(footer)
        setContentView(root)
    }

    private fun button(label: String, action: () -> Unit) = TextView(this).apply {
        text = label
        textSize = 16f
        gravity = Gravity.CENTER
        setTextColor(gold)
        setPadding(12, 8, 12, 8)
        setOnClickListener { action() }
    }

    private fun showHome() {
        address.setText("")
        status.text = "●  AKREX ana ekranı  •  Reklam filtresi etkin"
        val html = """
<!doctype html><html lang="tr"><head><meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
<style>
:root{color-scheme:dark}*{box-sizing:border-box}body{margin:0;background:radial-gradient(ellipse at 50% 8%,#292113 0,#101012 42%,#080809 100%);color:#f5f0e5;font-family:Arial,sans-serif;min-height:100vh}
.wrap{padding:28px 20px 34px;max-width:620px;margin:auto}.brand{text-align:center;margin:18px 0 28px}.sigil{font-size:52px;color:#e5bb62;text-shadow:0 0 24px #b8862d}.name{font-size:34px;letter-spacing:5px;font-weight:900;color:#e5bb62}.sub{font-size:11px;letter-spacing:5px;color:#c6b68e;margin-top:4px}
.tag{font-size:11px;letter-spacing:2px;color:#a88a4a;text-align:center;margin:20px 0 12px}.search{display:flex;background:#1c1b19;border:1px solid #a8843e;border-radius:18px;padding:6px;box-shadow:0 0 22px #8e672422}.search input{flex:1;min-width:0;background:transparent;border:0;outline:0;color:#fff;padding:14px;font-size:16px}.search button{background:linear-gradient(135deg,#f1d58d,#a8792c);border:0;border-radius:13px;color:#17120a;font-weight:bold;padding:0 18px;font-size:15px}
.section{margin-top:34px;color:#d9bd7b;font-size:13px;letter-spacing:2px}.grid{display:grid;grid-template-columns:repeat(2,1fr);gap:12px;margin-top:14px}.tile{display:block;text-decoration:none;color:#eee5d1;background:linear-gradient(145deg,#201e1a,#121214);border:1px solid #594523;border-radius:15px;padding:18px 14px;min-height:88px}.tile b{display:block;color:#e4bd6a;font-size:15px;margin-bottom:7px}.tile span{font-size:11px;color:#a9a29a}.line{height:1px;background:linear-gradient(90deg,transparent,#8f6c32,transparent);margin:30px 0 16px}.foot{text-align:center;color:#786b50;font-size:10px;letter-spacing:3px;margin-top:30px}
</style></head><body><div class="wrap"><div class="brand"><div class="sigil">♏</div><div class="name">AKREX</div><div class="sub">PRIVATE BROWSER</div></div>
<div class="tag">GÜVENLİ • HIZLI • ÖZGÜR</div>
<form class="search" action="https://www.google.com/search" method="get"><input name="q" placeholder="Web'de ara veya adres yaz..." autocomplete="off"><button type="submit">ARA ↗</button></form>
<div class="section">HIZLI ERİŞİM</div><div class="grid">
<a class="tile" href="https://www.google.com"><b>Google</b><span>Web araması</span></a>
<a class="tile" href="https://www.youtube.com"><b>YouTube</b><span>Video ve içerikler</span></a>
<a class="tile" href="https://www.wikipedia.org"><b>Wikipedia</b><span>Bilgi ve keşif</span></a>
<a class="tile" href="https://www.gmail.com"><b>Gmail</b><span>E-posta kutusu</span></a>
</div><div class="line"></div><div class="foot">SCORVEX STUDIO · AKREX</div></div></body></html>
        """.trimIndent()
        web.loadDataWithBaseURL("https://akrex.home/", html, "text/html", "UTF-8", null)
    }

    private fun openUrl(raw: String) {
        val value = raw.trim()
        if (value.isEmpty()) return
        val target = when {
            value.startsWith("https://") || value.startsWith("http://") -> value
            value.contains(".") && !value.contains(" ") -> "https://$value"
            else -> "https://www.google.com/search?q=" + Uri.encode(value)
        }
        web.loadUrl(target)
    }

    private fun showDownloads() {
        val intent = android.content.Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)
        try { startActivity(intent) } catch (_: Exception) {
            Toast.makeText(this, "İndirilenler klasörü Dosyalar uygulamasında", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::web.isInitialized) web.destroy()
        super.onDestroy()
    }
}
