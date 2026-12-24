package com.aziz.ai.presentation.permissions

import android.Manifest
import android.content.Intent
import androidx.core.net.toUri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource as tr
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aziz.ai.R
import com.aziz.ai.core.Glyph
import com.aziz.ai.permissions.*
import com.aziz.ai.permissions.PermissionState.*
import com.aziz.ai.permissions.PermissionType.*
import com.aziz.ai.control.ExecutionState

private val palette @Composable get() = MaterialTheme.colorScheme

private fun PermissionState.label() = when (this) {
    NOT_REQUESTED -> R.string.not_requested
    GRANTED -> R.string.granted
    DENIED -> R.string.denied
    DISABLED -> R.string.off
    CONNECTING -> R.string.connecting
    CONNECTED -> R.string.connected
    DISCONNECTED -> R.string.disconnected
    RESTRICTED -> R.string.restricted
    NOT_SUPPORTED -> R.string.unsupported
    SESSION_REQUIRED -> R.string.session
    ERROR -> R.string.unreadable
}

private fun PermissionState.headline() = when (this) {
    CONNECTED -> R.string.engine_on
    CONNECTING -> R.string.engine_wait
    DISCONNECTED -> R.string.engine_lost
    RESTRICTED -> R.string.engine_restricted
    DISABLED -> R.string.engine_off
    else -> label()
}

@Composable
fun PermissionsScreen(model: PermissionViewModel) {
    val ui by model.state.collectAsStateWithLifecycle()
    val controlState by model.controlState().collectAsStateWithLifecycle()
    var controlResult by remember { mutableStateOf<Boolean?>(null) }
    val context = LocalContext.current
    val origin = androidx.compose.ui.platform.LocalView.current
    val uri = ("package:" + context.packageName).toUri()
    val details = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri)
    val settings = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        model.refresh()
    }
    val runtime = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        model.refresh()
    }
    fun launch(intent: Intent) {
        try {
            settings.launch(intent)
        } catch (_: RuntimeException) {
            model.error()
            if (intent != details) runCatching { settings.launch(details) }
        }
    }
    fun prompt(type: PermissionType, permission: String) {
        runCatching {
            model.requested(type)
            runtime.launch(permission)
        }.onFailure { model.error() }
    }
    LifecycleResumeEffect(model) {
        model.refresh()
        onPauseOrDispose { }
    }
    val data = ui.snapshot
    if (data == null) {
        CircularProgressIndicator()
        return
    }
    val access = data.states.getValue(ACCESS)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(shape = RoundedCornerShape(22.dp), color = palette.primary.copy(.09f)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(tr(access.headline()), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = palette.primary)
                Hint(R.string.access_off_help)
                Button({ model.test(origin) }, Modifier.fillMaxWidth(), enabled = !ui.testing) {
                    Text(tr(if (ui.testing) R.string.testing else R.string.probe))
                }
                OutlinedButton(model::refresh, Modifier.fillMaxWidth()) { Text(tr(R.string.refresh_permissions)) }
                if (ui.event != null && !ui.testing) Report(data.access, ui.event!!)
            }
        }
        Surface(shape = RoundedCornerShape(20.dp), color = palette.surface) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr(R.string.control_engine), fontWeight = FontWeight.Bold, color = palette.primary)
                Text(tr(controlState.label()), color = if (controlState == ExecutionState.READY) palette.primary else palette.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button({ controlResult = model.testControlConnection() }, Modifier.weight(1f)) {
                        Text(tr(R.string.test_control_connection))
                    }
                    OutlinedButton({ model.stopControl(); controlResult = false }, Modifier.weight(1f)) {
                        Text(tr(R.string.stop_control_engine))
                    }
                }
                controlResult?.let { result ->
                    Text(tr(if (result) R.string.control_test_pass else R.string.control_test_fail),
                        color = if (result) palette.primary else palette.error)
                }
            }
        }
        Entry(R.string.permissions, R.string.access_label, R.string.access_info, access) {
            Action(R.string.open_access) { launch(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
            if (access == CONNECTED) {
                OutlinedButton(model::stop, Modifier.fillMaxWidth()) { Text(tr(R.string.stop_access)) }
            }
            if (Build.VERSION.SDK_INT >= 33 && !data.access.enabled) {
                Hint(R.string.blocked_help)
                Action(R.string.open_app) { launch(details) }
            }
        }
        val mic = data.states.getValue(MICROPHONE)
        Entry(R.string.mic, R.string.microphone_label, R.string.microphone_info, mic) {
            if (mic == NOT_REQUESTED || mic == DENIED) Action(R.string.request) {
                prompt(MICROPHONE, Manifest.permission.RECORD_AUDIO)
            }
            if (mic != NOT_REQUESTED && mic != NOT_SUPPORTED) Action(R.string.open_app) { launch(details) }
        }
        Entry(R.string.overlay_label, R.string.overlay_label, R.string.overlay_info, data.states.getValue(OVERLAY)) {
            Action(R.string.open_settings) { launch(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, uri)) }
        }
        val notifications = data.states.getValue(NOTIFICATIONS)
        Entry(R.string.notify_label, R.string.notify_label, R.string.notify_info, notifications) {
            if (Build.VERSION.SDK_INT >= 33 && (notifications == NOT_REQUESTED || notifications == DENIED)) {
                Action(R.string.request) { prompt(NOTIFICATIONS, Manifest.permission.POST_NOTIFICATIONS) }
            }
            Action(R.string.open_settings) {
                launch(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
            }
        }
        Entry(R.string.capture_label, R.string.capture_label, R.string.capture_info, data.states.getValue(CAPTURE)) {}
    }
    if (ui.error) AlertDialog(onDismissRequest = model::dismiss, text = { Text(tr(R.string.action_failed)) },
        confirmButton = { TextButton(model::dismiss) { Text(tr(R.string.close)) } })
}

