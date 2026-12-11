package com.vedic.app.feature.settings

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.ai.AiProviderKind
import com.vedic.app.core.ai.AiProviderProfile
import com.vedic.app.core.ai.LiteRtBackendPreference
import com.vedic.app.core.ui.VedicSettingsDivider
import com.vedic.app.core.ui.VedicSettingsGroup
import com.vedic.app.core.ui.VedicSettingsSectionHeader
import com.vedic.app.core.ui.VedicSettingsSwitchRow
import com.vedic.app.core.ui.VedicSettingsTopAppBar
import com.vedic.app.core.ui.VedicSurfaceCard
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsAiRouteScreen(
    onBack: () -> Unit,
    onOpenAiWorkspace: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsAiViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val active = uiState.activeProvider
    var creatingCustomProvider by remember { mutableStateOf(false) }
    var showProviderPickerSheet by remember { mutableStateOf(false) }
    var showModelPickerSheet by remember { mutableStateOf(false) }
    var showModelDropdownMenu by remember { mutableStateOf(false) }
    var modelSearchQuery by remember { mutableStateOf("") }
    var showApiKeyPlaintext by remember { mutableStateOf(false) }
    var showOptionalKeyField by remember(active?.id, creatingCustomProvider) { mutableStateOf(false) }
    var preferredCustomKind by remember { mutableStateOf(AiProviderKind.OPENAI_COMPATIBLE) }
    var showEndpointField by remember(active?.id, creatingCustomProvider) {
        mutableStateOf(
            creatingCustomProvider ||
                active?.kind == AiProviderKind.OLLAMA ||
                active?.id?.startsWith("custom-") == true ||
                active?.id == "llamacpp-local",
        )
    }
    var editKind by remember(active?.id, creatingCustomProvider, preferredCustomKind) {
        mutableStateOf(if (creatingCustomProvider) preferredCustomKind else active?.kind ?: AiProviderKind.NVIDIA)
    }
    var editName by remember(active?.id, creatingCustomProvider, preferredCustomKind) {
        mutableStateOf(if (creatingCustomProvider) "" else active?.displayName.orEmpty())
    }
    var editBaseUrl by remember(active?.id, creatingCustomProvider, preferredCustomKind) {
        mutableStateOf(if (creatingCustomProvider) preferredCustomKind.defaultBaseUrl else active?.baseUrl.orEmpty())
    }
    var editModel by remember(active?.id, active?.defaultModel, active?.isApiKeyVerified, creatingCustomProvider, preferredCustomKind) {
        mutableStateOf(
            if (creatingCustomProvider) {
                if (preferredCustomKind.requiresApiKey) "" else preferredCustomKind.defaultModel
            } else {
                active?.visibleActiveModelOrNull().orEmpty()
            },
        )
    }
    var apiKeyInput by remember(active?.id, creatingCustomProvider) { mutableStateOf("") }
    var importBackend by remember { mutableStateOf(LiteRtBackendPreference.CPU) }
    var showClearChatsConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.connectionCheckResult) {
        if (!creatingCustomProvider && uiState.connectionCheckResult?.success == true && apiKeyInput.isNotBlank()) {
            apiKeyInput = ""
        }
    }

    // Auto-load active models for an already-configured provider when opening Settings -> Vedic AI
    LaunchedEffect(active?.id, active?.hasApiKeyConfigured, active?.isApiKeyVerified, uiState.localOnlyAiMode) {
        val current = active ?: return@LaunchedEffect
        if (!creatingCustomProvider && shouldAutoDiscoverSettingsModels(current, uiState)) {
            viewModel.fetchModelsForDraft(
                kind = current.kind,
                displayName = current.displayName,
                baseUrl = current.baseUrl,
                typedApiKey = null,
                existingProviderId = current.id,
            )
        }
    }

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
                viewModel.importLiteRtModel(
                    displayName = fileName.substringBeforeLast('.'),
                    fileName = fileName,
                    inputStream = stream,
                    backend = importBackend,
                    minRamGb = 4,
                )
            }
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            val readyLocalName = uiState.localModels.firstOrNull { it.isReady }?.displayName
            VedicSettingsTopAppBar(
                title = "Vedic AI",
                subtitle = if (uiState.localOnlyAiMode) {
                    "Local-Only offline mode"
                } else {
                    active?.headerStatusLabel(readyLocalName) ?: "Not configured"
                },
                onBack = onBack,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (uiState.isBusy || uiState.isFetchingModels) {
                item(key = "ai_busy_indicator") {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            uiState.statusBanner?.let { msg ->
                item(key = "ai_banner") {
                    StatusBannerCard(message = msg, onDismiss = viewModel::dismissBanner)
                }
            }

            item(key = "ai_privacy_header") {
                VedicSettingsSectionHeader("Privacy & Context Sharing")
            }

            item(key = "ai_privacy_group") {
                VedicSettingsGroup {
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.Lock,
                        title = "Local-Only Offline AI Mode",
                        subtitle = "Block all outbound remote LLM calls; allow only local servers or on-device LiteRT-LM",
                        checked = uiState.localOnlyAiMode,
                        onCheckedChange = viewModel::setLocalOnlyAiMode,
                    )
                    VedicSettingsDivider()
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "Include Personal Notes in AI Context by Default",
                        subtitle = "Allow Vedic AI to ground answers in your saved notes (can still be toggled per chat)",
                        checked = uiState.inferencePreferences.includePersonalNotesByDefault,
                        onCheckedChange = { enabled ->
                            viewModel.updateInferencePreferences { it.copy(includePersonalNotesByDefault = enabled) }
                        },
                    )
                }
            }

            item(key = "ai_providers_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VedicSettingsSectionHeader("AI Provider, API Key & Model")
                    TextButton(
                        onClick = {
                            if (!creatingCustomProvider) preferredCustomKind = AiProviderKind.OPENAI_COMPATIBLE
                            creatingCustomProvider = !creatingCustomProvider
                        },
                        modifier = Modifier.testTag("settings_ai_add_provider_button"),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (creatingCustomProvider) "Cancel Custom" else "Add Custom")
                    }
                }
            }

            // Sleek Provider Dropdown Selector Card (replaces cramped multi-row radio stack)
            if (uiState.providers.isNotEmpty() && !creatingCustomProvider) {
                item(key = "ai_provider_dropdown_card") {
                    VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Active AI Provider",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { showProviderPickerSheet = true }
                                    .testTag("settings_ai_provider_selector"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = when {
                                                    active?.kind == AiProviderKind.LITERT_LM -> Icons.Outlined.Memory
                                                    active?.isLocal == true -> Icons.Outlined.Dns
                                                    else -> Icons.Outlined.Cloud
                                                },
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = active?.displayName ?: "Select Provider",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = active?.let { provider ->
                                                val model = provider.visibleActiveModelOrNull()
                                                when {
                                                    provider.isFreeKeylessCloud -> "Free Keyless · ${model ?: provider.defaultModel}"
                                                    model != null -> "${provider.kind.displayName} · $model"
                                                    provider.hasApiKeyConfigured -> "${provider.kind.displayName} · Tap Verify Key to load model"
                                                    else -> "${provider.kind.displayName} · Enter & verify API key"
                                                }
                                            } ?: "Tap to choose Pollinations, LLM7, AI Horde, NVIDIA, Gemini, or Local AI",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    ProviderStatusPill(
                                        provider = active,
                                        hasLoadedLiteRt = uiState.loadedLocalModelPath != null,
                                    )
                                    Icon(
                                        imageVector = Icons.Outlined.KeyboardArrowDown,
                                        contentDescription = "Choose AI provider",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Text(
                                text = "Powers Vedic AI Chat as well as native Reader explanations, themes, narrative context, and translations.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Provider Credentials & Live Active Model Dropdown Card
            if (creatingCustomProvider || (active != null && active.kind != AiProviderKind.LITERT_LM)) {
                item(key = "ai_provider_editor") {
                    VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Outlined.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = if (creatingCustomProvider) {
                                            "New Custom AI Provider"
                                        } else {
                                            "Credentials & Model"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                if (!creatingCustomProvider && active != null) {
                                    TextButton(onClick = { showEndpointField = !showEndpointField }) {
                                        Text(if (showEndpointField) "Hide URL" else "Edit URL")
                                    }
                                }
                            }

                            if (creatingCustomProvider) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    AiProviderKind.entries.filter {
                                        it != AiProviderKind.LITERT_LM
                                    }.forEach { kind ->
                                        FilterChip(
                                            selected = editKind == kind,
                                            onClick = {
                                                editKind = kind
                                                editBaseUrl = kind.defaultBaseUrl
                                                editModel = if (kind.requiresApiKey) "" else kind.defaultModel
                                                if (editName.isBlank()) editName = kind.displayName
                                            },
                                            label = { Text(kind.displayName) },
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = editName,
                                    onValueChange = { editName = it },
                                    label = { Text("Provider Display Name") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            val effectiveRequiresAuth = if (creatingCustomProvider) {
                                editKind.requiresApiKey
                            } else {
                                active?.requiresAuthKey ?: editKind.requiresApiKey
                            }
                            val effectiveIsFreeKeyless = if (creatingCustomProvider) {
                                !editKind.requiresApiKey && !editKind.isLocal
                            } else {
                                active?.isFreeKeylessCloud ?: (!editKind.requiresApiKey && !editKind.isLocal)
                            }
                            val modelUnlocked = !effectiveRequiresAuth || (
                                !creatingCustomProvider &&
                                    active?.isModelReadyForDisplay == true &&
                                    apiKeyInput.isBlank()
                                )

                            if (effectiveIsFreeKeyless) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "Free Keyless Cloud AI · Ready immediately with zero API key required.",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                        TextButton(
                                            onClick = { showOptionalKeyField = !showOptionalKeyField },
                                            contentPadding = PaddingValues(0.dp),
                                        ) {
                                            Text(
                                                text = if (showOptionalKeyField) "Hide optional token field" else "Optional: add personal quota token",
                                                style = MaterialTheme.typography.labelMedium,
                                            )
                                        }
                                    }
                                }
                            }

                            if (effectiveRequiresAuth || (effectiveIsFreeKeyless && showOptionalKeyField)) {
                                OutlinedTextField(
                                    value = apiKeyInput,
                                    onValueChange = { apiKeyInput = it },
                                    label = {
                                        Text(
                                            when {
                                                effectiveIsFreeKeyless -> "Optional Token (leave blank for free anonymous mode)"
                                                !creatingCustomProvider && active?.isApiKeyVerified == true ->
                                                    "API Key verified (enter new key to replace)"
                                                !creatingCustomProvider && active?.hasApiKeyConfigured == true ->
                                                    "API Key saved · Verify key to unlock active model"
                                                else ->
                                                    "Enter ${editKind.displayName} API Key"
                                            },
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            when (editKind) {
                                                AiProviderKind.NVIDIA -> "nvapi-..."
                                                AiProviderKind.OPENAI_COMPATIBLE -> "sk-..."
                                                AiProviderKind.ANTHROPIC -> "sk-ant-..."
                                                AiProviderKind.GEMINI -> "AIza..."
                                                AiProviderKind.KEYLESS_CLOUD, AiProviderKind.AI_HORDE -> "Optional (leave blank)"
                                                else -> "API key"
                                            },
                                        )
                                    },
                                    visualTransformation = if (showApiKeyPlaintext) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { showApiKeyPlaintext = !showApiKeyPlaintext }) {
                                            Icon(
                                                imageVector = if (showApiKeyPlaintext) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                                contentDescription = if (showApiKeyPlaintext) "Hide API key" else "Show API key",
                                            )
                                        }
                                    },
                                    supportingText = {
                                        Text("Stored with hardware-backed Tink AEAD encryption. Never logged or exported.")
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_ai_api_key_input"),
                                )
                            }

                            // Verify key & fetch active models action row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilledTonalButton(
                                    onClick = {
                                        viewModel.fetchModelsForDraft(
                                            kind = editKind,
                                            displayName = editName.ifBlank { active?.displayName ?: editKind.displayName },
                                            baseUrl = editBaseUrl,
                                            typedApiKey = apiKeyInput.takeIf { it.isNotBlank() },
                                            existingProviderId = if (creatingCustomProvider) null else active?.id,
                                        )
                                    },
                                    enabled = !uiState.isFetchingModels,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_ai_test_provider_button"),
                                ) {
                                    if (uiState.isFetchingModels) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("Fetching Models…")
                                    } else {
                                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (effectiveRequiresAuth) "Verify Key & Fetch Models" else "Fetch Live Models")
                                    }
                                }
                            }

                            // Active Model Selector Dropdown (populated dynamically from API key!)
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
                                                text = "${uiState.discoveredModels.size} live models",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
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
                                                if (uiState.discoveredModels.size > 6) {
                                                    modelSearchQuery = ""
                                                    showModelPickerSheet = true
                                                } else if (uiState.discoveredModels.isNotEmpty()) {
                                                    showModelDropdownMenu = true
                                                } else {
                                                    modelSearchQuery = ""
                                                    showModelPickerSheet = true
                                                }
                                            }
                                            .testTag("settings_ai_model_dropdown"),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 13.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (modelUnlocked) {
                                                        editModel.ifBlank { active?.defaultModel ?: editKind.defaultModel }
                                                    } else {
                                                        "Enter & verify API key first"
                                                    },
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = if (modelUnlocked) FontWeight.Medium else FontWeight.Normal,
                                                    color = if (modelUnlocked) {
                                                        MaterialTheme.colorScheme.onSurface
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    },
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = when {
                                                        !modelUnlocked -> "Active model appears automatically after key verification"
                                                        uiState.discoveredModels.isNotEmpty() ->
                                                            "Tap to choose from ${uiState.discoveredModels.size} active model(s)"
                                                        else -> "Verified · Tap to change or enter a custom model ID"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                                contentDescription = "Select active model",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = modelUnlocked && showModelDropdownMenu,
                                        onDismissRequest = { showModelDropdownMenu = false },
                                    ) {
                                        uiState.discoveredModels.forEach { modelId ->
                                            val isSelected = editModel == modelId
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = modelId,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    )
                                                },
                                                trailingIcon = if (isSelected) {
                                                    { Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                                                } else {
                                                    null
                                                },
                                                onClick = {
                                                    editModel = modelId
                                                    showModelDropdownMenu = false
                                                    if (!creatingCustomProvider && active != null) {
                                                        viewModel.selectModelForProvider(active, modelId)
                                                    }
                                                },
                                            )
                                        }
                                        HorizontalDivider()
                                        DropdownMenuItem(
                                            text = { Text("Enter custom model ID…") },
                                            onClick = {
                                                showModelDropdownMenu = false
                                                showModelPickerSheet = true
                                            },
                                        )
                                    }
                                }
                            }

                            if (showEndpointField) {
                                OutlinedTextField(
                                    value = editBaseUrl,
                                    onValueChange = { editBaseUrl = it },
                                    label = {
                                        Text("Endpoint Base URL (${if (editKind.isLocal) "Local HTTP/HTTPS" else "HTTPS required"})")
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            uiState.connectionCheckResult?.let { res ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (res.success) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                                    },
                                ) {
                                    Text(
                                        text = res.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (res.success) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.saveProviderProfile(
                                            providerId = if (creatingCustomProvider) null else active?.id,
                                            kind = editKind,
                                            displayName = editName.ifBlank { active?.displayName ?: editKind.displayName },
                                            baseUrl = editBaseUrl,
                                            defaultModel = if (modelUnlocked) editModel else "",
                                            apiKey = apiKeyInput.takeIf { it.isNotBlank() },
                                            activate = true,
                                        )
                                        apiKeyInput = ""
                                        creatingCustomProvider = false
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_ai_save_provider_button"),
                                ) {
                                    Text(if (creatingCustomProvider) "Add & Activate" else "Save & Activate")
                                }

                                if (!creatingCustomProvider && active != null && active.requiresAuthKey && active.hasApiKeyConfigured) {
                                    OutlinedButton(
                                        onClick = { viewModel.removeApiKey(active.id) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    ) {
                                        Text("Clear Key")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "keyless_cloud_header") {
                VedicSettingsSectionHeader("Free Keyless Cloud Gateways (Zero Setup)")
            }

            item(key = "keyless_cloud_card") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Outlined.Cloud, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("1-Tap Free AI Gateways", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "Start asking AI immediately with no account or API key needed. Switch anytime if one public gateway hits a cooldown.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    creatingCustomProvider = false
                                    viewModel.saveProviderProfile(
                                        providerId = "pollinations-free",
                                        kind = AiProviderKind.KEYLESS_CLOUD,
                                        displayName = "Pollinations AI (Free · No Key)",
                                        baseUrl = "https://text.pollinations.ai/openai",
                                        defaultModel = "openai-fast",
                                        apiKey = null,
                                        activate = true,
                                    )
                                },
                                modifier = Modifier.testTag("settings_ai_preset_pollinations"),
                            ) {
                                Text("Use Pollinations AI (Default)")
                            }
                            OutlinedButton(
                                onClick = {
                                    creatingCustomProvider = false
                                    viewModel.saveProviderProfile(
                                        providerId = "llm7-free",
                                        kind = AiProviderKind.KEYLESS_CLOUD,
                                        displayName = "LLM7.io Gateway (Free · No Key)",
                                        baseUrl = "https://api.llm7.io/v1",
                                        defaultModel = "gpt-oss:20b",
                                        apiKey = null,
                                        activate = true,
                                    )
                                },
                                modifier = Modifier.testTag("settings_ai_preset_llm7"),
                            ) {
                                Text("Use LLM7.io Gateway")
                            }
                            OutlinedButton(
                                onClick = {
                                    creatingCustomProvider = false
                                    viewModel.saveProviderProfile(
                                        providerId = "ai-horde-free",
                                        kind = AiProviderKind.AI_HORDE,
                                        displayName = "AI Horde (Free Volunteer Grid)",
                                        baseUrl = "https://aihorde.net/api",
                                        defaultModel = "auto",
                                        apiKey = null,
                                        activate = true,
                                    )
                                },
                                modifier = Modifier.testTag("settings_ai_preset_horde"),
                            ) {
                                Text("Use AI Horde")
                            }
                            FilledTonalButton(
                                onClick = {
                                    preferredCustomKind = AiProviderKind.KEYLESS_CLOUD
                                    creatingCustomProvider = true
                                },
                                modifier = Modifier.testTag("settings_ai_preset_custom_gateway"),
                            ) {
                                Text("+ Custom Free Gateway")
                            }
                        }
                    }
                }
            }

            item(key = "local_servers_header") {
                VedicSettingsSectionHeader("Local Servers (Ollama & llama.cpp)")
            }

            item(key = "local_servers_card") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Outlined.Dns, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Quick Local / LAN Presets", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "Run GGUF or local open-weight models on your desktop or Termux server over localhost/LAN with zero cloud telemetry.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.saveProviderProfile(
                                        providerId = "ollama-local",
                                        kind = AiProviderKind.OLLAMA,
                                        displayName = "Ollama (Localhost / LAN)",
                                        baseUrl = "http://127.0.0.1:11434",
                                        defaultModel = "gemma3:4b",
                                        apiKey = null,
                                        activate = true,
                                    )
                                },
                            ) {
                                Text("Use Ollama (127.0.0.1:11434)")
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.saveProviderProfile(
                                        providerId = "llamacpp-local",
                                        kind = AiProviderKind.OPENAI_COMPATIBLE,
                                        displayName = "llama.cpp Server (Local)",
                                        baseUrl = "http://127.0.0.1:8080/v1",
                                        defaultModel = "local-gguf",
                                        apiKey = null,
                                        activate = true,
                                    )
                                },
                            ) {
                                Text("Add llama.cpp (127.0.0.1:8080/v1)")
                            }
                        }
                    }
                }
            }

            item(key = "ai_device_header") {
                VedicSettingsSectionHeader("On-Device LiteRT-LM Models")
            }

            item(key = "ai_device_card") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Memory, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Hardware & Model Manager", style = MaterialTheme.typography.titleMedium)
                        }
                        if (uiState.deviceCapability.summary.isNotBlank()) {
                            Text(
                                text = uiState.deviceCapability.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LiteRtBackendPreference.entries.forEach { pref ->
                                FilterChip(
                                    selected = importBackend == pref,
                                    onClick = { importBackend = pref },
                                    label = { Text("Default ${pref.name}") },
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Button(
                                onClick = { modelPickerLauncher.launch(arrayOf("*/*")) },
                                modifier = Modifier.testTag("settings_ai_import_litert_button"),
                            ) {
                                Icon(Icons.Outlined.UploadFile, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Import .litertlm Model")
                            }
                            if (uiState.loadedLocalModelPath != null) {
                                OutlinedButton(onClick = viewModel::unloadLocalModel) {
                                    Icon(Icons.Outlined.Stop, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Unload")
                                }
                            }
                        }

                        if (uiState.localModels.isEmpty()) {
                            Text(
                                text = "No on-device .litertlm models imported yet. Import a model file from device storage or use Ollama / llama.cpp for GGUF files.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            uiState.localModels.forEach { model ->
                                val isLoaded = uiState.loadedLocalModelPath == model.filePath
                                val ramWarning = uiState.deviceCapability.totalRamGb > 0.0 &&
                                    uiState.deviceCapability.totalRamGb < model.minRamGb
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isLoaded) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = BorderStroke(
                                        width = if (isLoaded) 1.5.dp else 1.dp,
                                        color = if (isLoaded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                ) {
                                                    Text(model.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                                    if (isLoaded) {
                                                        Icon(
                                                            Icons.Outlined.CheckCircle,
                                                            contentDescription = "Loaded in memory",
                                                            tint = MaterialTheme.colorScheme.primary,
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "${model.preferredBackend} · ${formatBytes(model.sizeBytes)} · SHA ${model.sha256.take(10)}…",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                if (ramWarning) {
                                                    Text(
                                                        text = "Hardware notice: recommends >= ${model.minRamGb} GB RAM",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.error,
                                                    )
                                                }
                                            }
                                            IconButton(onClick = { viewModel.deleteLocalModel(model) }) {
                                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete local model")
                                            }
                                        }
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            if (isLoaded) {
                                                OutlinedButton(onClick = viewModel::unloadLocalModel) {
                                                    Icon(Icons.Outlined.Stop, contentDescription = null)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Unload")
                                                }
                                            } else {
                                                Button(onClick = { viewModel.loadLocalModel(model) }) {
                                                    Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Load Model")
                                                }
                                            }
                                            TextButton(
                                                onClick = {
                                                    val next = if (model.preferredBackend == LiteRtBackendPreference.CPU) {
                                                        LiteRtBackendPreference.GPU
                                                    } else {
                                                        LiteRtBackendPreference.CPU
                                                    }
                                                    viewModel.updateLocalModelBackend(model, next)
                                                },
                                            ) {
                                                Text("Switch to ${if (model.preferredBackend == LiteRtBackendPreference.CPU) "GPU" else "CPU"}")
                                            }
                                        }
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
                    }
                }
            }

            item(key = "ai_inference_header") {
                VedicSettingsSectionHeader("Inference & RAG Grounding Parameters")
            }

            item(key = "ai_inference_card") {
                val prefs = uiState.inferencePreferences
                VedicSettingsGroup {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Outlined.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Sampling & Context Window", style = MaterialTheme.typography.titleMedium)
                        }
                        val tempDisplay = "%.2f".format(prefs.temperature)
                        Text("Temperature: $tempDisplay (lower = more faithful to scripture)", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = prefs.temperature,
                            onValueChange = { v -> viewModel.updateInferencePreferences { it.copy(temperature = (v * 20).roundToInt() / 20f) } },
                            valueRange = 0f..1.2f,
                        )

                        val topPDisplay = "%.2f".format(prefs.topP)
                        Text("Top-P Nucleus Sampling: $topPDisplay", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = prefs.topP,
                            onValueChange = { v -> viewModel.updateInferencePreferences { it.copy(topP = (v * 20).roundToInt() / 20f) } },
                            valueRange = 0.5f..1.0f,
                        )

                        Text("RAG Scripture Passages Retrieved (Top-K): ${prefs.ragTopK}", style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = prefs.ragTopK.toFloat(),
                            onValueChange = { v -> viewModel.updateInferencePreferences { it.copy(ragTopK = v.roundToInt().coerceIn(2, 10)) } },
                            valueRange = 2f..10f,
                        )

                        Text("Context Window Length", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(1024, 2048, 4096, 8192).forEach { ctx ->
                                FilterChip(
                                    selected = prefs.contextLength == ctx,
                                    onClick = { viewModel.updateInferencePreferences { it.copy(contextLength = ctx) } },
                                    label = { Text("$ctx tokens") },
                                )
                            }
                        }
                    }
                    VedicSettingsDivider(startIndent = false)
                    VedicSettingsSwitchRow(
                        title = "Strict Citation Verification",
                        subtitle = "Validate every cited verse against the local scripture database and flag unverified references",
                        checked = prefs.strictCitationVerification,
                        onCheckedChange = { enabled ->
                            viewModel.updateInferencePreferences { it.copy(strictCitationVerification = enabled) }
                        },
                    )
                    VedicSettingsDivider(startIndent = false)
                    VedicSettingsSwitchRow(
                        title = "Concise Study Responses",
                        subtitle = "Prefer shorter, structured explanations when answering scripture questions",
                        checked = prefs.conciseResponses,
                        onCheckedChange = { enabled ->
                            viewModel.updateInferencePreferences { it.copy(conciseResponses = enabled) }
                        },
                    )
                }
            }

            item(key = "ai_lang_header") {
                VedicSettingsSectionHeader("AI Response Language")
            }

            item(key = "ai_lang_card") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            "en" to "English",
                            "hi" to "हिन्दी (Hindi)",
                            "or" to "ଓଡ଼ିଆ (Odia)",
                            "sa" to "संस्कृतम् (Sanskrit)",
                        ).forEach { (code, label) ->
                            FilterChip(
                                selected = uiState.aiResponseLanguageCode == code,
                                onClick = { viewModel.setAiResponseLanguage(code) },
                                label = { Text(label) },
                            )
                        }
                    }
                }
            }

            item(key = "ai_data_header") {
                VedicSettingsSectionHeader("Workspace & Chat History")
            }

            item(key = "ai_data_card") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Stored AI conversations: ${uiState.conversationCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Button(onClick = onOpenAiWorkspace) {
                                Text("Open Vedic AI Chat")
                            }
                            if (uiState.conversationCount > 0) {
                                OutlinedButton(
                                    onClick = { showClearChatsConfirm = true },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Clear Chat History")
                                }
                            }
                        }
                    }
                }
            }

            item(key = "ai_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }

    if (showProviderPickerSheet) {
        ModalBottomSheet(onDismissRequest = { showProviderPickerSheet = false }) {
            val cloudProviders = uiState.providers.filterNot { it.isLocal }
            val localProviders = uiState.providers.filter { it.isLocal }
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "sheet_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Choose AI Provider",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Select your API provider (BYOK) or local engine for Vedic AI Chat and Reader explanations.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }

                if (cloudProviders.isNotEmpty()) {
                    item(key = "cloud_hdr") {
                        Text(
                            text = "CLOUD API PROVIDERS (YOUR API KEY)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    items(cloudProviders, key = { it.id }) { profile ->
                        ProviderPickerRow(
                            profile = profile,
                            selected = profile.isActive,
                            hasLoadedLiteRt = false,
                            onClick = {
                                creatingCustomProvider = false
                                viewModel.selectActiveProvider(profile.id)
                                showProviderPickerSheet = false
                            },
                        )
                    }
                }

                if (localProviders.isNotEmpty()) {
                    item(key = "local_hdr") {
                        Text(
                            text = "LOCAL & ON-DEVICE AI",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    items(localProviders, key = { it.id }) { profile ->
                        ProviderPickerRow(
                            profile = profile,
                            selected = profile.isActive,
                            hasLoadedLiteRt = uiState.loadedLocalModelPath != null,
                            onClick = {
                                creatingCustomProvider = false
                                viewModel.selectActiveProvider(profile.id)
                                showProviderPickerSheet = false
                            },
                        )
                    }
                }

                item(key = "add_custom_cta") {
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = {
                            creatingCustomProvider = true
                            showProviderPickerSheet = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add Custom OpenAI-Compatible Endpoint")
                    }
                }
            }
        }
    }

    if (showModelPickerSheet) {
        val filteredModels = remember(uiState.discoveredModels, modelSearchQuery) {
            val q = modelSearchQuery.trim()
            if (q.isEmpty()) {
                uiState.discoveredModels
            } else {
                uiState.discoveredModels.filter { it.contains(q, ignoreCase = true) }
            }
        }
        var customModelDraft by remember(editModel) { mutableStateOf(editModel) }

        ModalBottomSheet(onDismissRequest = { showModelPickerSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Select Active Model",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                if (uiState.discoveredModels.isNotEmpty()) {
                    OutlinedTextField(
                        value = modelSearchQuery,
                        onValueChange = { modelSearchQuery = it },
                        placeholder = { Text("Search ${uiState.discoveredModels.size} live models…") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(filteredModels, key = { it }) { modelId ->
                            val isSelected = editModel == modelId
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = if (isSelected) {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                                } else {
                                    null
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        editModel = modelId
                                        if (!creatingCustomProvider && active != null) {
                                            viewModel.selectModelForProvider(active, modelId)
                                        }
                                        showModelPickerSheet = false
                                    },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = modelId,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = "Selected model",
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider()
                }

                Text(
                    text = "Or enter a custom model ID",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = customModelDraft,
                        onValueChange = { customModelDraft = it },
                        placeholder = { Text(editKind.defaultModel) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            val trimmed = customModelDraft.trim()
                            if (trimmed.isNotEmpty()) {
                                editModel = trimmed
                                if (!creatingCustomProvider && active != null) {
                                    viewModel.selectModelForProvider(active, trimmed)
                                }
                            }
                            showModelPickerSheet = false
                        },
                    ) {
                        Text("Use")
                    }
                }
                Spacer(Modifier.navigationBarsPadding().height(12.dp))
            }
        }
    }

    if (showClearChatsConfirm) {
        AlertDialog(
            onDismissRequest = { showClearChatsConfirm = false },
            title = { Text("Clear All Vedic AI Conversations?") },
            text = {
                Text("This permanently deletes all ${uiState.conversationCount} local AI conversation threads. Your personal Notes, Bookmarks, and Scriptures are not affected.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearChatsConfirm = false
                        viewModel.clearAllConversations()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearChatsConfirm = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun ProviderPickerRow(
    profile: AiProviderProfile,
    selected: Boolean,
    hasLoadedLiteRt: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = if (selected) {
            BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = when {
                    profile.kind == AiProviderKind.LITERT_LM -> Icons.Outlined.Memory
                    profile.isLocal -> Icons.Outlined.Dns
                    else -> Icons.Outlined.Cloud
                },
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = profile.visibleActiveModelOrNull()?.let { model ->
                        if (profile.isFreeKeylessCloud) "Free Keyless · $model" else model
                    }
                        ?: if (profile.hasApiKeyConfigured) {
                            "Verify API key to view active model"
                        } else {
                            "Enter & verify API key to load active model"
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            ProviderStatusPill(provider = profile, hasLoadedLiteRt = hasLoadedLiteRt)
            if (selected) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "Active provider",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun ProviderStatusPill(
    provider: AiProviderProfile?,
    hasLoadedLiteRt: Boolean,
) {
    val (label, containerColor, contentColor) = when {
        provider == null -> Triple("None", MaterialTheme.colorScheme.surfaceContainerHighest, MaterialTheme.colorScheme.onSurfaceVariant)
        provider.kind == AiProviderKind.LITERT_LM && hasLoadedLiteRt -> Triple("Loaded", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
        provider.isLocal -> Triple("Local", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
        !provider.requiresAuthKey -> Triple("Free · No Key", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
        provider.isApiKeyVerified -> Triple("Verified ✓", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
        provider.hasApiKeyConfigured -> Triple("Needs verify", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
        else -> Triple("Needs key", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
    }
    Surface(
        shape = CircleShape,
        color = containerColor,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

private fun shouldAutoDiscoverSettingsModels(
    provider: AiProviderProfile,
    uiState: SettingsAiUiState,
): Boolean {
    if (provider.kind == AiProviderKind.LITERT_LM) return false
    if (uiState.discoveredModels.isNotEmpty() || uiState.isFetchingModels) return false
    val networkAllowed = provider.isLocal || !uiState.localOnlyAiMode
    val authReady = !provider.requiresAuthKey || provider.hasApiKeyConfigured
    return networkAllowed && authReady
}

