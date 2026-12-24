package com.aziz.ai.control

/** Internal protocol only. It is not exposed through an intent, JSON or network endpoint. */
sealed interface DeviceAction {
    data class Tap(val x: Int, val y: Int) : DeviceAction
    data class LongPress(val x: Int, val y: Int, val durationMs: Long) : DeviceAction
    data class Swipe(val startX: Int, val startY: Int, val endX: Int, val endY: Int, val durationMs: Long) : DeviceAction
    data class Scroll(val direction: Direction) : DeviceAction
    data class TypeText(val text: String) : DeviceAction
    data class OpenApp(val packageName: String) : DeviceAction
    data object Back : DeviceAction
    data object Home : DeviceAction
    data object Recents : DeviceAction
    data class Wait(val durationMs: Long) : DeviceAction
    data class SetVolume(val levelPercent: Int) : DeviceAction
    data object Stop : DeviceAction
}

enum class Direction { UP, DOWN, LEFT, RIGHT }

data class ActionRequest(val actionId: String, val action: DeviceAction, val timeoutMs: Long)
