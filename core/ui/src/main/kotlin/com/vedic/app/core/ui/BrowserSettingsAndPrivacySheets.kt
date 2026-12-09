package com.vedic.app.core.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.UUID

/**
 * Full-screen Chrome-style Incognito biometric/PIN lock overlay displayed when Incognito
 * lock protection is enabled and the user returns to Vedic with active private tabs.
 */
@Composable
internal fun BrowserIncognitoLockOverlay(
    incognitoTabCount: Int,
    isAmoled: Boolean,
    usesCustomPasscode: Boolean = false,
    statusMessage: String? = null,
    onUnlock: () -> Unit,
    onCloseIncognitoTabs: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (isAmoled) Color.Black else Color(0xFF14131A)
    val badgeBg = Color(0xFF282436)
    val accentColor = Color(0xFFD0BCFF)
    val tabWord = if (incognitoTabCount == 1) "tab" else "tabs"
    val promptBody = if (usesCustomPasscode) {
        "Enter your Incognito passcode to view $incognitoTabCount open Incognito $tabWord."
    } else {
        "Verify your fingerprint, face, or device PIN/password to view $incognitoTabCount open Incognito $tabWord."
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(horizontal = 28.dp)
            .testTag("browser_incognito_lock_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.VisibilityOff,
                    contentDescription = "Incognito Locked",
                    tint = accentColor,
                    modifier = Modifier.size(40.dp),
                )
            }
            Text(
                text = "Incognito tabs are locked",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFF3EFF7),
                textAlign = TextAlign.Center,
            )
            Text(
                text = promptBody,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFCBC4D6),
                textAlign = TextAlign.Center,
            )
            if (!statusMessage.isNullOrBlank()) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFF2B8B5),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("browser_incognito_lock_status"),
                )
            }
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onUnlock,
                shape = RoundedCornerShape(24.dp),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                modifier = Modifier.testTag("browser_incognito_unlock_button"),
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Unlock Incognito", fontWeight = FontWeight.SemiBold)
            }
            TextButton(
                onClick = onCloseIncognitoTabs,
                modifier = Modifier.testTag("browser_incognito_close_all_locked_button"),
            ) {
                Text(
                    text = "Close Incognito tabs",
                    color = accentColor,
                )
            }
        }
    }
}

@Composable
internal fun BrowserSetIncognitoPinDialog(
    isChangingExisting: Boolean,
    onDismiss: () -> Unit,
    onPinSaved: (salt: String, hash: String) -> Unit,
) {
    var pinInput by remember { mutableStateOf("") }
    var confirmInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    val cs = MaterialTheme.colorScheme
    val blockerInteraction = remember { MutableInteractionSource() }

    BackHandler(onBack = onDismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = blockerInteraction,
                indication = null,
                onClick = {},
            )
            .padding(horizontal = 24.dp)
            .testTag("browser_incognito_set_pin_dialog"),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = cs.surfaceContainerHigh,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = cs.primary)
                    Text(
                        text = if (isChangingExisting) "Change Incognito Passcode" else "Create Incognito Passcode",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Text(
                    text = "Enter a 4+ character PIN or password to protect Incognito tabs whenever you enter or reopen them.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it
                        errorText = null
                    },
                    singleLine = true,
                    label = { Text("Passcode (4+ chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("browser_incognito_set_pin_input"),
                )
                OutlinedTextField(
                    value = confirmInput,
                    onValueChange = {
                        confirmInput = it
                        errorText = null
                    },
                    singleLine = true,
                    label = { Text("Confirm passcode") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("browser_incognito_confirm_pin_input"),
                )
                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.error,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val trimmed = pinInput.trim()
                            when {
                                trimmed.length < 4 -> errorText = "Use at least 4 digits or characters."
                                trimmed != confirmInput.trim() -> errorText = "Passcodes do not match."
                                else -> {
                                    val (salt, hash) = createBrowserIncognitoPinCredentials(trimmed)
                                    onPinSaved(salt, hash)
                                }
                            }
                        },
                        modifier = Modifier.testTag("browser_incognito_save_pin_button"),
                    ) {
                        Text("Save Passcode")
                    }
                }
            }
        }
    }
}

