package com.luna.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var chatLog: TextView
    private lateinit var input: EditText
    private val agent by lazy { LunaAgent(this) }

    private val micResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val heard = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!heard.isNullOrBlank()) {
            input.setText(heard)
            send()
        }
    }

    private val micPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchVoice() else append("LUNA", "Mic permission venum.")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        chatLog = findViewById(R.id.chatLog)
        input = findViewById(R.id.input)

        findViewById<Button>(R.id.sendButton).setOnClickListener { send() }
        input.setOnEditorActionListener { _, _, _ -> send(); true }

        findViewById<Button>(R.id.micButton).setOnClickListener {
            val granted = checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
            if (granted) launchVoice() else micPermission.launch(Manifest.permission.RECORD_AUDIO)
        }

        findViewById<Button>(R.id.settingsButton).setOnClickListener { askApiKey() }

        findViewById<Button>(R.id.accessButton).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        append("LUNA", "Hi, naan LUNA. First-a 'Key' button-la Gemini API key paste pannu.")
    }

    private fun launchVoice() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            .putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to LUNA")
        micResult.launch(intent)
    }

    private fun send() {
        val text = input.text.toString().trim()
        if (text.isEmpty()) return
        input.setText("")
        append("You", text)
        lifecycleScope.launch {
            val reply = agent.handle(text)
            append("LUNA", reply)
        }
    }

    private fun askApiKey() {
        val field = EditText(this).apply {
            hint = "Gemini API key"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setText(LunaPrefs.apiKey(this@MainActivity).orEmpty())
        }
        AlertDialog.Builder(this)
            .setTitle("Gemini API key")
            .setView(field)
            .setPositiveButton("Save") { _, _ ->
                LunaPrefs.saveApiKey(this, field.text.toString())
                append("LUNA", "Key save aayiduchu.")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun append(who: String, message: String) {
        chatLog.append("$who: $message\n\n")
    }
}
