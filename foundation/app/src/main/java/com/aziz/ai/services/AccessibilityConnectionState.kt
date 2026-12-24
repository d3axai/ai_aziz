package com.aziz.ai.services

enum class AccessibilityConnectionState { DISABLED, CONNECTING, CONNECTED, DISCONNECTED }

data class Link(
    val state: AccessibilityConnectionState = AccessibilityConnectionState.DISABLED,
    val generation: Long = 0,
    val acknowledged: Long = 0
)
