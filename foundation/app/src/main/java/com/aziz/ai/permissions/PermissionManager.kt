package com.aziz.ai.permissions

import androidx.core.content.edit
import android.Manifest.permission.*
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import com.aziz.ai.permissions.PermissionState.*
import com.aziz.ai.permissions.PermissionType.*
import com.aziz.ai.services.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PermissionManager(context: Context) : PermissionRepository {
    internal val appContext = context.applicationContext
    private val app = appContext
    private val manager = requireNotNull(app.getSystemService(AccessibilityManager::class.java))
    private val component = ComponentName(app, AzizAccessibilityService::class.java)
    private val history by lazy { app.getSharedPreferences("requests", Context.MODE_PRIVATE) }
    override val connection = AccessibilityServiceBridge.link

    override fun requested(type: PermissionType) {
        history.edit { putBoolean(type.name, true) }
    }

    private fun runtime(type: PermissionType, permission: String): PermissionState = when {
        app.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED -> GRANTED
        app.packageManager.isPermissionRevokedByPolicy(permission, app.packageName) -> RESTRICTED
        history.getBoolean(type.name, false) -> DENIED
        else -> NOT_REQUESTED
    }

    private fun notifications(): PermissionState {
        if (Build.VERSION.SDK_INT >= 33) {
            val grant = runtime(NOTIFICATIONS, POST_NOTIFICATIONS)
            if (grant != GRANTED) return grant
        }
        return if (app.getSystemService(NotificationManager::class.java)?.areNotificationsEnabled() == true)
            GRANTED else DISABLED
    }

    private fun matches(info: AccessibilityServiceInfo) =
        ComponentName.unflattenFromString(info.id) == component

    private fun accessibility(timedOut: Boolean, live: Boolean): Pair<AccessFacts, PermissionState> {
        val link = connection.value
        val info = manager.installedAccessibilityServiceList.firstOrNull(::matches)
        val bound = manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any(::matches)
        // Some releases only return already bound services. Read the user's toggle separately.
        val selected = runCatching {
            Settings.Secure.getString(app.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
                ?.split(':')?.any { ComponentName.unflattenFromString(it) == component }
        }.getOrNull()
        val enabled = selected ?: bound
        val flags = info?.capabilities ?: 0
        val facts = AccessFacts(info != null, enabled, enabled && bound && live,
            flags and AccessibilityServiceInfo.CAPABILITY_CAN_PERFORM_GESTURES != 0,
            flags and AccessibilityServiceInfo.CAPABILITY_CAN_RETRIEVE_WINDOW_CONTENT != 0,
            link.generation)
        return facts to accessState(facts.registered, enabled, facts.connected, false,
            timedOut || link.state == AccessibilityConnectionState.DISCONNECTED)
    }

    override suspend fun read(timedOut: Boolean): PermissionSnapshot {
        val live = AccessibilityServiceBridge.live()
        return withContext(Dispatchers.IO) {
            val (facts, state) = runCatching { accessibility(timedOut, live) }.getOrElse {
                AccessFacts(false, false, false, false, false, connection.value.generation) to
                    if (it is SecurityException) RESTRICTED else ERROR
            }
            PermissionSnapshot(mapOf(
                ACCESS to state,
                MICROPHONE to checked {
                    if (!app.packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)) NOT_SUPPORTED
                    else runtime(MICROPHONE, RECORD_AUDIO)
                },
                NOTIFICATIONS to checked { notifications() },
                OVERLAY to checked { if (Settings.canDrawOverlays(app)) GRANTED else DISABLED },
                CAPTURE to SESSION_REQUIRED
            ), facts)
        }
    }

    private fun checked(block: () -> PermissionState) = try {
        block()
    } catch (_: SecurityException) {
        RESTRICTED
    } catch (_: RuntimeException) {
        ERROR
    }

    override fun diagnose(origin: android.view.View) = AccessibilityServiceBridge.probe(manager, app.packageName, origin)
    override fun stop() = AccessibilityServiceBridge.disable()
}
