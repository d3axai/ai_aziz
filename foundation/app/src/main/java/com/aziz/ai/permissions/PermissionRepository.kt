package com.aziz.ai.permissions

import com.aziz.ai.services.Link
import kotlinx.coroutines.flow.StateFlow

interface PermissionRepository {
    val connection: StateFlow<Link>
    suspend fun read(timedOut: Boolean): PermissionSnapshot
    fun requested(type: PermissionType)
    fun diagnose(origin: android.view.View): Long
    fun stop(): Boolean
}
