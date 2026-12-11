package com.mayday.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private lateinit var transcript: TextView
    private lateinit var tts: TextToSpeech
    private var speechReady = false
    private val requestAudio = 41
    private val requestSpeech = 42

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(20, 24, 30)
        window.navigationBarColor = android.graphics.Color.rgb(20, 24, 30)
        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
            setBackgroundColor(android.graphics.Color.rgb(20, 24, 30))
        }
        val title = TextView(this).apply {
            text = "MAYDAY"
            textSize = 30f
            letterSpacing = 0.18f
            setTextColor(android.graphics.Color.rgb(225, 177, 87))
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "PERSONAL AI ASSISTANT  •  READY"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(android.graphics.Color.LTGRAY)
            setPadding(0, 12, 0, 26)
        }
        val listen = Button(this).apply {
            text = "TAP TO TALK"
            textSize = 16f
            setOnClickListener { startListening() }
        }
        transcript = TextView(this).apply {
            text = "MAYDAY is ready. Tap the button and speak a command."
            textSize = 17f
            setTextColor(android.graphics.Color.WHITE)
            setPadding(0, 28, 0, 20)
        }
        val help = TextView(this).apply {
            text = "Starter build\n• Voice input and spoken replies\n• Offline basic interface\n• Online features can be connected next\n\nThis prototype does not yet run an always-on wake-word service or access private messages."
            textSize = 14f
            setTextColor(android.graphics.Color.rgb(185, 193, 204))
            setPadding(0, 18, 0, 0)
        }
        root.addView(title)
        root.addView(status)
        root.addView(listen, LinearLayout.LayoutParams(-1, -2))
        root.addView(transcript)
        root.addView(help)
        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            tts.language = Locale.getDefault()
            speechReady = true
        }
    }

    private fun startListening() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestAudio)
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "VOICE INPUT UNAVAILABLE"
            transcript.text = "Speech recognition is not available on this device right now."
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to MAYDAY")
        }
        status.text = "LISTENING..."
        try {
            startActivityForResult(intent, requestSpeech)
        } catch (_: Exception) {
            status.text = "VOICE INPUT ERROR"
        }
    }

    @Deprecated("Deprecated by Android, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestSpeech && resultCode == RESULT_OK) {
            val words = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
            transcript.text = if (words.isBlank()) "I didn't catch that. Try again." else "You said: $words\n\n${handleCommand(words)}"
            status.text = "READY"
        } else if (requestCode == requestSpeech) {
            status.text = "READY"
            transcript.text = "No speech was received. Tap to try again."
        }
    }

    private fun handleCommand(raw: String): String {
        val command = raw.lowercase(Locale.ROOT)
        val reply = when {
            "hello" in command || "hi mayday" in command -> "Hello. MAYDAY is ready."
            "time" in command -> "The time is " + java.text.SimpleDateFormat("h:mm a", Locale.getDefault()).format(java.util.Date())
            "open settings" in command -> {
                startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                "Opening Android settings."
            }
            "open gmail" in command -> {
                val launch = packageManager.getLaunchIntentForPackage("com.google.android.gm")
                if (launch != null) startActivity(launch)
                "Opening Gmail if it is installed."
            }
            "open whatsapp" in command -> {
                val launch = packageManager.getLaunchIntentForPackage("com.whatsapp")
                if (launch != null) startActivity(launch)
                "Opening WhatsApp if it is installed."
            }
            else -> "I heard: $raw. Online AI and custom actions are not connected in this starter build yet."
        }
        if (speechReady) tts.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "mayday_reply")
        return reply
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
