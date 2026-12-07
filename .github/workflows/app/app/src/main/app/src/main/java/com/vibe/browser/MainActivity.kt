
package com.vibe.browser

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*

class MainActivity : Activity() {

    private lateinit var browser: WebView
    private lateinit var address: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(15, 15, 20))
            setPadding(12, 12, 12, 12)
        }

        val logo = TextView(this).apply {
            text = "VIBE BROWSER"
            textSize = 24f
            setTextColor(Color.WHITE)
            setPadding(8, 8, 8, 12)
        }
        root.addView(logo)

        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        address = EditText(this).apply {
            hint = "Search or enter website"
            textSize = 16f
            singleLine = true
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setBackgroundColor(Color.rgb(40, 40, 50))
            imeOptions = EditorInfo.IME_ACTION_GO
        }

        bar.addView(address, LinearLayout.LayoutParams(0, 52, 1f))

        val go = Button(this).apply {
            text = "GO"
            setOnClickListener { navigate() }
        }
        bar.addView(go)

        root.addView(bar)

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        fun control(label: String, action: () -> Unit) {
            controls.addView(Button(this).apply {
                text = label
                setOnClickListener { action() }
            })
        }

        control("BACK") {
            if (browser.canGoBack()) browser.goBack()
        }
        control("FORWARD") {
            if (browser.canGoForward()) browser.goForward()
        }
        control("HOME") {
            browser.loadUrl("https://www.google.com")
        }
        control("RELOAD") {
            browser.reload()
        }

        root.addView(controls)

        browser = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            setBackgroundColor(Color.WHITE)
        }

        root.addView(browser, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(root)

        address.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) {
                navigate()
                true
            } else false
        }

        browser.loadUrl("https://www.google.com")
    }

    private fun navigate() {
        var input = address.text.toString().trim()
        if (input.isEmpty()) return

        val url = if (input.contains(" ") || !input.contains(".")) {
            "https://www.google.com/search?q=" +
                android.net.Uri.encode(input)
        } else if (!input.startsWith("http://") &&
                   !input.startsWith("https://")) {
            "https://$input"
        } else input

        browser.loadUrl(url)
    }

    override fun onBackPressed() {
        if (::browser.isInitialized && browser.canGoBack()) {
            browser.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::browser.isInitialized) {
            browser.destroy()
        }
        super.onDestroy()
    }
}
