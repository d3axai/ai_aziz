# AZIZ AI · Groq USB

نسخة اختبار 0.1.2-groq للحوار النصي عبر وسيط محلي. تحمل معرّف com.aziz.ai.groq لتعمل بجوار التطبيق المحلي 0.2.0. لا تستخدم خدمة الوصول أو صلاحياته ولا تتصل بالشبكة من الهاتف مباشرةً.

## التشغيل

1. ثبّت AZIZ-AI-Groq-USB.apk على جهاز Android 10 أو أحدث.
2. جهّز على حاسوب موثوق Python 3.10 أو أحدث وAndroid Platform Tools مع adb ضمن PATH. لا تحتاج مكتبات Python خارجية.
3. وفّر GROQ_API_KEY في بيئة عملية Python على الحاسوب. مفتاح بيئة التطوير السحابية لا يُنزّل مع الملفات. لا تضع المفتاح في ملفات التطبيق أو المستودع.
4. وصّل جهازًا واحدًا بكابل USB وفعّل تصحيح USB ووافق على الحاسوب الموثوق. افتح التطبيق وشغّل الأوامر التالية من مجلد المشروع.

```sh
adb devices
python3 bridge/relay.py
```

أبقِ الوسيط مفتوحًا أثناء الاستخدام. أرسل سؤالك من التطبيق وانتظر الرد. أوقفه باستخدام Ctrl+C وعطّل تصحيح USB بعد الاستخدام. أبقِ الوقت مضبوطًا على الهاتف والحاسوب. يتطلب الاتصال نسخة Debug لدعم adb run-as.

## الخصوصية

تمر الرسالة الحالية فقط عبر ملفات مؤقتة ضمن cache الخاص بالتطبيق إلى الحاسوب، ثم إلى Groq عبر HTTPS باستخدام qwen/qwen3.6-27b. لا يرسل الوسيط سجل المحادثة ولا يفتح منفذًا عامًا. قد تبقى ملفات مؤقتة إذا قُطعت العملية. مهلة الانتظار دقيقتان. تُحتسب الطلبات على حساب Groq.

## البناء واختبار الاتصال

استخدم JDK 21 وAndroid SDK 37 وBuild Tools 36.0.0. يختبر الأمر الأخير إرسال سؤال حقيقي من واجهة التطبيق، ويتطلب وسيطًا يعمل ومفتاحًا صالحًا وإعداد اللغة العربية.

```sh
./gradlew assembleDebug assembleDebugAndroidTest testDebugUnitTest lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w com.aziz.ai.groq.test/com.aziz.ai.FoundationChecks
```
