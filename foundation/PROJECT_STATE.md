# AZIZ AI · Android

- Current Phase: 03.2
- Project Version: 0.2.0
- Version Code: 3
- Package: com.aziz.ai
- Minimum SDK: 29
- Target SDK: 37
- Permission Engine Status: Implemented
- Accessibility Connection Status: Verified on API 29 and disabled after the test
- Next Phase: Awaiting User Approval

## TASK 03.2 Status

- Branch: `feature/phase-03-device-control`
- Last commit before task: `cf9192b`
- Control bridge: Implemented with `StateFlow`, weak service reference and lock checks.
- Engine state: `DISCONNECTED`, `CONNECTING`, `READY`, `STOPPED`, `ERROR`.
- Action execution: Intentionally disabled. Requests are rejected with structured results.
- Build: PASS using `assembleDebug`, `testDebugUnitTest` and `lintDebug`.
- Device connection: BLOCKED because the available Android 10 emulator requires KVM and cannot start in this environment.
- Manual service and UI screenshot tests: NOT_TESTED/BLOCKED.
- Report: `reports/phase03/TEST_REPORT_03_2.md`.
- New files: `control/DeviceControlEngine.kt`, `control/ExecutionState.kt`, `CONTROL_ENGINE_API.md`, `SECURITY_REPORT.md`, `MANIFEST_CHANGES_03_2.md`.
- Modified files: `services/AccessibilityServiceBridge.kt`, `permissions/PermissionManager.kt`, `permissions/PermissionViewModel.kt`, `presentation/permissions/PermissionsScreen.kt`, Arabic and English strings.

## Completed Features

- تحديث المشروع المحلي القائم مع إبقاء الهوية والشاشات الخمس واللغتين والمظهر وDataStore.
- مركز صلاحيات اختياري لربط خدمة تسهيل الاستخدام، وطلب الميكروفون والإشعارات، والتحقق من الظهور فوق التطبيقات، وشرح موافقة مشاركة الشاشة لكل جلسة.
- تقرير حي يميّز بين التسجيل والتفعيل والاتصال وإقرار حدث تشخيصي جديد. يتوفر زر الإيقاف عند الاتصال.
- لا محرك ذكاء اصطناعي، ولا اتصال بالإنترنت، ولا تنفيذ إيماءات، ولا قراءة نصوص النوافذ أو تسجيل وسائط.

## Verified Tests

نجح إنشاء APK وتثبيته بالتوقيع السابق. نجحت اختبارات الوحدة السبعة ومرحلتا Instrumentation على Android 10، بما فيهما إعادة تشغيل العملية. أكدت التجربة اليدوية على محاكي API 29 وصول حدث من التطبيق بعد الموافقة الرسمية واكتشاف إيقاف الخدمة. راجع [تقرير الاختبارات](TEST_REPORT.md) والملفات في reports/phase02.

على Android 13 API 33 نجح تثبيت الحزمة وفتح الواجهة واختبار رفض الإشعارات وقبولها والتحقق من حالتها في النظام. النتيجة المجمّعة للاختبارات المطلوبة 16/16 ضمن النطاق المفصل في تقرير الاختبارات.

## Failed Tests

لا إخفاقات متبقية في الاختبارات المنفذة على Android 10. صحّحنا انهيار شاشة الأذونات وأعدنا إرسال الحدث مع عنصر واجهة مصدره التطبيق. احتُفظ بأدلة المحاولتين الأوليين ونتائج الإعادة.

## Untested Features

لم يُجر اختبار على هاتف فعلي أو على واجهات الشركات المصنّعة أو إعادة تشغيل هاتف حقيقي. لم تُختبر سياسات إدارة الأجهزة أو كل أشكال الإعدادات المقيّدة. لا يشمل الاختبار تنفيذ إيماءات أو قراءة نوافذ أو تسجيلًا صوتيًا أو تصويرًا.

## Known Issues

- إصدار Debug للتجربة. تتطابق شهادة الحزمة مع 0.1.0 ونسخة USB 0.1.1. تشغيل التحديث يستبدل نسخة USB بالتطبيق المحلي. يظل مشروع USB منفصلًا.
- تحذيرات Lint السبعة موثقة في تقرير الفحص. قد يفتح Android قائمة تطبيقات بدل تفاصيل التطبيق مباشرةً. إذا لم تتوفر الصفحة تعرض الواجهة تنبيهًا وتحاول فتح معلومات التطبيق.
- لا تسمح واجهات Android العامة بتحديد كل أسباب منع التفعيل على كل الأجهزة. يظهر شرح مشروط على API 33 فأحدث، ولا يُستنتج وجود قيد من مصدر التثبيت وحده.

- تعثرت واجهة نظام محاكي API 33 أثناء الإقلاع الأول، وظهر «غير مدعوم» مؤقتًا للخدمة. بعد تحديث الحالة عرضت البطاقة «غير مفعّل». لم يُعد اختبار الاتصال الكامل على هذا المحاكي.

## Architecture Decisions

