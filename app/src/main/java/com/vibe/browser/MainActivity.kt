font-size:11px;
            font-weight:bold;
            gap:5px;
        }
        a:hover,a:focus { outline:2px solid #b66aff; background:#49245f; }
        .emoji { font-size:20px; }
        .footer { margin-top:30px; color:#666; font-size:10px; letter-spacing:2px; }
        .engine { color:#c18aff; font-size:11px; margin-top:18px; }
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
        <div class="engine">Search engine: $selectedSearchEngine</div>
        <div class="footer">POWERED BY VIBE</div>
        </body>
        </html>
        """.trimIndent()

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

        return blockedHosts.any { host == it || host.endsWith(".$it") }
    }

    // CREATE NORMAL TAB

    private fun createTab(isPrivate: Boolean = false) {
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
            desktopMode = true,
            mobileUserAgent = WebSettings.getDefaultUserAgent(this)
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
                if (tabs.indexOf(tab) == activeTab && ::address.isInitialized) {
                    address.setText(
                        if (url == "https://vibe.home/") "" else url ?: ""
                    )
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                if (tabs.indexOf(tab) == activeTab && ::address.isInitialized) {
                    address.setText(
                        if (url == "https://vibe.home/") "" else url ?: ""
                    )
                }

                if (!url.isNullOrBlank() && url != "https://vibe.home/") {
                    browsingHistory.removeAll { it.first == url }
                    browsingHistory.add(0, Pair(url, tab.title.ifBlank { url }))
                    if (browsingHistory.size > 100) {
                        browsingHistory.removeAt(browsingHistory.lastIndex)
                    }
                }

                view?.setInitialScale((tab.pageZoom * 100).toInt())
            }
        }

        web.webChromeClient = object : WebChromeClient() {
            override fun onReceivedTitle(view: WebView?, title: String?) {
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