private fun ExecutionState.label() = when (this) {
    ExecutionState.DISCONNECTED -> R.string.control_disconnected
    ExecutionState.CONNECTING -> R.string.control_connecting
    ExecutionState.READY -> R.string.control_ready
    ExecutionState.STOPPED -> R.string.control_stopped
    ExecutionState.ERROR -> R.string.control_error
}

@Composable
private fun Hint(id: Int) {
    Text(tr(id), color = palette.onSurfaceVariant, fontSize = 14.sp, lineHeight = 21.sp)
}

@Composable
private fun Action(id: Int, onClick: () -> Unit) {
    TextButton(onClick, Modifier.fillMaxWidth()) { Text(tr(id)) }
}

@Composable
private fun Entry(icon: Int, title: Int, detail: Int, state: PermissionState, buttons: @Composable () -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Glyph(icon, Modifier.size(42.dp).background(palette.secondary.copy(.14f), CircleShape)
                    .padding(10.dp), palette.primary)
                Column {
                    Text(tr(title), fontWeight = FontWeight.Bold)
                    Text(tr(state.label()), color = if (state in listOf(ERROR, RESTRICTED, DENIED))
                        palette.error else palette.primary, fontSize = 13.sp)
                }
            }
            Hint(detail)
            if (state == RESTRICTED) Hint(R.string.restriction)
            buttons()
        }
    }
}

@Composable
private fun Report(facts: AccessFacts, event: Boolean) {
    Text(tr(R.string.probe_title), color = palette.onBackground, fontWeight = FontWeight.Bold)
    val yes = tr(R.string.yes)
    val no = tr(R.string.no)
    val available = tr(R.string.available)
    val unavailable = tr(R.string.unavailable)
    val pass = facts.passes(event)
    listOf(
        R.string.registered to if (facts.registered) yes else no,
        R.string.enabled to if (facts.enabled) yes else no,
        R.string.bound to if (facts.connected) yes else no,
        R.string.received to if (event) yes else no,
        R.string.gestures to if (facts.gestures) available else unavailable,
        R.string.windows to if (facts.windowContent) available else unavailable,
        R.string.android_version to Build.VERSION.RELEASE,
        R.string.api_level to Build.VERSION.SDK_INT.toString(),
        R.string.result to if (pass) "PASS" else "FAIL"
    ).forEach { (label, value) ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(tr(label), Modifier.weight(1f), fontSize = 14.sp, color = palette.onBackground)
            Text(value, color = if (value == "FAIL") palette.error else palette.primary, fontSize = 14.sp)
        }
    }
    Hint(R.string.probe_note)
}
