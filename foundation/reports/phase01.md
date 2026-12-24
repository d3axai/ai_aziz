# AZIZ AI

- Current Phase: 01
- Project Version: 0.1.0
- Package: com.aziz.ai
- Next Phase: Awaiting User Approval

## Completed Features

- واجهة Android أصلية بخمس شاشات وشريط تنقل، مع دعم العربية والإنجليزية والاتجاهين.
- كرة Canvas بتوهّج متحرك، ومؤشر جاهزية الواجهة، وإدخال نصي محلي ورسالة توضيحية للميكروفون.
- حالة فارغة للمهام وبيان عدم تفعيل محرك الصلاحيات.
- تفضيلات DataStore، ومظهر داكن وفاتح، ورقم الإصدار ومعلومات الخصوصية.

## Architecture Decisions

استخدم المشروع وحدة تطبيق واحدة وطبقات Kotlin منفصلة. يعرّف domain عقد الإعدادات ومنطق المحادثة، وينفذ data التخزين باستخدام سياق التطبيق. يعرض MainViewModel حالة StateFlow التي تجمعها واجهة Compose وفق دورة الحياة. يتولى MainActivity ربط الاعتماديات وتوفير سياق اللغة والاتجاه. يُستخدم Page للتنقل المباشر بين التبويبات والرجوع إلى الرئيسية. تحفظ الذاكرة آخر 100 رسالة فقط. المجلدات المخصصة للخدمات والأمان والصلاحيات تحتوي على توثيق فقط.

## Verified Tests

PHASE 01/10 · BUILD PASS · APK PASS · FINAL STATUS PASS

جهاز الاختبار محاكي Android 10 API 29 x86_64 بدقة 720×1440 مع تنفيذ برمجي دون KVM. ملفات السجل في reports.


- TEST-01 PASS — Gradle Tooling API imported GradleProject and IdeaProject models for AzizAI and app. Android Studio GUI was not used.
- TEST-02 PASS — assembleDebug compiled Kotlin and packaged the app.
- TEST-03 PASS — APK generated and signature verified by apksigner (v2).
- TEST-04 PASS — adb install succeeded on emulator-5554.
- TEST-05 PASS — activity resumed, Arabic greeting, system readiness and dark theme verified. See reports/home.png.
- TEST-06 PASS — Home, Chat, Tasks, Permissions and Settings opened with the expected contents.
- TEST-07 PASS — English labels, mirrored navigation coordinates and light background verified.
- TEST-08 PASS — English, LTR and light background verified after force-stop and relaunch. See reports/home-en.png.
- TEST-09 PASS — microphone notice, local Arabic text, send button, and disconnected engine notice verified.
- TEST-10 PASS — aapt dump permissions lists only the package name. No uses-permission entries.
- testDebugUnitTest — 4 passed, 0 failed, 0 skipped.
- lintDebug — 0 errors, 7 warnings. See reports/lint.txt.

## Failed Tests

لا توجد اختبارات معلقة أو فاشلة بعد إعادة الاختبار. تجاوز الأمر am start -W مهلة الانتظار في أول إقلاع للمحاكي البطيء، ثم ظهرت الواجهة وأكدتها اختبارات الجهاز. أخفقت محاولة فحص المظهر الأولى بسبب قراءة اللون السابق قبل إعادة الرسم. أُعيد الاختبار بانتظار اللون المطلوب ونجح التشغيلان. لم نحتسب انتهاء المهلة دليلًا على النجاح.

## Known Issues

- نسخة Debug موقعة للتجربة. لم يُختبر النشر في المتجر.
- ستة تنبيهات توفر تحديثات لأدوات البناء والمكتبات. قواعد dataExtractionRules تعمل من Android 12، مع تعطيل allowBackup للإصدارات الأقدم.
- لم يتم ربط محركات الذكاء الاصطناعي والصوت والصلاحيات، وفق حدود المرحلة الأولى.

## Modified Files

- `.gitignore`
- `PROJECT_STATE.md`
- `README.md`
- `app/build.gradle.kts`
- `app/src/androidTest/java/com/aziz/ai/FoundationChecks.kt`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/aziz/ai/MainActivity.kt`
- `app/src/main/java/com/aziz/ai/core/Design.kt`
- `app/src/main/java/com/aziz/ai/data/LocalSettings.kt`
- `app/src/main/java/com/aziz/ai/domain/Conversation.kt`
- `app/src/main/java/com/aziz/ai/domain/Preferences.kt`
- `app/src/main/java/com/aziz/ai/navigation/Page.kt`
- `app/src/main/java/com/aziz/ai/permissions/README.md`
- `app/src/main/java/com/aziz/ai/presentation/App.kt`
- `app/src/main/java/com/aziz/ai/presentation/MainViewModel.kt`
- `app/src/main/java/com/aziz/ai/presentation/Orb.kt`
- `app/src/main/java/com/aziz/ai/security/README.md`
- `app/src/main/java/com/aziz/ai/services/README.md`
- `app/src/main/java/com/aziz/ai/utils/Locale.kt`
- `app/src/main/res/drawable/logo.xml`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values/theme.xml`
- `app/src/main/res/values-en/strings.xml`
- `app/src/main/res/xml/backup_rules.xml`
- `app/src/test/java/com/aziz/ai/ConversationTest.kt`
- `build.gradle.kts`
- `gradle/wrapper/gradle-wrapper.jar`
- `gradle/wrapper/gradle-wrapper.properties`
- `gradle.properties`
- `gradlew`
- `gradlew.bat`
- `reports/TEST-com.aziz.ai.ConversationTest.xml`
- `reports/apk.txt`
- `reports/device.txt`
- `reports/gradle.txt`
- `reports/home-en.png`
- `reports/home.png`
- `reports/initial-attempt.txt`
- `reports/install.txt`
- `reports/lint.txt`
- `reports/restored.txt`
- `reports/runner-build.txt`
- `reports/sync.txt`
- `settings.gradle.kts`
