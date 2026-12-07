

package com.vibe.browser

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.widget.*

class MainActivity : Activity() {

    private lateinit var web: WebView
    private lateinit var address: EditText

    private val purple = Color.rgb(160, 75, 255)
    private val dark = Color.rgb(13, 10, 22)

    private fun style(view: android.view.View, color: Int) {
        view.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = 18f
        }
    }

    private fun button(name: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = name
            textSize = 13f
            setTextColor(Color.WHITE)
            style(this, Color.rgb(42, 28, 60))
            setOnClickListener { action() }
            isFocusable = true
        }
    }

    private fun openPage(value: String) {
        val query = value.trim()
        if (query.isEmpty()) return

        val url = when {
            query.startsWith("https://") || query.startsWith("http://") -> query
            query.contains(" ") -> "https://www.google.com/search?q=" +
                    java.net.URLEncoder.encode(query, "UTF-8")
            query.contains(".") -> "https://$query"
            else -> "https://www.google.com/search?q=" +
                    java.net.URLEncoder.encode(query, "UTF-8")
        }

        web.loadUrl(url)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = dark
        window.navigationBarColor = dark

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 8)
            setBackgroundColor(dark)
        }

        val logo = TextView(this).apply {
            text = "VIBE BROWSER"
            textSize = 25f
            setTextColor(purple)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 16)
        }
        root.addView(logo)

        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        address = EditText(this).apply {
            hint = "Search or enter website"
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 15f
            singleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(16, 8, 16, 8)
            style(this, Color.rgb(38, 30, 50))
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_GO) {
                    openPage(text.toString())
                    true
                } else false
            }
        }

        searchRow.addView(address, LinearLayout.LayoutParams(
            0, 54, 1f
        ))

        val go = button("GO") {
            openPage(address.text.toString())
        }
        searchRow.addView(go, LinearLayout.LayoutParams(
            65, 54
        ).apply { leftMargin = 8 })

        root.addView(searchRow)

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        controls.addView(button("BACK") {
            if (web.canGoBack()) web.goBack()
        }, LinearLayout.LayoutParams(0, 48, 1f))

        controls.addView(button("NEXT") {
            if (web.canGoForward()) web.goForward()
        }, LinearLayout.LayoutParams(0, 48, 1f))

        controls.addView(button("HOME") {
            web.loadUrl("https://www.google.com")
        }, LinearLayout.LayoutParams(0, 48, 1f))

        controls.addView(button("RELOAD") {
            web.reload()
        }, LinearLayout.LayoutParams(0, 48, 1f))

        root.addView(controls)

        web = WebView(this).apply {
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.setSupportZoom(true)
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
        }

        root.addView(web, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0, 1f
        ))

        setContentView(root)
        web.loadUrl("https://www.google.com")
    }

    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) {
            web.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::web.isInitialized) web.destroy()
        super.onDestroy()
    }
}
