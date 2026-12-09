package com.vibe.browser

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import java.io.ByteArrayInputStream
import java.net.URLEncoder

class PrivateActivity : Activity() {

    private val purple = Color.rgb(180, 75, 255)
    private val dark   = Color.rgb(10, 8, 17)
    private val panel  = Color.rgb(35, 25, 48)
    private val black  = Color.rgb(5, 5, 8)

    private val desktopUA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
        "AppleWebKit/537.36 (KHTML, like Gecko) " +
        "Chrome/131.0.0.0 Safari/537.36"

    // Declared BEFORE onCreate so no "unresolved 'web'" errors
    private lateinit var web: WebView
    private lateinit var address: EditText

    private var adBlockEnabled = false
    private var selectedSearchEngine = "Google"

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun rounded(view: View, color: Int, radius: Int = 14) {
        view.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun makeButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = 13f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            isAllCaps = false
            minWidth = 0; minHeight = 0
            minimumWidth = 0; minimumHeight = 0
            includeFontPadding = false
            gravity = Gravity.CENTER
            setPadding(dp(2), 0, dp(2), 0)
            backgroundTintList = null
            stateListAnimator = null
            rounded(this, panel, 12)
            setOnClickListener { action() }
        }

    private fun searchUrl(q: String): String {
        val enc = URLEncoder.encode(q, "UTF-8")
        return when (selectedSearchEngine) {
            "Bing"         -> "https://www.bing.com/search?q=$enc"
            "DuckDuckGo"   -> "https://duckduckgo.com/?q=$enc"
            "Yahoo"        -> "https://search.yahoo.com/search?p=$enc"
            "Brave Search" -> "https://search.brave.com/search?q=$enc"
            "Ecosia"       -> "https://www.ecosia.org/search?q=$enc"
            else           -> "https://www.google.com/search?q=$enc"
        }
    }

    private fun openPage(value: String) {
        val q = value.trim()
        if (q.isEmpty()) return
        val url = when {
            q.startsWith("https://", true) || q.startsWith("http://", true) -> q
            q.contains(" ") -> searchUrl(q)
            q.contains(".") && !q.startsWith(".") -> "https://$q"
            else -> searchUrl(q)
        }
        web.loadUrl(url)
    }

    private fun isBlockedAdUrl(url: String): Boolean {
        if (!adBlockEnabled) return false
        val host = try {
            android.net.Uri.parse(url).host?.lowercase() ?: return false
        } catch (_: Exception) { return false }

        val blocked = listOf(
            "doubleclick.net", "googlesyndication.com",
            "googleadservices.com", "adservice.google.com",
            "adnxs.com", "taboola.com", "outbrain.com",
            "popads.net", "popcash.net", "adcolony.com",
            "adsrvr.org", "advertising.com", "criteo.com",
            "scorecardresearch.com", "quantserve.com",
            "zedo.com", "smartadserver.com", "adform.net",
            "rubiconproject.com", "pubmatic.com", "openx.net",
            "amazon-adsystem.com", "moatads.com", "media.net"
        )
        return blocked.any { host == it || host.endsWith(".$it") }
    }

    private fun homePage() {
        val html = """
        <!DOCTYPE html><html><head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <style>
        body{margin:0;padding:40px 15px;
             background:radial-gradient(circle at top,#1a0f26,#05050a 75%);
             color:#fff;font-family:Arial,sans-serif;text-align:center}
        .logo{margin-top:15px;font-size:44px;font-weight:900;
              letter-spacing:7px;color:#b66aff;text-shadow:0 0 18px #a04bff}
        .subtitle{color:#888;letter-spacing:3px;font-size:10px}
        .title{margin-top:40px;font-size:19px;font-weight:bold}
        .desc{color:#999;margin:9px;font-size:12px;line-height:1.6}
        .footer{margin-top:40px;color:#555;font-size:10px;letter-spacing:2px}
        </style></head><body>
        <div class="logo">VIBE</div>
        <div class="subtitle">PRIVATE MODE</div>
        <div class="title">You are browsing privately</div>
        <div class="desc">Pages won't be saved to history.<br>
        Cookies, cache and site data are cleared when you leave.</div>
        <div class="footer">POWERED BY VIBE</div>
        </body></html>
        """.trimIndent()

        web.loadDataWithBaseURL(
            "https://vibe.private/", html, "text/html", "UTF-8", null
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // getSharedPreferences / MODE_PRIVATE are Context methods — must be inside an Activity method
        val prefs = getSharedPreferences("vibe_browser_settings", MODE_PRIVATE)
        selectedSearchEngine = prefs.getString("search_engine", "Google") ?: "Google"
        adBlockEnabled = prefs.getBoolean("adblock_enabled", false)

        window.statusBarColor = dark
        window.navigationBarColor = dark

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(dark)
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(7), dp(5), dp(7), dp(3))
        }

        toolbar.addView(
            makeButton("←") { finish() },
            LinearLayout.LayoutParams(dp(34), dp(36)).apply { rightMargin = dp(5) }
        )

        val searchBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(9), 0, dp(4), 0)
            rounded(this, black, 20)
        }

        address = EditText(this).apply {
            hint = "Search privately"
            setHintTextColor(Color.rgb(135, 130, 145))
            setTextColor(Color.WHITE)
            textSize = 12f
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(dp(5), 0, dp(5), 0)
            background = null
            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_GO ||
                    action == EditorInfo.IME_ACTION_DONE) {
                    openPage(text.toString()); true
                } else false
            }
        }
        searchBox.addView(address, LinearLayout.LayoutParams(0, dp(35), 1f))

        val go = makeButton("GO") { openPage(address.text.toString()) }
        rounded(go, purple, 16)
        searchBox.addView(go, LinearLayout.LayoutParams(dp(42), dp(29)))

        toolbar.addView(
            searchBox,
            LinearLayout.LayoutParams(0, dp(37), 1f).apply {
                leftMargin = dp(2); rightMargin = dp(5)
            }
        )

        toolbar.addView(
            makeButton("⌂") { homePage(); address.setText("") },
            LinearLayout.LayoutParams(dp(34), dp(36))
        )

        root.addView(toolbar)

        // Initialize WebView AFTER toolbar so `web` is ready before setContentView
        web = WebView(this).apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = false          // private mode
                databaseEnabled = false            // private mode
                saveFormData = false               // private mode
                loadsImagesAutomatically = true
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                textZoom = 100
                mediaPlaybackRequiresUserGesture = true
                userAgentString = desktopUA
                cacheMode = WebSettings.LOAD_NO_CACHE
            }
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?, request: WebResourceRequest?
                ): Boolean = false

                override fun shouldInterceptRequest(
                    view: WebView?, request: WebResourceRequest?
                ): WebResourceResponse? {
                    val url = request?.url?.toString() ?: return null
                    if (isBlockedAdUrl(url)) {
                        return WebResourceResponse(
                            "text/plain", "UTF-8",
                            ByteArrayInputStream(ByteArray(0))
                        )
                    }
                    return null
                }

                override fun onPageStarted(
                    view: WebView?, url: String?, favicon: android.graphics.Bitmap?
                ) {
                    address.setText(
                        if (url == "https://vibe.private/") "" else url ?: ""
                    )
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    address.setText(
                        if (url == "https://vibe.private/") "" else url ?: ""
                    )
                }
            }
            webChromeClient = WebChromeClient()
        }

        root.addView(
            web,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        )

        setContentView(root)
        homePage()
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else finish()
    }

    override fun onDestroy() {
        if (::web.isInitialized) {
            // Wipe everything this session created
            web.clearCache(true)
            web.clearHistory()
            web.clearFormData()
            web.clearSslPreferences()
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            WebStorage.getInstance().deleteAllData()

            web.stopLoading()
            web.destroy()
        }
        super.onDestroy()
    }
}