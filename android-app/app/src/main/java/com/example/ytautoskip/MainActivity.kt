package com.example.ytautoskip

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var count: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (20 * resources.displayMetrics.density).toInt()

        fun text(s: String, size: Float) = TextView(this).apply {
            text = s; textSize = size; setPadding(0, pad / 2, 0, pad / 2)
        }

        status = text("", 16f)
        count = text("", 16f)
        val toggle = Switch(this).apply {
            text = "Auto-skip enabled"
            textSize = 16f
            isChecked = Prefs.isEnabled(this@MainActivity)
            setOnCheckedChangeListener { _, v -> Prefs.setEnabled(this@MainActivity, v) }
        }
        val open = Button(this).apply {
            text = "Open Accessibility settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val help = text(
            "1. Tap the button above.\n" +
            "2. Open \"Installed apps\" (or \"Downloaded apps\") and choose YouTube Auto Skip.\n" +
            "3. Turn it on and accept the prompt.\n\n" +
            "On Android 13+ with a sideloaded APK, if the switch is greyed out: " +
            "Settings > Apps > YouTube Auto Skip > ⋮ menu > Allow restricted settings.\n\n" +
            "Non-skippable ads still play: the app only taps a Skip button that YouTube shows.",
            14f
        )

        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(pad, pad * 2, pad, pad)
            addView(text("YouTube Auto Skip", 24f))
            addView(status); addView(toggle); addView(count); addView(open); addView(help)
        })
    }

    override fun onResume() {
        super.onResume()
        val on = serviceEnabled()
        status.text = if (on) "Accessibility service: ON" else "Accessibility service: OFF - turn it on below"
        count.text = "Ads skipped: ${Prefs.count(this)}"
    }

    private fun serviceEnabled(): Boolean {
        val me = ComponentName(this, SkipAccessibilityService::class.java).flattenToString()
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?: return false
        return enabled.split(':').any { it.equals(me, ignoreCase = true) }
    }
}
