package com.aziz.ai.permissions

enum class PermissionState {
    NOT_REQUESTED, GRANTED, DENIED, DISABLED, CONNECTING, CONNECTED, DISCONNECTED,
    RESTRICTED, NOT_SUPPORTED, SESSION_REQUIRED, ERROR
}

data class AccessFacts(
    val registered: Boolean, val enabled: Boolean, val connected: Boolean,
    val gestures: Boolean, val windowContent: Boolean, val generation: Long
) {
    fun passes(event: Boolean) = registered && enabled && connected && event && gestures && windowContent
}

data class PermissionSnapshot(
    val states: Map<PermissionType, PermissionState>,
    val access: AccessFacts
)

fun accessState(registered: Boolean, enabled: Boolean, live: Boolean, restricted: Boolean,
                disconnected: Boolean): PermissionState = when {
    restricted -> PermissionState.RESTRICTED
    !registered -> PermissionState.NOT_SUPPORTED
    !enabled -> PermissionState.DISABLED
    live -> PermissionState.CONNECTED
    disconnected -> PermissionState.DISCONNECTED
    else -> PermissionState.CONNECTING
}
