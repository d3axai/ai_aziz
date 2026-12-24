package com.aziz.ai.control

import android.app.KeyguardManager
import android.content.Context
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import com.aziz.ai.services.AccessibilityServiceBridge
import com.aziz.ai.services.AccessibilityConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Internal bridge only. No external intent, JSON, network or action execution is accepted. */
class DeviceControlEngine(context: Context) {
    private val app = context.applicationContext
    private val keyguard = app.getSystemService(KeyguardManager::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutable = MutableStateFlow(ExecutionState.DISCONNECTED)
    val state: StateFlow<ExecutionState> = mutable.asStateFlow()
    private var stoppedByUser = false
    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_SCREEN_OFF || intent.action == Intent.ACTION_USER_PRESENT) refresh()
        }
    }

    init {
        app.registerReceiver(screenReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        })
        scope.launch {
            AccessibilityServiceBridge.link.collect { refresh() }
        }
        refresh()
    }

    fun refresh() {
        mutable.value = when {
            stoppedByUser -> ExecutionState.STOPPED
            AccessibilityServiceBridge.link.value.state == AccessibilityConnectionState.DISCONNECTED ->
                ExecutionState.DISCONNECTED
            AccessibilityServiceBridge.link.value.state == AccessibilityConnectionState.CONNECTING ->
                ExecutionState.CONNECTING
            keyguard?.isKeyguardLocked == true -> ExecutionState.STOPPED
            AccessibilityServiceBridge.live() -> ExecutionState.READY
            else -> ExecutionState.DISCONNECTED
        }
    }

    fun diagnose(): Boolean {
        stoppedByUser = false
        refresh()
        return AccessibilityServiceBridge.diagnosticReady(app)
    }

    /** Phase 03.2 deliberately exposes no executor. Every action is rejected safely. */
    fun submit(request: ActionRequest): ActionResult {
        refresh()
        val current = state.value
        return when (current) {
            ExecutionState.STOPPED -> ActionResult(
                request.actionId,
                ActionStatus.BLOCKED,
                errorCode = if (keyguard?.isKeyguardLocked == true) "DEVICE_LOCKED" else "ENGINE_STOPPED"
            )
            ExecutionState.READY -> ActionResult(request.actionId, ActionStatus.UNSUPPORTED, errorCode = "EXECUTION_NOT_ENABLED_PHASE_03_2")
            else -> ActionResult(request.actionId, ActionStatus.SERVICE_DISCONNECTED, errorCode = "ACCESSIBILITY_UNAVAILABLE")
        }
    }

    fun stop() {
        stoppedByUser = true
        mutable.value = ExecutionState.STOPPED
    }

    fun close() {
        runCatching { app.unregisterReceiver(screenReceiver) }
        scope.coroutineContext[ kotlinx.coroutines.Job ]?.cancel()
    }
}
