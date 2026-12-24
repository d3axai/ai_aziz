# AZIZ AI · Groq USB

- Version 0.1.2-groq (4), com.aziz.ai.groq
- Independent debug build based on 0.1.0. The 0.2.0 permission engine remains offline.
- Replaces the OpenAI relay from 0.1.1-usb, previously blocked by exhausted credit.
- Groq model qwen/qwen3.6-27b. The host sends only the current message via HTTPS. No API key in the APK, no Android permissions.
- Direct HTTPS test passed with HTTP 200. The Arabic response identified Tokyo as the capital of Japan.
- Host relay generation test passed. It returned طوكيو.
- assembleDebug, assembleDebugAndroidTest, testDebugUnitTest and lintDebug succeeded. 3 unit tests passed. Lint reported 0 errors and 7 warnings.
- APK signature verified. Installed and launched on an Android 10 emulator.
- Requires one authorized ADB device, a running host relay and a Groq account. No physical phone tested.

## Manual emulator test

On Android 10 the on-screen input contained only “Japan cap” when submitted. Groq asked for clarification. This verifies real two-way transport, not the Arabic answer check. [Screenshot](reports/groq-manual.png) · [Relay log](reports/relay.txt)

## Arabic end-to-end test · PASS

On Android 10 (API 29), FoundationChecks entered «ما عاصمة اليابان؟» through the app UI, clicked Send and found the model response «عاصمة اليابان هي **طوكيو**.» in chat. The check required the expected city and no opening think tag. It finished with result=PASS. The UI displays Markdown punctuation literally. The Android emulator used ADB on the host. Physical USB hardware was not tested.

[Chat screenshot](reports/groq-chat.png) · [Instrumentation output](reports/device.txt) · [Groq relay](reports/relay.txt) · [Build](reports/gradle.txt)
