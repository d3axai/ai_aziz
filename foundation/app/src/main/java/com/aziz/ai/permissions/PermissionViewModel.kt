package com.aziz.ai.permissions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aziz.ai.permissions.PermissionState.*
import com.aziz.ai.permissions.PermissionType.ACCESS
import com.aziz.ai.control.DeviceControlEngine
import com.aziz.ai.control.ExecutionState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class PermissionUi(
    val snapshot: PermissionSnapshot? = null,
    val testing: Boolean = false,
    val event: Boolean? = null,
    val error: Boolean = false
)

class PermissionViewModel(private val repository: PermissionRepository) : ViewModel() {
    private val control = DeviceControlEngine((repository as PermissionManager).appContext)
    private val current = MutableStateFlow(PermissionUi())
    val state = current.asStateFlow()
    private var refreshJob: Job? = null

    init {
        viewModelScope.launch {
            repository.connection.map { it.generation }.distinctUntilChanged().collect { refresh() }
        }
    }

    fun refresh() {
        control.refresh()
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val first = repository.read(false)
            applySnapshot(first)
            if (first.states[ACCESS] == CONNECTING) {
                delay(5000)
                applySnapshot(repository.read(true))
            }
        }
    }

    fun controlState(): StateFlow<ExecutionState> = control.state
    fun testControlConnection(): Boolean = control.diagnose()
    fun stopControl() = control.stop()

    override fun onCleared() {
        control.close()
        super.onCleared()
    }

    private fun applySnapshot(next: PermissionSnapshot) {
        current.update {
            val changed = it.snapshot?.access != next.access
            it.copy(snapshot = next, event = if (changed && it.event != null) false else it.event)
        }
    }

    fun requested(type: PermissionType) = repository.requested(type)
    fun error() = current.update { it.copy(error = true) }
    fun dismiss() = current.update { it.copy(error = false) }

    fun stop() {
        if (!repository.stop()) error()
        refresh()
    }

    fun test(origin: android.view.View) {
        if (current.value.testing) return
        current.update { it.copy(testing = true, event = null) }
        viewModelScope.launch {
            val before = repository.read(false)
            val id = if (before.states[ACCESS] == CONNECTED)
                runCatching { repository.diagnose(origin) }.getOrNull() else null
            val received = id != null && withTimeoutOrNull(6000) {
                repository.connection.first {
                    it.acknowledged == id || it.generation != before.access.generation
                }.acknowledged == id
            } == true
            val after = repository.read(true)
            current.update {
                it.copy(snapshot = after, testing = false,
                    event = received && before.access == after.access && after.states[ACCESS] == CONNECTED)
            }
        }
    }
}
