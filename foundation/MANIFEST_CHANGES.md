# Manifest · 0.2.0

| Android permission | الاستخدام |
|---|---|
| android.permission.RECORD_AUDIO | طلب اختياري من بطاقة الميكروفون. لا يوجد تسجيل |
| android.permission.SYSTEM_ALERT_WINDOW | فتح صفحة السماح والتحقق من الحالة. لا يرسم التطبيق نافذة عائمة |
| android.permission.POST_NOTIFICATIONS | طلب اختياري بدءًا من API 33. لا توجد خدمة لقراءة الإشعارات |

تتطلب الخدمة المصدّرة `com.aziz.ai.services.AzizAccessibilityService` إذن الربط `android.permission.BIND_ACCESSIBILITY_SERVICE` من الجهة التي تربطها. هذا قيد على الارتباط من النظام، وليس طلب صلاحية من المستخدم في uses-permission. عُرّف الميكروفون عتادًا اختياريًا. تقتصر الأحداث على TYPE_VIEW_CLICKED من com.aziz.ai فقط، والإمكانات المعلنة هي canRetrieveWindowContent وcanPerformGestures مع flagReportViewIds وflagRetrieveInteractiveWindows. لم تُضف صلاحيات إنترنت أو جهات اتصال أو تخزين أو رسائل أو تسجيل شاشة.
