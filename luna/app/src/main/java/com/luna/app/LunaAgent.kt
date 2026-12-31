package com.luna.app

import android.content.Context
import org.json.JSONException
import org.json.JSONObject

/**
 * The brain of LUNA. For each user message it:
 *  1. reads the current screen text (if the accessibility service is on),
 *  2. asks Gemini for a JSON reply: { "say": "...", "action": {...} | null },
 *  3. speaks/shows "say" and runs the action through ActionExecutor.
 */
class LunaAgent(private val context: Context) {

    private val gemini = GeminiClient()
    private val executor = ActionExecutor(context)
    private val history = ArrayDeque<Pair<String, String>>() // role to text, newest last

    suspend fun handle(userText: String): String {
        val apiKey = LunaPrefs.apiKey(context)
            ?: return "API key illa. 'Key' button-la paste pannu."

        val screen = LunaAccessibilityService.snapshotText()
        val prompt = buildString {
            append("User said: ").append(userText).append("\n\n")
            append("Current screen text (may be empty):\n")
            append(screen.ifBlank { "(not available)" })
        }

        val raw = try {
            gemini.generate(apiKey, SYSTEM_PROMPT, history.toList(), prompt)
        } catch (e: Exception) {
            return "Gemini error: ${e.message}"
        }

        history.addLast("user" to prompt)
        history.addLast("model" to raw)
        while (history.size > MAX_HISTORY) history.removeFirst()

        val reply = parseReply(raw)
        val status = executor.execute(reply.action)
        return if (status.isNullOrBlank()) reply.say else "${reply.say}\n($status)"
    }

    private data class Reply(val say: String, val action: JSONObject?)

    private fun parseReply(raw: String): Reply {
        val cleaned = raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        return try {
            val obj = JSONObject(cleaned)
            Reply(obj.optString("say", cleaned), obj.optJSONObject("action"))
        } catch (e: JSONException) {
            // Model did not return JSON: show its text as-is, run nothing.
            Reply(cleaned, null)
        }
    }

    companion object {
        private const val MAX_HISTORY = 12

        private val SYSTEM_PROMPT = """
            You are LUNA, a friendly voice assistant that controls an Android phone.
            Reply ONLY with a JSON object of this shape:
            {"say": "<short reply, under 20 words>", "action": null | {"type": "...", ...}}

            Allowed action types:
            - {"type":"open_app","package_or_name":"WhatsApp"}
            - {"type":"web_search","query":"..."}
            - {"type":"open_url","url":"https://..."}
            - {"type":"tap_text","text":"Visible button text"}   (uses the screen text you are given)
            - {"type":"type_text","text":"..."}                  (types into the focused text field)
            - {"type":"scroll","direction":"up"|"down"}
            - {"type":"back"} | {"type":"home"} | {"type":"recents"}

            Rules:
            - Use only text that appears in the provided screen text when tapping.
            - Never guess what is on screen. If you cannot see it, say so.
            - Anything that sends a message, deletes, pays, or purchases: do NOT act.
              Set "action" to null and ask the user to confirm first.
            - If the user just chats, set "action" to null.
            - Reply in English. Understand Tamil or Tanglish input too.
        """.trimIndent()
    }
}
