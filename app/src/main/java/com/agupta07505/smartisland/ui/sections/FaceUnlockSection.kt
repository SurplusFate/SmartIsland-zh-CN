/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui.sections
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.agupta07505.smartisland.R
import com.agupta07505.smartisland.data.SmartIslandSettings
import com.agupta07505.smartisland.data.SmartIslandSettingsRepository
import com.agupta07505.smartisland.ui.glass.Card
import com.agupta07505.smartisland.util.FaceUnlockLog
import com.agupta07505.smartisland.util.FaceUnlockLogEvent
import com.agupta07505.smartisland.util.FaceUnlockMode
import com.agupta07505.smartisland.util.ShizukuManager
import com.agupta07505.smartisland.util.UnlockType
import com.agupta07505.smartisland.util.UnlockTypeTracker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.app.KeyguardManager
import android.content.Context
import androidx.compose.material3.Surface
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment

@Composable
fun FaceUnlockSection(
    settings: SmartIslandSettings,
    repository: SmartIslandSettingsRepository
) {
    val context = LocalContext.current
    val fuMsgNoPerm = stringResource(R.string.faceid_error_shizuku_unavailable)
    val fuMsgNoShell = stringResource(R.string.faceid_state_recording)
    val fuShellCmd = stringResource(R.string.faceid_logcat_command)
    val fuLogMsg = stringResource(R.string.faceid_capture_file_name)
    val scope = rememberCoroutineScope()
    var capturing by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var captureText by remember { mutableStateOf<String?>(null) }
    val mode = FaceUnlockMode.fromId(settings.faceUnlockMode)
    val lastUnlock by UnlockTypeTracker.last.collectAsState()
    // Whether the phone is locked right now. The lock screen is the only reliable source for this.
    val keyguard = remember(context) {
        context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
    }
    var lockedNow by remember { mutableStateOf(keyguard?.isKeyguardLocked == true) }
    // Poll the lock state: it changes without the screen telling us.
    LaunchedEffect(Unit) {
        while (true) {
            lockedNow = keyguard?.isKeyguardLocked == true
            delay(1000)
        }
    }
    val shizukuReady = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        shizukuReady.value = runCatching { ShizukuManager.isInstalled(context) && ShizukuManager.hasPermission() }.getOrDefault(false)
    }

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(stringResource(R.string.faceid_capture_mime_type))
    ) { uri: Uri? ->
        val text = captureText
        if (uri == null || text == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray(Charsets.UTF_8)) } != null
                }.getOrDefault(false)
            }
            Toast.makeText(context, if (ok) context.getString(R.string.faceid_status_capture_saved) else context.getString(R.string.faceid_status_save_failed), Toast.LENGTH_LONG).show()
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.faceid_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.faceid_note_unlock_trigger_intro) +
                    stringResource(R.string.faceid_note_shizuku_requirement),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // Is the phone locked right now? Without this the user cannot tell whether the island
            // is showing an unlock that happened or one it missed.
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (lockedNow) MaterialTheme.colorScheme.errorContainer
                            else MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = stringResource(
                            if (lockedNow) R.string.faceid_state_locked else R.string.faceid_state_unlocked
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (lockedNow) MaterialTheme.colorScheme.onErrorContainer
                                else MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                // Can the island tell an unlock happened at all? Face-only mode reads the system's
                // unlock log, which needs Shizuku; without it the island never sees an unlock.
                if (mode == FaceUnlockMode.FaceOnly && !shizukuReady.value) {
                    Text(
                        text = stringResource(R.string.faceid_error_no_detection_source),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Text(
                text = lastUnlock?.let {
                    stringResource(R.string.faceid_note_last_unlock, stringResource(it.type.labelRes)) +
                        " " + java.text.DateFormat.getTimeInstance().format(java.util.Date(it.atMillis))
                } ?: stringResource(R.string.faceid_note_last_unlock_none),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = mode == FaceUnlockMode.FaceOnly,
                    onClick = { scope.launch { repository.setFaceUnlockMode(FaceUnlockMode.FaceOnly.id) } },
                    label = { Text(stringResource(R.string.faceid_trigger_face_unlock_only)) }
                )
                FilterChip(
                    selected = mode == FaceUnlockMode.Any,
                    onClick = { scope.launch { repository.setFaceUnlockMode(FaceUnlockMode.Any.id) } },
                    label = { Text(stringResource(R.string.faceid_trigger_any_unlock)) }
                )
            }
            Text(
                text = stringResource(R.string.faceid_action_capture_log),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.faceid_step_lock_and_unlock) +
                    stringResource(R.string.faceid_step_app_unlock) +
                    stringResource(R.string.faceid_step_stop_and_send),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!capturing) {
                    Button(
                        enabled = !busy,
                        onClick = {
                            if (!ShizukuManager.hasPermission()) {
                                status = fuMsgNoPerm
                                return@Button
                            }
                            busy = true
                            scope.launch {
                                val result = ShizukuManager.runShellForOutput(
                                    "log -t ${FaceUnlockLog.CAPTURE_TAG} ${FaceUnlockLog.CAPTURE_MARKER_TEXT}"
                                )
                                busy = false
                                if (result.isSuccess) {
                                    capturing = true
                                    captureText = null
                                    status = fuMsgNoShell
                                } else {
                                    status = "Could not start: ${result.exceptionOrNull()?.localizedMessage ?: "shell error"}"
                                }
                            }
                        }
                    ) { Text(stringResource(R.string.faceid_action_start)) }
                } else {
                    Button(
                        enabled = !busy,
                        onClick = {
                            busy = true
                            scope.launch {
                                val result = ShizukuManager.runShellForOutput(fuShellCmd)
                                busy = false
                                capturing = false
                                val dump = result.getOrNull()
                                if (dump == null) {
                                    status = "Could not read the log: ${result.exceptionOrNull()?.localizedMessage ?: "shell error"}"
                                    return@launch
                                }
                                val lines = FaceUnlockLog.extractCapture(dump)
                                val found = FaceUnlockLog.summarize(lines)
                                val unlocks = FaceUnlockLog.summarizeUnlocks(lines)
                                val unlockSummary = UnlockType.entries.joinToString(" ") {
                                    "${it.name.lowercase()}=${unlocks[it] ?: 0}"
                                }
                                captureText = buildString {
                                    appendLine(fuLogMsg)
                                    appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
                                    appendLine("Build: ${Build.DISPLAY}")
                                    appendLine(
                                        "Detected: start=${found[FaceUnlockLogEvent.Start] ?: 0} " +
                                            "success=${found[FaceUnlockLogEvent.Success] ?: 0} " +
                                            "failure=${found[FaceUnlockLogEvent.Failure] ?: 0} " +
                                            "ended=${found[FaceUnlockLogEvent.End] ?: 0}"
                                    )
                                    appendLine("Unlock types: $unlockSummary")
                                    appendLine("Lines: ${lines.size} (lines the detector recognised end with <<< what it found)")
                                    appendLine()
                                    lines.forEach { line ->
                                        val note = FaceUnlockLog.annotation(line)
                                        appendLine(if (note == null) line else "$line   <<< $note")
                                    }
                                }
                                status = "Captured ${lines.size} lines. Face: " +
                                    "start ${found[FaceUnlockLogEvent.Start] ?: 0}, success ${found[FaceUnlockLogEvent.Success] ?: 0}, " +
                                    "failure ${found[FaceUnlockLogEvent.Failure] ?: 0}, ended ${found[FaceUnlockLogEvent.End] ?: 0}. " +
                                    "Unlocks: $unlockSummary."
                            }
                        }
                    ) { Text(stringResource(R.string.faceid_action_stop)) }
                }
                OutlinedButton(
                    enabled = captureText != null && !capturing,
                    onClick = { saveLauncher.launch("smartisland_face_unlock_capture.txt") }
                ) { Text(stringResource(R.string.faceid_action_save_capture)) }
            }
            status?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
internal fun FaceStyleChips(selected: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = selected == "square_tick",
            onClick = { onSelect("square_tick") },
            label = { Text(stringResource(R.string.faceid_mode_expanded)) }
        )
        FilterChip(
            selected = selected != "cutout" && selected != "square_tick",
            onClick = { onSelect("square") },
            label = { Text(stringResource(R.string.faceid_mode_mix)) }
        )
        FilterChip(
            selected = selected == "cutout",
            onClick = { onSelect("cutout") },
            label = { Text(stringResource(R.string.faceid_mode_cutout)) }
        )
    }
}
