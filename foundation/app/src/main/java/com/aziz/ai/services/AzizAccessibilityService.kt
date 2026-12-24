package com.aziz.ai.services

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class AzizAccessibilityService : AccessibilityService() {
    override fun onCreate() {
        super.onCreate()
        AccessibilityServiceBridge.attach(this, false)
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        AccessibilityServiceBridge.attach(this, true)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event != null) AccessibilityServiceBridge.accept(this, event)
    }

    // No speech or feedback to cancel. Interrupt does not imply disconnection.
    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        AccessibilityServiceBridge.detach(this)
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        AccessibilityServiceBridge.detach(this)
        super.onDestroy()
    }
}
