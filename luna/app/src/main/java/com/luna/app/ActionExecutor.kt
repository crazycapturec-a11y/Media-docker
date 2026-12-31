package com.luna.app

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.net.Uri
import org.json.JSONObject
import java.net.URLEncoder

/** Runs one action chosen by the model. Every branch returns a short status for the chat. */
class ActionExecutor(private val context: Context) {

    fun execute(action: JSONObject?): String? {
        if (action == null) return null
        return try {
            when (action.optString("type")) {
                "open_app" -> openApp(action.optString("package_or_name"))
                "web_search" -> openUrl(
                    "https://www.google.com/search?q=" +
                        URLEncoder.encode(action.optString("query"), Charsets.UTF_8.name())
                )
                "open_url" -> openUrl(action.optString("url"))
                "tap_text" -> if (LunaAccessibilityService.tapText(action.optString("text"))) {
                    "Tapped"
                } else {
                    "Screen-la andha text illa"
                }
                "type_text" -> if (LunaAccessibilityService.typeText(action.optString("text"))) {
                    "Typed"
                } else {
                    "Text field focus-la illa"
                }
                "scroll" -> if (LunaAccessibilityService.scroll(action.optString("direction") == "up")) {
                    "Scrolled"
                } else {
                    "Scroll panna mudiyala"
                }
                "back" -> global(AccessibilityService.GLOBAL_ACTION_BACK)
                "home" -> global(AccessibilityService.GLOBAL_ACTION_HOME)
                "recents" -> global(AccessibilityService.GLOBAL_ACTION_RECENTS)
                else -> "Unknown action: ${action.optString("type")}"
            }
        } catch (e: Exception) {
            "Action failed: ${e.message}"
        }
    }

    private fun global(id: Int): String =
        if (LunaAccessibilityService.performGlobal(id)) "Done" else "Accessibility service on pannunga"

    private fun openApp(query: String): String {
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(0)
        fun label(info: android.content.pm.ApplicationInfo) = pm.getApplicationLabel(info).toString()

        val match = apps.firstOrNull { it.packageName.equals(query, true) }
            ?: apps.firstOrNull { label(it).equals(query, true) }
            ?: apps.firstOrNull { label(it).contains(query, true) }
            ?: return "'$query' app kandupidikka mudiyala"

        val launch = pm.getLaunchIntentForPackage(match.packageName)
            ?: return "${label(match)} launch panna mudiyala"
        context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return "Opened ${label(match)}"
    }

    private fun openUrl(url: String): String {
        val uri = Uri.parse(url)
        require(uri.scheme == "https" || uri.scheme == "http") { "Only http/https links" }
        context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return "Opened link"
    }
}