- يحافظ التطبيق على MVVM. يتولى PermissionManager قراءة Android APIs وتنفيذ عقد PermissionRepository. يعرض PermissionViewModel حالة StateFlow، وتستخدم واجهة Compose عقود Activity Result عند الطلب فقط.
- يُحفظ تاريخ طلب الإذن فقط للتفريق بين الرفض وعدم الطلب. تعتمد حالات المنح على Android. لا تُحفظ الجاهزية بعد موت العملية. لا يوجد مستقبل للإقلاع.
- يستخدم الجسر مرجعًا ضعيفًا للخدمة وجيل اتصال ورقم طلب. ترتبط النتيجة باستلام حدث TYPE_VIEW_CLICKED المخصص لحزمة التطبيق عبر النظام. لا يقرأ المعالج نص الأحداث أو العقد.
- أذونات التعديل في [MANIFEST_CHANGES.md](MANIFEST_CHANGES.md). يفعّل المستخدم الخدمة من الإعدادات الرسمية ويستطيع إيقافها باستخدام disableSelf.

## Phase 01 History

النسخة 0.1.0 اجتازت اختبارات المرحلة الأولى العشرة على API 29. أُبقي [سجل المرحلة الأولى](reports/phase01.md) كاملًا مع [تعليمات البناء الأصلية](reports/phase01-build.md) وتقاريرها ولقطاتها في reports. تخص قيود ذلك الإصدار تاريخ المرحلة الأولى.
## Modified Files

- `PROJECT_STATE.md`
- `README.md`
- `app/build.gradle.kts`
- `app/src/androidTest/java/com/aziz/ai/FoundationChecks.kt`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/aziz/ai/MainActivity.kt`
- `app/src/main/java/com/aziz/ai/core/Design.kt`
- `app/src/main/java/com/aziz/ai/permissions/README.md`
- `app/src/main/java/com/aziz/ai/presentation/App.kt`
- `app/src/main/java/com/aziz/ai/services/README.md`
- `app/src/main/res/values-en/strings.xml`
- `app/src/main/res/values/strings.xml`

### New Files

- `FILES.md`
- `MANIFEST_CHANGES.md`
- `TEST_REPORT.md`
- `app/src/main/java/com/aziz/ai/permissions/PermissionManager.kt`
- `app/src/main/java/com/aziz/ai/permissions/PermissionRepository.kt`
- `app/src/main/java/com/aziz/ai/permissions/PermissionState.kt`
- `app/src/main/java/com/aziz/ai/permissions/PermissionType.kt`
- `app/src/main/java/com/aziz/ai/permissions/PermissionViewModel.kt`
- `app/src/main/java/com/aziz/ai/presentation/permissions/PermissionsScreen.kt`
- `app/src/main/java/com/aziz/ai/services/AccessibilityConnectionState.kt`
- `app/src/main/java/com/aziz/ai/services/AccessibilityServiceBridge.kt`
- `app/src/main/java/com/aziz/ai/services/AzizAccessibilityService.kt`
- `app/src/main/res/xml/accessibility_service_config.xml`
- `app/src/test/java/com/aziz/ai/PermissionsTest.kt`
- `reports/phase01-build.md`
- `reports/phase01.md`
- `reports/phase02/TEST-com.aziz.ai.ConversationTest.xml`
- `reports/phase02/TEST-com.aziz.ai.PermissionsTest.xml`
- `reports/phase02/android-enabled.png`
- `reports/phase02/android-settings.png`
- `reports/phase02/api33-before.txt`
- `reports/phase02/api33-denied.png`
- `reports/phase02/api33-denied.txt`
- `reports/phase02/api33-granted.png`
- `reports/phase02/api33-granted.txt`
- `reports/phase02/api33-home.png`
- `reports/phase02/api33-install.txt`
- `reports/phase02/api33-not-requested.png`
- `reports/phase02/api33-refreshed.png`
- `reports/phase02/api33-request.png`
- `reports/phase02/connected.png`
- `reports/phase02/consent.png`
- `reports/phase02/disabled.png`
- `reports/phase02/enabled.png`
- `reports/phase02/gradle.txt`
- `reports/phase02/initial-crash.txt`
- `reports/phase02/initial-probe.png`
- `reports/phase02/install-final.txt`
- `reports/phase02/install.txt`
- `reports/phase02/instrumentation.txt`
- `reports/phase02/lint-results-debug.txt`
- `reports/phase02/mic-denied.png`
- `reports/phase02/mic-dialog.png`
- `reports/phase02/mic-granted.png`
- `reports/phase02/notifications-disabled.png`
- `reports/phase02/notifications-off.png`
- `reports/phase02/notifications-system.png`
- `reports/phase02/overlay-enabled.png`
- `reports/phase02/overlay-granted.png`
- `reports/phase02/overlay-revoked.png`
- `reports/phase02/overlay-system.png`
- `reports/phase02/package.txt`
- `reports/phase02/permissions.png`
- `reports/phase02/privacy.txt`
- `reports/phase02/probe.png`
- `reports/phase02/session.png`
- `reports/phase02/stopped.png`
- `reports/phase02/system-bound.txt`
- `reports/phase02/system-stopped.txt`
- `reports/phase02/upgrade.txt`
