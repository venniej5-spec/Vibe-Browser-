
package com.vibe.browser

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import android.text.InputType
import android.animation.ObjectAnimator
import android.animation.ValueAnimator

class BrowserTab(
    val web: WebView,
    var title: String = "New tab",
    var url: String = "vibe.home",
    val privateMode: Boolean = false
)

class MainActivity : Activity() {

    private val purple = Color.rgb(151, 90, 255)
    private val backgroundColor = Color.rgb(12, 12, 19)
    private val panelColor = Color.rgb(23, 23, 34)
    private val textColor = Color.WHITE
    private val mutedColor = Color.rgb(155, 155, 175)

    private lateinit var root: LinearLayout
    private lateinit var browserArea: FrameLayout

    private val tabs = mutableListOf<BrowserTab>()
    private var activeTab = 0

    private var splitWeb: WebView? = null
    private var splitEnabled = false
    private var splitAddress: EditText? = null

    private var desktopMode = true
    private var textZoom = 100
    private var pageZoom = 100

    private val bookmarks = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        bookmarks.addAll(
            getSharedPreferences("vibe", MODE_PRIVATE)
                .getStringSet("bookmarks", emptySet()) ?: emptySet()
        )

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        setContentView(root)
        createTab()
        showBrowser()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(
        color: Int,
        strokeColor: Int = Color.TRANSPARENT,
        strokeWidth: Int = 0,
        radius: Int = 16
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (strokeWidth > 0) {
                setStroke(dp(strokeWidth), strokeColor)
            }
        }
    }

    private fun label(
        value: String,
        size: Float = 13f,
        color: Int = textColor
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER_VERTICAL
        }
    }

    private fun button(
        value: String,
        action: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = 12f
            setTextColor(textColor)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = rounded(panelColor, Color.rgb(48, 45, 65), 1, 12)
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
    }

    private fun addSpace(parent: LinearLayout, width: Int = 8) {
        parent.addView(View(this), LinearLayout.LayoutParams(dp(width), 1))
    }

    private fun createWebView(privateMode: Boolean): WebView {
        return WebView(this).apply {
            setBackgroundColor(backgroundColor)

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = !privateMode
                databaseEnabled = !privateMode
                cacheMode = if (privateMode) {
                    WebSettings.LOAD_NO_CACHE
                } else {
                    WebSettings.LOAD_DEFAULT
                }

                useWideViewPort = true
                loadWithOverviewMode = true
                builtInZoomControls = true
                displayZoomControls = false
                textZoom = this@MainActivity.textZoom

                userAgentString = if (desktopMode) {
                    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
                } else {
                    WebSettings.getDefaultUserAgent(this@MainActivity)
                }
            }

            webChromeClient = WebChromeClient()

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest
                ): Boolean {
                    val url = request.url.toString()

                    if (url == "vibe-private://start") {
                        view.loadUrl("https://www.google.com")
                        return true
                    }

                    return false
                }

                override fun onPageFinished(view: WebView, url: String) {
                    val tab = tabs.find { it.web == view }
                    if (tab != null) {
                        tab.url = url
                        tab.title = view.title ?: "VIBE Browser"
                    }
                }
            }

            setOnLongClickListener {
                false
            }
        }
    }

    private fun createTab(privateMode: Boolean = false) {
        val web = createWebView(privateMode)
        val tab = BrowserTab(
            web = web,
            title = if (privateMode) "Private tab" else "New tab",
            privateMode = privateMode
        )

        tabs.add(tab)
        activeTab = tabs.lastIndex

        if (privateMode) {
            showPrivateWelcome(web)
        } else {
            showHome(web)
        }
    }

    private fun showHome(web: WebView) {
        val html = """
            <!DOCTYPE html>
            <html>
            <head>
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>
                * { box-sizing: border-box; }
                body {
                    margin: 0;
                    padding: 55px 20px;
                    background: #0c0c13;
                    color: white;
                    font-family: Arial, sans-serif;
                    text-align: center;
                }
                h1 {
                    font-size: 34px;
                    letter-spacing: 5px;
                    margin-bottom: 5px;
                }
                .purple { color: #a477ff; }
                .sub {
                    color: #88889b;
                    font-size: 12px;
                    letter-spacing: 3px;
                    margin-bottom: 48px;
                }
                .grid {
                    display: flex;
                    justify-content: center;
                    flex-wrap: wrap;
                    gap: 15px;
                    max-width: 600px;
                    margin: auto;
                }
                a {
                    display: flex;
                    flex-direction: column;
                    justify-content: center;
                    align-items: center;
                    width: 90px;
                    height: 78px;
                    background: #191925;
                    border: 1px solid #29263a;
                    border-radius: 15px;
                    color: white;
                    text-decoration: none;
                    font-size: 11px;
                    gap: 8px;
                }
                .icon { font-size: 22px; }
                .footer {
                    color: #656579;
                    font-size: 11px;
                    margin-top: 65px;
                }
            </style>
            </head>
            <body>
                <h1>VIBE<span class="purple">.</span></h1>
                <div class="sub">YOUR WORLD. YOUR WEB.</div>

                <div class="grid">
                    <a href="https://www.google.com"><span class="icon">G</span>Google</a>
                    <a href="https://www.youtube.com"><span class="icon">▶</span>YouTube</a>
                    <a href="https://www.tiktok.com"><span class="icon">♪</span>TikTok</a>
                    <a href="https://www.facebook.com"><span class="icon">f</span>Facebook</a>
                    <a href="https://www.instagram.com"><span class="icon">◎</span>Instagram</a>
                    <a href="https://chatgpt.com"><span class="icon">✳</span>ChatGPT</a>
                </div>

                <div class="footer">VIBE BROWSER • EXPLORE WITHOUT LIMITS</div>
            </body>
            </html>
        """.trimIndent()

        web.loadDataWithBaseURL("https://vibe.home/", html, "text/html", "UTF-8", null)
    }

    private fun showPrivateWelcome(web: WebView) {
        val html = """
            <!DOCTYPE html>
            <html>
            <head>
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>
                body {
                    background: #0c0c13;
                    color: white;
                    font-family: Arial, sans-serif;
                    text-align: center;
                    padding: 80px 20px;
                }
                .symbol {
                    font-size: 45px;
                    color: #a477ff;
                    margin-bottom: 20px;
                }
                h1 { font-size: 26px; }
                p {
                    color: #9999aa;
                    font-size: 14px;
                    line-height: 1.8;
                    max-width: 430px;
                    margin: 15px auto;
                }
                a {
                    display: inline-block;
                    background: #925cff;
                    color: white;
                    padding: 14px 28px;
                    border-radius: 12px;
                    text-decoration: none;
                    margin-top: 25px;
                    font-weight: bold;
                }
                .note {
                    font-size: 11px;
                    color: #77778a;
                    margin-top: 30px;
                }
            </style>
            </head>
            <body>
                <div class="symbol">◉</div>
                <h1>Anonymous Browsing</h1>
                <p>
                    Browse in a private tab. VIBE won't add pages to your
                    browser history, and this tab uses no-cache settings.
                </p>
                <p>
                    Your activity may still be visible to websites,
                    network administrators and your internet provider.
                    Cookie isolation is not guaranteed.
                </p>
                <a href="vibe-private://start">Start private browsing</a>
                <div class="note">PRIVATE SESSION • VIBE BROWSER</div>
            </body>
            </html>
        """.trimIndent()

        web.loadDataWithBaseURL("https://vibe.home/", html, "text/html", "UTF-8", null)
    }

    private fun currentTab(): BrowserTab = tabs[activeTab]

    private fun showBrowser() {
        root.removeAllViews()

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(9), dp(12), dp(9))
            setBackgroundColor(backgroundColor)
        }

        val logo = label("VIBE", 17f, purple).apply {
            typeface = Typeface.DEFAULT_BOLD
        }
        toolbar.addView(logo)

        addSpace(toolbar, 12)

        val address = EditText(this).apply {
            textSize = 12f
            setTextColor(textColor)
            setHintTextColor(mutedColor)
            hint = "Search or enter address"
            isSingleLine = true
            inputType = InputType.TYPE_TEXT_VARIATION_URI
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(dp(14), 0, dp(14), 0)
            background = rounded(panelColor, Color.rgb(75, 58, 110), 1, 20)
            setSelectAllOnFocus(true)

            setOnEditorActionListener { _, actionId, event ->
                if (
                    actionId == EditorInfo.IME_ACTION_GO ||
                    event?.keyCode == KeyEvent.KEYCODE_ENTER
                ) {
                    navigate(text.toString())
                    val manager = getSystemService(Context.INPUT_METHOD_SERVICE)
                            as InputMethodManager
                    manager.hideSoftInputFromWindow(windowToken, 0)
                    true
                } else {
                    false
                }
            }

            setOnFocusChangeListener { view, focused ->
                view.background = rounded(
                    panelColor,
                    if (focused) purple else Color.rgb(75, 58, 110),
                    if (focused) 2 else 1,
                    20
                )
            }

            setOnHoverListener { view, event ->
                if (event.action == android.view.MotionEvent.ACTION_HOVER_ENTER) {
                    view.background = rounded(panelColor, purple, 1, 20)
                }
                if (event.action == android.view.MotionEvent.ACTION_HOVER_EXIT && !hasFocus()) {
                    view.background = rounded(
                        panelColor,
                        Color.rgb(75, 58, 110),
                        1,
                        20
                    )
                }
                false
            }
        }

        val addressParams = LinearLayout.LayoutParams(0, dp(38), 1f)
        toolbar.addView(address, addressParams)

        val glow = ObjectAnimator.ofFloat(address, "alpha", 0.94f, 1f).apply {
            duration = 1800
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
        }
        glow.start()

        addSpace(toolbar, 6)
        toolbar.addView(button("↻") {
            currentTab().web.reload()
        })
        addSpace(toolbar, 4)
        toolbar.addView(button("＋") {
            createTab()
            showBrowser()
        })
        addSpace(toolbar, 4)
        toolbar.addView(button("Tabs ${tabs.size}") {
            showTabs()
        })
        addSpace(toolbar, 4)
        toolbar.addView(button("⋮") {
            showMenu()
        })

        root.addView(
            toolbar,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(58)
            )
        )

        browserArea = FrameLayout(this)
        root.addView(
            browserArea,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        if (splitEnabled && splitWeb != null) {
            showSplitContent()
        } else {
            attachWeb(browserArea, currentTab().web)
        }

        address.setText(
            if (currentTab().url == "vibe.home") "" else currentTab().url
        )
    }

    private fun attachWeb(container: ViewGroup, web: WebView) {
        (web.parent as? ViewGroup)?.removeView(web)
        container.removeAllViews()
        container.addView(
            web,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    private fun navigate(input: String) {
        val value = input.trim()
        if (value.isEmpty()) return

        val url = when {
            value.startsWith("https://") || value.startsWith("http://") -> value
            value.contains(".") && !value.contains(" ") -> "https://$value"
            else -> "https://www.google.com/search?q=" +
                    java.net.URLEncoder.encode(value, "UTF-8")
        }

        currentTab().url = url
        currentTab().web.loadUrl(url)
    }

    private fun showMenu() {
        val options = arrayOf(
            "Settings",
            "Anonymous Browsing",
            "Split Screen",
            "Bookmarks",
            "Add Bookmark",
            "Desktop / Mobile Mode",
            "Back",
            "Forward",
            "Home"
        )

        AlertDialog.Builder(this)
            .setTitle("VIBE BROWSER")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showSettings()
                    1 -> {
                        createTab(true)
                        showBrowser()
                    }
                    2 -> toggleSplit()
                    3 -> showBookmarks()
                    4 -> addBookmark()
                    5 -> toggleDesktopMode()
                    6 -> currentTab().web.goBack()
                    7 -> currentTab().web.goForward()
                    8 -> showHome(currentTab().web)
                }
            }
            .show()
    }

    private fun showSettings() {
        root.removeAllViews()

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(28), dp(22), dp(28), dp(22))
            setBackgroundColor(backgroundColor)
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        top.addView(label("VIBE SETTINGS", 20f, purple),
            LinearLayout.LayoutParams(0, dp(48), 1f))
        top.addView(button("← Back") { showBrowser() })

        page.addView(top)

        page.addView(label("Customize your browser", 12f, mutedColor))
        page.addView(View(this), LinearLayout.LayoutParams(1, dp(24)))

        addSetting(page, "Appearance", "Dark browser interface")
        addSetting(page, "Browsing mode", if (desktopMode) "Desktop mode" else "Mobile mode")
        addSetting(page, "Text size", "$textZoom%")
        addSetting(page, "Page zoom", "$pageZoom%")
        addSetting(page, "Bookmarks", "${bookmarks.size} saved")

        page.addView(View(this), LinearLayout.LayoutParams(1, dp(12)))

        page.addView(button("Switch Desktop / Mobile Mode") {
            toggleDesktopMode()
            showSettings()
        })

        page.addView(View(this), LinearLayout.LayoutParams(1, dp(10)))

        page.addView(button("Text Size  −") {
            textZoom = (textZoom - 10).coerceAtLeast(50)
            updateZoom()
            showSettings()
        })

        page.addView(View(this), LinearLayout.LayoutParams(1, dp(8)))

        page.addView(button("Text Size  +") {
            textZoom = (textZoom + 10).coerceAtMost(200)
            updateZoom()
            showSettings()
        })

        page.addView(View(this), LinearLayout.LayoutParams(1, dp(8)))

        page.addView(button("Page Zoom  −") {
            pageZoom = (pageZoom - 10).coerceAtLeast(50)
            updatePageZoom()
            showSettings()
        })

        page.addView(View(this), LinearLayout.LayoutParams(1, dp(8)))

        page.addView(button("Page Zoom  +") {
            pageZoom = (pageZoom + 10).coerceAtMost(200)
            updatePageZoom()
            showSettings()
        })

        page.addView(View(this), LinearLayout.LayoutParams(1, dp(8)))

        page.addView(button("Manage Bookmarks") {
            showBookmarks()
        })

        page.addView(View(this), LinearLayout.LayoutParams(1, dp(8)))

        page.addView(button("Close Settings") {
            showBrowser()
        })

        root.addView(
            ScrollView(this).apply { addView(page) },
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    private fun addSetting(
        parent: LinearLayout,
        heading: String,
        description: String
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(11), dp(14), dp(11))
            background = rounded(panelColor, Color.rgb(40, 38, 54), 1, 12)
        }

        card.addView(label(heading, 13f))
        card.addView(label(description, 11f, mutedColor))

        parent.addView(
            card,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(9)
            }
        )
    }

    private fun updateZoom() {
        tabs.forEach {
            it.web.settings.textZoom = textZoom
        }
        splitWeb?.settings?.textZoom = textZoom
    }

    private fun updatePageZoom() {
        val factor = pageZoom / 100f
        tabs.forEach { it.web.setInitialScale(pageZoom) }
        splitWeb?.setInitialScale(pageZoom)
    }

    private fun toggleDesktopMode() {
        desktopMode = !desktopMode

        val agent = if (desktopMode) {
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
        } else {
            WebSettings.getDefaultUserAgent(this)
        }

        tabs.forEach {
            it.web.settings.userAgentString = agent
            it.web.settings.useWideViewPort = desktopMode
            it.web.settings.loadWithOverviewMode = desktopMode
            it.web.reload()
        }

        splitWeb?.settings?.userAgentString = agent
        splitWeb?.reload()
    }

    private fun toggleSplit() {
        if (splitEnabled) {
            splitEnabled = false
            splitWeb?.destroy()
            splitWeb = null
        } else {
            splitEnabled = true
            splitWeb = createWebView(false)
            splitWeb?.loadUrl("https://www.google.com")
        }

        showBrowser()
    }

    private fun showSplitContent() {
        browserArea.removeAllViews()

        val panels = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(backgroundColor)
        }

        val left = makeSplitPanel(currentTab().web, false)
        val right = makeSplitPanel(splitWeb!!, true)

        panels.addView(
            left,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        )
        panels.addView(
            right,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        )

        browserArea.addView(panels)
    }

    private fun makeSplitPanel(web: WebView, isRight: Boolean): LinearLayout {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(3), dp(3), dp(3), dp(3))
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(3), dp(4), dp(3), dp(4))
        }

        val address = EditText(this).apply {
            hint = if (isRight) "Right page address" else "Left page address"
            textSize = 10f
            isSingleLine = true
            setTextColor(textColor)
            setHintTextColor(mutedColor)
            setPadding(dp(8), 0, dp(8), 0)
            background = rounded(panelColor, purple, 1, 10)
            imeOptions = EditorInfo.IME_ACTION_GO
            inputType = InputType.TYPE_TEXT_VARIATION_URI

            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_GO) {
                    val value = text.toString().trim()
                    if (value.isNotEmpty()) {
                        val url = if (
                            value.startsWith("http://") ||
                            value.startsWith("https://")
                        ) value else "https://$value"
                        web.loadUrl(url)
                    }
                    true
                } else false
            }
        }

        controls.addView(
            address,
            LinearLayout.LayoutParams(0, dp(36), 1f)
        )

        controls.addView(button("←") { web.goBack() })
        controls.addView(button("→") { web.goForward() })
        controls.addView(button("↻") { web.reload() })

        panel.addView(controls)

        panel.addView(
            View(this).apply { setBackgroundColor(Color.rgb(55, 48, 75)) },
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(1)
            )
        )

        (web.parent as? ViewGroup)?.removeView(web)

        panel.addView(
            web,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(3), dp(5), dp(3), dp(5))
        }

        bottom.addView(button("Swap sides") {
            swapSplit()
        })

        if (isRight) {
            bottom.addView(button("Close split") {
                toggleSplit()
            })
        }

        panel.addView(bottom)

        return panel
    }

    private fun swapSplit() {
        val old = currentTab().web
        val other = splitWeb ?: return

        val currentUrl = old.url
        val otherUrl = other.url

        old.loadUrl(otherUrl ?: "https://www.google.com")
        other.loadUrl(currentUrl ?: "https://www.google.com")
    }

    private fun addBookmark() {
        val url = currentTab().web.url ?: return
        bookmarks.add(url)

        getSharedPreferences("vibe", MODE_PRIVATE)
            .edit()
            .putStringSet("bookmarks", bookmarks)
            .apply()

        Toast.makeText(this, "Bookmark saved", Toast.LENGTH_SHORT).show()
    }

    private fun showBookmarks() {
        if (bookmarks.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("Bookmarks")
                .setMessage("You haven't saved any bookmarks yet.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val list = bookmarks.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Your Bookmarks")
            .setItems(list) { _, which ->
                currentTab().web.loadUrl(list[which])
                currentTab().url = list[which]
                showBrowser()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showTabs() {
        val names = tabs.mapIndexed { index, tab ->
            "${index + 1}. ${if (tab.privateMode) "Private • " else ""}${tab.title}"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Your tabs")
            .setItems(names) { _, which ->
                activeTab = which
                showBrowser()
            }
            .setPositiveButton("New tab") { _, _ ->
                createTab()
                showBrowser()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun closeCurrentTab() {
        if (tabs.size <= 1) {
            currentTab().web.loadUrl("about:blank")
            currentTab().web.destroy()
            tabs.clear()
            createTab()
        } else {
            tabs[activeTab].web.destroy()
            tabs.removeAt(activeTab)
            activeTab = (activeTab - 1).coerceAtLeast(0)
        }
        showBrowser()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (event.isCtrlPressed) {
            when (keyCode) {
                KeyEvent.KEYCODE_L -> {
                    showBrowser()
                    return true
                }
                KeyEvent.KEYCODE_T -> {
                    createTab()
                    showBrowser()
                    return true
                }
                KeyEvent.KEYCODE_W -> {
                    closeCurrentTab()
                    return true
                }
                KeyEvent.KEYCODE_R -> {
                    currentTab().web.reload()
                    return true
                }
            }
        }

        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (splitEnabled) {
                toggleSplit()
                return true
            }

            if (currentTab().web.canGoBack()) {
                currentTab().web.goBack()
                return true
            }

            return true
        }

        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        tabs.forEach {
            it.web.destroy()
        }
        splitWeb?.destroy()
        super.onDestroy()
    }
}
