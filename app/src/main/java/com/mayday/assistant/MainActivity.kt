package com.mayday.assistant

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import dev.ffmpegkit.llama.Llama
import dev.ffmpegkit.llama.LlamaConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private val gold = Color.rgb(224, 184, 83)
    private val dark = Color.rgb(18, 20, 24)
    private lateinit var log: TextView
    private lateinit var status: TextView
    private lateinit var input: EditText
    private lateinit var send: Button
    private lateinit var voice: Button
    private lateinit var load: Button
    private lateinit var tts: TextToSpeech
    private var model: Any? = null
    private val history = StringBuilder()
    private val pickModel = 501
    private val speechRequest = 502

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
        append("MAYDAY", "Local AI assistant ready. Select a GGUF model to begin.")
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 16)
            setBackgroundColor(dark)
        }
        val title = TextView(this).apply {
            text = "M A Y D A Y"
            textSize = 25f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "MODEL NOT LOADED"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 14)
        }
        log = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(12, 12, 12, 12)
        }
        val scroll = ScrollView(this).apply { addView(log) }
        load = makeButton("SELECT LOCAL AI MODEL")
        input = EditText(this).apply {
            hint = "Message MAYDAY..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            setSingleLine(false)
            setBackgroundColor(Color.rgb(40, 43, 49))
            setPadding(12, 10, 12, 10)
        }
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        send = makeButton("SEND")
        voice = makeButton("VOICE")
        row.addView(send, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(voice, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(title)
        root.addView(status)
        root.addView(load)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(input)
        root.addView(row)
        setContentView(root)

        load.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            startActivityForResult(intent, pickModel)
        }
        send.setOnClickListener { sendMessage() }
        voice.setOnClickListener {
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to MAYDAY")
            }
            try { startActivityForResult(i, speechRequest) }
            catch (_: Exception) { append("MAYDAY", "Speech recognition is unavailable on this phone.") }
        }
    }

    private fun makeButton(label: String) = Button(this).apply {
        text = label
        setTextColor(Color.BLACK)
        setBackgroundColor(gold)
        textSize = 12f
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK || data?.data == null) return
        if (requestCode == pickModel) copyAndLoad(data.data!!)
        if (requestCode == speechRequest) {
            val spoken = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) { input.setText(spoken); sendMessage() }
        }
    }

    private fun copyAndLoad(uri: Uri) {
        status.text = "COPYING MODEL..."
        load.isEnabled = false
        lifecycleScope.launch {
            try {
                val modelFile = withContext(Dispatchers.IO) {
                    val dest = File(filesDir, "mayday-model.gguf")
                    contentResolver.openInputStream(uri).use { source ->
                        requireNotNull(source) { "Could not open selected file." }
                        dest.outputStream().use { output -> source.copyTo(output) }
                    }
                    dest
                }
                status.text = "LOADING LOCAL MODEL..."
                model = withContext(Dispatchers.IO) {
                    Llama.loadModel(
                        modelPath = modelFile.absolutePath,
                        config = LlamaConfig(contextSize = 1024, threads = 3)
                    )
                }
                status.text = "MAYDAY AI ONLINE • ON-DEVICE"
                append("MAYDAY", "Local model loaded. You can now chat without an API key or internet.")
            } catch (e: Exception) {
                status.text = "MODEL LOAD FAILED"
                append("MAYDAY", "Could not load that model: ${e.message ?: "unknown error"}. Check that it is a compatible GGUF file.")
            } finally { load.isEnabled = true }
        }
    }

    private fun sendMessage() {
        val prompt = input.text.toString().trim()
        if (prompt.isEmpty()) return
        input.setText("")
        append("YOU", prompt)
        val active = model
        if (active == null) {
            append("MAYDAY", "Please select and load the GGUF model first.")
            return
        }
        send.isEnabled = false
        status.text = "MAYDAY IS THINKING..."
        lifecycleScope.launch {
            try {
                val fullPrompt = "You are MAYDAY, a concise, calm, helpful personal assistant. Be honest about limitations. Do not claim to perform phone actions unless the app actually did them.\\n\\nConversation:\\n$history\\nUser: $prompt"
                val answer = withContext(Dispatchers.IO) {
                    Llama.complete(
                        active as dev.ffmpegkit.llama.Llama.Model,
                        prompt = fullPrompt,
                        systemPrompt = "You are MAYDAY. Answer clearly and safely.",
                        maxTokens = 180
                    ).text
                }
                append("MAYDAY", answer.trim())
                if (::tts.isInitialized) tts.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "mayday-reply")
                status.text = "MAYDAY AI ONLINE • ON-DEVICE"
            } catch (e: Exception) {
                status.text = "AI ERROR"
                append("MAYDAY", "The model could not answer: ${e.message ?: "unknown error"}.")
            } finally { send.isEnabled = true }
        }
    }

    private fun append(who: String, message: String) {
        log.append("\\n$who\\n$message\\n")
        history.append("$who: $message\\n")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) tts.language = Locale.getDefault()
    }

    override fun onDestroy() {
        try {
            val active = model
            if (active != null) lifecycleScope.launch(Dispatchers.IO) {
                try { Llama.releaseModel(active as dev.ffmpegkit.llama.Llama.Model) } catch (_: Exception) {}
            }
            if (::tts.isInitialized) { tts.stop(); tts.shutdown() }
        } finally { super.onDestroy() }
    }
}
