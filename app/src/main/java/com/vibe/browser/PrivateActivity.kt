
package com.vibe.browser

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import java.net.URLEncoder

class PrivateActivity : Activity() {

    private val blue = Color.rgb(55, 155, 255)
    private val dark = Color.rgb(7, 13, 25)
    private val panel = Color.rgb(18, 31, 51)

    private lateinit var web: WebView
    private lateinit var address: EditText

    private val desktopUA =
        "Mozilla/5.0 (X11; Linux x86_64) " +
        "AppleWebKit/537.36 (KHTML, like Gecko) " +
        "Chrome/131.0.0.0 Safari/537.36"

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
            minHeight = 0
            setPadding(dp(4), 0, dp(4), 0)
            backgroundTintList = null
            stateListAnimator = null
            rounded(this, panel)
            setOnClickListener { action() }
        }
    }

    private fun homePage() {
        val html = """
            <!DOCTYPE html>
            <html>
            <head>
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>
                * { box-sizing: border-box; }
                body {
                    margin: 0;
                    padding: 35px 20px;
                    background: radial-gradient(circle at top, #102d50, #070d19 75%);
                    color: white;
                    font-family: Arial, sans-serif;
                    text-align: center;
                }
                .shield {
                    font-size: 48px;
                    margin-top: 15px;
                }
                h1 {
                    color: #55aaff;
                    letter-spacing: 5px;
                    font-size: 28px;
                }
                .card {
                    max-width: 520px;
                    margin: 25px auto;
                    padding: 22px;
                    background: #12223a;
                    border: 1px solid #28558a;
                    border-radius: 18px;
                    text-align: left;
                }
                .card h2 {
                    font-size: 18px;
                    margin-top: 0;
                }
                p {
                    color: #b8c7dc;
                    font-size: 14px;
                    line-height: 1.7;
                }
                .note {
                    color: #78baff;
                    font-size: 12px;
                }
                a {
                    display: inline-block;
                    margin-top: 12px;
                    padding: 13px 22px;
                    border-radius: 12px;
                    background: #1976d2;
                    color: white;
                    text-decoration: none;
                    font-weight: bold;
                }
            </style>
            </head>
            <body>
                <div class="shield">🛡️</div>
                <h1>VIBE PRIVATE</h1>
                <p>Your private browsing window</p>

                <div class="card">
                    <h2>Browse privately</h2>
                    <p>
                        Pages you visit in this window will not be added
                        to your normal VIBE browsing history.
                    </p>
                    <p>
                        When you close this private window, VIBE clears
                        its private browsing data.
                    </p>
                    <p class="note">
                        Private browsing does not hide your IP address.
                        Websites, network administrators and your internet
                        provider may still be able to see your activity.
                    </p>
                </div>

                <a href="https://www.google.com">Start browsing</a>
            </body>
            </html>
        """.trimIndent()

        web.loadDataWithBaseURL(
            "https://vibe.private/",
            html,
            "text/html",
            "UTF-8",
            null
        )
    }

    private fun openPage(value: String) {
        val query = value.trim()
        if (query.isEmpty()) return

        val url = when {
            query.startsWith("https://", true) ||
            query.startsWith("http://", true) -> query

            query.contains(" ") ->
                "https://www.google.com/search?q=" +
                URLEncoder.encode(query, "UTF-8")

            query.contains(".") -> "https://$query"

            else ->
                "https://www.google.com/search?q=" +
                URLEncoder.encode(query, "UTF-8")
        }

        web.loadUrl(url)
        web.requestFocus()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Set the private WebView data directory before creating any WebView.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WebView.setDataDirectorySuffix("vibe_private")
        }

        super.onCreate(savedInstanceState)

        window.statusBarColor = dark
        window.navigationBarColor = dark

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(7), dp(7), dp(7), dp(5))
            setBackgroundColor(dark)
        }

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        toolbar.addView(
            button("‹") {
                if (web.canGoBack()) web.goBack()
            },
            LinearLayout.LayoutParams(dp(38), dp(38))
        )

        toolbar.addView(
            button("›") {
                if (web.canGoForward()) web.goForward()
            },
            LinearLayout.LayoutParams(dp(38), dp(38))
        )

        val searchBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), 0, dp(4), 0)
            rounded(this, Color.rgb(3, 8, 17), 18)
        }

        address = EditText(this).apply {
            hint = "Private search or website"
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 12f
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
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
            LinearLayout.LayoutParams(0, dp(36), 1f)
        )

        searchBox.addView(
            button("GO") {
                openPage(address.text.toString())
            },
            LinearLayout.LayoutParams(dp(45), dp(32))
        )

        toolbar.addView(
            searchBox,
            LinearLayout.LayoutParams(0, dp(39), 1f).apply {
                setMargins(dp(5), 0, dp(5), 0)
            }
        )

        toolbar.addView(
            button("CLOSE") {
                closePrivateWindow()
            },
            LinearLayout.LayoutParams(dp(65), dp(38))
        )

        root.addView(toolbar)

        web = WebView(this)

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = false
            databaseEnabled = false
            saveFormData = false
            cacheMode = android.webkit.WebSettings.LOAD_NO_CACHE
            userAgentString = desktopUA
            useWideViewPort = true
            loadWithOverviewMode = true
            loadsImagesAutomatically = true
            mediaPlaybackRequiresUserGesture = true
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
        }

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
                address.setText(
                    if (url == "https://vibe.private/") "" else url ?: ""
                )
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                address.setText(
                    if (url == "https://vibe.private/") "" else url ?: ""
                )
            }
        }

        web.webChromeClient = WebChromeClient()

        root.addView(
            web,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            ).apply {
                topMargin = dp(6)
            }
        )

        setContentView(root)
        homePage()
    }

    private fun closePrivateWindow() {
        web.stopLoading()
        web.clearHistory()
        web.clearCache(true)
        web.clearFormData()

        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()

        android.webkit.WebStorage.getInstance().deleteAllData()

        web.destroy()
        finish()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_ESCAPE) {
            closePrivateWindow()
            return true
        }

        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (web.canGoBack()) {
                web.goBack()
            } else {
                closePrivateWindow()
            }
            return true
        }

        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        if (::web.isInitialized) {
            web.stopLoading()
            web.clearHistory()
            web.clearCache(true)
            web.clearFormData()

            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            android.webkit.WebStorage.getInstance().deleteAllData()

            web.destroy()
        }

        super.onDestroy()
    }
}
