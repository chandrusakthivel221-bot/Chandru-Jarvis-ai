package com.chandru.jarvis.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class JarvisAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Screen updates are read on demand when the user asks JARVIS.
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        if (instance == this) {
            instance = null
        }
        super.onDestroy()
    }

    fun extractCurrentScreenText(maxChars: Int = 2500): String {
        val root = rootInActiveWindow ?: return ""
        val builder = StringBuilder()
        collectNodeText(root, builder, maxChars)
        return builder.toString().trim()
    }

    private fun collectNodeText(
        node: AccessibilityNodeInfo?,
        out: StringBuilder,
        maxChars: Int
    ) {
        if (node == null || out.length >= maxChars) return

        val text = node.text?.toString()?.trim()
        val desc = node.contentDescription?.toString()?.trim()

        val value = when {
            !text.isNullOrEmpty() -> text
            !desc.isNullOrEmpty() -> desc
            else -> ""
        }

        if (value.isNotEmpty()) {
            if (out.isNotEmpty()) out.append(" | ")
            out.append(value)
        }

        for (i in 0 until node.childCount) {
            if (out.length >= maxChars) break
            collectNodeText(node.getChild(i), out, maxChars)
        }
    }

    companion object {
        @Volatile
        var instance: JarvisAccessibilityService? = null
            private set

        fun isEnabled(): Boolean = instance != null
    }
}
