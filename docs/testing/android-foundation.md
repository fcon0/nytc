# Android Foundation Verification

Prerequisites: JDK 17, Android SDK platform 36, and one API 36 emulator or device for instrumentation tests.

```bash
./gradlew lintDebug testDebugUnitTest assembleDebug
./gradlew connectedDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The foundation deliberately keeps all journal content in memory. Closing the process clears it until encrypted persistence is implemented.
