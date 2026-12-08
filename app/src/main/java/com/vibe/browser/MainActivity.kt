
private fun makeButton(
    label: String,
    action: () -> Unit
): Button {

    return Button(this).apply {
        text = label
        textSize = 14f
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD

        isAllCaps = false
        isFocusable = true
        isFocusableInTouchMode = true

        gravity = Gravity.CENTER
        includeFontPadding = false

        minWidth = 0
        minHeight = 0
        minimumWidth = 0
        minimumHeight = 0

        setPadding(4, 0, 4, 0)

        backgroundTintList = null
        stateListAnimator = null

        rounded(this, panel)

        setOnFocusChangeListener { v, focused ->
            rounded(
                v,
                if (focused)
                    Color.rgb(120, 45, 190)
                else
                    panel
            )
        }

        setOnClickListener {
            action()
        }
    }
}
