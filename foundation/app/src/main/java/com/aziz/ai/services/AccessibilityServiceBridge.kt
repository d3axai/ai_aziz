package com.aziz.ai.services

import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import java.lang.ref.WeakReference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.aziz.ai.services.AccessibilityConnectionState.*

/** Main-thread lifecycle and diagnostic handshake. No view or event objects retained. */
object AccessibilityServiceBridge {
    private var active = WeakReference<AzizAccessibilityService>(null)
    private val mutable = MutableStateFlow(Link())
    val link = mutable.asStateFlow()
    private var sequence = 0L
    private var pending = 0L

    internal fun attach(service: AzizAccessibilityService, connected: Boolean) {
        active = WeakReference(service)
        pending = 0
        mutable.value = Link(if (connected) CONNECTED else CONNECTING, mutable.value.generation + 1)
    }

    internal fun detach(service: AzizAccessibilityService) {
        if (active.get() !== service) return
        active.clear()
        pending = 0
        mutable.value = Link(DISCONNECTED, mutable.value.generation + 1)
    }

    fun live(): Boolean = mutable.value.state == CONNECTED &&
        runCatching { active.get()?.serviceInfo != null }.getOrDefault(false)

    fun diagnosticReady(context: android.content.Context): Boolean =
        live() && !(context.getSystemService(android.app.KeyguardManager::class.java)?.isKeyguardLocked ?: true)

    fun disable(): Boolean {
        val service = active.get() ?: return false
        return runCatching { service.disableSelf() }.isSuccess
    }

    private fun marker(id: Long) = "com.aziz.ai.ConnectionProbe$id"

    @Suppress("DEPRECATION")
    fun probe(manager: AccessibilityManager, app: String, origin: android.view.View): Long {
        check(live() && manager.isEnabled)
        val id = ++sequence
        pending = id
        val event = AccessibilityEvent.obtain(AccessibilityEvent.TYPE_VIEW_CLICKED).apply {
            setSource(origin)
            packageName = app
            className = marker(id)
        }
        manager.sendAccessibilityEvent(event)
        return id
    }

    internal fun accept(service: AzizAccessibilityService, event: AccessibilityEvent) {
        if (pending == 0L || active.get() !== service ||
            event.eventType != AccessibilityEvent.TYPE_VIEW_CLICKED ||
            event.packageName?.toString() != service.packageName ||
            event.className?.toString() != marker(pending)) return
        mutable.value = mutable.value.copy(acknowledged = pending)
        pending = 0
    }
}
