package com.aziz.ai.control

enum class ActionStatus {
    PENDING, VALIDATING, RUNNING, SUCCESS, FAILED, TIMEOUT, CANCELLED,
    BLOCKED, UNVERIFIED, SERVICE_DISCONNECTED, PERMISSION_REQUIRED, UNSUPPORTED
}

data class ActionResult(
    val actionId: String,
    val status: ActionStatus,
    val verified: Boolean = false,
    val verificationMethod: String? = null,
    val durationMs: Long = 0,
    val errorCode: String? = null,
)
