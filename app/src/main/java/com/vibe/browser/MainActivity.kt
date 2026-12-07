
package com.vibe.browser

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val screen = TextView(this).apply {
            text = "VIBE BROWSER\n\nAPP IS WORKING!"
            textSize = 28f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(15, 15, 22))
            gravity = android.view.Gravity.CENTER
        }

        setContentView(screen)
    }
}
