package com.aziz.ai

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo as Node

class FoundationChecks : Instrumentation() {

    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        start()
    }

    private fun report(message: String) {
        sendStatus(0, Bundle().apply { putString("check", message) })
    }

    private fun find(node: Node, text: String): Node? {
        if (text == "#answer" && node.text?.toString()?.startsWith("Groq · ") == true) return node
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

    override fun onStart() {
        try {
            startActivitySync(Intent(targetContext, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            await("النظام الأساسي جاهز")
            val args = Bundle().apply {
                putCharSequence(Node.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "ما عاصمة اليابان؟")
            }
            check(await("#input").performAction(Node.ACTION_SET_TEXT, args))
            await("ما عاصمة اليابان؟")
            click("إرسال")
            report("Request submitted")
            val answer = await("#answer").text.toString()
            check("طوكيو" in answer && "<think>" !in answer)
            report(answer)
            SystemClock.sleep(10000)
            finish(Activity.RESULT_OK, Bundle().apply { putString("result", "PASS") })
        } catch (e: Throwable) {
            finish(Activity.RESULT_CANCELED, Bundle().apply { putString("error", e.stackTraceToString()) })
        }
    }
}