@Composable
internal fun BrowserVerifyIncognitoPinDialog(
    preferences: BrowserPreferences,
    title: String,
    canAlsoUseDeviceLock: Boolean,
    onUseDeviceLock: () -> Unit,
    onVerified: () -> Unit,
    onDismiss: () -> Unit,
) {
    var pinInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    val cs = MaterialTheme.colorScheme
    val blockerInteraction = remember { MutableInteractionSource() }

    BackHandler(onBack = onDismiss)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = blockerInteraction,
                indication = null,
                onClick = {},
            )
            .padding(horizontal = 24.dp)
            .testTag("browser_incognito_verify_pin_dialog"),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = cs.surfaceContainerHigh,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = cs.primary)
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Text(
                    text = "Enter your Vedic Incognito passcode to continue.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it
                        errorText = null
                    },
                    singleLine = true,
                    label = { Text("Incognito passcode") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("browser_incognito_verify_pin_input"),
                )
                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.error,
                    )
                }
                if (canAlsoUseDeviceLock) {
                    TextButton(
                        onClick = onUseDeviceLock,
                        modifier = Modifier.testTag("browser_incognito_use_device_lock_button"),
                    ) {
                        Text("Use Fingerprint / Device Lock instead")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (verifyBrowserIncognitoPin(pinInput.trim(), preferences)) {
                                onVerified()
                            } else {
                                errorText = "Incorrect passcode. Please try again."
                            }
                        },
                        modifier = Modifier.testTag("browser_incognito_verify_pin_submit"),
                    ) {
                        Text("Unlock")
                    }
                }
            }
        }
    }
}

