package com.example.ytautoskip

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Watches the YouTube app (see accessibility_service_config.xml) and taps the
 * "Skip ads" button as soon as it is on screen.
 */
class SkipAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var scanPending = false
    private var lastClick = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !Prefs.isEnabled(this)) return
        // Debounce: YouTube fires many events per second while an ad counts down.
        if (scanPending) return
        scanPending = true
        handler.postDelayed({
            scanPending = false
            scan()
        }, SCAN_DELAY_MS)
    }

    private fun scan() {
        if (!Prefs.isEnabled(this)) return
        val root = rootInActiveWindow ?: return
        val button = findSkipButton(root) ?: return
        val now = SystemClock.uptimeMillis()
        if (now - lastClick < CLICK_COOLDOWN_MS) return
        if (click(button)) {
            lastClick = now
            Prefs.increment(this)
        }
    }

    private fun findSkipButton(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isVisibleToUser) {
            val id = node.viewIdResourceName
            if (id != null && id in SKIP_IDS) return node
            val label = (node.text ?: node.contentDescription)?.toString()?.trim()?.lowercase()
            if (label != null && label in SKIP_LABELS) return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            findSkipButton(child)?.let { return it }
        }
        return null
    }

    private fun click(button: AccessibilityNodeInfo): Boolean {
        // The matched node is often a label inside the real button, so try its ancestors too.
        var n: AccessibilityNodeInfo? = button
        var hops = 0
        while (n != null && hops < 5) {
            if (n.isClickable && n.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
            n = n.parent
            hops++
        }
        // Fallback: tap the middle of the button.
        val r = Rect()
        button.getBoundsInScreen(r)
        if (r.isEmpty) return false
        val path = Path().apply { moveTo(r.exactCenterX(), r.exactCenterY()) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 50))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    companion object {
        private const val SCAN_DELAY_MS = 150L
        private const val CLICK_COOLDOWN_MS = 1000L

        // The view id works in every language; labels are the English fallback.
        // YouTube changes both from time to time - extend these sets if it stops working.
        private val SKIP_IDS = setOf("com.google.android.youtube:id/skip_ad_button")
        private val SKIP_LABELS = setOf("skip ads", "skip ad", "skip")
    }
}
