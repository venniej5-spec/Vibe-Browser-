// TAB MANAGER

    private fun showTabs() {
        var dialog: AlertDialog? = null

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            setBackgroundColor(dark)
        }

        val heading = TextView(this).apply {
            text = "YOUR TABS"
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(12))
        }
        content.addView(heading)

        val scroll = ScrollView(this)
        val tabList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        tabs.forEachIndexed { index, tab ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), dp(7), dp(7), dp(7))
                rounded(
                    this,
                    if (index == activeTab) Color.rgb(65, 35, 90) else panel,
                    13
                )
            }

            val details = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(5), 0, dp(5), 0)
            }

            val tabTitle = TextView(this).apply {
                text = tab.title.ifBlank { "New Tab" }
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Color.WHITE)
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }

            val tabAddress = TextView(this).apply {
                text = tab.web.url ?: "New tab"
                textSize = 10f
                setTextColor(Color.LTGRAY)
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }

            details.addView(tabTitle)
            details.addView(tabAddress)
            card.addView(details, LinearLayout.LayoutParams(0, dp(45), 1f))

            val selectedLabel = TextView(this).apply {
                text = if (index == activeTab) "✓" else ""
                textSize = 17f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(purple)
                gravity = Gravity.CENTER
            }
            card.addView(selectedLabel, LinearLayout.LayoutParams(dp(25), dp(38)))

            val closeButton = makeButton("✕") {
                if (tabs.size <= 1) {
                    Toast.makeText(
                        this,
                        "Keep at least one tab open",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    dialog?.dismiss()
                    val removed = tabs.removeAt(index)
                    removed.web.stopLoading()
                    removed.web.destroy()

                    if (index < activeTab) {
                        activeTab--
                    } else if (index == activeTab && activeTab >= tabs.size) {
                        activeTab = tabs.size - 1
                    }

                    switchTab(activeTab)
                    // Post to next frame so the current dialog finishes dismissing
                    // before a new one is created.
                    content.post { showTabs() }
                }
            }
            card.addView(closeButton, LinearLayout.LayoutParams(dp(38), dp(36)))

            card.setOnClickListener {
                dialog?.dismiss()
                switchTab(index)
            }

            tabList.addView(
                card,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(62)
                ).apply {
                    bottomMargin = dp(7)
                }
            )
        }

        scroll.addView(tabList)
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
            setPadding(0, dp(10), 0, 0)
        }

        val newTabButton = makeButton("+  New tab") {
            dialog?.dismiss()
            content.post { createTab(false) }
        }

        val privateButton = makeButton("◉  Private") {
            dialog?.dismiss()
            content.post { launchPrivateWindow() }
        }

        actions.addView(
            newTabButton,
            LinearLayout.LayoutParams(0, dp(43), 1f).apply {
                setMargins(0, 0, dp(5), 0)
            }
        )
        actions.addView(
            privateButton,
            LinearLayout.LayoutParams(0, dp(43), 1f).apply {
                setMargins(dp(5), 0, 0, 0)
            }
        )
        content.addView(actions)

        dialog = AlertDialog.Builder(this)
            .setView(content)
            .setNegativeButton("Done", null)
            .create()

        dialog?.show()
    }