/**
 * Granular history & cache clearing dialog supporting Today, This Week, This Month, and All Time.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BrowserClearHistoryDialog(
    initialSelectBrowsing: Boolean,
    initialSelectSearch: Boolean,
    onConfirmClear: (range: BrowserHistoryRange, clearBrowsing: Boolean, clearSearch: Boolean, clearSiteData: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    var selectedRange by remember { mutableStateOf(BrowserHistoryRange.TODAY) }
    var clearBrowsing by remember { mutableStateOf(initialSelectBrowsing) }
    var clearSearch by remember { mutableStateOf(initialSelectSearch) }
    var clearSiteData by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.DeleteSweep, contentDescription = null, tint = cs.primary) },
        title = { Text("Clear Browsing Data") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Time range",
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BrowserHistoryRange.entries.forEach { range ->
                        FilterChip(
                            selected = selectedRange == range,
                            onClick = { selectedRange = range },
                            label = { Text(range.label) },
                            modifier = Modifier.testTag("clear_range_${range.name.lowercase()}"),
                        )
                    }
                }
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                ClearCheckRow(
                    label = "Browsing history",
                    checked = clearBrowsing,
                    onCheckedChange = { clearBrowsing = it },
                )
                ClearCheckRow(
                    label = "Search history",
                    checked = clearSearch,
                    onCheckedChange = { clearSearch = it },
                )
                ClearCheckRow(
                    label = "Cached web files & cookies",
                    checked = clearSiteData,
                    onCheckedChange = { clearSiteData = it },
                )
            }
        },
        confirmButton = {
            FilledTonalButton(
                onClick = {
                    onConfirmClear(selectedRange, clearBrowsing, clearSearch, clearSiteData)
                    onDismiss()
                },
                enabled = clearBrowsing || clearSearch || clearSiteData,
                modifier = Modifier.testTag("confirm_clear_browser_data_button"),
            ) {
                Text("Clear Data")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun ClearCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}

/**
 * Full Browser Settings Bottom Sheet consolidating Force Dark Website (AMOLED),
 * Home Screen layout customization, Default & Custom Search Engines, and Incognito Biometric Lock.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun BrowserSettingsSheet(
    preferences: BrowserPreferences,
    effectiveForceDark: Boolean,
    effectiveAmoledWeb: Boolean,
    shieldConfig: VedicShieldConfig = VedicShieldConfig(),
    shieldBlockedTotal: Long = 0L,
    initialFocusCustomEngine: Boolean = false,
    hasDeviceSecurity: Boolean = true,
    hasOpenIncognitoTabs: Boolean = false,
    onUpdatePreferences: (BrowserPreferences) -> Unit,
    onToggleIncognitoLock: (Boolean) -> Unit = { enabled ->
        onUpdatePreferences(preferences.copy(lockIncognitoWhenLeaving = enabled))
    },
    onManageCustomPin: () -> Unit = {},
    onClearCustomPin: () -> Unit = {},
    onLockIncognitoNow: () -> Unit = {},
    onOpenShieldPrivacy: () -> Unit = {},
    onClearAllCacheAndCookies: () -> Unit,
    onOpenBookmarksAndHistory: () -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    var showAddEngineForm by remember(initialFocusCustomEngine) { mutableStateOf(initialFocusCustomEngine) }
    var customEngineName by remember { mutableStateOf("") }
    var customEngineTemplate by remember { mutableStateOf("") }
    var customEngineError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Outlined.Tune, contentDescription = null, tint = cs.primary)
                    Column {
                        Text(
                            text = "Browser Settings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Rendering · Home Screen · Search Engines · Incognito Privacy",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("browser_settings_done_button"),
                ) {
                    Text("Done")
                }
            }

            // Section 0: Vedic Shield & Privacy Quick Entry
            BrowserSettingsSectionCard(title = "Vedic Shield & Privacy") {
                val modeSummary = when (shieldConfig.effectiveGlobalMode()) {
                    VedicShieldMode.STANDARD -> "Balanced ad & tracker shield active"
                    VedicShieldMode.AGGRESSIVE -> "Aggressive shield active"
                    VedicShieldMode.DISABLED -> "Shields turned off globally"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onDismiss()
                            onOpenShieldPrivacy()
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, tint = cs.primary, modifier = Modifier.size(22.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Open Vedic Shield & Privacy",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "$modeSummary · $shieldBlockedTotal blocked",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            onDismiss()
                            onOpenShieldPrivacy()
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("browser_settings_open_shield_button"),
                    ) {
                        Text("Configure")
                    }
                }
            }

            // Section 1: Force Dark & AMOLED Web Rendering
            BrowserSettingsSectionCard(title = "Web Rendering & AMOLED Dark (Beta)") {
                BrowserSettingsToggleRow(
                    icon = Icons.Outlined.DarkMode,
                    title = "Force Dark Websites",
                    subtitle = "Smart DOM + CSS darkifier with live SPA observer",
                    checked = effectiveForceDark,
                    onCheckedChange = { enabled ->
                        onUpdatePreferences(preferences.copy(forceDarkWebsites = enabled))
                    },
                    testTag = "browser_setting_force_dark_switch",
                )
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                BrowserSettingsToggleRow(
                    icon = Icons.Outlined.DarkMode,
                    title = "Force Dark Website: AMOLED",
                    subtitle = "Render browser & websites onto true pitch-black #000000 canvas",
                    checked = effectiveAmoledWeb,
                    enabled = true,
                    onCheckedChange = { enabled ->
                        onUpdatePreferences(
                            preferences.copy(
                                forceDarkWebsites = if (enabled) true else preferences.forceDarkWebsites,
                                forceDarkAmoled = enabled,
                            ),
                        )
                    },
                    testTag = "browser_setting_force_dark_amoled_switch",
                )
            }

            // Section 2: Browser Home Screen Customization
            BrowserSettingsSectionCard(title = "Browser Home Screen") {
                Text(
                    text = "Home Layout",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BrowserHomeStyle.entries.forEach { style ->
                        FilterChip(
                            selected = preferences.homeStyle == style,
                            onClick = {
                                val nextQuick = if (style == BrowserHomeStyle.STANDARD) true else false
                                onUpdatePreferences(
                                    preferences.copy(
                                        homeStyle = style,
                                        showQuickLinksOnHome = nextQuick,
                                        showBookmarksOnHome = style == BrowserHomeStyle.STANDARD,
                                    ),
                                )
                            },
                            label = { Text(style.displayName) },
                        )
                    }
                }
                Text(
                    text = preferences.homeStyle.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
                if (preferences.homeStyle != BrowserHomeStyle.MINIMAL) {
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                    BrowserSettingsToggleRow(
                        icon = Icons.Outlined.Home,
                        title = "Show Sacred Archive Cards",
                        subtitle = "Display quick-access research portals under the search bar",
                        checked = preferences.showQuickLinksOnHome,
                        onCheckedChange = { enabled ->
                            onUpdatePreferences(preferences.copy(showQuickLinksOnHome = enabled))
                        },
                    )
                    BrowserSettingsToggleRow(
                        icon = Icons.Outlined.Home,
                        title = "Show Saved Bookmarks on Home",
                        subtitle = "Pin your saved web bookmarks directly on the New Tab page",
                        checked = preferences.showBookmarksOnHome,
                        onCheckedChange = { enabled ->
                            onUpdatePreferences(preferences.copy(showBookmarksOnHome = enabled))
                        },
                    )
                }
            }

            // Section 3: Search Engines & Custom Search Engine
            BrowserSettingsSectionCard(title = "Search Engine & Custom Engines") {
                preferences.allSearchEngines().forEach { engine ->
                    val isSelected = engine.id == preferences.activeSearchEngine().id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onUpdatePreferences(preferences.copy(selectedSearchEngineId = engine.id))
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                onUpdatePreferences(preferences.copy(selectedSearchEngineId = engine.id))
                            },
                        )
                        BrowserSearchEngineGlyph(
                            engine = engine,
                            size = 20.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = engine.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                            Text(
                                text = engine.searchUrlTemplate,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (engine.isCustom) {
                            IconButton(
                                onClick = {
                                    val updatedList = preferences.customSearchEngines.filterNot { it.id == engine.id }
                                    val fallbackId = if (preferences.selectedSearchEngineId == engine.id) {
                                        VEDIC_BUILTIN_SEARCH_ENGINES.first().id
                                    } else {
                                        preferences.selectedSearchEngineId
                                    }
                                    onUpdatePreferences(
                                        preferences.copy(
                                            customSearchEngines = updatedList,
                                            selectedSearchEngineId = fallbackId,
                                        ),
                                    )
                                },
                                modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove custom engine", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                if (!showAddEngineForm) {
                    OutlinedButton(
                        onClick = { showAddEngineForm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("browser_add_custom_engine_toggle"),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Custom Search Engine")
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = cs.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Custom Search Engine",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            OutlinedTextField(
                                value = customEngineName,
                                onValueChange = {
                                    customEngineName = it
                                    customEngineError = null
                                },
                                label = { Text("Name (e.g. WisdomLib)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = customEngineTemplate,
                                onValueChange = {
                                    customEngineTemplate = it
                                    customEngineError = null
                                },
                                label = { Text("Search URL with %s") },
                                placeholder = { Text("https://www.wisdomlib.org/search?q=%s") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (customEngineError != null) {
                                Text(
                                    text = customEngineError.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.error,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                TextButton(onClick = { showAddEngineForm = false }) {
                                    Text("Cancel")
                                }
                                Spacer(Modifier.width(8.dp))
                                FilledTonalButton(
                                    onClick = {
                                        val err = validateCustomSearchTemplate(customEngineName, customEngineTemplate)
                                        if (err != null) {
                                            customEngineError = err
                                        } else {
                                            val cleanTemplate = customEngineTemplate.trim()
                                            val newEngine = BrowserSearchEngine(
                                                id = "custom-${UUID.randomUUID().toString().take(8)}",
                                                name = customEngineName.trim(),
                                                searchUrlTemplate = cleanTemplate,
                                                homeUrl = "https://${extractBrowserHost(cleanTemplate.replace("%s", ""))}",
                                                isCustom = true,
                                            )
                                            onUpdatePreferences(
                                                preferences.copy(
                                                    customSearchEngines = preferences.customSearchEngines + newEngine,
                                                    selectedSearchEngineId = newEngine.id,
                                                ),
                                            )
                                            customEngineName = ""
                                            customEngineTemplate = ""
                                            customEngineError = null
                                            showAddEngineForm = false
                                        }
                                    },
                                ) {
                                    Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Save & Select")
                                }
                            }
                        }
                    }
                }
            }

            // Section 4: Privacy & Chrome-Exact Incognito Screen Lock
            BrowserSettingsSectionCard(title = "Privacy & Incognito Lock") {
                BrowserSettingsToggleRow(
                    icon = Icons.Outlined.Shield,
                    title = "Lock Incognito tabs",
                    subtitle = "Require fingerprint, face, PIN, or passcode to enter or reopen private tabs",
                    checked = preferences.lockIncognitoWhenLeaving,
                    onCheckedChange = onToggleIncognitoLock,
                    testTag = "browser_setting_incognito_lock_switch",
                )
                val lockSummary = when {
                    !preferences.lockIncognitoWhenLeaving ->
                        "Incognito lock is off"
                    preferences.hasCustomIncognitoPin ->
                        "Protected by your custom Incognito passcode"
                    hasDeviceSecurity ->
                        "Protected by device fingerprint, face, or screen lock"
                    else ->
                        "No device screen lock found — set an Incognito passcode"
                }
                Text(
                    text = lockSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onManageCustomPin,
                        modifier = Modifier.testTag("browser_setting_manage_incognito_pin"),
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (preferences.hasCustomIncognitoPin) "Change Passcode" else "Set Passcode")
                    }
                    if (preferences.hasCustomIncognitoPin && hasDeviceSecurity) {
                        TextButton(onClick = onClearCustomPin) {
                            Text("Use Device Lock")
                        }
                    }
                    if (hasOpenIncognitoTabs) {
                        FilledTonalButton(
                            onClick = {
                                onLockIncognitoNow()
                                onDismiss()
                            },
                            modifier = Modifier.testTag("browser_setting_lock_incognito_now"),
                        ) {
                            Text("Lock Now")
                        }
                    }
                }
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenBookmarksAndHistory()
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("History & Searches")
                    }
                    OutlinedButton(
                        onClick = onClearAllCacheAndCookies,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Outlined.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Clear Cache")
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun BrowserSettingsSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cs.surfaceContainerLow,
        border = BorderStroke(0.8.dp, cs.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = cs.primary,
                fontWeight = FontWeight.Bold,
            )
            content()
        }
    }
}

@Composable
private fun BrowserSettingsToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    testTag: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}
