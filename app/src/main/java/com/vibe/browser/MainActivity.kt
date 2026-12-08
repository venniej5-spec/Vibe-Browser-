
package com.vibe.browser

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.KeyEvent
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
    private val desktopUA =
        "Mozilla/5.0 (X11; Linux x86_64) " +
        "AppleWebKit/537.36 (KHTML, like Gecko) " +
        "Chrome/131.0.0.0 Safari/537.36"

    private lateinit var address: EditText
    private lateinit var webContainer: FrameLayout
    private lateinit var tabButton: Button

    private data class BrowserTab(
        val web: WebView,
        var title: String = "New Tab",
        var isPrivate: Boolean = false,
        var desktopMode: Boolean = true,
        var mobileUserAgent: String = "",
        var textZoom: Int = 100,
        var pageZoom: Float = 1f
    )

    private val tabs = mutableListOf<BrowserTab>()
    private var activeTab = 0

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    // BACKGROUND DESIGN

    private fun rounded(
        view: View,
        color: Int,
        radius: Float = 18f
    ) {
        view.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius.toInt()).toFloat()
        }
    }

    // BUTTON DESIGN

    private fun makeButton(
        label: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = label
            textSize = 12f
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
            setPadding(dp(3), 0, dp(3), 0)
            backgroundTintList = null
            stateListAnimator = null
            rounded(this, panel, 12f)

            setOnFocusChangeListener { view, focused ->
                rounded(
                    view,
                    if (focused) Color.rgb(100, 40, 150) else panel,
                    12f
                )
            }

            setOnClickListener { action() }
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
            query.startsWith("https://", true) ||
            query.startsWith("http://", true) -> query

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
        currentWeb().requestFocus()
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
            padding: 24px 15px;
            background: radial-gradient(circle at top, #35104f, #0a0811 72%);
            color: white;
            font-family: Arial, sans-serif;
            text-align: center;
        }

        .logo {
            margin-top: 18px;
            font-size: 52px;
            font-weight: 900;
            letter-spacing: 8px;
            color: #b66aff;
            text-shadow: 0 0 22px #a04bff;
        }

        .subtitle {
            color: #aaa;
            letter-spacing: 4px;
            font-size: 11px;
        }

        .welcome {
            margin-top: 32px;
            font-size: 21px;
            font-weight: bold;
        }

        .description {
            color: #aaa;
            margin: 10px;
            font-size: 14px;
        }

        .shortcuts {
            display: grid;
            grid-template-columns: repeat(3, minmax(100px, 145px));
            justify-content: center;
            gap: 14px;
            margin: 30px auto;
            max-width: 540px;
        }

        a {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            min-height: 88px;
            background: linear-gradient(145deg, #352044, #1d1528);
            border: 1px solid #75429a;
            border-radius: 15px;
            color: white;
            text-decoration: none;
            font-size: 14px;
            font-weight: bold;
            gap: 8px;
            cursor: pointer;
        }

        a:hover, a:focus {
            outline: 2px solid #b66aff;
            background: #542779;
        }

        .emoji { font-size: 26px; }

        .footer {
            margin-top: 35px;
            color: #777;
            font-size: 11px;
            letter-spacing: 2px;
        }

        @media(max-width: 500px) {
            .logo { font-size: 40px; }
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
            <a href="https://www.google.com"><span class="emoji">🔍</span>Google</a>
            <a href="https://www.youtube.com"><span class="emoji">▶️</span>YouTube</a>
            <a href="https://www.tiktok.com"><span class="emoji">🎵</span>TikTok</a>
            <a href="https://www.facebook.com"><span class="emoji">📘</span>Facebook</a>
            <a href="https://www.instagram.com"><span class="emoji">📸</span>Instagram</a>
            <a href="https://chatgpt.com"><span class="emoji">🤖</span>ChatGPT</a>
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

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = !isPrivate
            loadsImagesAutomatically = true
            useWideViewPort = true
            loadWithOverviewMode = true
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            textZoom = 100
            mediaPlaybackRequiresUserGesture = true
        }

        // Keep normal WebView mouse and keyboard interaction.
        web.isClickable = true
        web.isFocusable = true
        web.isFocusableInTouchMode = true
        web.isVerticalScrollBarEnabled = true
        web.isHorizontalScrollBarEnabled = true

        if (isPrivate) {
            web.settings.cacheMode = WebSettings.LOAD_NO_CACHE
            web.settings.saveFormData = false
            web.clearCache(true)
            web.clearHistory()
        }

        val tab = BrowserTab(
            web = web,
            isPrivate = isPrivate,
            desktopMode = true,
            mobileUserAgent = web.settings.userAgentString
        )

        // Desktop browsing is the default.
        web.settings.userAgentString = desktopUA

        tabs.add(tab)

        web.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                // Let WebView open normal links itself.
                return false
            }

            override fun onPageStarted(
                view: WebView?,
                url: String?,
                favicon: android.graphics.Bitmap?
            ) {
                val index = tabs.indexOf(tab)

                if (index == activeTab && url != "https://vibe.home/") {
                    address.setText(url ?: "")
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                val index = tabs.indexOf(tab)

                if (index == activeTab && url != "https://vibe.home/") {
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

            // No fullscreen override: videos stay embedded unless
            // the website's own player is used to enter fullscreen.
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

        val next = if (activeTab >= tabs.size) tabs.size - 1 else activeTab
        switchTab(next)
    }

    // DESKTOP / MOBILE MODE

    private fun setDesktopMode(enabled: Boolean) {
        val tab = tabs[activeTab]
        val web = tab.web

        web.settings.userAgentString = if (enabled) {
            desktopUA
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

    // TEXT SIZE

    private fun showTextSizeSettings() {
        val tab = tabs[activeTab]

        val sizes = arrayOf(
            "75% - Very small",
            "85% - Small",
            "100% - Normal",
            "110% - Large",
            "125% - Larger",
            "150% - Very large"
        )

        val values = intArrayOf(75, 85, 100, 110, 125, 150)
        val selected = values.indexOf(tab.textZoom).coerceAtLeast(2)

        AlertDialog.Builder(this)
            .setTitle("WEBSITE TEXT SIZE")
            .setSingleChoiceItems(sizes, selected) { dialog, which ->
                tab.textZoom = values[which]
                tab.web.settings.textZoom = values[which]

                Toast.makeText(
                    this,
                    "Text size: ${values[which]}%",
                    Toast.LENGTH_SHORT
                ).show()

                dialog.dismiss()
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    // PAGE ZOOM

    private fun changePageZoom(factor: Float) {
        val tab = tabs[activeTab]
        val newZoom = (tab.pageZoom * factor).coerceIn(0.5f, 2f)
        val actualFactor = newZoom / tab.pageZoom

        if (actualFactor != 1f) {
            tab.web.zoomBy(actualFactor)
            tab.pageZoom = newZoom
        }

        Toast.makeText(
            this,
            "Page zoom: ${(tab.pageZoom * 100).toInt()}%",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun showPageZoomSettings() {
        val options = arrayOf(
            "Zoom in  (+10%)",
            "Zoom out  (-10%)",
            "Reset page zoom"
        )

        AlertDialog.Builder(this)
            .setTitle("PAGE ZOOM")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> changePageZoom(1.1f)
                    1 -> changePageZoom(1f / 1.1f)
                    2 -> {
                        val tab = tabs[activeTab]
                        tab.web.zoomBy(1f / tab.pageZoom)
                        tab.pageZoom = 1f
                        Toast.makeText(
                            this,
                            "Page zoom reset",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .show()
    }

    // SETTINGS

    private fun showSettings() {
        val tab = tabs[activeTab]

        val options = arrayOf(
            if (tab.desktopMode) "✓ Desktop mode" else "Desktop mode",
            "Website text size",
            "Page zoom",
            "Clear browsing cache",
            "JavaScript: ${if (tab.web.settings.javaScriptEnabled) "ON" else "OFF"}",
            "About VIBE BROWSER"
        )

        AlertDialog.Builder(this)
            .setTitle("VIBE SETTINGS")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> setDesktopMode(!tab.desktopMode)

                    1 -> showTextSizeSettings()

                    2 -> showPageZoomSettings()

                    3 -> {
                        tab.web.clearCache(true)
                        Toast.makeText(
                            this,
                            "Cache cleared",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    4 -> {
                        tab.web.settings.javaScriptEnabled =
                            !tab.web.settings.javaScriptEnabled
                        tab.web.reload()
                    }

                    5 -> {
                        AlertDialog.Builder(this)
                            .setTitle("VIBE BROWSER")
                            .setMessage(
                                "YOUR WEB. YOUR WORLD.\n\nVersion 3.0"
                            )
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
            setPadding(dp(9), dp(5), dp(9), dp(5))
            setBackgroundColor(dark)
        }

        // HEADER

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = TextView(this).apply {
            text = "VIBE"
            textSize = 19f
            setTextColor(purple)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
            letterSpacing = 0.12f
        }

        header.addView(
            logo,
            LinearLayout.LayoutParams(0, dp(40), 1f)
        )

        tabButton = makeButton("TABS (0)") {
            showTabs()
        }

        header.addView(
            tabButton,
            LinearLayout.LayoutParams(dp(90), dp(36)).apply {
                setMargins(dp(3), 0, dp(3), 0)
            }
        )

        header.addView(
            makeButton("⚙") {
                showSettings()
            },
            LinearLayout.LayoutParams(dp(42), dp(36)).apply {
                setMargins(dp(3), 0, dp(3), 0)
            }
        )

        header.addView(
            makeButton("+") {
                createTab(false)
            },
            LinearLayout.LayoutParams(dp(42), dp(36)).apply {
                setMargins(dp(3), 0, 0, 0)
            }
        )

        root.addView(header)

        // COMPACT SEARCH BAR

        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(3), 0, dp(3))
        }

        val searchIcon = TextView(this).apply {
            text = "⌕"
            textSize = 24f
            setTextColor(purple)
            gravity = Gravity.CENTER
        }

        val searchBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), 0, dp(5), 0)
            rounded(this, panel, 24f)
        }

        searchBox.addView(
            searchIcon,
            LinearLayout.LayoutParams(dp(30), dp(38))
        )

        address = EditText(this).apply {
            hint = "Search or enter website"
            setHintTextColor(Color.rgb(160, 150, 170))
            setTextColor(Color.WHITE)
            textSize = 14f
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(dp(5), 0, dp(5), 0)
            background = null
            isFocusable = true
            isFocusableInTouchMode = true

            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_GO ||
                    action == EditorInfo.IME_ACTION_DONE
                ) {
                    openPage(text.toString())
                    true
                } else {
                    false
                }
            }
        }

        searchBox.addView(
            address,
            LinearLayout.LayoutParams(0, dp(38), 1f)
        )

        searchBox.addView(
            makeButton("GO") {
                openPage(address.text.toString())
            },
            LinearLayout.LayoutParams(dp(48), dp(32))
        )

        searchRow.addView(
            searchBox,
            LinearLayout.LayoutParams(0, dp(42), 1f)
        )

        root.addView(searchRow)

        // NAVIGATION

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val navButtons = listOf(
            "←" to {
                if (currentWeb().canGoBack()) currentWeb().goBack()
            },
            "→" to {
                if (currentWeb().canGoForward()) currentWeb().goForward()
            },
            "HOME" to {
                homePage(currentWeb())
                address.setText("")
            },
            "↻" to {
                currentWeb().reload()
            },
            "PRIVATE" to {
                createTab(true)
            }
        )

        navButtons.forEach { item ->
            controls.addView(
                makeButton(item.first, item.second),
                LinearLayout.LayoutParams(
                    0,
                    dp(34),
                    if (item.first == "PRIVATE") 1.3f else 1f
                ).apply {
                    setMargins(dp(2), 0, dp(2), dp(3))
                }
            )
        }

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

    // DESKTOP KEYBOARD SHORTCUTS

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.isCtrlPressed) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_L -> {
                    address.requestFocus()
                    address.selectAll()
                    return true
                }

                KeyEvent.KEYCODE_T -> {
                    createTab(false)
                    return true
                }

                KeyEvent.KEYCODE_W -> {
                    closeTab()
                    return true
                }

                KeyEvent.KEYCODE_R -> {
                    currentWeb().reload()
                    return true
                }
            }
        }

        if (event.action == KeyEvent.ACTION_DOWN && event.isAltPressed) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    if (currentWeb().canGoBack()) currentWeb().goBack()
                    return true
                }

                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    if (currentWeb().canGoForward()) currentWeb().goForward()
                    return true
                }
            }
        }

        return super.dispatchKeyEvent(event)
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
