package com.aziz.ai

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo as Node

/** Run on a fresh emulator, then repeat with -e restore true after force-stop. */
class FoundationChecks : Instrumentation() {
    private var restore = false

    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        restore = arguments?.getString("restore") == "true"
        start()
    }

    private fun report(message: String) {
        sendStatus(0, Bundle().apply { putString("check", message) })
    }

    private fun find(node: Node, text: String): Node? {
        if (node.text?.toString() == text || node.contentDescription?.toString() == text ||
            (text == "#input" && node.isEditable)) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            find(child, text)?.let { return it }
        }
        return null
    }

    private fun await(text: String): Node {
        val deadline = SystemClock.elapsedRealtime() + 90000
        do {
            uiAutomation.rootInActiveWindow?.let { root ->
                find(root, text)?.let { return it }
            }
            SystemClock.sleep(250)
        } while (SystemClock.elapsedRealtime() < deadline)
        error("Missing $text")
    }

    private fun click(text: String) {
        var node = await(text)
        while (!node.isClickable) node = node.parent ?: error("Cannot click $text")
        check(node.performAction(Node.ACTION_CLICK)) { "Click failed $text" }
        SystemClock.sleep(450)
    }

    private fun x(text: String): Int = Rect().also { await(text).getBoundsInScreen(it) }.centerX()

    private fun checkTheme(light: Boolean) {
        val deadline = SystemClock.elapsedRealtime() + 60000
        do {
            val image = uiAutomation.takeScreenshot()
            if (image != null) {
                val pixel = image.getPixel(image.width / 12, image.height / 6)
                image.recycle()
                if ((android.graphics.Color.red(pixel) > 180) == light) return
            }
            SystemClock.sleep(500)
        } while (SystemClock.elapsedRealtime() < deadline)
        error("Theme did not update")
    }

    override fun onStart() {
        try {
            startActivitySync(Intent(targetContext, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            if (restore) {
                await("Core system ready")
                check(x("Home") < x("Settings"))
                checkTheme(true)
                report("TEST-08 English, LTR and light theme restored")
                click("Permissions")
                await("Access engine disabled")
                report("On restart, system status remained disabled")
                click("Settings")
                await("Appearance")
                click("Dark")
                checkTheme(false)
                click("العربية")
                await("المظهر")
            } else {
                await("مرحبًا عبدالعزيز")
                await("النظام الأساسي جاهز")
                check(x("الرئيسية") > x("الإعدادات"))
                checkTheme(false)
                report("TEST-05 Arabic home, RTL and dark theme")
                click("الميكروفون")
                await("المحرك الصوتي غير مفعّل في هذا الإصدار.")
                report("Voice notice visible")
                click("المحادثة")
                await("لا توجد رسائل بعد")
                click("المهام")
                await("لا توجد مهام حاليًا")
                click("الصلاحيات")
                await("مركز الصلاحيات")
                await("محرك الوصول غير مفعّل")
                click("تحديث حالة الصلاحيات")
                click("اختبار اتصال محرك الوصول")
                await("FAIL")
                report("Permission center opened, disabled diagnostic failed as expected")
                click("الرئيسية")
                await("النظام الأساسي جاهز")
                val input = await("#input")
                val args = Bundle().apply {
                    putCharSequence(Node.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "اختبار محلي")
                }
                check(input.performAction(Node.ACTION_SET_TEXT, args))
                await("اختبار محلي")
                click("إرسال")
                await("لم يُربط محرك الذكاء الاصطناعي بعد. النصوص تظهر محليًا فقط.")
                check(!await("اختبار محلي").isEditable)
                report("TEST-09 Local message, engine notices and buttons")
                click("الإعدادات")
                await("المظهر")
                report("TEST-06 All five pages")
                click("English")
                await("Appearance")
                check(x("Home") < x("Settings"))
                click("Light")
                SystemClock.sleep(1500)
                checkTheme(true)
                report("TEST-07 English, LTR and light theme")
            }
            finish(Activity.RESULT_OK, Bundle().apply { putString("result", "PASS") })
        } catch (e: Throwable) {
            finish(Activity.RESULT_CANCELED, Bundle().apply { putString("error", e.stackTraceToString()) })
        }
    }
}
