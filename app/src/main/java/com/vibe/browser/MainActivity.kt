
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

    private val purple = Color.rgb(170, 75, 255)
    private val dark = Color.rgb(10, 8, 17)
    private val panel = Color.rgb(29, 22, 42)

    private lateinit var address: EditText
    private lateinit var webContainer: FrameLayout
    private lateinit var tabButton: Button

    private data class BrowserTab(
        val web: WebView,
        var title: String = "New Tab"
    )

    private val tabs = mutableListOf<BrowserTab>()
    private var activeTab = 0

    private fun rounded(view: View, color: Int, radius: Float = 20f) {
        view.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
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
            isAllCaps = false
            isFocusable = true
            isFocusableInTouchMode = true
            rounded(this, panel)

            setOnFocusChangeListener { v, focused ->
                rounded(
                    v,
                    if (focused) Color.rgb(100, 40, 155)
                    else panel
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

    private fun openPage(value: String) {
        val query = value.trim()
        if (query.isEmpty()) return

        val url = when {
            query.startsWith("https://") ||
            query.startsWith("http://") -> query

            query.contains(" ") ->
                "https://www.google.com/search?q=" +
                URLEncoder.encode(query, "UTF-8")

            query.contains(".") -> "https://$query"

            else ->
                "https://www.google.com/search?q=" +
                URLEncoder.encode(query, "UTF-8")
        }

        currentWeb().loadUrl(url)
    }

    private fun homePage(web: WebView) {
        val html = """
        <!DOCTYPE html>
        <html>
        <head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <style>
        * { box-sizing:border-box; }

        body {
            margin:0;
            padding:35px 20px;
            background:radial-gradient(circle at top,#26103c,#0a0811 65%);
            color:white;
            font-family:Arial,sans-serif;
            text-align:center;
        }

        .logo {
            margin-top:35px;
            font-size:65px;
            font-weight:900;
            letter-spacing:8px;
            color:#b66aff;
            text-shadow:0 0 25px #a04bff;
        }

        .subtitle {
            color:#aaa;
            letter-spacing:5px;
            font-size:14px;
            margin-top:5px;
        }

        .welcome {
            margin-top:65px;
            font-size:25px;
            font-weight:bold;
        }

        .description {
            color:#aaa;
            font-size:15px;
            margin:12px;
        }

        .shortcuts {
            display:grid;
            grid-template-columns:repeat(3,minmax(100px,160px));
            justify-content:center;
            gap:18px;
            margin:40px auto;
            max-width:600px;
        }

        a {
            display:flex;
            align-items:center;
            justify-content:center;
            min-height:85px;
            background:linear-gradient(145deg,#352044,#1d1528);
            border:1px solid #51306c;
            border-radius:18px;
            color:white;
            text-decoration:none;
            font-size:17px;
            font-weight:bold;
            transition:.2s;
        }

        a:focus {
            outline:3px solid #b66aff;
            background:#542779;
            transform:scale(1.05);
        }

        .footer {
            margin-top:65px;
            color:#777;
            font-size:12px;
            letter-spacing:2px;
        }

        @media(max-width:500px) {
            .logo {font-size:45px;}
            .shortcuts {grid-template-columns:repeat(2,1fr);}
        }
        </style>
        </head>

        <body>

        <div class="logo">VIBE</div>
        <div class="subtitle">YOUR WEB. YOUR WORLD.</div>

        <div class="welcome">Welcome to VIBE BROWSER</div>
        <div class="description">
        Explore the internet your way.
        </div>

        <div class="shortcuts">
        <a href="https://www.google.com">Google</a>
        <a href="https://www.youtube.com">YouTube</a>
        <a href="https://www.tiktok.com">TikTok</a>
        <a href="https://www.facebook.com">Facebook</a>
        <a href="https://www.instagram.com">Instagram</a>
        <a href="https://chatgpt.com">ChatGPT</a>
        </div>

        <div class="footer">
        POWERED BY VIBE • BROWSE WITHOUT LIMITS
        </div>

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

    private fun createTab() {
        val web = WebView(this)

        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.loadsImagesAutomatically = true
        web.settings.useWideViewPort = true
        web.settings.loadWithOverviewMode = true
        web.settings.setSupportZoom(true)
        web.settings.builtInZoomControls = true
        web.settings.displayZoomControls = false

        web.webViewClient = object : WebViewClient() {

            override fun onPageStarted(
                view: WebView?,
                url: String?,
                favicon: android.graphics.Bitmap?
            ) {
                if (tabs.isNotEmpty() &&
                    tabs[activeTab].web == web &&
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
                val index = tabs.indexOfFirst { it.web == web }

                if (index >= 0) {
                    tabs[index].title = title ?: "New Tab"
                }
            }
        }

        tabs.add(BrowserTab(web))
        switchTab(tabs.size - 1)
        homePage(web)
        updateTabButton()
    }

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

        address.setText("")
        updateTabButton()
    }

    private fun showTabs() {
        val names = tabs.mapIndexed { index, tab ->
            "${index + 1}. ${tab.title}"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("VIBE TABS")
            .setItems(names) { _, which ->
                switchTab(which)
            }
            .setPositiveButton("New Tab") { _, _ ->
                createTab()
            }
            .setNegativeButton("Close Tab") { _, _ ->
                closeTab()
            }
            .show()
    }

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
        old.web.destroy()

        switchTab(
            if (activeTab >= tabs.size) tabs.size - 1
            else activeTab
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = dark
        window.navigationBarColor = dark

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(10, 8, 10, 8)
            setBackgroundColor(dark)
        }

        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }

        val logo = TextView(this).apply {
            text = "VIBE BROWSER"
            textSize = 21f
            setTextColor(purple)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
        }

        header.addView(
            logo,
            LinearLayout.LayoutParams(0, 55, 1f)
        )

        tabButton = makeButton("TABS (0)") { showTabs() }

        header.addView(
            tabButton,
            LinearLayout.LayoutParams(105, 48)
        )

        header.addView(
            makeButton("+") { createTab() },
            LinearLayout.LayoutParams(55, 48)
        )

        root.addView(header)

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
                } else false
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

        root.addView(controls)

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
        createTab()
    }

    override fun onBackPressed() {
        if (::webContainer.isInitialized &&
            tabs.isNotEmpty() &&
            currentWeb().canGoBack()
        ) {
            currentWeb().goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        tabs.forEach { it.web.destroy() }
        tabs.clear()
        super.onDestroy()
    }
}
