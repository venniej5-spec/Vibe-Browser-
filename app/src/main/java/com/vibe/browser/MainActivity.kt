
package com.vibe.browser

import android.app.Activity
import android.app.AlertDialog
import android.app.DownloadManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.DownloadListener
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AlphaAnimation
import java.net.URLEncoder

class MainActivity : Activity() {

    private val purple = Color.rgb(165, 95, 255)
    private val dark = Color.rgb(15, 15, 21)
    private val panel = Color.rgb(27, 26, 36)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 165, 180)

    private lateinit var root: FrameLayout
    private lateinit var mainLayout: LinearLayout
    private lateinit var browserFrame: FrameLayout
    private lateinit var addressBar: EditText
    private lateinit var tabButton: TextView
    private lateinit var drawer: LinearLayout
    private lateinit var scrim: View

    private val tabs = mutableListOf<BrowserTab>()
    private var activeTab = 0
    private var desktopMode = true
    private var drawerOpen = false
    private var searchEngine = "Google"

    private val history = mutableListOf<String>()
    private val bookmarks = mutableListOf<String>()

    private val prefs by lazy {
        getSharedPreferences("vibe_browser", Context.MODE_PRIVATE)
    }

    private data class BrowserTab(
        val web: WebView,
        var title: String = "New Tab",
        var privateMode: Boolean = false
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = dark
        window.navigationBarColor = dark

        history.addAll(
            prefs.getString("history", "")!!
                .split("\n").filter { it.isNotBlank() }
        )

        bookmarks.addAll(
            prefs.getString("bookmarks", "")!!
                .split("\n").filter { it.isNotBlank() }
        )

        desktopMode = prefs.getBoolean("desktop", true)
        searchEngine = prefs.getString("search", "Google") ?: "Google"

        buildInterface()
        createTab(false)
    }

    private fun buildInterface() {
        root = FrameLayout(this).apply {
            setBackgroundColor(dark)
            isFocusable = true
            isFocusableInTouchMode = true
        }

        mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(dark)
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(7), dp(9), dp(7), dp(9))
            setBackgroundColor(dark)
        }

        val menuButton = makeButton("☰", 17) {
            toggleDrawer()
        }
        toolbar.addView(menuButton, LinearLayout.LayoutParams(dp(43), dp(43)))

        val backButton = makeButton("‹", 25) {
            currentWeb()?.let {
                if (it.canGoBack()) it.goBack()
            }
        }
        toolbar.addView(backButton, LinearLayout.LayoutParams(dp(38), dp(43)))

        val forwardButton = makeButton("›", 25) {
            currentWeb()?.let {
                if (it.canGoForward()) it.goForward()
            }
        }
        toolbar.addView(forwardButton, LinearLayout.LayoutParams(dp(38), dp(43)))

        val refreshButton = makeButton("↻", 22) {
            currentWeb()?.reload()
        }
        toolbar.addView(refreshButton, LinearLayout.LayoutParams(dp(38), dp(43)))

        addressBar = EditText(this).apply {
            setSingleLine(true)
            hint = "Search or enter website"
            textSize = 13f
            setTextColor(white)
            setHintTextColor(muted)
            setPadding(dp(13), 0, dp(10), 0)
            background = roundedDrawable(panel, 18)
            imeOptions = EditorInfo.IME_ACTION_GO
            isFocusable = true

            setOnEditorActionListener { _, actionId, event ->
                if (actionId == EditorInfo.IME_ACTION_GO ||
                    event?.keyCode == KeyEvent.KEYCODE_ENTER
                ) {
                    loadAddress(text.toString())
                    true
                } else {
                    false
                }
            }
        }

        toolbar.addView(
            addressBar,
            LinearLayout.LayoutParams(0, dp(43), 1f).apply {
                setMargins(dp(5), 0, dp(5), 0)
            }
        )

        tabButton = makeButton("1", 14) {
            showTabs()
        }
        toolbar.addView(tabButton, LinearLayout.LayoutParams(dp(40), dp(43)))

        val newButton = makeButton("+", 23) {
            createTab(false)
        }
        toolbar.addView(newButton, LinearLayout.LayoutParams(dp(40), dp(43)))

        mainLayout.addView(toolbar)

        browserFrame = FrameLayout(this).apply {
            setBackgroundColor(dark)
        }

        mainLayout.addView(
            browserFrame,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        root.addView(
            mainLayout,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        scrim = View(this).apply {
            setBackgroundColor(Color.argb(150, 0, 0, 0))
            visibility = View.GONE
            setOnClickListener { closeDrawer() }
        }

        root.addView(
            scrim,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        buildDrawer()

        root.addView(
            drawer,
            FrameLayout.LayoutParams(
                dp(285),
                ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.START
            )
        )

        drawer.translationX = -dp(300).toFloat()

        setContentView(root)
    }

    private fun buildDrawer() {
        drawer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(panel)
            elevation = dp(18).toFloat()
            setPadding(dp(17), dp(25), dp(17), dp(15))
        }

        val brand = TextView(this).apply {
            text = "VIBE BROWSER"
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(purple)
            letterSpacing = 0.08f
            setPadding(dp(8), dp(12), 0, dp(4))
        }
        drawer.addView(brand)

        val subtitle = TextView(this).apply {
            text = "YOUR WEB. YOUR WORLD."
            textSize = 10f
            letterSpacing = 0.15f
            setTextColor(muted)
            setPadding(dp(8), 0, 0, dp(24))
        }
        drawer.addView(subtitle)

        drawerItem("⌂", "Home") {
            currentWeb()?.loadDataWithBaseURL(
                "https://vibe.home/",
                homeHtml(),
                "text/html",
                "UTF-8",
                null
            )
            closeDrawer()
        }

        drawerItem("☆", "Bookmarks") {
            closeDrawer()
            showSavedList("Bookmarks", bookmarks) { url ->
                currentWeb()?.loadUrl(url)
            }
        }

        drawerItem("◷", "History") {
            closeDrawer()
            showSavedList("History", history) { url ->
                currentWeb()?.loadUrl(url)
            }
        }

        drawerItem("↓", "Downloads") {
            closeDrawer()
            showDownloads()
        }

        drawerItem("▣", "Your tabs") {
            closeDrawer()
            showTabs()
        }

        drawerItem("◉", "New private tab") {
            closeDrawer()
            createTab(true)
        }

        val divider = View(this).apply {
            setBackgroundColor(Color.rgb(65, 60, 78))
        }
        drawer.addView(
            divider,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(1)
            ).apply {
                setMargins(0, dp(17), 0, dp(17))
            }
        )

        drawerItem("⚙", "Settings") {
            closeDrawer()
            showSettings()
        }

        val spacer = View(this)
        drawer.addView(
            spacer,
            LinearLayout.LayoutParams(1, 0, 1f)
        )

        val version = TextView(this).apply {
            text = "VIBE BROWSER  •  VERSION 1.0"
            textSize = 10f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, dp(15), 0, dp(10))
        }
        drawer.addView(version)
    }

    private fun drawerItem(
        icon: String,
        label: String,
        action: () -> Unit
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), 0, dp(10), 0)
            background = roundedDrawable(panel, 13)
            isFocusable = true
            isClickable = true
        }

        val iconView = TextView(this).apply {
            text = icon
            textSize = 21f
            setTextColor(purple)
            gravity = Gravity.CENTER
        }

        row.addView(iconView, LinearLayout.LayoutParams(dp(39), dp(48)))

        val text = TextView(this).apply {
            this.text = label
            textSize = 14f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
        }

        row.addView(
            text,
            LinearLayout.LayoutParams(0, dp(48), 1f)
        )

        row.setOnClickListener { action() }

        row.setOnFocusChangeListener { view, focused ->
            view.alpha = if (focused) 0.78f else 1f
        }

        drawer.addView(
            row,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(49)
            ).apply {
                bottomMargin = dp(5)
            }
        )
    }

    private fun toggleDrawer() {
        if (drawerOpen) closeDrawer() else openDrawer()
    }

    private fun openDrawer() {
        if (drawerOpen) return
        drawerOpen = true
        scrim.visibility = View.VISIBLE

        drawer.animate()
            .translationX(0f)
            .setDuration(230)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .start()

        scrim.startAnimation(AlphaAnimation(0f, 1f).apply {
            duration = 230
        })
    }

    private fun closeDrawer() {
        if (!drawerOpen) return
        drawerOpen = false

        drawer.animate()
            .translationX(-dp(300).toFloat())
            .setDuration(210)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                if (!drawerOpen) scrim.visibility = View.GONE
            }
            .start()
    }

    private fun createTab(privateMode: Boolean) {
        val web = WebView(this)

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadsImagesAutomatically = true
            builtInZoomControls = true
            displayZoomControls = false
            setSupportZoom(true)
            javaScriptCanOpenWindowsAutomatically = true
            setGeolocationEnabled(false)
            userAgentString = if (desktopMode) {
                DESKTOP_USER_AGENT
            } else {
                DEFAULT_USER_AGENT
            }

            if (privateMode) {
                cacheMode = android.webkit.WebSettings.LOAD_NO_CACHE
            }
        }

        useWideViewPort = desktopMode
        loadWithOverviewMode = desktopMode
        
        web.setBackgroundColor(dark)

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                return false
            }

            override fun onPageStarted(
                view: WebView?,
                url: String?,
                favicon: android.graphics.Bitmap?
            ) {
                super.onPageStarted(view, url, favicon)
                if (activeWeb() === view && url != null) {
                    addressBar.setText(url)
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (activeWeb() === view) {
                    addressBar.setText(url ?: "")
                }

                if (!privateMode && url != null &&
                    !url.startsWith("data:")
                ) {
                    addHistory(url)
                }
            }
        }

        web.webChromeClient = object : WebChromeClient() {
            override fun onReceivedTitle(view: WebView?, title: String?) {
                val tab = tabs.firstOrNull { it.web === view }
                if (tab != null) {
                    tab.title = title ?: "New Tab"
                    updateTabButton()
                }
            }
        }

        web.setDownloadListener(
            DownloadListener { url, _, contentDisposition, mimeType, _ ->
                try {
                    val request = DownloadManager.Request(Uri.parse(url))
                    request.setMimeType(mimeType)
                    request.setNotificationVisibility(
                        DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                    )
                    request.setTitle(
                        android.webkit.URLUtil.guessFileName(
                            url,
                            contentDisposition,
                            mimeType
                        )
                    )
                    request.setDestinationInExternalFilesDir(
                        this,
                        android.os.Environment.DIRECTORY_DOWNLOADS,
                        android.webkit.URLUtil.guessFileName(
                            url,
                            contentDisposition,
                            mimeType
                        )
                    )

                    val manager =
                        getSystemService(DOWNLOAD_SERVICE) as DownloadManager
                    manager.enqueue(request)
                    Toast.makeText(
                        this,
                        "Download started",
                        Toast.LENGTH_SHORT
                    ).show()
                } catch (_: Exception) {
                    Toast.makeText(
                        this,
                        "Unable to download this file",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        val tab = BrowserTab(web, "New Tab", privateMode)
        tabs.add(tab)
        activeTab = tabs.lastIndex

        showActiveTab()
        web.loadDataWithBaseURL(
            "https://vibe.home/",
            homeHtml(),
            "text/html",
            "UTF-8",
            null
        )

        updateTabButton()
    }

    private fun showActiveTab() {
        if (tabs.isEmpty()) return

        browserFrame.removeAllViews()

        val web = tabs[activeTab].web
        (web.parent as? ViewGroup)?.removeView(web)

        browserFrame.addView(
            web,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        addressBar.setText(
            if (web.url?.startsWith("data:") == true) ""
            else web.url ?: ""
        )

        updateTabButton()
    }

    private fun currentWeb(): WebView? {
        return if (tabs.isEmpty()) null else tabs[activeTab].web
    }

    private fun activeWeb(): WebView? = currentWeb()

    private fun switchTab(index: Int) {
        if (index !in tabs.indices) return
        activeTab = index
        showActiveTab()
    }

    private fun closeTab(index: Int) {
        if (tabs.size <= 1) {
            Toast.makeText(
                this,
                "Keep at least one tab open",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val removed = tabs.removeAt(index)
        removed.web.stopLoading()
        browserFrame.removeView(removed.web)
        removed.web.destroy()

        if (index < activeTab) {
            activeTab--
        } else if (index == activeTab && activeTab >= tabs.size) {
            activeTab = tabs.lastIndex
        }

        showActiveTab()
    }

    private fun showTabs() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(12))
            setBackgroundColor(dark)
        }

        val heading = TextView(this).apply {
            text = "YOUR TABS  (${tabs.size})"
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            setPadding(0, 0, 0, dp(14))
        }
        content.addView(heading)

        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        tabs.toList().forEachIndexed { index, tab ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(8), dp(8), dp(8))
                background = roundedDrawable(
                    if (index == activeTab) Color.rgb(62, 39, 85) else panel,
                    13
                )
                isFocusable = true
            }

            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
            }

            val title = TextView(this).apply {
                text = (if (tab.privateMode) "◉  " else "") +
                    tab.title.ifBlank { "New Tab" }
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(white)
                maxLines = 1
            }

            val url = TextView(this).apply {
                text = tab.web.url ?: "New tab"
                textSize = 10f
                setTextColor(muted)
                maxLines = 1
            }

            details.addView(title)
            details.addView(url)

            card.addView(
                details,
                LinearLayout.LayoutParams(0, dp(43), 1f)
            )

            val close = makeButton("✕", 15) {
                showTabsAfterClose(index)
            }

            card.addView(close, LinearLayout.LayoutParams(dp(39), dp(36)))

            card.setOnClickListener {
                switchTab(index)
                tabDialog?.dismiss()
            }

            list.addView(
                card,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(60)
                ).apply {
                    bottomMargin = dp(7)
                }
            )
        }

        scroll.addView(list)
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
            setPadding(0, dp(12), 0, 0)
        }

        val normal = makeButton("+  New tab", 13) {
            tabDialog?.dismiss()
            createTab(false)
        }

        val private = makeButton("◉  Private", 13) {
            tabDialog?.dismiss()
            createTab(true)
        }

        actions.addView(
            normal,
            LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                setMargins(0, 0, dp(5), 0)
            }
        )

        actions.addView(
            private,
            LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                setMargins(dp(5), 0, 0, 0)
            }
        )

        content.addView(actions)

        tabDialog = AlertDialog.Builder(this)
            .setView(content)
            .setNegativeButton("Done", null)
            .create()

        tabDialog?.show()
        tabDialog?.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )
    }

    private var tabDialog: AlertDialog? = null

    private fun showTabsAfterClose(index: Int) {
        tabDialog?.dismiss()
        closeTab(index)
        browserFrame.post { showTabs() }
    }

    private fun updateTabButton() {
        if (::tabButton.isInitialized) {
            tabButton.text = tabs.size.toString()
        }
    }

    private fun loadAddress(input: String) {
        val value = input.trim()
        if (value.isEmpty()) return

        val url = when {
            value.startsWith("https://") ||
                value.startsWith("http://") -> value

            value.contains(".") && !value.contains(" ") ->
                "https://$value"

            else -> searchUrl(value)
        }

        currentWeb()?.loadUrl(url)
    }

    private fun searchUrl(query: String): String {
        val encoded = URLEncoder.encode(query, "UTF-8")
        return when (searchEngine) {
            "Bing" -> "https://www.bing.com/search?q=$encoded"
            "DuckDuckGo" -> "https://duckduckgo.com/?q=$encoded"
            else -> "https://www.google.com/search?q=$encoded"
        }
    }

    private fun addHistory(url: String) {
        if (url.isBlank()) return
        history.remove(url)
        history.add(0, url)

        while (history.size > 200) {
            history.removeAt(history.lastIndex)
        }

        prefs.edit()
            .putString("history", history.joinToString("\n"))
            .apply()
    }

    private fun saveBookmark() {
        val url = currentWeb()?.url ?: return

        if (url.startsWith("data:")) {
            Toast.makeText(this, "Nothing to bookmark", Toast.LENGTH_SHORT).show()
            return
        }

        if (!bookmarks.contains(url)) {
            bookmarks.add(0, url)
            prefs.edit()
                .putString("bookmarks", bookmarks.joinToString("\n"))
                .apply()
        }

        Toast.makeText(this, "Bookmark saved", Toast.LENGTH_SHORT).show()
    }

    private fun showSavedList(
        title: String,
        items: MutableList<String>,
        onSelect: (String) -> Unit
    ) {
        if (items.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage("Nothing here yet.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val labels = items.map { it }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle(title)
            .setItems(labels) { _, which ->
                onSelect(items[which])
            }
            .setNeutralButton("Clear") { _, _ ->
                items.clear()
                val key = if (title == "History") "history" else "bookmarks"
                prefs.edit().putString(key, "").apply()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showDownloads() {
        val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
        val cursor = manager.query(DownloadManager.Query())

        val names = mutableListOf<String>()

        cursor?.use {
            val titleIndex = it.getColumnIndex(DownloadManager.COLUMN_TITLE)
            val statusIndex = it.getColumnIndex(DownloadManager.COLUMN_STATUS)

            while (it.moveToNext()) {
                val title = if (titleIndex >= 0) it.getString(titleIndex) else "Download"
                val status = if (statusIndex >= 0) it.getInt(statusIndex) else -1

                val statusText = when (status) {
                    DownloadManager.STATUS_SUCCESSFUL -> "Completed"
                    DownloadManager.STATUS_FAILED -> "Failed"
                    DownloadManager.STATUS_RUNNING -> "Downloading"
                    DownloadManager.STATUS_PENDING -> "Waiting"
                    else -> "Unknown"
                }

                names.add("$title  •  $statusText")
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Downloads")
            .setItems(names.toTypedArray(), null)
            .setPositiveButton("Done", null)
            .show()
    }

    private fun showSettings() {
        val options = arrayOf(
            "Search engine",
            "Desktop mode: ${if (desktopMode) "ON" else "OFF"}",
            "Save current page as bookmark",
            "Clear browsing history",
            "Zoom in",
            "Zoom out"
        )

        AlertDialog.Builder(this)
            .setTitle("VIBE SETTINGS")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> chooseSearchEngine()
                    1 -> {
                        desktopMode = !desktopMode
                        prefs.edit().putBoolean("desktop", desktopMode).apply()
                        applyDesktopMode()
                    }
                    2 -> saveBookmark()
                    3 -> {
                        history.clear()
                        prefs.edit().putString("history", "").apply()
                        Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show()
                    }
                    4 -> currentWeb()?.zoomIn()
                    5 -> currentWeb()?.zoomOut()
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun chooseSearchEngine() {
        val engines = arrayOf("Google", "Bing", "DuckDuckGo")

        AlertDialog.Builder(this)
            .setTitle("Choose search engine")
            .setSingleChoiceItems(engines, engines.indexOf(searchEngine)) { dialog, which ->
                searchEngine = engines[which]
                prefs.edit().putString("search", searchEngine).apply()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun applyDesktopMode() {
        tabs.forEach { tab ->
            tab.web.settings.userAgentString =
                if (desktopMode) DESKTOP_USER_AGENT
                else DEFAULT_USER_AGENT

            tab.web.settings.useWideViewPort = desktopMode
            tab.web.settings.loadWithOverviewMode = desktopMode
            tab.web.reload()
        }

        Toast.makeText(
            this,
            if (desktopMode) "Desktop mode enabled" else "Mobile mode enabled",
            Toast.LENGTH_SHORT
        ).show()
    }

 
private fun homeHtml(): String {
    return """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <style>
            * { box-sizing: border-box; }
            body {
                margin: 0;
                padding: 35px 20px;
                background: #0f0f15;
                color: white;
                font-family: Arial, sans-serif;
                text-align: center;
            }
            .logo {
                font-size: 38px;
                font-weight: 800;
                letter-spacing: 3px;
                margin-top: 55px;
                color: #b477ff;
            }
            .tagline {
                color: #9993a9;
                font-size: 11px;
                letter-spacing: 3px;
                margin-top: 8px;
            }
            form {
                max-width: 650px;
                margin: 38px auto 35px;
                display: flex;
                background: #211e2c;
                border: 1px solid #423653;
                border-radius: 30px;
                padding: 7px;
            }
            input {
                flex: 1;
                min-width: 0;
                background: transparent;
                border: 0;
                outline: 0;
                color: white;
                font-size: 16px;
                padding: 12px 15px;
            }
            button {
                background: #9954ed;
                color: white;
                border: 0;
                border-radius: 25px;
                padding: 0 22px;
                font-weight: bold;
            }
            .heading {
                color: #aaa3b6;
                font-size: 12px;
                letter-spacing: 2px;
                margin: 35px 0 18px;
            }
            .shortcuts {
                display: flex;
                flex-wrap: wrap;
                justify-content: center;
                gap: 15px;
                max-width: 650px;
                margin: auto;
            }
            .shortcut {
                text-decoration: none;
                color: white;
                background: #211e2c;
                border: 1px solid #302b3c;
                border-radius: 16px;
                width: 105px;
                padding: 17px 5px;
                transition: transform .2s, background .2s;
            }
            .shortcut:active {
                transform: scale(.94);
                background: #3a2a50;
            }
            .symbol {
                font-size: 25px;
                margin-bottom: 9px;
                color: #bb8aff;
            }
            .name { font-size: 12px; }
            .footer {
                margin-top: 70px;
                font-size: 10px;
                color: #777183;
                letter-spacing: 2px;
            }
        </style>
        </head>
        <body>
            <div class="logo">VIBE</div>
            <div class="tagline">YOUR WEB. YOUR WORLD.</div>

            <form id="searchForm">
                <input id="q" placeholder="Search anything or enter a website">
                <button type="submit">Search</button>
            </form>

            <div class="heading">YOUR SHORTCUTS</div>

            <div class="shortcuts">
                <a class="shortcut" href="https://www.google.com">
                    <div class="symbol">G</div><div class="name">Google</div>
                </a>
                <a class="shortcut" href="https://www.youtube.com">
                    <div class="symbol">▶</div><div class="name">YouTube</div>
                </a>
                <a class="shortcut" href="https://www.facebook.com">
                    <div class="symbol">f</div><div class="name">Facebook</div>
                </a>
                <a class="shortcut" href="https://www.instagram.com">
                    <div class="symbol">◎</div><div class="name">Instagram</div>
                </a>
                <a class="shortcut" href="https://www.bing.com">
                    <div class="symbol">B</div><div class="name">Bing</div>
                </a>
                <a class="shortcut" href="https://www.wikipedia.org">
                    <div class="symbol">W</div><div class="name">Wikipedia</div>
                </a>
                <a class="shortcut" href="https://www.reddit.com">
                    <div class="symbol">R</div><div class="name">Reddit</div>
                </a>
                <a class="shortcut" href="https://www.github.com">
                    <div class="symbol">⌘</div><div class="name">GitHub</div>
                </a>
            </div>

            <div class="footer">VIBE BROWSER</div>

            <script>
                document.getElementById('searchForm').addEventListener('submit', function(e) {
                    e.preventDefault();

                    const query = document.getElementById('q').value.trim();
                    if (!query) return;

                    let url;

                    if (/^https?:\/\//i.test(query)) {
                        url = query;
                    } else if (/^[a-zA-Z0-9-]+\.[a-zA-Z]{2,}([\/?#].*)?$/.test(query) && !query.includes(' ')) {
                        url = 'https://' + query;
                    } else {
                        const encoded = encodeURIComponent(query);
                        const engine = '$searchEngine';

                        if (engine === 'Bing') {
                            url = 'https://www.bing.com/search?q=' + encoded;
                        } else if (engine === 'DuckDuckGo') {
                            url = 'https://duckduckgo.com/?q=' + encoded;
                        } else {
                            url = 'https://www.google.com/search?q=' + encoded;
                        }
                    }

                    location.href = url;
                });
            </script>
        </body>
        </html>
    """.trimIndent()
}

        """.trimIndent()
    }

    private fun makeButton(
        label: String,
        size: Int = 16,
        action: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = label
            textSize = size.toFloat()
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            gravity = Gravity.CENTER
            background = roundedDrawable(panel, 13)
            isFocusable = true
            isClickable = true
            setOnClickListener { action() }

            setOnFocusChangeListener { view, focused ->
                view.alpha = if (focused) 0.72f else 1f
            }
        }
    }

    private fun roundedDrawable(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onBackPressed() {
        if (drawerOpen) {
            closeDrawer()
            return
        }

        val web = currentWeb()
        if (web != null && web.canGoBack()) {
            web.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        tabs.forEach {
            it.web.stopLoading()
            it.web.destroy()
        }
        tabs.clear()
        super.onDestroy()
    }

    companion object {
        private const val DESKTOP_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/120.0.0.0 Safari/537.36"

        private const val DEFAULT_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 10; Android TV) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/120.0.0.0 Safari/537.36"
    }
}
