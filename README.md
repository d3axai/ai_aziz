<div align="center">

# AZIZ AI

**مساعد شخصي قيد التطوير لأجهزة Android**

Kotlin · Jetpack Compose · Material 3 · Android 10+ · العربية والإنجليزية

[التنزيل](#downloads) · [صور الاختبارات](#tests) · [التشغيل](#start) · [المصدر](#source)

</div>

يضم المستودع تطبيقين يمكن تثبيتهما معًا. يتيح الأول فحص صلاحيات Android واتصال خدمة تسهيل الاستخدام محليًا. ويرسل الثاني سؤالًا نصيًا إلى Groq عبر حاسوب موثوق. لا يستطيع النموذج استخدام خدمة الوصول أو تنفيذ أوامر على الهاتف.

<a id="downloads"></a>
## اختر النسخة المناسبة

| | مركز الصلاحيات | المحادثة عبر Groq |
|---|---|---|
| تنزيل APK | [الإصدار المحلي 0.2.0](https://github.com/d3axai/ai_aziz/raw/refs/heads/main/apk/AZIZ-AI-v0.2.0.apk) | [الإصدار 0.1.2-groq](https://github.com/d3axai/ai_aziz/raw/refs/heads/main/apk/AZIZ-AI-Groq-USB.apk) |
| الحزمة | `com.aziz.ai` | `com.aziz.ai.groq` |
| المتطلبات | هاتف Android 10 أو أحدث | هاتف Android 10 أو أحدث مع حاسوب وUSB وحساب Groq |
| المحادثة | عرض النص محليًا | رد فعلي من `qwen/qwen3.6-27b` على الرسالة الحالية |
| الخصوصية | يعمل دون إنترنت | يرسل الوسيط الرسالة إلى Groq عبر HTTPS. يبقى المفتاح على الحاسوب |

النسختان موقّعتان بمفتاح تطوير Debug. [تحقّق من بصمات SHA-256](apk/SHA256SUMS.txt) قبل التثبيت. احتفظ بنسخة من بياناتك قبل استبدال تثبيت يحمل توقيعًا مختلفًا.

<a id="tests"></a>
## صور الاختبارات الفعلية

| الواجهة الرئيسية | مركز الصلاحيات | الخدمة في إعدادات Android |
|:---:|:---:|:---:|
| ![الرئيسية على Android 13](foundation/reports/phase02/api33-home.png) | ![الأذونات اختيارية](foundation/reports/phase02/permissions.png) | ![ظهور AZIZ AI قبل التفعيل](foundation/reports/phase02/android-settings.png) |

| اتصال الخدمة | وصول الحدث التشخيصي | إيقاف الخدمة |
|:---:|:---:|:---:|
| ![حالة الاتصال](foundation/reports/phase02/connected.png) | ![نجاح الاختبار](foundation/reports/phase02/probe.png) | ![اكتشاف قطع الاتصال](foundation/reports/phase02/stopped.png) |

في اختبار Android 10 فعّل المختبِر الخدمة يدويًا من إعدادات النظام. وصلت إشارة نقر من واجهة AZIZ AI نفسها. بعد طلب الإيقاف، ظهرت نتيجة **FAIL** المتوقعة لانقطاع الاتصال. لم تُنفّذ إيماءات أو قراءة لمحتوى النوافذ.

- **Android 10** — [نتائج اختبارات المرحلة الثانية الستة عشر وحدودها](foundation/TEST_REPORT.md) و[السجلات والصور](foundation/reports/phase02).
- **Android 13** — فحص إضافي للإشعارات يشمل [الطلب](foundation/reports/phase02/api33-request.png) و[الرفض](foundation/reports/phase02/api33-denied.png) و[القبول](foundation/reports/phase02/api33-granted.png).
- **Groq** — [سجل اختبار المحادثة](connected/PROJECT_STATE.md) و[لقطة الرد على رسالة مختصرة](connected/reports/groq-manual.png).

### اختبار المحادثة بالعربية على Android 10

أدخل اختبار الواجهة سؤال «ما عاصمة اليابان؟» وضغط زر الإرسال. تلقّى الوسيط رد Groq وعرض التطبيق «عاصمة اليابان هي طوكيو». انتهى الاختبار بنتيجة **PASS**. تظهر علامات Markdown كنص عادي في هذا الإصدار.

<p align="center"><img src="connected/reports/groq-chat.png" width="300" alt="رد Groq بالعربية في تطبيق AZIZ AI"></p>

[سجل اختبار الواجهة](connected/reports/device.txt) · [سجل الوسيط](connected/reports/relay.txt) · [صورة بالحجم الكامل](connected/reports/groq-chat.png)

<a id="start"></a>
## التشغيل

### مركز الصلاحيات

افتح «الصلاحيات» واختر ما تريد اختباره. لتشخيص الخدمة، افتح إعدادات تسهيل الاستخدام وراجع موافقة Android، ثم عد واضغط «اختبار اتصال محرك الوصول». يمكنك إيقاف الخدمة من التطبيق. لا يبدأ التطبيق التسجيل الصوتي أو التقاط الشاشة. تتطلب مشاركة الشاشة موافقة مستقلة لكل جلسة مستقبلية.

### المحادثة عبر USB

ثبّت نسخة Groq، وجهّز Python 3.10 أو أحدث وAndroid Platform Tools على حاسوب موثوق. عيّن متغير البيئة `GROQ_API_KEY` على الحاسوب فقط. وصّل جهازًا واحدًا، وفعّل تصحيح USB، ووافق على اتصال الحاسوب.

```sh
adb devices
python3 connected/bridge/relay.py
```

اترك الوسيط يعمل وأرسل رسالة من التطبيق. قد تُحتسب الطلبات على حسابك. أوقف الوسيط باستخدام Ctrl+C وعطّل تصحيح USB بعد الانتهاء. [تعليمات الاتصال والاختبار](connected/README.md)

<a id="source"></a>
## المصدر والبناء

افتح أحد المشروعين في Android Studio. يستخدم كلاهما MVVM وDataStore لحفظ اللغة والمظهر. يتطلب البناء JDK 21 وAndroid SDK 37 وBuild Tools 36.0.0.

```sh
cd foundation  # or connected
./gradlew assembleDebug testDebugUnitTest lintDebug
```

- [المشروع المحلي وتعليمات البناء](foundation/README.md) · [حالة المرحلة الثانية](foundation/PROJECT_STATE.md) · [تغييرات Manifest](foundation/MANIFEST_CHANGES.md)
- [مصدر نسخة Groq](connected) · [الوسيط](connected/bridge/relay.py) · [الاختبار على Android](connected/app/src/androidTest)
- [تاريخ المرحلة الأولى](foundation/reports/phase01.md)

### TASK 03.2 · قناة محرك التحكم

أضيفت قناة داخلية آمنة بين خدمة الوصول ومحرك التحكم في فرع `feature/phase-03-device-control`. تعرض شاشة الصلاحيات بطاقة «محرك التحكم» وحالة الاتصال، وتتحقق من قفل الهاتف. لا تنفذ هذه المهمة أي إيماءة أو كتابة أو فتح تطبيق، ولا تربط Groq. راجع [واجهة القناة](foundation/CONTROL_ENGINE_API.md) و[تقرير الاختبارات](foundation/reports/phase03/TEST_REPORT_03_2.md). تعذر اختبار الخدمة يدويًا لأن محاكي Android 10 في بيئة التنفيذ يحتاج KVM غير المتاح.
