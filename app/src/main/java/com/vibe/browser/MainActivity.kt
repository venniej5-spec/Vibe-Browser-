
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
import android.view.animation.AlphaAnimation
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.*
import java.net.URLEncoder

class MainActivity : Activity() {

    private val purple = Color.rgb(180, 75, 255)
    private val dark = Color.rgb(10, 8, 17)
    private val panel = Color.rgb(35, 25, 48)
    private val black = Color.rgb(5, 5, 8)

    private val desktopUA =
        "Mozilla/5.0 (X11; Linux x86_64) " +
        "AppleWebKit/537.36 (KHTML, like Gecko) " +
        "Chrome/131.0.0.0 Safari/537.36"

    private lateinit var root: LinearLayout
    private lateinit var browserScreen: LinearLayout
    private lateinit var webContainer: FrameLayout
    private lateinit var address: EditText
    private lateinit var tabButton: Button

    private var settingsOpen = false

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

    private fun rounded(view: View, color: Int, radius: Int = 14) {
        view.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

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
            minWidth = 0
            minHeight = 0
            minimumWidth = 0
            minimumHeight = 0
            includeFontPadding = false
            gravity = Gravity.CENTER
            setPadding(dp(3), 0, dp(3), 0)
            backgroundTintList = null
            stateListAnimator = null

            rounded(this, panel, 12)

            setOnFocusChangeListener { view, focused ->
                rounded(
                    view,
                    if (focused) Color.rgb(105, 40, 160)
                    else panel,
                    12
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

    private fun animateView(view: View) {
        val animation = AlphaAnimation(0.65f, 1f)
        animation.duration = 180
        view.startAnimation(animation)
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
            padding: 35px 15px;
            background: radial-gradient(circle at top, #29123d, #08070d 75%);
            color: white;
            font-family: Arial, sans-serif;
            text-align: center;
        }

        .logo {
            margin-top: 15px;
            font-size: 44px;
            font-weight: 900;
            letter-spacing: 7px;
            color: #b66aff;
            text-shadow: 0 0 18px #a04bff;
        }

        .subtitle {
            color: #aaa;
            letter-spacing: 3px;
            font-size: 10px;
        }

        .welcome {
            margin-top: 30px;
            font-size: 19px;
            font-weight: bold;
        }

        .description {
            color: #999;
            margin: 9px;
            font-size: 12px;
        }

        .shortcuts {
            display: grid;
            grid-template-columns: repeat(3, minmax(75px, 105px));
            justify-content: center;
            gap: 10px;
            margin: 27px auto;
            max-width: 370px;
        }

        a {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            min-height: 68px;
            background: linear-gradient(145deg, #30203c, #17121f);
            border: 1px solid #51366a;
            border-radius: 12px;
            color: white;
            text-decoration: none;
            font-size: 11px;
            font-weight: bold;
            gap: 5px;
            transition: 0.2s;
        }

        a:hover, a:focus {
            outline: 2px solid #b66aff;
            background: #49245f;
            transform: scale(1.04);
        }

        .emoji { font-size: 20px; }

        .footer {
            margin-top: 30px;
            color: #666;
            font-size: 10px;
            letter-spacing: 2px;
        }

        @media(max-width: 500px) {
            .logo { font-size: 35px; }
            .shortcuts { grid-template-columns: repeat(2, 90px); }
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

        web.isClickable = true
        web.isFocusable = true
        web.isFocusableInTouchMode = true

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

        web.settings.userAgentString = desktopUA

        tabs.add(tab)

        web.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean = false

            override fun onPageStarted(
                view: WebView?,
                url: String?,
                favicon: android.graphics.Bitmap?
            ) {
                if (tabs.indexOf(tab) == activeTab &&
                    url != "https://vibe.home/") {
                    address.setText(url ?: "")
                }
            }

            override fun onPageFinished(
                view: WebView?,
                url: String?
            ) {
                if (tabs.indexOf(tab) == activeTab &&
                    url != "https://vibe.home/") {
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

    // TABS PAGE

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

        val next = if (activeTab >= tabs.size)
            tabs.size - 1 else activeTab

        switchTab(next)
    }

    // DESKTOP MODE

    private fun setDesktopMode(enabled: Boolean) {

        val tab = tabs[activeTab]

        tab.web.settings.userAgentString =
            if (enabled) desktopUA else tab.mobileUserAgent

        tab.desktopMode = enabled

        tab.web.settings.useWideViewPort = true
        tab.web.settings.loadWithOverviewMode = true

        Toast.makeText(
            this,
            if (enabled) "Desktop mode ON" else "Mobile mode ON",
            Toast.LENGTH_SHORT
        ).show()

        tab.web.reload()
    }

    // SIZE CONTROLS

    private fun sizeRow(
        label: String,
        getValue: () -> Int,
        decrease: () -> Unit,
        increase: () -> Unit
    ): LinearLayout {

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(9), dp(12), dp(9))
            rounded(this, panel, 13)
        }

        val name = TextView(this).apply {
            text = label
            textSize = 12f
            setTextColor(Color.LTGRAY)
        }

        val percent = TextView(this).apply {
            text = "${getValue()}%"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(purple)
            gravity = Gravity.CENTER
        }

        val minus = makeButton("−") {
            decrease()
            percent.text = "${getValue()}%"
        }

        val plus = makeButton("+") {
            increase()
            percent.text = "${getValue()}%"
        }

        row.addView(
            name,
            LinearLayout.LayoutParams(0, dp(35), 1f)
        )

        row.addView(
            minus,
            LinearLayout.LayoutParams(dp(38), dp(32))
        )

        row.addView(
            percent,
            LinearLayout.LayoutParams(dp(57), dp(35))
        )

        row.addView(
            plus,
            LinearLayout.LayoutParams(dp(38), dp(32))
        )

        return row
    }

    private fun changeTextSize(amount: Int) {
        val tab = tabs[activeTab]
        tab.textZoom = (tab.textZoom + amount).coerceIn(50, 200)
        tab.web.settings.textZoom = tab.textZoom
    }

    private fun changePageSize(amount: Float) {
        val tab = tabs[activeTab]

        val newZoom = (tab.pageZoom + amount).coerceIn(0.5f, 2f)
        val factor = newZoom / tab.pageZoom

        if (factor != 1f) {
            tab.web.zoomBy(factor)
            tab.pageZoom = newZoom
        }
    }

    // SETTINGS PAGE

    private fun settingsTitle(text: String): TextView {
        return TextView(this).apply {
            this.text = text
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(purple)
            letterSpacing = 0.12f
            setPadding(0, dp(15), 0, dp(8))
        }
    }

    private fun showSettingsPage() {

        settingsOpen = true
        root.removeAllViews()

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(10), dp(16), dp(10))
            setBackgroundColor(dark)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        header.addView(
            makeButton("← BACK") {
                showBrowser()
            },
            LinearLayout.LayoutParams(dp(85), dp(36))
        )

        header.addView(
            TextView(this).apply {
                text = "SETTINGS"
                textSize = 18f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
            },
            LinearLayout.LayoutParams(0, dp(42), 1f)
        )

        page.addView(header)

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, dp(20))
        }

        content.addView(settingsTitle("APPEARANCE"))

        content.addView(
            sizeRow(
                "Website text size",
                { tabs[activeTab].textZoom },
                { changeTextSize(-5) },
                { changeTextSize(5) }
            )
        )

        val gap1 = View(this)
        content.addView(gap1, LinearLayout.LayoutParams(1, dp(9)))

        content.addView(
            sizeRow(
                "Page size / Zoom",
                { (tabs[activeTab].pageZoom * 100).toInt() },
                { changePageSize(-0.1f) },
                { changePageSize(0.1f) }
            )
        )

        content.addView(settingsTitle("BROWSING"))

        val desktopSwitch = Switch(this).apply {
            text = "Desktop mode"
            textSize = 13f
            setTextColor(Color.WHITE)
            isChecked = tabs[activeTab].desktopMode
            buttonTintList = android.content.res.ColorStateList.valueOf(purple)

            setOnCheckedChangeListener { _, checked ->
                setDesktopMode(checked)
            }
        }

        content.addView(desktopSwitch)

        val jsSwitch = Switch(this).apply {
            text = "JavaScript"
            textSize = 13f
            setTextColor(Color.WHITE)
            isChecked = currentWeb().settings.javaScriptEnabled
            buttonTintList = android.content.res.ColorStateList.valueOf(purple)

            setOnCheckedChangeListener { _, checked ->
                currentWeb().settings.javaScriptEnabled = checked
                currentWeb().reload()
            }
        }

        content.addView(jsSwitch)

        content.addView(settingsTitle("PRIVACY & DATA"))

        content.addView(
            makeSettingsButton("Clear browsing cache") {
                currentWeb().clearCache(true)
                Toast.makeText(
                    this,
                    "Cache cleared",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        content.addView(
            makeSettingsButton("Clear current tab history") {
                currentWeb().clearHistory()
                Toast.makeText(
                    this,
                    "History cleared for this tab",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        content.addView(settingsTitle("ABOUT"))

        content.addView(
            makeSettingsButton("About VIBE BROWSER") {
                AlertDialog.Builder(this)
                    .setTitle("VIBE BROWSER")
                    .setMessage(
                        "YOUR WEB. YOUR WORLD.\n\nVersion 4.0\n\nBuilt for a better browsing experience."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }
        )

        scroll.addView(content)

        page.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(
            page,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        animateView(page)
    }

    private fun makeSettingsButton(
        label: String,
        action: () -> Unit
    ): Button {

        return makeButton(label, action).apply {
            gravity = Gravity.CENTER_VERTICAL or Gravity.START
            setPadding(dp(14), 0, dp(10), 0)
            textSize = 13f
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(43)
            ).apply {
                bottomMargin = dp(6)
            }
        }
    }

    // RETURN TO BROWSER

    private fun showBrowser() {
        settingsOpen = false
        root.removeAllViews()

        root.addView(
            browserScreen,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        updateTabButton()
    }

    // MAIN SCREEN

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = dark
        window.navigationBarColor = dark

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(dark)
        }

        browserScreen = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(7), dp(3), dp(7), dp(3))
            setBackgroundColor(dark)
        }

        // HEADER

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = TextView(this).apply {
            text = "VIBE"
            textSize = 17f
            setTextColor(purple)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
            letterSpacing = 0.12f
        }

        header.addView(
            logo,
            LinearLayout.LayoutParams(0, dp(34), 1f)
        )

        tabButton = makeButton("TABS (0)") {
            showTabs()
        }

        header.addView(
            tabButton,
            LinearLayout.LayoutParams(dp(82), dp(31)).apply {
                setMargins(dp(2), 0, dp(2), 0)
            }
        )

        header.addView(
            makeButton("⚙") {
                showSettingsPage()
            },
            LinearLayout.LayoutParams(dp(38), dp(31)).apply {
                setMargins(dp(2), 0, dp(2), 0)
            }
        )

        header.addView(
            makeButton("+") {
                createTab(false)
            },
            LinearLayout.LayoutParams(dp(38), dp(31))
        )

        browserScreen.addView(header)

        // BLACK SEARCH BAR

        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(3), 0, dp(3))
        }

        val searchBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), 0, dp(4), 0)
            rounded(this, black, 22)
            elevation = dp(2).toFloat()
        }

        val searchIcon = TextView(this).apply {
            text = "⌕"
            textSize = 23f
            setTextColor(purple)
            gravity = Gravity.CENTER
        }

        searchBox.addView(
            searchIcon,
            LinearLayout.LayoutParams(dp(28), dp(34))
        )

        address = EditText(this).apply {
            hint = "Search or enter website"
            setHintTextColor(Color.rgb(135, 130, 145))
            setTextColor(Color.WHITE)
            textSize = 13f
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(dp(5), 0, dp(5), 0)
            background = null

            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_GO ||
                    action == EditorInfo.IME_ACTION_DONE
                ) {
                    openPage(text.toString())
                    true
                } else false
            }
        }

