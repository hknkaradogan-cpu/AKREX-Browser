package com.scorvex.akrex

import android.app.Activity
import android.app.AlertDialog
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
    private lateinit var addressRow: LinearLayout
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
            text = "🦂"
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
        val more = TextView(this).apply {
            text = "⋮"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(gold)
            setPadding(14, 0, 4, 0)
            contentDescription = "Medya indirme menüsü"
            setOnClickListener { showMediaMenu() }
        }
        brand.addView(more, LinearLayout.LayoutParams(48, 48))
        root.addView(brand, LinearLayout.LayoutParams(-1, 48))

        addressRow = LinearLayout(this).apply {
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
        web.setBackgroundColor(black)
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
            queueMediaDownload(url, userAgent, contentDisposition, mimeType)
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

    private fun showMediaMenu() {
        val popup = PopupMenu(this, web)
        popup.menu.add("Video indir")
        popup.menu.add("MP3 indir")
        popup.setOnMenuItemClickListener { item ->
            val wantVideo = item.title == "Video indir"
            val js = """
                (function() {
                  const out = [];
                  const add = (u, kind, label) => {
                    if (u && /^https?:\/\//i.test(u) && !out.some(x => x.url === u))
                      out.push({url:u, kind:kind, label:label || u.split('/').pop() || kind});
                  };
                  document.querySelectorAll('video').forEach((v,i) => {
                    add(v.currentSrc, 'video', 'Video ' + (i+1));
                    v.querySelectorAll('source').forEach(s => add(s.src, 'video', s.type || 'Video ' + (i+1)));
                  });
                  document.querySelectorAll('audio').forEach((a,i) => {
                    add(a.currentSrc, 'audio', 'Ses ' + (i+1));
                    a.querySelectorAll('source').forEach(s => add(s.src, 'audio', s.type || 'Ses ' + (i+1)));
                  });
                  return JSON.stringify(out);
                })();
            """.trimIndent()
            web.evaluateJavascript(js) { raw ->
                try {
                    val jsonText = if (raw == null || raw == "null") "[]" else org.json.JSONTokener(raw).nextValue().toString()
                    val arr = org.json.JSONArray(jsonText)
                    val choices = mutableListOf<Pair<String, String>>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val kind = obj.optString("kind")
                        if ((wantVideo && kind == "video") || (!wantVideo && kind == "audio")) {
                            choices.add(obj.optString("label") to obj.optString("url"))
                        }
                    }
                    if (choices.isEmpty()) {
                        val message = if (wantVideo)
                            "Bu sayfada doğrudan indirilebilir video bağlantısı bulunamadı."
                        else
                            "Bu sayfada doğrudan indirilebilir ses/MP3 bağlantısı bulunamadı."
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    } else {
                        val labels = choices.map { it.first }.toTypedArray()
                        AlertDialog.Builder(this)
                            .setTitle(if (wantVideo) "Video seç" else "Ses / MP3 seç")
                            .setItems(labels) { _, which ->
                                queueMediaDownload(choices[which].second, web.settings.userAgentString, null,
                                    if (wantVideo) "video/mp4" else "audio/mpeg")
                            }
                            .setNegativeButton("İptal", null)
                            .show()
                    }
                } catch (_: Exception) {
                    Toast.makeText(this, "Medya bağlantıları okunamadı", Toast.LENGTH_LONG).show()
                }
            }
            true
        }
        popup.show()
    }

    private fun queueMediaDownload(url: String, userAgent: String?, contentDisposition: String?, mimeType: String?) {
        val parsed = Uri.parse(url)
        val path = parsed.lastPathSegment?.lowercase() ?: ""
        val isMedia = path.contains(".mp4") || path.contains(".mp3") || path.contains(".m4a") ||
            path.contains(".webm") || mimeType?.startsWith("video/") == true || mimeType?.startsWith("audio/") == true
        if ((parsed.scheme == "https" || parsed.scheme == "http") && isMedia) {
            try {
                val request = DownloadManager.Request(parsed)
                    .setTitle(URLUtil.guessFileName(url, contentDisposition, mimeType))
                    .setDescription("AKREX Browser medya indirmesi")
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setAllowedOverMetered(true)
                    .setAllowedOverRoaming(false)
                if (!userAgent.isNullOrBlank()) request.addRequestHeader("User-Agent", userAgent)
                val cookie = CookieManager.getInstance().getCookie(url)
                if (!cookie.isNullOrBlank()) request.addRequestHeader("Cookie", cookie)
                web.url?.let { request.addRequestHeader("Referer", it) }
                val filename = URLUtil.guessFileName(url, contentDisposition, mimeType)
                request.setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, filename)
                (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                Toast.makeText(this, "İndirme başladı", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this, "Bu dosya indirilemedi", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Bu medya doğrudan indirilebilir bir MP3/MP4 bağlantısı değil.", Toast.LENGTH_LONG).show()
        }
    }

    private fun showHome() {
        address.setText("")
        addressRow.visibility = View.GONE
        status.visibility = View.GONE
        val scorpionImage = "data:image/webp;base64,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"
        val html = """
<!doctype html><html lang="tr"><head><meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
<style>
*{box-sizing:border-box}html,body{margin:0;min-height:100%;background:#030304;color:#f6f0e5;font-family:Arial,sans-serif}
body{background:radial-gradient(ellipse at 50% 57%,#211607 0,#090807 42%,#030304 80%);overflow-x:hidden}
.wrap{max-width:680px;margin:auto;padding:12px 16px 18px;min-height:100vh;display:flex;flex-direction:column}
.brand{display:flex;align-items:center;gap:11px;margin:3px 4px 15px}
.logo{width:49px;height:49px;border:1.5px solid #dca52d;border-radius:13px;overflow:hidden;background:#080808;box-shadow:0 0 13px #ffb52c66}
.logo img{width:100%;height:100%;object-fit:cover}
.brandText{font-size:24px;font-weight:900;letter-spacing:1px;color:#f3d18a;text-shadow:0 0 12px #d88b1e}.brandText small{font-size:14px;font-weight:400;color:#ddd;letter-spacing:0}
.star{margin-left:auto;color:#e7b52f;font-size:28px}
.search{display:flex;align-items:center;background:#20202a;border:1px solid #75603a;border-radius:28px;padding:4px 10px;box-shadow:0 5px 18px #000}
.search input{flex:1;min-width:0;background:transparent;border:0;outline:0;color:white;padding:14px 8px;font-size:15px}.search button{background:transparent;border:0;color:#e6b843;font-size:24px;padding:4px 8px}
.shortcuts{display:grid;grid-template-columns:repeat(5,1fr);gap:4px;margin:20px 0 8px}
.short{text-decoration:none;color:#f4eee2;text-align:center;font-size:12px}
.circle{width:56px;height:56px;margin:0 auto 7px;border-radius:50%;background:linear-gradient(145deg,#24232b,#08080b);border:1px solid #49404a;display:flex;align-items:center;justify-content:center;font-size:26px;box-shadow:0 4px 12px #000}
.yt{color:#ff3434;font-size:30px}.google{font-size:29px;font-weight:bold;background:conic-gradient(from -45deg,#4285f4 0 25%,#34a853 0 48%,#fbbc05 0 70%,#ea4335 0 87%,#4285f4 0);color:transparent;background-clip:text}.ig{color:#ec4aa6;text-shadow:0 0 8px #9b39df}.tt{color:#fff;text-shadow:2px 1px #e52d54,-2px -1px #22d5e8}.plus{color:#e9bb48;font-size:34px}
.art{flex:1;min-height:270px;display:flex;align-items:center;justify-content:center;margin:0 0 8px;position:relative}
.art:before{content:"";position:absolute;inset:18% 2%;background:radial-gradient(ellipse,#b9781777 0,#38200733 43%,transparent 72%);filter:blur(22px)}
.art img{position:relative;width:min(100%,390px);height:310px;object-fit:contain;filter:drop-shadow(0 0 15px #f4a51d)}
.panels{display:grid;grid-template-columns:repeat(4,1fr);gap:8px;margin:7px 0 10px}
.panel{border:1px solid #594522;border-radius:16px;background:linear-gradient(145deg,#242129,#0d0c0d);padding:13px 3px;text-align:center;color:#f4e8ca;text-decoration:none;box-shadow:0 4px 12px #000}
.panel b{display:block;font-size:27px;color:#eab83c;margin-bottom:7px}.panel span{font-size:12px}
.foot{text-align:right;color:#d9a832;font-size:13px;font-weight:bold;letter-spacing:2px;margin:6px 4px 0}
@media(max-height:760px){.wrap{padding-top:7px}.logo{width:42px;height:42px}.brand{margin-bottom:10px}.shortcuts{margin:14px 0 4px}.circle{width:49px;height:49px}.art{min-height:190px}.art img{height:220px}.panel{padding:9px 2px}}
</style></head><body><div class="wrap">
<div class="brand"><div class="logo"><img src="SCORPION_IMAGE" alt="AKREX"></div><div class="brandText">AKREX <small>Browser</small></div><div class="star">★</div></div>
<form class="search" onsubmit="location.href='https://www.google.com/search?q='+encodeURIComponent(this.q.value);return false"><input name="q" placeholder="Arama yap veya adres girin..." autocomplete="off"><button type="submit">⌕</button></form>
<div class="shortcuts">
<a class="short" href="https://www.youtube.com"><div class="circle yt">▶</div>YouTube</a>
<a class="short" href="https://www.google.com"><div class="circle google">G</div>Google</a>
<a class="short" href="https://www.instagram.com"><div class="circle ig">◎</div>Instagram</a>
<a class="short" href="https://www.tiktok.com"><div class="circle tt">♪</div>TikTok</a>
<a class="short" href="#" onclick="var u=prompt('Eklenecek site adresi:');if(u){if(!/^https?:\\/\\//i.test(u))u='https://'+u;location.href=u}return false"><div class="circle plus">＋</div>Ekle</a>
</div>
<div class="art"><img src="SCORPION_IMAGE" alt="Siyah ve altın AKREX akrep amblemi"></div>
<div class="panels">
<a class="panel" href="#" onclick="return false"><b>↓</b><span>İndirilenler</span></a>
<a class="panel" href="#" onclick="return false"><b>◷</b><span>Geçmiş</span></a>
<a class="panel" href="#" onclick="return false"><b>★</b><span>Yer İmleri</span></a>
<a class="panel" href="#" onclick="return false"><b>⚙</b><span>Ayarlar</span></a>
</div><div class="foot">♛ SCORVEX STUDIO</div></div></body></html>
        """.trimIndent().replace("SCORPION_IMAGE", scorpionImage)
        web.loadDataWithBaseURL("https://akrex.home/", html, "text/html", "UTF-8", null)
    }

    private fun openUrl(raw: String) {
        addressRow.visibility = View.VISIBLE
        status.visibility = View.VISIBLE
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
