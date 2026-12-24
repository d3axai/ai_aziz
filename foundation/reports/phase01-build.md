# AZIZ AI · 0.1.0

تطبيق Android أصلي للمرحلة الأولى. معرّف الحزمة `com.aziz.ai`. يدعم Android 10 أو أحدث. العربية والمظهر الداكن هما الإعدادان الافتراضيان.

## البناء

استخدم JDK 21 وAndroid SDK Platform 37 وBuild Tools 36.0.0 وPlatform Tools. اضبط `JAVA_HOME` و`ANDROID_HOME` وأضف platform-tools إلى PATH. ثبّت الحزم من SDK Manager واقبل اتفاقياتها. يتطلب البناء الأول اتصالًا لتنزيل Gradle والتبعيات من المستودعات الرسمية. يمكن فتح مجلد المشروع في Android Studio المتوافق مع Android Gradle Plugin 9.1.1.

```sh
chmod +x gradlew
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug
```

في Windows استخدم gradlew.bat. يوجد ملف التثبيت في `app/build/outputs/apk/debug/app-debug.apk` وتقرير الفحص في `app/build/reports/lint-results-debug.html`.

## التثبيت والتشغيل

يمكن فتح APK المرفق على الهاتف والسماح لمصدر الملف بالتثبيت عند الحاجة. للتثبيت عبر USB، فعّل تصحيح USB واختر جهازًا واحدًا ثم نفّذ الأوامر التالية.

```sh
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.aziz.ai/.MainActivity
```

هذه نسخة تطوير موقعة بمفتاح Debug. قد يستخدم البناء على جهاز آخر مفتاحًا مختلفًا، وعندها يرفض Android التحديث المباشر. لم يُضمّن مفتاح خاص في المشروع.

## اختبار الواجهة

استخدم محاكيًا مفتوح القفل بتثبيت جديد وإعدادات افتراضية. الحزمة التالية خاصة بالاختبار ولا تدخل في APK التطبيق. يتحقق التشغيل الأول من الشاشة العربية والأزرار والتنقل ويُغيّر اللغة والمظهر. يتحقق الثاني من بقائهما بعد إيقاف العملية. ابحث عن نتيجة PASS في كل تشغيل.

```sh
./gradlew assembleDebugAndroidTest
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w com.aziz.ai.test/com.aziz.ai.FoundationChecks
adb shell am force-stop com.aziz.ai
adb shell am instrument -w -e restore true com.aziz.ai.test/com.aziz.ai.FoundationChecks
```

## حدود المرحلة

الأوامر نصوص محلية فقط. يعرض التطبيق آخر 100 رسالة في ذاكرة العملية. لا يوجد اتصال بمحرك ذكاء اصطناعي أو تسجيل صوت أو حفظ للمحادثات على القرص. تُخزّن تفضيلات اللغة والمظهر محليًا باستخدام DataStore. لا توجد خدمات أو صلاحيات مطلوبة.