        searchBox.addView(
            address,
            LinearLayout.LayoutParams(0, dp(35), 1f)
        )

        val goButton = makeButton("GO") {
            openPage(address.text.toString())
            animateView(it)
        }

        rounded(goButton, purple, 18)

        goButton.setOnFocusChangeListener { view, focused ->
            rounded(
                view,
                if (focused) Color.rgb(215, 145, 255)
                else purple,
                18
            )
        }

        searchBox.addView(
            goButton,
            LinearLayout.LayoutParams(dp(45), dp(29))
        )

        searchRow.addView(
            searchBox,
            LinearLayout.LayoutParams(0, dp(39), 1f)
        )

        browserScreen.addView(searchRow)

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
                    dp(29),
                    if (item.first == "PRIVATE") 1.3f else 1f
                ).apply {
                    setMargins(dp(2), 0, dp(2), dp(2))
                }
            )
        }

        browserScreen.addView(controls)

        // WEB PAGE

        webContainer = FrameLayout(this)

        browserScreen.addView(
            webContainer,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(
            browserScreen,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        setContentView(root)

        createTab(false)
    }

    // KEYBOARD SHORTCUTS

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {

        if (settingsOpen &&
            event.action == KeyEvent.ACTION_DOWN &&
            event.keyCode == KeyEvent.KEYCODE_ESCAPE
        ) {
            showBrowser()
            return true
        }

        if (event.action == KeyEvent.ACTION_DOWN &&
            event.isCtrlPressed
        ) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_L -> {
                    if (!settingsOpen) {
                        address.requestFocus()
                        address.selectAll()
                    }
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

        if (!settingsOpen &&
            event.action == KeyEvent.ACTION_DOWN &&
            event.isAltPressed
        ) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    if (currentWeb().canGoBack())
                        currentWeb().goBack()
                    return true
                }

                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    if (currentWeb().canGoForward())
                        currentWeb().goForward()
                    return true
                }
            }
        }

        return super.dispatchKeyEvent(event)
    }

    // BACK BUTTON

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {

        if (settingsOpen) {
            showBrowser()
            return
        }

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
