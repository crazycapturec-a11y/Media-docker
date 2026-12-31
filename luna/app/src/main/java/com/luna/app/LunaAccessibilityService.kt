package com.luna.app

import android.accessibilityservice.AccessibilityService
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Lets LUNA read the screen text and act on it (tap, type, scroll, back/home).
 * Turned on by the user in Settings > Accessibility. Nothing runs without it.
 */
class LunaAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        private var instance: LunaAccessibilityService? = null

        fun snapshotText(): String = instance?.collectText().orEmpty()

        fun tapText(text: String): Boolean = instance?.clickByText(text) ?: false

        fun typeText(text: String): Boolean = instance?.typeIntoFocused(text) ?: false

        fun scroll(up: Boolean): Boolean = instance?.scrollFirst(up) ?: false

        fun performGlobal(action: Int): Boolean = instance?.performGlobalAction(action) ?: false
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // LUNA reads the screen on demand, so events are not needed.
    }

    override fun onInterrupt() {}

    private fun collectText(): String {
        val root = rootInActiveWindow ?: return ""
        val out = StringBuilder()
        walk(root) { node ->
            val t = node.text?.toString() ?: node.contentDescription?.toString()
            if (!t.isNullOrBlank()) out.append(t).append('\n')
        }
        return out.toString().take(4000)
    }

    private fun clickByText(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        for (node in root.findAccessibilityNodeInfosByText(text)) {
            var current: AccessibilityNodeInfo? = node
            while (current != null && !current.isClickable) current = current.parent
            if (current != null && current.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
        }
        return false
    }

    private fun typeIntoFocused(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val field = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return false
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        return field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }

    private fun scrollFirst(up: Boolean): Boolean {
        val root = rootInActiveWindow ?: return false
        var target: AccessibilityNodeInfo? = null
        walk(root) { if (target == null && it.isScrollable) target = it }
        val node = target ?: return false
        val action = if (up) {
            AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
        } else {
            AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
        }
        return node.performAction(action)
    }

    private fun walk(node: AccessibilityNodeInfo?, visit: (AccessibilityNodeInfo) -> Unit) {
        if (node == null) return
        visit(node)
        for (i in 0 until node.childCount) walk(node.getChild(i), visit)
    }
}
