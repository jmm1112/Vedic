package com.vedic.app.feature.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vedic.app.core.ai.AiProviderKind
import com.vedic.app.core.ai.AiProviderProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AiQuickProviderAndModelSheet(
    uiState: AiChatUiState,
    onDismiss: () -> Unit,
    onSelectProvider: (String) -> Unit,
    onSelectModel: (String) -> Unit,
    onFetchModels: (
        kind: AiProviderKind,
        displayName: String,
        baseUrl: String,
        typedApiKey: String?,
        existingProviderId: String?,
    ) -> Unit,
    onSaveApiKeyAndModel: (provider: AiProviderProfile, apiKey: String, modelId: String) -> Unit,
    onOpenFullSettings: () -> Unit,
) {
    val active = uiState.activeProvider
    var apiKeyDraft by remember(active?.id) { mutableStateOf("") }
    var modelDraft by remember(active?.id, active?.defaultModel, active?.isApiKeyVerified) {
        mutableStateOf(active?.visibleActiveModelOrNull().orEmpty())
    }
    var showKeyPlaintext by remember { mutableStateOf(false) }
    var showModelDropdown by remember { mutableStateOf(false) }
    var modelSearch by remember(active?.id) { mutableStateOf("") }

    LaunchedEffect(uiState.connectionCheckResult) {
        if (uiState.connectionCheckResult?.success == true && apiKeyDraft.isNotBlank()) {
            apiKeyDraft = ""
        }
    }

    LaunchedEffect(active?.id, active?.hasApiKeyConfigured, active?.isApiKeyVerified) {
        val current = active ?: return@LaunchedEffect
        if (shouldAutoDiscoverProviderModels(current, uiState)) {
            onFetchModels(
                current.kind,
                current.displayName,
                current.baseUrl,
                null,
                current.id,
            )
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Provider & Active Model",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Powers Vedic AI Chat and native Reader study explanations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onOpenFullSettings) {
                    Icon(Icons.Outlined.Tune, contentDescription = "Open full AI settings")
                }
            }

            // Provider quick switcher strip (includes NVIDIA AI (NIM), Gemini, OpenAI, Groq, Claude, Ollama, LiteRT-LM)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(uiState.providers, key = { it.id }) { profile ->
                    FilterChip(
                        selected = profile.id == active?.id,
                        onClick = { onSelectProvider(profile.id) },
                        leadingIcon = {
                            Icon(
                                imageVector = when {
                                    profile.kind == AiProviderKind.LITERT_LM -> Icons.Outlined.Memory
                                    profile.isLocal -> Icons.Outlined.Dns
                                    else -> Icons.Outlined.Cloud
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = {
                            val badge = when {
                                profile.isLocal -> ""
                                profile.isFreeKeylessCloud -> " · Free"
                                profile.isApiKeyVerified -> " ✓"
                                profile.hasApiKeyConfigured -> " •"
                                else -> ""
                            }
                            Text(profile.displayName + badge)
                        },
                        modifier = Modifier.testTag("ai_sheet_provider_${profile.id}"),
                    )
                }
            }

            if (active != null && active.kind != AiProviderKind.LITERT_LM) {
                val modelUnlocked = active.isModelReadyForDisplay && apiKeyDraft.isBlank()
                if (active.requiresAuthKey) {
                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = { apiKeyDraft = it },
                        label = {
                            Text(
                                when {
                                    active.hasApiKeyConfigured && active.isApiKeyVerified ->
                                        "${active.displayName} API Key (verified · enter to replace)"
                                    active.hasApiKeyConfigured ->
                                        "${active.displayName} API Key (saved · verify below)"
                                    else ->
                                        "Enter ${active.displayName} API Key"
                                },
                            )
                        },
                        placeholder = {
                            Text(
                                when (active.kind) {
                                    AiProviderKind.NVIDIA -> "nvapi-..."
                                    AiProviderKind.OPENAI_COMPATIBLE -> "sk-..."
                                    AiProviderKind.ANTHROPIC -> "sk-ant-..."
                                    AiProviderKind.GEMINI -> "AIza..."
                                    else -> "API key"
                                },
                            )
                        },
                        visualTransformation = if (showKeyPlaintext) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showKeyPlaintext = !showKeyPlaintext }) {
                                Icon(
                                    imageVector = if (showKeyPlaintext) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (showKeyPlaintext) "Hide API key" else "Show API key",
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_sheet_api_key_input"),
                    )
                } else if (active.isFreeKeylessCloud) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Free Keyless Cloud AI · Ready immediately with zero API key setup. Configure an optional token in Settings → Vedic AI for higher quotas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }

                // Fetch live active models against the API key
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = {
                            onFetchModels(
                                active.kind,
                                active.displayName,
                                active.baseUrl,
                                apiKeyDraft.takeIf { it.isNotBlank() },
                                active.id,
                            )
                        },
                        enabled = !uiState.isFetchingModels,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_sheet_fetch_models_button"),
                    ) {
                        if (uiState.isFetchingModels) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Fetching Models…")
                        } else {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (active.requiresAuthKey && (!active.isApiKeyVerified || apiKeyDraft.isNotBlank())) {
                                    "Verify Key & Fetch Models"
                                } else {
                                    "Fetch Active Models"
                                },
                            )
                        }
                    }

                    if (apiKeyDraft.isNotBlank() || (modelUnlocked && modelDraft != active.defaultModel)) {
                        Button(
                            onClick = {
                                onSaveApiKeyAndModel(
                                    active,
                                    apiKeyDraft,
                                    if (modelUnlocked) modelDraft else "",
                                )
                                apiKeyDraft = ""
                            },
                            modifier = Modifier.testTag("ai_sheet_save_button"),
                        ) {
                            Text("Save")
                        }
                    }
                }

                uiState.connectionCheckResult?.let { res ->
                    Text(
                        text = res.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (res.success) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    )
                }

                // Model Selector Dropdown View (gated until API key is verified for cloud providers)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Active Model",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (modelUnlocked && uiState.discoveredModels.isNotEmpty()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            ) {
                                Text(
                                    text = "${uiState.discoveredModels.size} active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = modelUnlocked) {
                                    showModelDropdown = !showModelDropdown
                                }
                                .testTag("ai_sheet_model_dropdown"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (modelUnlocked) {
                                        modelDraft.ifBlank { active.defaultModel }
                                    } else {
                                        "Enter & verify API key to load active model"
                                    },
                                    style = if (modelUnlocked) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (modelUnlocked) FontWeight.Medium else FontWeight.Normal,
                                    color = if (modelUnlocked) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = "Choose model",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (modelUnlocked && uiState.discoveredModels.size in 1..10) {
                            DropdownMenu(
                                expanded = showModelDropdown,
                                onDismissRequest = { showModelDropdown = false },
                            ) {
                                uiState.discoveredModels.forEach { modelId ->
                                    val selected = modelDraft == modelId
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = modelId,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            )
                                        },
                                        trailingIcon = if (selected) {
                                            { Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                                        } else {
                                            null
                                        },
                                        onClick = {
                                            modelDraft = modelId
                                            showModelDropdown = false
                                            onSelectModel(modelId)
                                        },
                                    )
                                }
                            }
                        }
                    }

                    // Inline searchable list when provider returns many active models (e.g., NVIDIA NIM / OpenAI / Gemini)
                    if (modelUnlocked && showModelDropdown && uiState.discoveredModels.size > 10) {
                        val filtered = remember(uiState.discoveredModels, modelSearch) {
                            val q = modelSearch.trim()
                            if (q.isEmpty()) uiState.discoveredModels else uiState.discoveredModels.filter { it.contains(q, ignoreCase = true) }
                        }
                        OutlinedTextField(
                            value = modelSearch,
                            onValueChange = { modelSearch = it },
                            placeholder = { Text("Filter ${uiState.discoveredModels.size} models…") },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(filtered, key = { it }) { modelId ->
                                val selected = modelDraft == modelId
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            modelDraft = modelId
                                            showModelDropdown = false
                                            onSelectModel(modelId)
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = modelId,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = "Selected model",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (active?.kind == AiProviderKind.LITERT_LM) {
                Text(
                    text = if (uiState.localModels.any { it.isReady }) {
                        "On-device LiteRT-LM ready (${uiState.localModels.first { it.isReady }.displayName})."
                    } else {
                        "No .litertlm model imported yet. Open Full AI Settings to import an on-device model."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenFullSettings,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("All AI Settings & Local Models")
                }
                Button(onClick = onDismiss) {
                    Text("Done")
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun shouldAutoDiscoverProviderModels(
    provider: AiProviderProfile,
    uiState: AiChatUiState,
): Boolean {
    if (provider.kind == AiProviderKind.LITERT_LM) return false
    if (uiState.discoveredModels.isNotEmpty() || uiState.isFetchingModels) return false
    val networkAllowed = provider.isLocal || !uiState.localOnlyAiMode
    val authReady = !provider.requiresAuthKey || provider.hasApiKeyConfigured
    return networkAllowed && authReady
}
