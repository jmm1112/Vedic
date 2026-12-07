package com.vedic.app.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.BorderColor
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.ui.VedicSettingsDivider
import com.vedic.app.core.ui.VedicSettingsGroup
import com.vedic.app.core.ui.VedicSettingsNavigationRow
import com.vedic.app.core.ui.VedicSettingsSectionHeader
import com.vedic.app.core.ui.VedicSettingsSwitchRow
import com.vedic.app.core.ui.VedicSettingsTopAppBar
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.data.notes.NotesBackupSerializer
import java.io.File
import kotlinx.coroutines.launch

private enum class BackupPassphraseMode {
    EXPORT_VAULT,
    RESTORE_VAULT,
    VERIFY_VAULT,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBackupRestoreRouteScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsBackupViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var pendingPassphraseMode by remember { mutableStateOf<BackupPassphraseMode?>(null) }
    var passphraseText by remember { mutableStateOf("") }
    var pendingFileBytes by remember { mutableStateOf<ByteArray?>(null) }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val payload = viewModel.buildPlainJsonBackup()
                context.contentResolver.openOutputStream(uri)?.use { it.write(payload.toByteArray()) }
                viewModel.reportStatus("Exported Notes JSON backup")
            }
        }
    }

    val exportZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bytes = viewModel.buildMarkdownZipBackup()
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                viewModel.reportStatus("Exported Markdown ZIP archive")
            }
        }
    }

    val exportHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val html = viewModel.buildHtmlBackup()
                context.contentResolver.openOutputStream(uri)?.use { it.write(html.toByteArray()) }
                viewModel.reportStatus("Exported standalone HTML archive")
            }
        }
    }

    val exportBookmarksLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.buildBookmarksJsonBackup()
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                viewModel.reportStatus("Exported ${uiState.bookmarksCount} bookmarks")
            }
        }
    }

    val exportHighlightsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.buildHighlightsJsonBackup()
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                viewModel.reportStatus("Exported ${uiState.highlightsCount} highlights")
            }
        }
    }

    val exportStudyLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.buildStudyMaterialsJsonBackup()
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                viewModel.reportStatus("Exported study vocabulary & reading plan progress")
            }
        }
    }

    val exportAiChatsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.buildAiConversationsJsonBackup()
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                viewModel.reportStatus("Exported ${uiState.aiConversationsCount} AI conversations")
            }
        }
    }

    val exportVaultLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        val pass = passphraseText.toCharArray()
        passphraseText = ""
        if (uri != null && pass.size >= 6) {
            scope.launch {
                val bytes = viewModel.buildEncryptedVaultBackup(pass)
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                viewModel.reportStatus("Exported AES-256-GCM encrypted .vedicbackup vault")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes != null) {
                if (NotesBackupSerializer.isEncryptedBackupBytes(bytes)) {
                    pendingFileBytes = bytes
                    pendingPassphraseMode = BackupPassphraseMode.RESTORE_VAULT
                } else {
                    viewModel.importBackupBytes(
                        bytes = bytes,
                        passphrase = null,
                        sandboxDir = File(context.cacheDir, "vault_restore").apply { mkdirs() },
                    )
                }
            }
        }
    }

    val verifyLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes != null) {
                if (NotesBackupSerializer.isEncryptedBackupBytes(bytes)) {
                    pendingFileBytes = bytes
                    pendingPassphraseMode = BackupPassphraseMode.VERIFY_VAULT
                } else {
                    viewModel.verifyBackupBytes(
                        bytes = bytes,
                        passphrase = null,
                        sandboxDir = File(context.cacheDir, "vault_verify").apply { mkdirs() },
                    )
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "Backup & Data Management",
                subtitle = "${uiState.activeNotesCount} notes · ${uiState.bookmarksCount} bookmarks · ${formatBytes(uiState.storageUsage.totalBytes)}",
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
            uiState.statusBanner?.let { banner ->
                item(key = "backup_banner") {
                    StatusBannerCard(message = banner, onDismiss = viewModel::dismissBanner)
                }
            }

            item(key = "backup_summary") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Your Personal Study Vault", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${uiState.activeNotesCount} notes · ${uiState.notebooksCount} notebooks · ${uiState.bookmarksCount} bookmarks · ${uiState.highlightsCount} highlights · ${uiState.savedWordsCount} saved words",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item(key = "encrypted_vault_header") {
                VedicSettingsSectionHeader("Encrypted Vault Backup & Restore")
            }

            item(key = "encrypted_vault_group") {
                VedicSettingsGroup {
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.Lock,
                        title = "Encrypted Vault Backup (.vedicbackup)",
                        subtitle = "AES-256-GCM password-protected archive (backward-compatible format)",
                        onClick = { pendingPassphraseMode = BackupPassphraseMode.EXPORT_VAULT },
                        modifier = Modifier.testTag("settings_backup_encrypted_export"),
                    )
                    VedicSettingsDivider()
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.Restore,
                        title = "Restore Encrypted Backup",
                        subtitle = "Decrypt and safely merge a .vedicbackup archive into your vault",
                        onClick = {
                            importLauncher.launch(arrayOf("application/octet-stream", "*/*"))
                        },
                        modifier = Modifier.testTag("settings_backup_encrypted_restore"),
                    )
                    VedicSettingsDivider()
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.VerifiedUser,
                        title = "Backup Verification",
                        subtitle = "Validate integrity & inspect contents of .vedicbackup or JSON without overwriting local data",
                        onClick = {
                            verifyLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*"))
                        },
                        modifier = Modifier.testTag("settings_backup_verify"),
                    )
                }
            }

            uiState.lastVerificationSummary?.let { summary ->
                item(key = "verification_summary_card") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Text(
                                    text = "Last Backup Verified (${if (summary.isEncrypted) "AES-256-GCM Vault" else "JSON"})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Text(
                                text = "${summary.noteCount} notes · ${summary.notebookCount} notebooks · ${summary.bookmarkCount} bookmarks · ${summary.highlightCount} highlights · ${summary.tagCount} tags · ${summary.collectionCount} collections",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }

            item(key = "granular_export_header") {
                VedicSettingsSectionHeader("Export Personal Data")
            }

            item(key = "granular_export_group") {
                VedicSettingsGroup {
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.Backup,
                        title = "Export Notes (JSON)",
                        subtitle = "Full structured backup of notes, links, anchors & tags",
                        onClick = { exportJsonLauncher.launch("vedic-notes-backup.json") },
                    )
                    VedicSettingsDivider()
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.Backup,
                        title = "Export Notes (Markdown ZIP)",
                        subtitle = "Portable .md files with [[wiki-links]] for Obsidian & Logseq",
                        onClick = { exportZipLauncher.launch("vedic-notes-markdown.zip") },
                    )
                    VedicSettingsDivider()
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.Backup,
                        title = "Export Notes (Printable HTML)",
                        subtitle = "Self-contained readable study archive",
                        onClick = { exportHtmlLauncher.launch("vedic-notes.html") },
                    )
                    VedicSettingsDivider()
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.BookmarkBorder,
                        title = "Export Bookmarks",
                        subtitle = "Export ${uiState.bookmarksCount} saved passage bookmarks as JSON",
                        onClick = { exportBookmarksLauncher.launch("vedic-bookmarks.json") },
                    )
                    VedicSettingsDivider()
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.BorderColor,
                        title = "Export Highlights",
                        subtitle = "Export ${uiState.highlightsCount} scripture highlights as JSON",
                        onClick = { exportHighlightsLauncher.launch("vedic-highlights.json") },
                    )
                    VedicSettingsDivider()
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.School,
                        title = "Export Study Materials",
                        subtitle = "Export ${uiState.savedWordsCount} Sanskrit vocabulary flashcards & reading plan progress",
                        onClick = { exportStudyLauncher.launch("vedic-study-materials.json") },
                    )
                    VedicSettingsDivider()
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "Permit AI Conversation Export",
                        subtitle = "Opt in explicitly before exporting local Vedic AI chats (${uiState.aiConversationsCount} threads)",
                        checked = uiState.allowAiConversationExport,
                        onCheckedChange = viewModel::setAllowAiConversationExport,
                    )
                    if (uiState.allowAiConversationExport) {
                        VedicSettingsDivider()
                        VedicSettingsNavigationRow(
                            icon = Icons.Outlined.AutoAwesome,
                            title = "Export AI Conversations",
                            subtitle = "Export ${uiState.aiConversationsCount} threads (excludes API keys & credentials)",
                            onClick = { exportAiChatsLauncher.launch("vedic-ai-conversations.json") },
                        )
                    }
                }
            }

            item(key = "import_header") {
                VedicSettingsSectionHeader("Import Data")
            }

            item(key = "import_group") {
                VedicSettingsGroup {
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.UploadFile,
                        title = "Import Data (JSON or .vedicbackup)",
                        subtitle = "Safely imports notes, notebooks, bookmarks & verse highlights",
                        onClick = {
                            importLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*"))
                        },
                    )
                }
            }

            item(key = "storage_header") {
                VedicSettingsSectionHeader("Storage Usage")
            }

            item(key = "storage_card") {
                val usage = uiState.storageUsage
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Outlined.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("On-Device Data Footprint", style = MaterialTheme.typography.titleMedium)
                        }
                        StorageRow("Offline Scripture Corpus DB", formatBytes(usage.corpusDbBytes))
                        StorageRow("Personal Notes, Study & AI DB", formatBytes(usage.userDbBytes))
                        StorageRow("On-Device LiteRT-LM Models", formatBytes(usage.localModelsBytes))
                        StorageRow("Temporary Cache", formatBytes(usage.cacheBytes))
                        VedicSettingsDivider(startIndent = false)
                        StorageRow("Total App Data Managed", formatBytes(usage.totalBytes), emphasize = true)
                    }
                }
            }

            item(key = "backup_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }

    pendingPassphraseMode?.let { mode ->
        AlertDialog(
            onDismissRequest = {
                pendingPassphraseMode = null
                pendingFileBytes = null
                passphraseText = ""
            },
            title = {
                Text(
                    when (mode) {
                        BackupPassphraseMode.EXPORT_VAULT -> "Set Vault Passphrase"
                        BackupPassphraseMode.RESTORE_VAULT -> "Enter Vault Passphrase"
                        BackupPassphraseMode.VERIFY_VAULT -> "Verify Encrypted Vault"
                    },
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when (mode) {
                            BackupPassphraseMode.EXPORT_VAULT ->
                                "Choose at least 6 characters to encrypt your .vedicbackup archive with AES-256-GCM."
                            BackupPassphraseMode.RESTORE_VAULT ->
                                "Enter the passphrase used when this .vedicbackup file was created."
                            BackupPassphraseMode.VERIFY_VAULT ->
                                "Enter the vault passphrase to decrypt and validate integrity in a temporary sandbox without modifying your current notes."
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = passphraseText,
                        onValueChange = { passphraseText = it },
                        label = { Text("Passphrase") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = passphraseText.length >= 6,
                    onClick = {
                        when (mode) {
                            BackupPassphraseMode.EXPORT_VAULT -> {
                                pendingPassphraseMode = null
                                exportVaultLauncher.launch("vedic_notes.vedicbackup")
                            }
                            BackupPassphraseMode.RESTORE_VAULT -> {
                                val bytes = pendingFileBytes
                                val pass = passphraseText.toCharArray()
                                pendingPassphraseMode = null
                                pendingFileBytes = null
                                passphraseText = ""
                                if (bytes != null) {
                                    viewModel.importBackupBytes(
                                        bytes = bytes,
                                        passphrase = pass,
                                        sandboxDir = File(context.cacheDir, "vault_restore").apply { mkdirs() },
                                    )
                                }
                            }
                            BackupPassphraseMode.VERIFY_VAULT -> {
                                val bytes = pendingFileBytes
                                val pass = passphraseText.toCharArray()
                                pendingPassphraseMode = null
                                pendingFileBytes = null
                                passphraseText = ""
                                if (bytes != null) {
                                    viewModel.verifyBackupBytes(
                                        bytes = bytes,
                                        passphrase = pass,
                                        sandboxDir = File(context.cacheDir, "vault_verify").apply { mkdirs() },
                                    )
                                }
                            }
                        }
                    },
                ) {
                    Text(
                        when (mode) {
                            BackupPassphraseMode.EXPORT_VAULT -> "Continue"
                            BackupPassphraseMode.RESTORE_VAULT -> "Decrypt & Restore"
                            BackupPassphraseMode.VERIFY_VAULT -> "Verify Only"
                        },
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingPassphraseMode = null
                        pendingFileBytes = null
                        passphraseText = ""
                    },
                ) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun StorageRow(
    label: String,
    value: String,
    emphasize: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = if (emphasize) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Normal,
            color = if (emphasize) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = if (emphasize) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium,
            color = if (emphasize) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}
