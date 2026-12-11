# MAYDAY — Android starter project

This is a native Android starter app for the Samsung Galaxy A05 / Android 15 target.
It is a clean first build, not a repackaged Linux RPM.

## Included
- MAYDAY name and dark grey / muted gold interface
- Tap-to-talk speech recognition using Android's available recognizer
- Spoken replies using Android Text-to-Speech
- Basic local commands: greeting, current time, open Android settings, open Gmail, open WhatsApp
- No API keys or private credentials embedded

## Not included yet
- Always-on "Hey MAYDAY" hotword detection
- Online AI backend
- Gmail message reading or sending
- SMS reading or sending
- WhatsApp message access
- Background automation

These require separate, permission-based integrations. Android limits continuous microphone access in the background. WhatsApp personal-account message access is not exposed through a general public API; the app can open WhatsApp or share text to it, while supported business workflows use WhatsApp Business Platform.

## Build
Open this folder as a project in AndroidIDE or Android Studio.
Use JDK 17, Android Gradle Plugin 8.7.3, Gradle 8.9, and Android SDK Platform 35.
Build the `app` debug APK. On first launch, grant microphone permission.

## Important
The supplied `OpenJarvis-1.0.5-1.x86_64.rpm` is a Linux x86-64 RPM package. It is not an Android APK and cannot be installed directly on the Galaxy A05. This project is a native Android implementation of a first MAYDAY prototype, not a direct port of that binary.
