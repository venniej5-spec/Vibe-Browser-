
package com.vibe.browser

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.*
import java.net.URLEncoder

class MainActivity : Activity() {

    private val purple = Color.rgb(180, 75, 255)
    private val dark = Color.rgb(10, 8, 17)
    private val panel = Color.rgb(35, 25, 48)

    private lateinit var address: EditText
    private lateinit var webContainer: FrameLayout
    private lateinit var tabButton: Button

    private data class BrowserTab(
        val web: WebView,
        var title: String = "New Tab",
        var isPrivate: Boolean = false,
        var desktopMode: Boolean = false,
        var mobileUserAgent: String = ""
    )

    private val tabs = mutableListOf<BrowserTab>()
    private var activeTab = 0

    // BACKGROUND DESIGN

    private fun rounded(
        view: View,
        color: Int,
        radius: Float = 18f
    ) {
        view.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
        }
    }

    // BUTTON DESIGN

    private fun makeButton(
        label: String,
        action: () -> Unit
    ): Button {

        return Button(this).apply {
            text = label
            textSize = 14f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD

            isAllCaps = false
            isFocusable = true
            isFocusableInTouchMode = true

            gravity = Gravity.CENTER
            includeFontPadding = false

            minWidth = 0
            minHeight = 0
            minimumWidth = 0
            minimumHeight = 0

            setPadding(4, 0, 4, 0)

            backgroundTintList = null
            stateListAnimator = null

            rounded(this, panel)

            setOnFocusChangeListener { v, focused ->
                rounded(
                    v,
                    if (focused)
                        Color.rgb(120, 45, 190)
                    else
                        panel
                )
            }

            setOnClickListener {
                action()
            }
        }
    }

    private fun currentWeb(): WebView = tabs[activeTab].web

    private fun updateTabButton() {
        if (::tabButton.isInitialized) {
            tabButton.text = "TABS (${tabs.size})"
        }
    }

    // SEARCH

    private fun openPage(value: String) {
        val query = value.trim()
        if (query.isEmpty()) return

        val url = when {
            query.startsWith("https://") ||
            query.startsWith("http://") -> query

            query.contains(" ") ->
                "https://www.google.com/search?q=" +
                URLEncoder.encode(query, "UTF-8")

            query.contains(".") ->
                "https://$query"

            else ->
                "https://www.google.com/search?q=" +
                URLEncoder.encode(query, "UTF-8")
        }

        currentWeb().loadUrl(url)
    }

    // HOMEPAGE

    private fun homePage(web: WebView) {

        val html = """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">

        <style>
        * { box-sizing: border-box; }

        body {
            margin: 0;
            padding: 30px 15px;
            background: radial-gradient(circle at top,
                #35104f, #0a0811 70%);
            color: white;
            font-family: Arial, sans-serif;
            text-align: center;
        }

        .logo {
            margin-top: 30px;
            font-size: 65px;
            font-weight: 900;
            letter-spacing: 9px;
            color: #b66aff;
            text-shadow: 0 0 25px #a04bff;
        }

        .subtitle {
            color: #aaa;
            letter-spacing: 5px;
            font-size: 13px;
        }

        .welcome {
            margin-top: 45px;
            font-size: 25px;
            font-weight: bold;
        }

        .description {
            color: #aaa;
            margin: 12px;
        }

        .shortcuts {
            display: grid;
            grid-template-columns: repeat(3, minmax(100px, 160px));
            justify-content: center;
            gap: 18px;
            margin: 40px auto;
            max-width: 600px;
        }

        a {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            min-height: 105px;
            background: linear-gradient(145deg,#352044,#1d1528);
            border: 1px solid #75429a;
            border-radius: 18px;
            color: white;
            text-decoration: none;
            font-size: 16px;
            font-weight: bold;
            gap: 10px;
        }

        a:focus {
            outline: 3px solid #b66aff;
            background: #542779;
            transform: scale(1.05);
        }

        .emoji { font-size: 30px; }

        .footer {
            margin-top: 50px;
            color: #777;
            font-size: 12px;
            letter-spacing: 2px;
        }

        @media(max-width: 500px) {
            .logo { font-size: 45px; }
            .shortcuts { grid-template-columns: repeat(2, 1fr); }
        }
        </style>
        </head>

        <body>
        <div class="logo">VIBE</div>
        <div class="subtitle">YOUR WEB. YOUR WORLD.</div>

        <div class="welcome">Welcome to VIBE BROWSER</div>
        <div class="description">Discover something new today.</div>

        <div class="shortcuts">
            <a href="https://www.google.com">
                <span class="emoji">🔍</span>Google
            </a>
            <a href="https://www.youtube.com">
                <span class="emoji">▶️</span>YouTube
            </a>
            <a href="https://www.tiktok.com">
                <span class="emoji">🎵</span>TikTok
            </a>
            <a href="https://www.facebook.com">
                <span class="emoji">📘</span>Facebook
            </a>
            <a href="https://www.instagram.com">
                <span class="emoji">📸</span>Instagram
            </a>
            <a href="https://chatgpt.com">
                <span class="emoji">🤖</span>ChatGPT
            </a>
        </div>

        <div class="footer">POWERED BY VIBE</div>
        </body>
        </html>
        """

        web.loadDataWithBaseURL(
            "https://vibe.home/",
            html,
            "text/html",
            "UTF-8",
            null
        )
    }

    // CREATE TABS

    private fun createTab(isPrivate: Boolean = false) {

        val web = WebView(this)

        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = !isPrivate
        web.settings.loadsImagesAutomatically = true
        web.settings.useWideViewPort = true
        web.settings.loadWithOverviewMode = true
        web.settings.setSupportZoom(true)
        web.settings.builtInZoomControls = true
        web.settings.displayZoomControls = false

        if (isPrivate) {
            web.settings.cacheMode = WebSettings.LOAD_NO_CACHE
            web.settings.saveFormData = false
            web.clearCache(true)
            web.clearHistory()
        }

        val tab = BrowserTab(
            web = web,
            isPrivate = isPrivate,
            mobileUserAgent = web.settings.userAgentString
        )

        tabs.add(tab)

        web.webViewClient = object : WebViewClient() {

            override fun onPageStarted(
                view: WebView?,
                url: String?,
                favicon: android.graphics.Bitmap?
            ) {
                val index = tabs.indexOf(tab)

                if (index == activeTab &&
                    url != "https://vibe.home/"
                ) {
                    address.setText(url ?: "")
                }
            }
        }

        web.webChromeClient = object : WebChromeClient() {

            override fun onReceivedTitle(
                view: WebView?,
                title: String?
            ) {
                tab.title = title ?: "New Tab"
                updateTabButton()
            }
        }

        switchTab(tabs.size - 1)
        homePage(web)
        updateTabButton()
    }

    // SWITCH TABS

    private fun switchTab(index: Int) {

        if (index !in tabs.indices) return

        activeTab = index
        webContainer.removeAllViews()

        webContainer.addView(
            currentWeb(),
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val url = currentWeb().url ?: ""

        address.setText(
            if (url == "https://vibe.home/") "" else url
        )

        updateTabButton()
    }

    // TAB MENU

    private fun showTabs() {

        val names = tabs.mapIndexed { index, tab ->
            val type = if (tab.isPrivate) "PRIVATE" else "NORMAL"
            "${index + 1}. [$type] ${tab.title}"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("VIBE TABS")
            .setItems(names) { _, which ->
                switchTab(which)
            }
            .setPositiveButton("NEW TAB") { _, _ ->
                createTab(false)
            }
            .setNeutralButton("PRIVATE TAB") { _, _ ->
                createTab(true)
            }
            .setNegativeButton("CLOSE TAB") { _, _ ->
                closeTab()
            }
            .show()
    }

    // CLOSE TAB

    private fun closeTab() {

        if (tabs.size <= 1) {
            currentWeb().stopLoading()
            currentWeb().clearHistory()
            homePage(currentWeb())
            address.setText("")
            return
        }

        val old = tabs.removeAt(activeTab)

        webContainer.removeAllViews()
        old.web.stopLoading()

        if (old.isPrivate) {
            old.web.clearHistory()
            old.web.clearCache(true)
            old.web.clearFormData()
        }

        old.web.destroy()

        val next = if (activeTab >= tabs.size) {
            tabs.size - 1
        } else {
            activeTab
        }

        switchTab(next)
    }

    // DESKTOP / MOBILE MODE

    private fun setDesktopMode(enabled: Boolean) {

        val tab = tabs[activeTab]
        val web = tab.web

        web.settings.userAgentString = if (enabled) {
            "Mozilla/5.0 (X11; Linux x86_64) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/131.0.0.0 Safari/537.36"
        } else {
            tab.mobileUserAgent
        }

        web.settings.useWideViewPort = true
        web.settings.loadWithOverviewMode = true

        tab.desktopMode = enabled

        Toast.makeText(
            this,
            if (enabled) "Desktop mode ON" else "Mobile mode ON",
            Toast.LENGTH_SHORT
        ).show()

        web.reload()
    }

    // SETTINGS

    private fun showSettings() {

        val tab = tabs[activeTab]

        val options = arrayOf(
            if (tab.desktopMode) "✓ Desktop mode" else "Desktop mode",
            "Clear browsing cache",
            "JavaScript: ${if (tab.web.settings.javaScriptEnabled) "ON" else "OFF"}",
            "About VIBE BROWSER"
        )

        AlertDialog.Builder(this)
            .setTitle("VIBE SETTINGS")
            .setItems(options) { _, which ->

                when (which) {

                    0 -> setDesktopMode(!tab.desktopMode)

                    1 -> {
                        tab.web.clearCache(true)
                        Toast.makeText(
                            this,
                            "Cache cleared",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    2 -> {
                        tab.web.settings.javaScriptEnabled =
                            !tab.web.settings.javaScriptEnabled
                        tab.web.reload()
                    }

                    3 -> {
                        AlertDialog.Builder(this)
                            .setTitle("VIBE BROWSER")
                            .setMessage("YOUR WEB. YOUR WORLD.\nVersion 2.0")
                            .setPositiveButton("OK", null)
                            .show()
                    }
                }
            }
            .show()
    }

    // MAIN SCREEN

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = dark
        window.navigationBarColor = dark

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 8, 10, 8)
            setBackgroundColor(dark)
        }

        // HEADER

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = TextView(this).apply {
            text = "VIBE BROWSER"
            textSize = 20f
            setTextColor(purple)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
        }

        header.addView(
            logo,
            LinearLayout.LayoutParams(0, 55, 1f)
        )

        tabButton = makeButton("TABS (0)") {
            showTabs()
        }

        header.addView(
            tabButton,
            LinearLayout.LayoutParams(105, 48)
        )

        header.addView(
            makeButton("⚙") {
                showSettings()
            },
            LinearLayout.LayoutParams(55, 48)
        )

        header.addView(
            makeButton("+") {
                createTab(false)
            },
            LinearLayout.LayoutParams(55, 48)
        )

        root.addView(header)

        // SEARCH BAR

        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        address = EditText(this).apply {
            hint = "Search or enter website..."
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 15f
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(15, 5, 15, 5)

            rounded(this, panel)

            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_GO) {
                    openPage(text.toString())
                    true
                } else {
                    false
                }
            }
        }

        searchRow.addView(
            address,
            LinearLayout.LayoutParams(0, 52, 1f)
        )

        searchRow.addView(
            makeButton("GO") {
                openPage(address.text.toString())
            },
            LinearLayout.LayoutParams(65, 52)
        )

        root.addView(searchRow)

        // NAVIGATION

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        controls.addView(
            makeButton("BACK") {
                if (currentWeb().canGoBack()) currentWeb().goBack()
            },
            LinearLayout.LayoutParams(0, 45, 1f)
        )

        controls.addView(
            makeButton("NEXT") {
                if (currentWeb().canGoForward()) currentWeb().goForward()
            },
            LinearLayout.LayoutParams(0, 45, 1f)
        )

        controls.addView(
            makeButton("HOME") {
                homePage(currentWeb())
                address.setText("")
            },
            LinearLayout.LayoutParams(0, 45, 1f)
        )

        controls.addView(
            makeButton("RELOAD") {
                currentWeb().reload()
            },
            LinearLayout.LayoutParams(0, 45, 1f)
        )

        controls.addView(
            makeButton("PRIVATE") {
                createTab(true)
            },
            LinearLayout.LayoutParams(0, 45, 1f)
        )

        root.addView(controls)

        // WEB PAGE

        webContainer = FrameLayout(this)

        root.addView(
            webContainer,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)

        createTab(false)
    }

    // BACK BUTTON

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {

        if (tabs.isNotEmpty() && currentWeb().canGoBack()) {
            currentWeb().goBack()
        } else {
            super.onBackPressed()
        }
    }

    // CLEANUP

    override fun onDestroy() {

        tabs.forEach {
            it.web.stopLoading()
            it.web.destroy()
        }

        tabs.clear()

        super.onDestroy()
    }
}

