
package com.vibe.browser

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.*
import java.net.URLEncoder
import android.app.AlertDialog
class MainActivity : Activity() {

    private val purple = Color.rgb(160, 75, 255)
    private val dark = Color.rgb(13, 10, 22)

    private lateinit var root: LinearLayout
    private lateinit var address: EditText
    private lateinit var webContainer: FrameLayout

    private data class BrowserTab(
        val web: WebView,
        var title: String = "New Tab"
    )

    private val tabs = mutableListOf<BrowserTab>()
    private var activeTab = 0

    private fun round(view: View, color: Int) {
        view.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = 22f
        }
    }

    private fun button(label: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 12f
            setTextColor(Color.WHITE)
            isAllCaps = false
            isFocusable = true
            round(this, Color.rgb(42, 28, 60))
            setOnClickListener { action() }
        }
    }

    private fun currentWeb(): WebView = tabs[activeTab].web

    private fun homePage(web: WebView) {
        web.loadDataWithBaseURL(
            "https://vibe.home/",
            """
            <!DOCTYPE html>
            <html>
            <head>
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>
            body {
                background:#0d0a16;
                color:white;
                font-family:Arial;
                text-align:center;
                padding:25px;
            }
            h1 {color:#a04bff;font-size:48px;}
            p {color:#aaa;}
            .links {
                display:grid;
                grid-template-columns:repeat(2,1fr);
                gap:15px;
                max-width:600px;
                margin:35px auto;
            }
            a {
                background:#291c3b;
                color:white;
                text-decoration:none;
                padding:25px 10px;
                border-radius:15px;
                font-size:19px;
            }
            a:focus {outline:3px solid #a04bff;}
            </style>
            </head>
            <body>
            <h1>VIBE</h1>
            <h2>BROWSER</h2>
            <p>YOUR WEB. YOUR WORLD.</p>
            <div class="links">
            <a href="https://www.google.com">Google</a>
            <a href="https://www.youtube.com">YouTube</a>
            <a href="https://www.facebook.com">Facebook</a>
            <a href="https://www.wikipedia.org">Wikipedia</a>
            </div>
            <p>Browse freely with VIBE.</p>
            </body>
            </html>
            """,
            "text/html",
            "UTF-8",
            null
        )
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

            else -> "https://www.google.com/search?q=" +
                URLEncoder.encode(query, "UTF-8")
        }

        currentWeb().loadUrl(url)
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
                super.onPageStarted(view, url, favicon)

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

        switchTab(if (activeTab >= tabs.size) tabs.size - 1 else activeTab)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = dark
        window.navigationBarColor = dark

        root = LinearLayout(this).apply {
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

        header.addView(
            button("TABS") { showTabs() },
            LinearLayout.LayoutParams(85, 48)
        )

        header.addView(
            button("+") { createTab() },
            LinearLayout.LayoutParams(55, 48)
        )

        root.addView(header)

        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        address = EditText(this).apply {
            hint = "Search Google or enter website"
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 14f
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(15, 5, 15, 5)
            round(this, Color.rgb(38, 30, 50))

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
            button("GO") {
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
            button("BACK") {
                if (currentWeb().canGoBack()) currentWeb().goBack()
            },
            LinearLayout.LayoutParams(0, 45, 1f)
        )

        controls.addView(
            button("NEXT") {
                if (currentWeb().canGoForward()) currentWeb().goForward()
            },
            LinearLayout.LayoutParams(0, 45, 1f)
        )

        controls.addView(
            button("HOME") {
                homePage(currentWeb())
                address.setText("")
            },
            LinearLayout.LayoutParams(0, 45, 1f)
        )

        controls.addView(
            button("RELOAD") {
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
