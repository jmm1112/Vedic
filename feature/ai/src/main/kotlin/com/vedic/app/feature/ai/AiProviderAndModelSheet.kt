package com.vedic.app.feature.ai

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vedic.app.core.ai.AiProviderKind
import com.vedic.app.core.ai.AiProviderProfile
import com.vedic.app.core.ai.LiteRtBackendPreference
import com.vedic.app.core.ai.LocalAiModelInfo
import java.io.InputStream

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiProviderAndModelSheet(
    uiState: AiChatUiState,
    onDismiss: () -> Unit,
    onSelectProvider: (String) -> Unit,
    onSaveProviderProfile: (
        providerId: String?,
        kind: AiProviderKind,
        displayName: String,
        baseUrl: String,
        defaultModel: String,
        apiKey: String?,
        activate: Boolean,
    ) -> Unit,
    onTestProvider: (AiProviderProfile) -> Unit,
    onRemoveApiKey: (String) -> Unit,
    onImportLiteRtModel: (
        displayName: String,
        fileName: String,
        inputStream: InputStream,
        backend: LiteRtBackendPreference,
        minRamGb: Int,
    ) -> Unit,
    onUpdateLocalModelBackend: (LocalAiModelInfo, LiteRtBackendPreference) -> Unit,
    onDeleteLocalModel: (LocalAiModelInfo) -> Unit,
    onToggleLocalOnlyMode: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val active = uiState.activeProvider

    var editKind by remember(active?.id) { mutableStateOf(active?.kind ?: AiProviderKind.OLLAMA) }
    var editName by remember(active?.id) { mutableStateOf(active?.displayName ?: "") }
    var editBaseUrl by remember(active?.id) { mutableStateOf(active?.baseUrl ?: "") }
    var editModel by remember(active?.id) { mutableStateOf(active?.defaultModel ?: "") }
    var newApiKey by remember { mutableStateOf("") }
    var preferredBackend by remember { mutableStateOf(LiteRtBackendPreference.CPU) }

    val modelPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            } ?: "vedic_local.litertlm"
            val stream = context.contentResolver.openInputStream(uri)
            if (stream != null) {
                onImportLiteRtModel(
                    fileName.substringBeforeLast('.'),
                    fileName,
                    stream,
                    preferredBackend,
                    4,
                )
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "sheet_header") {
                Text(
                    text = "AI Providers, API Keys & LiteRT-LM",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            item(key = "local_only_switch") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text("Local-Only AI Mode", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Strictly blocks external Cloud AI calls; allows on-device LiteRT-LM & localhost/LAN Ollama only",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = uiState.localOnlyAiMode, onCheckedChange = onToggleLocalOnlyMode)
                    }
                }
            }

            item(key = "provider_chips") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Configured Providers", style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        uiState.providers.forEach { p ->
                            FilterChip(
                                selected = p.isActive,
                                onClick = { onSelectProvider(p.id) },
                                leadingIcon = if (p.hasApiKeyConfigured) {
                                    { Icon(Icons.Outlined.CheckCircle, contentDescription = null) }
                                } else {
                                    null
                                },
                                label = { Text(p.displayName) },
                            )
                        }
                    }
                }
            }

            if (active != null && active.kind != AiProviderKind.LITERT_LM) {
                item(key = "edit_provider") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("Configure ${active.displayName}", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = editBaseUrl,
                                onValueChange = { editBaseUrl = it },
                                label = { Text("Base URL (${if (active.isLocal) "HTTP/HTTPS" else "HTTPS required"})") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = editModel,
                                onValueChange = { editModel = it },
                                label = { Text("Model ID") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (active.kind.requiresApiKey) {
                                OutlinedTextField(
                                    value = newApiKey,
                                    onValueChange = { newApiKey = it },
                                    label = {
                                        Text(
                                            if (active.hasApiKeyConfigured) {
                                                "Update API Key (Tink encrypted; leave blank to keep current)"
                                            } else {
                                                "Paste API Key (Hardware Tink Encrypted)"
                                            },
                                        )
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = {
                                        onSaveProviderProfile(
                                            active.id,
                                            editKind,
                                            editName.ifBlank { active.displayName },
                                            editBaseUrl,
                                            editModel,
                                            newApiKey.takeIf { it.isNotBlank() },
                                            true,
                                        )
                                        newApiKey = ""
                                    },
                                ) { Text("Save Profile") }

                                OutlinedButton(onClick = { onTestProvider(active) }) {
                                    Text("Test & List Models")
                                }

                                if (active.kind.requiresApiKey && active.hasApiKeyConfigured) {
                                    TextButton(onClick = { onRemoveApiKey(active.id) }) {
                                        Text("Clear Key")
                                    }
                                }
                            }
                            uiState.connectionCheckResult?.let { res ->
                                Text(
                                    text = res.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (res.success) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                )
                                if (res.discoveredModels.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        res.discoveredModels.take(8).forEach { model ->
                                            FilterChip(
                                                selected = editModel == model,
                                                onClick = { editModel = model },
                                                label = { Text(model) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "litert_lm_section") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Memory, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "On-Device LiteRT-LM Models (.litertlm)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    uiState.deviceCapability?.let { cap ->
                        Text(
                            text = cap.summary,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LiteRtBackendPreference.entries.forEach { pref ->
                            FilterChip(
                                selected = preferredBackend == pref,
                                onClick = { preferredBackend = pref },
                                label = { Text("${pref.name} Backend") },
                            )
                        }
                    }
                    Button(
                        onClick = { modelPickerLauncher.launch(arrayOf("*/*")) },
                    ) {
                        Icon(Icons.Outlined.UploadFile, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Import .litertlm Model File")
                    }

                    uiState.localModels.forEach { model ->
                        val ramWarning = (uiState.deviceCapability?.totalRamGb ?: 8.0) < model.minRamGb
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(model.displayName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${model.preferredBackend} · ${model.sizeBytes / (1024 * 1024)} MB · SHA ${model.sha256.take(10)}…",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (ramWarning) {
                                        Text(
                                            text = "Warning: recommends >= ${model.minRamGb} GB RAM",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        TextButton(
                                            onClick = {
                                                val next = if (model.preferredBackend == LiteRtBackendPreference.CPU) {
                                                    LiteRtBackendPreference.GPU
                                                } else {
                                                    LiteRtBackendPreference.CPU
                                                }
                                                onUpdateLocalModelBackend(model, next)
                                            },
                                        ) { Text("Switch to ${if (model.preferredBackend == LiteRtBackendPreference.CPU) "GPU" else "CPU"}") }
                                    }
                                }
                                IconButton(onClick = { onDeleteLocalModel(model) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete local model")
                                }
                            }
                        }
                    }

                    Text(
                        text = "Recommended Open Weights (LiteRT Community):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    uiState.recommendedLiteRtModels.forEach { rec ->
                        Text(
                            text = "• ${rec.displayName} — ${rec.approxSizeLabel}, >=${rec.minRamGb} GB RAM (${rec.sourceHint})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
