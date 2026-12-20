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
        status.text = "●  AKREX ana ekranı hazır"
        val html = """
<!doctype html><html lang="tr"><head><meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
<style>
*{box-sizing:border-box}html,body{margin:0;min-height:100%;background:#050506;color:#f6f0e5;font-family:Arial,sans-serif}
body{background:radial-gradient(ellipse at 50% 55%,#30200b 0,#100d08 36%,#050506 75%);overflow-x:hidden}
.wrap{max-width:680px;margin:auto;padding:22px 18px 28px;min-height:100vh;display:flex;flex-direction:column}
.brand{text-align:center;margin:10px 0 18px}
.scorpion{width:148px;height:148px;margin:0 auto 8px;border:2px solid #dca52d;border-radius:32px;display:flex;align-items:center;justify-content:center;background:radial-gradient(circle,#392608,#090909 70%);box-shadow:0 0 18px #ffb52c66,inset 0 0 22px #c27b1a55}
.scorpion svg{width:122px;height:122px;filter:drop-shadow(0 0 8px #f5a623)}
.name{font-size:38px;line-height:1;font-weight:900;letter-spacing:5px;color:#f3d18a;text-shadow:0 2px 0 #8a4e0b,0 0 14px #d88b1e}
.sub{font-size:15px;letter-spacing:8px;color:#d8a83d;margin-top:7px}
.tag{font-size:12px;letter-spacing:2px;color:#d9b35f;text-align:center;margin:10px 0 13px}
.search{display:flex;align-items:center;background:#20202a;border:1px solid #6c5a3b;border-radius:28px;padding:5px 8px;box-shadow:0 5px 18px #000}
.google{font-size:27px;font-weight:bold;color:#4285f4;padding:0 8px}.search input{flex:1;min-width:0;background:transparent;border:0;outline:0;color:white;padding:13px 4px;font-size:15px}.search button{background:transparent;border:0;color:#e6b843;font-size:22px;padding:5px 9px}
.shortcuts{display:grid;grid-template-columns:repeat(5,1fr);gap:6px;margin:23px 0 18px}
.short{text-decoration:none;color:#f4eee2;text-align:center;font-size:11px}
.circle{width:54px;height:54px;margin:0 auto 7px;border-radius:50%;background:linear-gradient(145deg,#24232b,#08080b);border:1px solid #49404a;display:flex;align-items:center;justify-content:center;font-size:25px;box-shadow:0 4px 12px #000}
.yt{color:#ff3434}.ig{color:#ed53b7}.tt{color:#fff}.plus{color:#e9bb48;font-size:32px}
.art{flex:1;min-height:190px;display:flex;align-items:center;justify-content:center;margin:3px 0 14px;position:relative}
.art:before{content:"";position:absolute;inset:15% 4%;background:radial-gradient(ellipse,#b97817aa 0,#38200766 36%,transparent 72%);filter:blur(24px)}
.art svg{position:relative;width:min(92%,340px);max-height:280px;filter:drop-shadow(0 0 13px #f4a51d)}
.panels{display:grid;grid-template-columns:repeat(4,1fr);gap:8px;margin:8px 0 14px}
.panel{border:1px solid #594522;border-radius:16px;background:linear-gradient(145deg,#242129,#0d0c0d);padding:13px 3px;text-align:center;color:#f4e8ca;text-decoration:none;box-shadow:0 4px 12px #000}
.panel b{display:block;font-size:25px;color:#eab83c;margin-bottom:7px}.panel span{font-size:11px}
.foot{text-align:right;color:#d9a832;font-size:13px;font-weight:bold;letter-spacing:2px;margin:5px 4px 0}
@media(max-height:720px){.wrap{padding-top:8px}.scorpion{width:104px;height:104px}.scorpion svg{width:88px;height:88px}.name{font-size:30px}.art{min-height:120px}.art svg{max-height:180px}.shortcuts{margin:14px 0}.panel{padding:8px 2px}}
</style></head><body><div class="wrap">
<div class="brand"><div class="scorpion"><svg viewBox="0 0 200 200" xmlns="http://www.w3.org/2000/svg" fill="none" stroke="#f4b52e" stroke-width="7" stroke-linecap="round" stroke-linejoin="round">
<path d="M91 121C57 137 41 116 50 91c8-23 36-29 54-12 14 13 13 34-2 45-13 10-31 5-34-8-3-11 7-20 17-17"/>
<path d="M100 80C81 53 83 28 104 17c18-9 36 2 35 18-1 11-12 18-22 13-8-4-8-14-2-18"/>
<path d="M93 119L67 147 45 151 56 132 76 119M111 117l27 28 23 2-12-19-20-14"/>
<path d="M68 92L40 80 22 87 43 104 69 106M128 91l28-13 19 8-22 18-25 2"/>
<path d="M81 105L54 112 35 130M119 105l27 7 19 18"/>
<path d="M91 121l-9 29-17 14M109 121l9 29 17 14"/>
<path d="M103 20l-8-10M117 18l7-11" stroke-width="5"/>
<circle cx="88" cy="91" r="4" fill="#ffe5a0" stroke="none"/><circle cx="112" cy="91" r="4" fill="#ffe5a0" stroke="none"/>
</svg></div><div class="name">AKREX</div><div class="sub">BROWSER</div></div>
<div class="tag">GÜÇLÜ • HIZLI • GÜVENLİ</div>
<form class="search" onsubmit="location.href='https://www.google.com/search?q='+encodeURIComponent(this.q.value);return false"><span class="google">G</span><input name="q" placeholder="Arama yap veya adres girin..." autocomplete="off"><button type="submit">⌕</button></form>
<div class="shortcuts">
<a class="short" href="https://www.youtube.com"><div class="circle yt">▶</div>YouTube</a>
<a class="short" href="https://www.google.com"><div class="circle">G</div>Google</a>
<a class="short" href="https://www.instagram.com"><div class="circle ig">◎</div>Instagram</a>
<a class="short" href="https://www.tiktok.com"><div class="circle tt">♪</div>TikTok</a>
<a class="short" href="https://www.google.com"><div class="circle plus">＋</div>Ekle</a>
</div>
<div class="art"><svg viewBox="0 0 360 260" xmlns="http://www.w3.org/2000/svg" fill="none" stroke="#e9a927" stroke-width="9" stroke-linecap="round" stroke-linejoin="round">
<path d="M171 170c-50 25-88 0-76-39 10-31 48-43 73-19 19 18 15 47-7 57-19 9-39-5-33-23 4-12 18-16 27-8"/>
<path d="M171 118c-34-37-33-77-2-91 25-11 49 4 43 27-4 15-22 21-32 10-7-8-2-20 7-22"/>
<path d="M150 165l-42 48-38 4 20-32 37-24M191 164l42 48 38 4-20-32-37-24"/>
<path d="M111 131l-48-20-31 12 34 31 47 2M224 131l48-20 31 12-34 31-47 2"/>
<path d="M132 151l-43 13-30 32M204 151l43 13 30 32"/>
<path d="M158 177l-17 48-28 23M184 177l17 48 28 23"/>
<path d="M180 27l-12-18M204 26l12-18" stroke-width="6"/>
<circle cx="149" cy="126" r="5" fill="#ffe6a0" stroke="none"/><circle cx="203" cy="126" r="5" fill="#ffe6a0" stroke="none"/>
</svg></div>
<div class="panels">
<a class="panel" href="https://www.google.com"><b>↓</b><span>İndirilenler</span></a>
<a class="panel" href="https://www.google.com"><b>◷</b><span>Geçmiş</span></a>
<a class="panel" href="https://www.google.com"><b>★</b><span>Yer İmleri</span></a>
<a class="panel" href="https://www.google.com"><b>⚙</b><span>Ayarlar</span></a>
</div><div class="foot">♛ SCORVEX STUDIO</div></div></body></html>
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
