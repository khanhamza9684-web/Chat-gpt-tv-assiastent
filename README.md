# ChatGPT TV Pop-up — starter project

This is an Android TV starter project, not a finished ChatGPT client and not a compiled APK.

## Included
- Android TV launcher entry
- D-pad-friendly Compose interface
- Voice-input handoff through Android speech recognition (device support varies)
- Dark TV-style assistant panel

## Not yet included
- ChatGPT replies: needs a secure server integration with an authorized API credential.
- System-wide floating overlay: requires user-granted overlay permission and may be restricted by TV firmware.
- Long-press remote mapping: vendors may reserve remote keys; arbitrary keys cannot be guaranteed.
- In-game screen reading, screenshots, and 4K/60 recording: depend on OS permissions, hardware and DRM restrictions.

## Build
1. Open this folder in Android Studio.
2. Allow Gradle sync.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Test on an Android TV emulator or your own TV.

Do not put API secrets in the APK. A production app should call a secure backend.
Android TV guide: https://developer.android.com/training/tv/get-started/create
