package com.vibe.browser

import android.app.Activity
import android.app.AlertDialog
import android.os.Build
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebStorage
import android.widget.*
import java.net.URLEncoder

class PrivateActivity : Activity() {

    private val purple = Color.rgb(180, 75, 255)
    private val dark = Color.rgb(10, 8, 17)
    private val panel = Color.rgb(35, 25, 48)

    private val desktopUA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
        "AppleWebKit/537.36 (KHTML, like Gecko) " +
        "Chrome/131.0.0.0 Safari/537.36"

    private lateinit var web: WebView
    private lateinit var address: EditText
    private var isClosing = false

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun rounded(view: View, color: Int, radius: Int = 12) {
        view.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun button(label: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 13f
            isAllCaps = false
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            minWidth = 0
            minimumWidth = 0
            minHeight = 0
            minimumHeight = 0
            setPadding(dp(4), 0, dp(4), 0)
            backgroundTintList = null
            stateListAnimator = null
            rounded(this, panel)
            setOnClickListener { action() }
        }
    }

    private fun openPage(value: String) {
        val query = value.trim()
        if (query.isEmpty()) return

        val encoded = URLEncoder.encode(query, "UTF-8")
        val engine = getSharedPreferences(
            "vibe_browser_settings",
            MODE_PRIVATE
        ).getString("search_engine", "Google") ?: "Google"

        val searchAddress = when (engine) {
            "Bing" -> "https://www.bing.com/search?q=$encoded"
            "DuckDuckGo" -> "https://duckduckgo.com/?q=$encoded"
            "Yahoo" -> "https://search.yahoo.com/search?p=$encoded"
            "Brave Search" -> "https://search.brave.com/search?q=$encoded"
            "Ecosia" -> "https://www.ecosia.org/search?q=$encoded"
            else -> "https://www.google.com/search?q=$encoded"
        }

        val url = when {
            query.startsWith("https://", true) ||
            query.startsWith("http://", true) -> query
            query.contains(" ") || !query.contains(".") -> searchAddress
            else -> "https://$query"
        }
        web.loadUrl(url)
    }
