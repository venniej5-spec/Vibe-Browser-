
package com.vibe.browser

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.*

class MainActivity : Activity() {
    private lateinit var browser: WebView
    private lateinit var address: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(10, 10, 10, 10)
        root.setBackgroundColor(Color.rgb(15, 15, 22))

        val logo = TextView(this)
        logo.text = "VIBE BROWSER"
        logo.textSize = 24f
        logo.setTextColor(Color.WHITE)
        root.addView(logo)

        val bar = LinearLayout(this)
        address = EditText(this)
        address.hint = "Search or enter website"
        address.setSingleLine(true)
        address.setTextColor(Color.WHITE)
        address.setHintTextColor(Color.LTGRAY)
        address.imeOptions = EditorInfo.IME_ACTION_GO

        bar.addView(address, LinearLayout.LayoutParams(0, 55, 1f))

        val go = Button(this)
        go.text = "GO"
        go.setOnClickListener { navigate() }
        bar.addView(go)
        root.addView(bar)

        val controls = LinearLayout(this)

        fun addButton(label: String, action: () -> Unit) {
            val button = Button(this)
            button.text = label
            button.setOnClickListener { action() }
            controls.addView(button)
        }

        addButton("BACK") {
            if (browser.canGoBack()) browser.goBack()
        }
        addButton("FORWARD") {
            if (browser.canGoForward()) browser.goForward()
        }
        addButton("HOME") {
            browser.loadUrl("https://www.google.com")
        }
        addButton("RELOAD") {
            browser.reload()
        }

        root.addView(controls)

        browser = WebView(this)
        browser.settings.javaScriptEnabled = true
        browser.settings.domStorageEnabled = true
        browser.settings.useWideViewPort = true
        browser.settings.loadWithOverviewMode = true
        browser.webViewClient = WebViewClient()
        browser.webChromeClient = WebChromeClient()

        root.addView(browser, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))

        setContentView(root)

        address.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_GO) {
                navigate()
                true
            } else false
        }

        browser.loadUrl("https://www.google.com")
    }

    private fun navigate() {
        val input = address.text.toString().trim()
        if (input.isEmpty()) return

        val url = if (input.contains(" ") || !input.contains(".")) {
            "https://www.google.com/search?q=" +
                android.net.Uri.encode(input)
        } else if (!input.startsWith("http")) {
            "https://$input"
        } else input

        browser.loadUrl(url)
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::browser.isInitialized && browser.canGoBack()) {
            browser.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
