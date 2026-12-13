# MAYDAY V2 — Local AI starter

This is a phone-first Android project for the Samsung Galaxy A05 (Android 15, 4 GB RAM). It uses the `llama-android` Android library and a separate GGUF model file. The app does not use OpenAI, Gemini, an API key, or paid per-token access.

## What is included
- Dark grey and gold MAYDAY interface.
- Local GGUF model selection using Android's file picker.
- On-device text chat through llama.cpp.
- Android speech-to-text intent and text-to-speech replies.
- Small context (1024 tokens) and 3 inference threads to reduce memory use.
- GitHub Actions workflow that builds a debug APK.

## Model choice
Start with **Qwen2.5-0.5B-Instruct-GGUF, Q4_K_M**. The model repository lists the Q4_K_M file at about 491 MB. Download the exact `Q4_K_M` GGUF file from:
https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF

Keep at least 2 GB free storage before downloading. Model inference can still be slow or close other apps on a 4 GB phone. If the phone reports low memory, close other apps and restart MAYDAY.

## Build using your existing GitHub Actions method
1. Replace the files in your existing `Mayday` repository with the contents of this ZIP.
2. Commit and push the changes to GitHub.
3. Open the repository's **Actions** tab.
4. Open **Build MAYDAY APK** and wait for the green success mark.
5. Open the completed workflow run, download artifact **MAYDAY-V2-APK**, extract it, and install `app-debug.apk`.

## First launch
1. Download the GGUF model from the repository above. Choose the Q4_K_M variant (not the full precision model).
2. In MAYDAY, tap **SELECT LOCAL AI MODEL**.
3. Choose the downloaded `.gguf` file.
4. Wait for the status to say **MAYDAY AI ONLINE • ON-DEVICE**.
5. Try a short message first.

## Important limitations
- This is a local chat prototype, not a fully autonomous phone-control assistant.
- Voice input uses Android's speech recognition service; whether speech recognition works offline depends on the speech service and installed language pack. The language service may use the internet.
- Text-to-speech uses the phone's installed speech engine.
- No always-listening “Hey MAYDAY” hotword is included.
- It does not read or send SMS, WhatsApp, Gmail, or other messages.
- A 0.5B model is lightweight but less capable than large cloud AI systems.
- The code uses the public `llama-android` 0.1.1 API. This dependency is maintained by a third party; review its license and updates before distributing the app.

## Sources
- llama.cpp Android support: https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md
- Android llama library/API and model notes: https://github.com/ffmpegkit-maintained/llama-android
- Qwen model and quantization details: https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF
