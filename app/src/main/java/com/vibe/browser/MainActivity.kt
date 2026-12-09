
package com.vibe.browser
import android.content.Intent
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
import android.content.res.ColorStateList
import java.net.URLEncoder
import java.io.ByteArrayInputStream

class MainActivity : Activity() {

    private val purple = Color.rgb(180, 75, 255)
    private val dark = Color.rgb(10, 8, 17)
    private val panel = Color.rgb(35, 25, 48)
    private val black = Color.rgb(5, 5, 8)

    private val desktopUA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
        "AppleWebKit/537.36 (KHTML, like Gecko) " +
        "Chrome/131.0.0.0 Safari/537.36"

    private lateinit var root: LinearLayout
    private lateinit var browserScreen: LinearLayout
    private lateinit var webContainer: FrameLayout
    private lateinit var address: EditText
    private lateinit var tabButton: Button

    private lateinit var menuButtonReference: View

    private var settingsOpen = false
    private var adBlockEnabled = false

    private val browsingHistory = mutableListOf<Pair<String, String>>()

    private data class BrowserTab(
        val web: WebView,
        var title: String = "New Tab",
        var isPrivate: Boolean = false,
        var desktopMode: Boolean = true,
        var mobileUserAgent: String = "",
        var pageZoom: Float = 0.85f,
        var textZoom: Int = 100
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
            textSize = 13f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            isAllCaps = false
            minWidth = 0
            minHeight = 0
            minimumWidth = 0
            minimumHeight = 0
            includeFontPadding = false
            gravity = Gravity.CENTER
            setPadding(dp(2), 0, dp(2), 0)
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
private fun createTab(isPrivate: Boolean = false) {

    // Private browsing uses a separate window and data profile.
    if (isPrivate) {
        launchPrivateWindow()
        return
    }

    val web = WebView(this)

    web.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        loadsImagesAutomatically = true

        useWideViewPort = true
        loadWithOverviewMode = true

        setSupportZoom(true)
        builtInZoomControls = true
        displayZoomControls = false

        textZoom = 100
        mediaPlaybackRequiresUserGesture = true
        userAgentString = desktopUA
    }

    web.isClickable = true
    web.isFocusable = true
    web.isFocusableInTouchMode = true

    val tab = BrowserTab(
        web = web,
        isPrivate = false,
        mobileUserAgent = web.settings.userAgentString
    )

    web.settings.textZoom = tab.textZoom

    tabs.add(tab)

    web.webViewClient = object : WebViewClient() {

        override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?
        ): Boolean = false

        override fun shouldInterceptRequest(
            view: WebView?,
            request: WebResourceRequest?
        ): WebResourceResponse? {

            val url = request?.url?.toString() ?: return null

            if (isBlockedAdUrl(url)) {
                return WebResourceResponse(
                    "text/plain",
                    "UTF-8",
                    ByteArrayInputStream(ByteArray(0))
                )
            }

            return null
        }

        override fun onPageStarted(
            view: WebView?,
            url: String?,
            favicon: android.graphics.Bitmap?
        ) {
            if (tabs.indexOf(tab) == activeTab) {
                address.setText(
                    if (url == "https://vibe.home/") "" else url ?: ""
                )
            }
        }

        override fun onPageFinished(
            view: WebView?,
            url: String?
        ) {
            if (tabs.indexOf(tab) == activeTab) {
                address.setText(
                    if (url == "https://vibe.home/") "" else url ?: ""
                )
            }

            if (!url.isNullOrBlank() && url != "https://vibe.home/") {
                browsingHistory.removeAll { it.first == url }
                browsingHistory.add(
                    0,
                    Pair(url, tab.title.ifBlank { url })
                )

                if (browsingHistory.size > 100) {
                    browsingHistory.removeAt(browsingHistory.lastIndex)
                }
            }

            view?.setInitialScale((tab.pageZoom * 100).toInt())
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
        }

        a:hover, a:focus {
            outline: 2px solid #b66aff;
            background: #49245f;
        }

        .emoji { font-size: 20px; }

        .footer {
            margin-top: 30px;
            color: #666;
            font-size: 10px;
            letter-spacing: 2px;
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

    // BASIC ADBLOCK

    private fun isBlockedAdUrl(url: String): Boolean {
        if (!adBlockEnabled) return false

        val host = try {
            android.net.Uri.parse(url).host?.lowercase() ?: return false
        } catch (_: Exception) {
            return false
        }

        val blockedHosts = listOf(
            "doubleclick.net",
            "googlesyndication.com",
            "googleadservices.com",
            "adservice.google.com",
            "adnxs.com",
            "taboola.com",
            "outbrain.com",
            "popads.net",
            "popcash.net",
            "adcolony.com",
            "adsrvr.org",
            "advertising.com",
            "criteo.com",
            "scorecardresearch.com",
            "quantserve.com",
            "zedo.com",
            "smartadserver.com",
            "adform.net",
            "rubiconproject.com",
            "pubmatic.com",
            "openx.net",
            "amazon-adsystem.com",
            "moatads.com",
            "media.net"
        )

        return blockedHosts.any {
            host == it || host.endsWith(".$it")
        }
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

            if (isPrivate) {
                cacheMode = WebSettings.LOAD_NO_CACHE
                saveFormData = false
            }
        }

        web.isClickable = true
        web.isFocusable = true
        web.isFocusableInTouchMode = true

        if (isPrivate) {
            web.clearCache(true)
            web.clearHistory()
        }

        val tab = BrowserTab(
            web = web,
            isPrivate = isPrivate,
            mobileUserAgent = web.settings.userAgentString
        )

        web.settings.userAgentString = desktopUA
        web.settings.textZoom = tab.textZoom

        tabs.add(tab)

        web.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean = false

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {

                val url = request?.url?.toString() ?: return null

                if (isBlockedAdUrl(url)) {
                    return WebResourceResponse(
                        "text/plain",
                        "UTF-8",
                        ByteArrayInputStream(ByteArray(0))
                    )
                }

                return null
            }

            override fun onPageStarted(
                view: WebView?,
                url: String?,
                favicon: android.graphics.Bitmap?
            ) {
                if (tabs.indexOf(tab) == activeTab) {
                    address.setText(
                        if (url == "https://vibe.home/") "" else url ?: ""
                    )
                }
            }

            override fun onPageFinished(
                view: WebView?,
                url: String?
            ) {
                if (tabs.indexOf(tab) == activeTab) {
                    address.setText(
                        if (url == "https://vibe.home/") "" else url ?: ""
                    )
                }

                if (!tab.isPrivate &&
                    !url.isNullOrBlank() &&
                    url != "https://vibe.home/"
                ) {
                    val title = tab.title.ifBlank { url }
                    browsingHistory.removeAll { it.first == url }
                    browsingHistory.add(0, Pair(url, title))

                    if (browsingHistory.size > 100) {
                        browsingHistory.removeAt(browsingHistory.lastIndex)
                    }
                }

                view?.setInitialScale((tab.pageZoom * 100).toInt())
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

    // TAB MANAGER
private fun showTabs() {

    var dialog: AlertDialog? = null

    val content = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(10), dp(14), dp(10))
        setBackgroundColor(dark)
    }

    val heading = TextView(this).apply {
        text = "YOUR TABS"
        textSize = 18f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(Color.WHITE)
        setPadding(0, 0, 0, dp(12))
    }

    content.addView(heading)

    val scroll = ScrollView(this)

    val tabList = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }

    tabs.forEachIndexed { index, tab ->

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(7), dp(7), dp(7))

            rounded(
                this,
                if (index == activeTab)
                    Color.rgb(65, 35, 90)
                else panel,
                13
            )
        }

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(5), 0, dp(5), 0)
        }

        val tabTitle = TextView(this).apply {
            text = tab.title.ifBlank { "New Tab" }
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        }

        val tabAddress = TextView(this).apply {
            text = tab.web.url ?: "New tab"
            textSize = 10f
            setTextColor(Color.LTGRAY)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
        }

        details.addView(tabTitle)
        details.addView(tabAddress)

        card.addView(
            details,
            LinearLayout.LayoutParams(0, dp(45), 1f)
        )

        val selectedLabel = TextView(this).apply {
            text = if (index == activeTab) "✓" else ""
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(purple)
            gravity = Gravity.CENTER
        }

        card.addView(
            selectedLabel,
            LinearLayout.LayoutParams(dp(25), dp(38))
        )

        val closeButton = makeButton("✕") {
            if (tabs.size > 1) {
                dialog?.dismiss()

                val removed = tabs.removeAt(index)
                removed.web.stopLoading()
                removed.web.destroy()

                if (index < activeTab) {
                    activeTab--
                } else if (index == activeTab && activeTab >= tabs.size) {
                    activeTab = tabs.size - 1
                }

                switchTab(activeTab)
                showTabs()

            } else {
                Toast.makeText(
                    this,
                    "Keep at least one normal tab open",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        card.addView(
            closeButton,
            LinearLayout.LayoutParams(dp(38), dp(36))
        )

        card.setOnClickListener {
            dialog?.dismiss()
            switchTab(index)
        }

        tabList.addView(
            card,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(62)
            ).apply {
                bottomMargin = dp(7)
            }
        )
    }

    scroll.addView(tabList)

    content.addView(
        scroll,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        )
    )

    val actions = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
        setPadding(0, dp(10), 0, 0)
    }

    val newTabButton = makeButton("+  New tab") {
        dialog?.dismiss()
        createTab(false)
    }

    val privateButton = makeButton("◉  Private") {
        dialog?.dismiss()
        launchPrivateWindow()
    }

    actions.addView(
        newTabButton,
        LinearLayout.LayoutParams(0, dp(43), 1f).apply {
            setMargins(0, 0, dp(5), 0)
        }
    )

    actions.addView(
        privateButton,
        LinearLayout.LayoutParams(0, dp(43), 1f).apply {
            setMargins(dp(5), 0, 0, 0)
        }
    )

    content.addView(actions)

    dialog = AlertDialog.Builder(this)
        .setView(content)
        .setNegativeButton("Done", null)
        .create()

    dialog?.show()
}  }

                // Refresh the tab manager after closing.
                showTabs()
            } else {
                Toast.makeText(
                    this,
                    "Keep at least one normal tab open",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        card.addView(
            closeButton,
            LinearLayout.LayoutParams(dp(38), dp(36))
        )

        card.setOnClickListener {
            switchTab(index)
            // The dialog is dismissed by the button below.
        }

        tabList.addView(
            card,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(62)
            ).apply {
                bottomMargin = dp(7)
            }
        )
    }

    scroll.addView(tabList)

    content.addView(
        scroll,
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        )
    )

    val actions = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
        setPadding(0, dp(10), 0, 0)
    }

    val newTabButton = makeButton("+  New tab") {
        createTab(false)
        dialog?.dismiss()
    }

    val privateButton = makeButton("◉  Private") {
        launchPrivateWindow()
        dialog?.dismiss()
    }

    actions.addView(
        newTabButton,
        LinearLayout.LayoutParams(0, dp(43), 1f).apply {
            setMargins(0, 0, dp(5), 0)
        }
    )

    actions.addView(
        privateButton,
        LinearLayout.LayoutParams(0, dp(43), 1f).apply {
            setMargins(dp(5), 0, 0, 0)
        }
    )

    content.addView(actions)

    dialog = AlertDialog.Builder(this)
        .setView(content)
        .setNegativeButton("Done", null)
        .create()

  dialog?.show()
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

    // HISTORY

    private fun showHistory() {

        if (browsingHistory.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("HISTORY")
                .setMessage("No browsing history yet.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val entries = browsingHistory.map {
            "${it.second}\n${it.first}"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("BROWSING HISTORY")
            .setItems(entries) { _, which ->
                openPage(browsingHistory[which].first)
            }
            .setNegativeButton("CLOSE", null)
            .show()
    }

    // DELETE BROWSING HISTORY

    private fun deleteBrowsingHistory() {

        AlertDialog.Builder(this)
            .setTitle("Delete browsing data?")
            .setMessage(
                "This will clear saved browsing history, cache, cookies and website data."
            )
            .setNegativeButton("CANCEL", null)
            .setPositiveButton("DELETE") { _, _ ->

                browsingHistory.clear()

                tabs.forEach {
                    it.web.clearHistory()
                    it.web.clearCache(true)
                    it.web.clearFormData()
                }

                CookieManager.getInstance().removeAllCookies(null)
                CookieManager.getInstance().flush()

                WebStorage.getInstance().deleteAllData()

                Toast.makeText(
                    this,
                    "Browsing data deleted",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    // ADBLOCK

    private fun showAdBlock() {

        val options = arrayOf(
            "Enable AdBlock",
            "Disable AdBlock"
        )

        AlertDialog.Builder(this)
            .setTitle("VIBE ADBLOCK")
            .setMessage(
                if (adBlockEnabled)
                    "AdBlock is currently ON."
                else
                    "AdBlock is currently OFF."
            )
            .setItems(options) { _, which ->

                adBlockEnabled = which == 0

                Toast.makeText(
                    this,
                    if (adBlockEnabled)
                        "AdBlock enabled"
                    else
                        "AdBlock disabled",
                    Toast.LENGTH_SHORT
                ).show()

                currentWeb().reload()
            }
            .setNegativeButton("CLOSE", null)
            .show()
    }

    // ACCOUNT

    private fun showAccount() {

        val options = arrayOf(
            "Google account",
            "Microsoft account"
        )

        AlertDialog.Builder(this)
            .setTitle("SIGN IN")
            .setMessage("Choose an account provider.")
            .setItems(options) { _, which ->

                when (which) {
                    0 -> openPage("https://accounts.google.com/")
                    1 -> openPage("https://login.live.com/")
                }
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    // THREE-LINE MENU

    private fun showMenu(anchor: View) {

        addMenuItem("◉    New private window") {
    launchPrivateWindow()
}
        val menu = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
            rounded(this, panel, 16)
        }

        fun addMenuItem(label: String, action: () -> Unit) {

            val item = makeButton(label) {
                action()
            }

            item.gravity = Gravity.CENTER_VERTICAL or Gravity.START
            item.textSize = 13f
            setMenuPadding(item)

            menu.addView(
                item,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(42)
                ).apply {
                    bottomMargin = dp(3)
                }
            )
        }

        addMenuItem("◷    History") {
            showHistory()
        }

        addMenuItem("⚙    Settings") {
            showSettingsPage()
        }

        addMenuItem("◈    AdBlock") {
            showAdBlock()
        }

        addMenuItem("♙    Account") {
            showAccount()
        }

        val divider = View(this).apply {
            setBackgroundColor(Color.rgb(75, 60, 88))
        }

        menu.addView(
            divider,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(1)
            ).apply {
                setMargins(dp(5), dp(5), dp(5), dp(5))
            }
        )

        addMenuItem("▤    Delete browsing history") {
            deleteBrowsingHistory()
        }

        val popup = PopupWindow(
            menu,
            dp(220),
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )

        popup.setBackgroundDrawable(
            GradientDrawable().apply {
                setColor(panel)
                cornerRadius = dp(16).toFloat()
            }
        )

        popup.elevation = dp(12).toFloat()
        popup.isOutsideTouchable = true
        popup.showAsDropDown(anchor, -dp(170), dp(4))
    }

    private fun setMenuPadding(button: Button) {
        button.setPadding(dp(12), 0, dp(8), 0)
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

    // PAGE ZOOM

    private fun changePageSize(amount: Float) {

        val tab = tabs[activeTab]

        val newZoom = (tab.pageZoom + amount).coerceIn(0.5f, 1.5f)
        val factor = newZoom / tab.pageZoom

        if (factor != 1f) {
            tab.web.zoomBy(factor)
            tab.pageZoom = newZoom
        }
    }

    private fun zoomRow(): LinearLayout {

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(9), dp(12), dp(9))
            rounded(this, panel, 13)
        }

        val label = TextView(this).apply {
            text = "Page zoom"
            textSize = 13f
            setTextColor(Color.WHITE)
        }

        val percent = TextView(this).apply {
            text = "${(tabs[activeTab].pageZoom * 100).toInt()}%"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(purple)
            gravity = Gravity.CENTER
        }

        val minus = makeButton("−") {
            changePageSize(-0.05f)
            percent.text =
                "${(tabs[activeTab].pageZoom * 100).toInt()}%"
        }

        val plus = makeButton("+") {
            changePageSize(0.05f)
            percent.text =
                "${(tabs[activeTab].pageZoom * 100).toInt()}%"
        }

        row.addView(
            label,
            LinearLayout.LayoutParams(0, dp(38), 1f)
        )

        row.addView(
            minus,
            LinearLayout.LayoutParams(dp(40), dp(34))
        )

        row.addView(
            percent,
            LinearLayout.LayoutParams(dp(65), dp(38))
        )

        row.addView(
            plus,
            LinearLayout.LayoutParams(dp(40), dp(34))
        )

        return row
    }

    // TEXT ZOOM

    private fun changeTextZoom(amount: Int) {

        val tab = tabs[activeTab]

        val newZoom = (tab.textZoom + amount).coerceIn(50, 200)

        tab.textZoom = newZoom
        tab.web.settings.textZoom = newZoom
    }

    private fun textZoomRow(): LinearLayout {

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(9), dp(12), dp(9))
            rounded(this, panel, 13)
        }

        val label = TextView(this).apply {
            text = "Text size"
            textSize = 13f
            setTextColor(Color.WHITE)
        }

        val percent = TextView(this).apply {
            text = "${tabs[activeTab].textZoom}%"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(purple)
            gravity = Gravity.CENTER
        }

        val minus = makeButton("A−") {
            changeTextZoom(-10)
            percent.text = "${tabs[activeTab].textZoom}%"
        }

        val plus = makeButton("A+") {
            changeTextZoom(10)
            percent.text = "${tabs[activeTab].textZoom}%"
        }

        val reset = makeButton("Reset") {
            tabs[activeTab].textZoom = 100
            currentWeb().settings.textZoom = 100
            percent.text = "100%"
        }

        row.addView(
            label,
            LinearLayout.LayoutParams(0, dp(38), 1f)
        )

        row.addView(
            minus,
            LinearLayout.LayoutParams(dp(42), dp(34))
        )

        row.addView(
            percent,
            LinearLayout.LayoutParams(dp(65), dp(38))
        )

        row.addView(
            plus,
            LinearLayout.LayoutParams(dp(42), dp(34))
        )

        row.addView(
            reset,
            LinearLayout.LayoutParams(dp(55), dp(34)).apply {
                setMargins(dp(5), 0, 0, 0)
            }
        )

        return row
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
            makeButton("←") {
                showBrowser()
            },
            LinearLayout.LayoutParams(dp(45), dp(36))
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

        var dialog: AlertDialog? = null
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, dp(20))
        }

        content.addView(settingsTitle("PAGE DISPLAY"))
        content.addView(zoomRow())
        content.addView(textZoomRow())

        content.addView(settingsTitle("BROWSING"))

        val desktopSwitch = Switch(this).apply {
            text = "Desktop mode"
            textSize = 13f
            setTextColor(Color.WHITE)
            isChecked = tabs[activeTab].desktopMode
            buttonTintList = ColorStateList.valueOf(purple)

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
            buttonTintList = ColorStateList.valueOf(purple)

            setOnCheckedChangeListener { _, checked ->
                currentWeb().settings.javaScriptEnabled = checked
                currentWeb().reload()
            }
        }

        content.addView(jsSwitch)

        val adSwitch = Switch(this).apply {
            text = "Basic AdBlock"
            textSize = 13f
            setTextColor(Color.WHITE)
            isChecked = adBlockEnabled
            buttonTintList = ColorStateList.valueOf(purple)

            setOnCheckedChangeListener { _, checked ->
                adBlockEnabled = checked
                currentWeb().reload()
            }
        }

        content.addView(adSwitch)

        content.addView(settingsTitle("PRIVACY & DATA"))

        content.addView(
            makeSettingsButton("Delete browsing history") {
                deleteBrowsingHistory()
            }
        )

        content.addView(settingsTitle("ABOUT"))

        content.addView(
            makeSettingsButton("About VIBE BROWSER") {
                AlertDialog.Builder(this)
                    .setTitle("VIBE BROWSER")
                    .setMessage(
                        "YOUR WEB. YOUR WORLD.\n\nVersion 5.1\n\nBuilt for a better browsing experience."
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
            setPadding(dp(7), dp(5), dp(7), dp(3))
            setBackgroundColor(dark)
        }

        // MAIN TOOLBAR

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        // BACK

        toolbar.addView(
            makeButton("‹") {
                if (currentWeb().canGoBack()) currentWeb().goBack()
            },
            LinearLayout.LayoutParams(dp(34), dp(36)).apply {
                setMargins(0, 0, dp(3), 0)
            }
        )

        // FORWARD

        toolbar.addView(
            makeButton("›") {
                if (currentWeb().canGoForward()) currentWeb().goForward()
            },
            LinearLayout.LayoutParams(dp(34), dp(36)).apply {
                setMargins(0, 0, dp(3), 0)
            }
        )

        // HOME

        toolbar.addView(
            makeButton("⌂") {
                homePage(currentWeb())
                address.setText("")
            },
            LinearLayout.LayoutParams(dp(34), dp(36)).apply {
                setMargins(0, 0, dp(5), 0)
            }
        )

        // ADDRESS BAR

        val searchBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(9), 0, dp(4), 0)
            rounded(this, black, 20)
            elevation = dp(2).toFloat()
        }

        address = EditText(this).apply {
            hint = "Search or enter website"
            setHintTextColor(Color.rgb(135, 130, 145))
            setTextColor(Color.WHITE)
            textSize = 12f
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

        // GO BUTTON

        val goButton = makeButton("GO") {
            openPage(address.text.toString())
        }

        rounded(goButton, purple, 16)

        searchBox.addView(
            goButton,
            LinearLayout.LayoutParams(dp(42), dp(29)).apply {
                setMargins(0, 0, dp(3), 0)
            }
        )

        // RELOAD BUTTON

        val reloadButton = makeButton("⟳") {
            currentWeb().reload()
        }

        reloadButton.textSize = 19f
        reloadButton.setTextColor(Color.WHITE)
        reloadButton.background = null
        reloadButton.contentDescription = "Reload page"

        searchBox.addView(
            reloadButton,
            LinearLayout.LayoutParams(dp(32), dp(32))
        )

        toolbar.addView(
            searchBox,
            LinearLayout.LayoutParams(0, dp(37), 1f).apply {
                setMargins(dp(2), 0, dp(5), 0)
            }
        )

        // TAB COUNTER

        tabButton = makeButton("1") {
            showTabs()
        }

        tabButton.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(panel)
            setStroke(dp(1), purple)
        }

        toolbar.addView(
            tabButton,
            LinearLayout.LayoutParams(dp(35), dp(35)).apply {
                setMargins(dp(2), 0, dp(3), 0)
            }
        )

        // MENU

        val menuButton = makeButton("☰") {
            showMenu(menuButtonReference)
        }

        menuButtonReference = menuButton

        toolbar.addView(
            menuButton,
            LinearLayout.LayoutParams(dp(36), dp(35)).apply {
                setMargins(dp(2), 0, dp(2), 0)
            }
        )

        // NEW TAB

        toolbar.addView(
            makeButton("+") {
                createTab(false)
            },
            LinearLayout.LayoutParams(dp(35), dp(35)).apply {
                setMargins(dp(2), 0, 0, 0)
            }
        )

        browserScreen.addView(toolbar)

        // WEB PAGE

        webContainer = FrameLayout(this)

        browserScreen.addView(
            webContainer,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            ).apply {
                topMargin = dp(5)
            }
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
        } else if (tabs.size > 1) {
            closeTab()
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
