package com.vedic.app.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Cookie
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.GppMaybe
import androidx.compose.material.icons.outlined.Https
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Compact Vedic Shield button with live session blocked counter for Browser top omnibox / toolbar.
 */
@Composable
internal fun VedicShieldToolbarBadge(
    config: VedicShieldConfig,
    currentUrl: String,
    siteBlockedCount: Int,
    isIncognito: Boolean,
    isDarkSurface: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val effMode = config.effectiveModeForSite(currentUrl)
    val isPaused = config.isTemporarilyPaused(currentUrl)
    val isActive = effMode != VedicShieldMode.DISABLED && !isPaused

    val badgeContainer = when {
        !isActive -> cs.errorContainer.copy(alpha = 0.72f)
        isIncognito -> Color(0xFF2D273B)
        isDarkSurface -> Color(0xFF22212A)
        effMode == VedicShieldMode.AGGRESSIVE -> cs.primaryContainer
        else -> cs.secondaryContainer.copy(alpha = 0.8f)
    }
    val iconTint = when {
        !isActive -> cs.error
        isIncognito -> Color(0xFFD0BCFF)
        isDarkSurface -> Color(0xFFFFB68B)
        effMode == VedicShieldMode.AGGRESSIVE -> cs.primary
        else -> cs.onSecondaryContainer
    }
    val statusDesc = when {
        isPaused -> "Vedic Shield paused"
        effMode == VedicShieldMode.DISABLED -> "Vedic Shield off"
        else -> "Vedic Shield active ($siteBlockedCount blocked)"
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = badgeContainer,
        modifier = modifier
            .sizeIn(minHeight = 36.dp)
            .semantics { contentDescription = statusDesc }
            .testTag("browser_vedic_shield_button"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = when {
                    isPaused -> Icons.Outlined.GppMaybe
                    isActive -> Icons.Filled.Shield
                    else -> Icons.Outlined.Shield
                },
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp),
            )
            if (siteBlockedCount > 0 && isActive) {
                Text(
                    text = if (siteBlockedCount > 99) "99+" else "$siteBlockedCount",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = iconTint,
                )
            }
        }
    }
}

/**
 * Full Vedic Shield & Privacy sheet inspired by Arc Shield & Privacy and styled natively with
 * Vedic Surface Cards, M3 Expressive / Liquid Glass / Frosted Glass tokens, and AMOLED colors.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun VedicShieldAndPrivacySheet(
    config: VedicShieldConfig,
    stats: VedicShieldStats,
    currentSiteUrl: String,
    siteSessionBlockedCount: Int,
    globalForceDark: Boolean,
    onUpdateConfig: (VedicShieldConfig) -> Unit,
    onResetStats: () -> Unit,
    onApplyAndReloadSite: () -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val currentHost = remember(currentSiteUrl) { VedicShieldEngine.normalizeHost(currentSiteUrl) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ShieldHeroHeader(
                config = config,
                currentHost = currentHost,
                onApplyAndReloadSite = {
                    onApplyAndReloadSite()
                    onDismiss()
                },
            )

            ShieldStatsStripCard(
                stats = stats,
                onResetStats = onResetStats,
            )

            if (currentHost.isNotEmpty()) {
                ShieldPerSiteCard(
                    config = config,
                    host = currentHost,
                    siteSessionBlockedCount = siteSessionBlockedCount,
                    globalForceDark = globalForceDark,
                    onUpdateConfig = onUpdateConfig,
                    onApplyAndReload = {
                        onApplyAndReloadSite()
                        onDismiss()
                    },
                )
            }

            ShieldGlobalProtectionCard(
                config = config,
                onUpdateConfig = onUpdateConfig,
            )

            ShieldPrivacySecurityCard(
                config = config,
                onUpdateConfig = onUpdateConfig,
            )

            ShieldContentFilteringCard(
                config = config,
                onUpdateConfig = onUpdateConfig,
            )

            ShieldAllowedWebsitesCard(
                config = config,
                onUpdateConfig = onUpdateConfig,
            )

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            ) {
                Text("Done")
            }
        }
    }
}

@Composable
private fun ShieldHeroHeader(
    config: VedicShieldConfig,
    currentHost: String,
    onApplyAndReloadSite: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val effMode = if (currentHost.isNotEmpty()) config.effectiveModeForSite(currentHost) else config.effectiveGlobalMode()
    val paused = currentHost.isNotEmpty() && config.isTemporarilyPaused(currentHost)
    val remMin = if (paused) config.remainingPauseMinutes(currentHost) else 0

    val (pillBg, pillFg, pillText) = when {
        paused -> Triple(cs.secondaryContainer, cs.onSecondaryContainer, "PAUSED ON $currentHost (${remMin}m left)")
        effMode == VedicShieldMode.DISABLED && currentHost.isNotEmpty() ->
            Triple(cs.errorContainer, cs.onErrorContainer, "SHIELDS DOWN ON $currentHost")
        effMode == VedicShieldMode.DISABLED ->
            Triple(cs.errorContainer, cs.onErrorContainer, "SHIELD DISABLED GLOBALLY")
        effMode == VedicShieldMode.AGGRESSIVE && currentHost.isNotEmpty() ->
            Triple(cs.primaryContainer, cs.onPrimaryContainer, "AGGRESSIVE SHIELD ON $currentHost")
        effMode == VedicShieldMode.AGGRESSIVE ->
            Triple(cs.primaryContainer, cs.onPrimaryContainer, "AGGRESSIVE SHIELD ACTIVE")
        currentHost.isNotEmpty() ->
            Triple(cs.tertiaryContainer, cs.onTertiaryContainer, "BALANCED SHIELD ON $currentHost")
        else ->
            Triple(cs.tertiaryContainer, cs.onTertiaryContainer, "BALANCED SHIELD ACTIVE")
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(cs.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column {
                    Text(
                        text = "Vedic Shield & Privacy",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Ad blocking, anti-tracking & privacy controls tailored for Vedic",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
            if (currentHost.isNotEmpty()) {
                FilledTonalButton(
                    onClick = onApplyAndReloadSite,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("vedic_shield_reload_header_button"),
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reload")
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(999.dp),
            color = pillBg,
        ) {
            Text(
                text = pillText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = pillFg,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("vedic_shield_status_pill"),
            )
        }
    }
}

@Composable
private fun ShieldStatsStripCard(
    stats: VedicShieldStats,
    onResetStats: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    VedicSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Protection Statistics",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = cs.primary,
            )
            TextButton(
                onClick = onResetStats,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
            ) {
                Text("Reset")
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ShieldStatTile(value = stats.totalAllBlocked, label = "Total", modifier = Modifier.weight(1f))
            ShieldStatTile(value = stats.adsBlocked, label = "Ads", modifier = Modifier.weight(1f))
            ShieldStatTile(value = stats.trackersBlocked, label = "Trackers", modifier = Modifier.weight(1f))
            ShieldStatTile(value = stats.httpsUpgraded, label = "HTTPS", modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ShieldStatTile(
    value: Long,
    label: String,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = cs.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = cs.primary,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShieldPerSiteCard(
    config: VedicShieldConfig,
    host: String,
    siteSessionBlockedCount: Int,
    globalForceDark: Boolean,
    onUpdateConfig: (VedicShieldConfig) -> Unit,
    onApplyAndReload: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val baseHost = remember(host) { VedicShieldEngine.baseHost(host) }
    val effMode = config.effectiveModeForSite(host)
    val paused = config.isTemporarilyPaused(host)
    val remMin = config.remainingPauseMinutes(host)

    fun updateSiteOverride(transform: (VedicSiteShieldOverride) -> VedicSiteShieldOverride) {
        val current = config.siteOverrides[host] ?: VedicSiteShieldOverride()
        val updated = transform(current)
        onUpdateConfig(config.copy(siteOverrides = config.siteOverrides + (host to updated)))
    }

    VedicSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vedic_shield_site_card"),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "This Website · $host",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$siteSessionBlockedCount blocked items on this site this session",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                )
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = when {
                    paused -> cs.secondaryContainer
                    effMode == VedicShieldMode.DISABLED -> cs.errorContainer
                    effMode == VedicShieldMode.AGGRESSIVE -> cs.primaryContainer
                    else -> cs.tertiaryContainer
                },
            ) {
                Text(
                    text = when {
                        paused -> "Paused ${remMin}m"
                        effMode == VedicShieldMode.DISABLED -> "Off"
                        effMode == VedicShieldMode.AGGRESSIVE -> "Aggressive"
                        else -> "Balanced"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                VedicShieldMode.STANDARD to "Standard",
                VedicShieldMode.AGGRESSIVE to "Aggressive",
                VedicShieldMode.DISABLED to "Shields Off",
            ).forEach { (mode, label) ->
                FilterChip(
                    selected = !paused && effMode == mode,
                    onClick = {
                        val nextAllowed = if (mode == VedicShieldMode.DISABLED) {
                            config.allowedHosts + baseHost
                        } else {
                            config.allowedHosts - host - baseHost
                        }
                        val ov = (config.siteOverrides[host] ?: VedicSiteShieldOverride()).copy(
                            modeOverride = mode,
                            pausedUntilEpochMs = 0L,
                        )
                        onUpdateConfig(
                            config.copy(
                                allowedHosts = nextAllowed,
                                siteOverrides = config.siteOverrides + (host to ov),
                            ),
                        )
                    },
                    label = { Text(label) },
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    val nextUntil = if (paused) 0L else System.currentTimeMillis() + 30L * 60_000L
                    updateSiteOverride { it.copy(pausedUntilEpochMs = nextUntil) }
                },
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = if (paused) Icons.Outlined.PlayCircle else Icons.Outlined.PauseCircle,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(if (paused) "Resume" else "Pause 30m", maxLines = 1)
            }
            Button(
                onClick = onApplyAndReload,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Apply & Reload", maxLines = 1)
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = cs.outlineVariant.copy(alpha = 0.4f))

        ShieldToggleRow(
            icon = Icons.Outlined.Block,
            title = "Block Scripts on Site",
            subtitle = "Stop JavaScript execution for $host",
            checked = config.isBlockScriptsForSite(host),
            onCheckedChange = { v -> updateSiteOverride { it.copy(blockScriptsOverride = v) } },
        )
        ShieldToggleRow(
            icon = Icons.Outlined.Fingerprint,
            title = "Fingerprinting Defense",
            subtitle = "Protect canvas, WebGL & hardware identity",
            checked = config.isFingerprintProtectedForSite(host),
            onCheckedChange = { v -> updateSiteOverride { it.copy(fingerprintOverride = v) } },
        )
        ShieldToggleRow(
            icon = Icons.AutoMirrored.Outlined.OpenInNew,
            title = "Pop-up & Redirect Blocker",
            subtitle = "Block unwanted popups from $host",
            checked = config.isBlockPopupsForSite(host),
            onCheckedChange = { v -> updateSiteOverride { it.copy(blockPopupsOverride = v) } },
        )
        ShieldToggleRow(
            icon = Icons.Outlined.DarkMode,
            title = "Force Dark on Site",
            subtitle = "Override light theme styling on $host",
            checked = config.isForceDarkForSite(host, globalForceDark),
            onCheckedChange = { v -> updateSiteOverride { it.copy(forceDarkOverride = v) } },
        )

        Spacer(Modifier.height(6.dp))
        Text(
            text = "Cookies on $host",
            style = MaterialTheme.typography.labelMedium,
            color = cs.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(4.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val activeCookie = config.effectiveCookiePolicyForSite(host)
            VedicCookiePolicy.entries.forEach { policy ->
                FilterChip(
                    selected = activeCookie == policy,
                    onClick = { updateSiteOverride { it.copy(cookiePolicyOverride = policy) } },
                    label = { Text(policy.displayName) },
                )
            }
        }

        if (config.hasSiteOverride(host)) {
            TextButton(
                onClick = {
                    onUpdateConfig(
                        config.copy(
                            allowedHosts = config.allowedHosts - host - baseHost,
                            siteOverrides = config.siteOverrides - host - baseHost,
                        ),
                    )
                },
            ) {
                Text("Reset site to global defaults")
            }
        }
    }
}

@Composable
private fun ShieldGlobalProtectionCard(
    config: VedicShieldConfig,
    onUpdateConfig: (VedicShieldConfig) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val effectiveGlobal = config.effectiveGlobalMode()
    VedicSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        Text(
            text = "Protection Level",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = cs.primary,
        )
        Spacer(Modifier.height(6.dp))
        VedicShieldMode.entries.forEach { mode ->
            val selected = effectiveGlobal == mode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        onUpdateConfig(
                            config.copy(
                                globalMode = mode,
                                globalEnabled = mode != VedicShieldMode.DISABLED,
                            ),
                        )
                    }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = selected,
                    onClick = {
                        onUpdateConfig(
                            config.copy(
                                globalMode = mode,
                                globalEnabled = mode != VedicShieldMode.DISABLED,
                            ),
                        )
                    },
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(mode.displayName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(mode.subtitle, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = cs.outlineVariant.copy(alpha = 0.4f))
        ShieldToggleRow(
            icon = Icons.Outlined.VerifiedUser,
            title = "Allow essential site elements",
            subtitle = "Keep logins, CAPTCHAs, checkout forms & video playback working",
            checked = config.allowEssentialCompat,
            onCheckedChange = { onUpdateConfig(config.copy(allowEssentialCompat = it)) },
            testTag = "vedic_shield_essential_compat_switch",
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShieldPrivacySecurityCard(
    config: VedicShieldConfig,
    onUpdateConfig: (VedicShieldConfig) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    VedicSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        Text(
            text = "Privacy & Security",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = cs.primary,
        )
        Spacer(Modifier.height(6.dp))
        ShieldToggleRow(
            icon = Icons.Outlined.Shield,
            title = "Smart Anti-Tracking",
            subtitle = "Block analytics beacons & cross-site profiling",
            checked = config.blockTrackers,
            onCheckedChange = { onUpdateConfig(config.copy(blockTrackers = it)) },
            testTag = "vedic_shield_trackers_switch",
        )
        ShieldToggleRow(
            icon = Icons.AutoMirrored.Outlined.OpenInNew,
            title = "Block Pop-ups & Redirects",
            subtitle = "Stop background popups and deceptive tab hijacks",
            checked = config.blockPopups,
            onCheckedChange = { onUpdateConfig(config.copy(blockPopups = it)) },
        )
        ShieldToggleRow(
            icon = Icons.Outlined.Security,
            title = "Malicious & Unsafe Site Guard",
            subtitle = "Safe Browsing + block phishing & cryptojacking domains",
            checked = config.malwareProtection,
            onCheckedChange = { onUpdateConfig(config.copy(malwareProtection = it)) },
        )
        ShieldToggleRow(
            icon = Icons.Outlined.Fingerprint,
            title = "Fingerprinting Protection",
            subtitle = "Randomize canvas readback & flatten hardware traits",
            checked = config.fingerprintProtection,
            onCheckedChange = { onUpdateConfig(config.copy(fingerprintProtection = it)) },
        )
        ShieldToggleRow(
            icon = Icons.Outlined.Block,
            title = "Block Scripts (Strict)",
            subtitle = "Disable JavaScript globally; enable per site when needed",
            checked = config.blockScripts,
            onCheckedChange = { onUpdateConfig(config.copy(blockScripts = it)) },
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = cs.outlineVariant.copy(alpha = 0.4f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Outlined.Cookie, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp))
            Text("Cookie Policy", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(4.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            VedicCookiePolicy.entries.forEach { policy ->
                FilterChip(
                    selected = config.cookiePolicy == policy,
                    onClick = { onUpdateConfig(config.copy(cookiePolicy = policy)) },
                    label = { Text(policy.displayName) },
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Outlined.Https, contentDescription = null, tint = cs.primary, modifier = Modifier.size(16.dp))
            Text("HTTPS & Security", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(4.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            VedicHttpsMode.entries.forEach { mode ->
                FilterChip(
                    selected = config.httpsMode == mode,
                    onClick = { onUpdateConfig(config.copy(httpsMode = mode)) },
                    label = { Text(mode.displayName) },
                )
            }
        }
    }
}

@Composable
private fun ShieldContentFilteringCard(
    config: VedicShieldConfig,
    onUpdateConfig: (VedicShieldConfig) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    VedicSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        Text(
            text = "Content Filtering",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = cs.primary,
        )
        Spacer(Modifier.height(6.dp))
        ShieldToggleRow(
            icon = Icons.Outlined.FilterList,
            title = "Ad Network Rules",
            subtitle = "Block curated ad-network & banner endpoints",
            checked = config.filterAdRules,
            onCheckedChange = { onUpdateConfig(config.copy(filterAdRules = it)) },
        )
        ShieldToggleRow(
            icon = Icons.Outlined.FilterList,
            title = "Privacy Tracker Rules",
            subtitle = "Filter analytics SDKs, pixels & behavioral telemetry",
            checked = config.filterPrivacyRules,
            onCheckedChange = { onUpdateConfig(config.copy(filterPrivacyRules = it)) },
        )
        ShieldToggleRow(
            icon = Icons.Outlined.GppMaybe,
            title = "Hide Cookie & Consent Banners",
            subtitle = "Suppress intrusive CMP consent overlays cleanly",
            checked = config.filterAnnoyances,
            onCheckedChange = { onUpdateConfig(config.copy(filterAnnoyances = it)) },
        )
        ShieldToggleRow(
            icon = Icons.Outlined.LinkOff,
            title = "Strip Tracking URL Parameters",
            subtitle = "Remove utm_*, fbclid, gclid, igshid & ad click IDs",
            checked = config.stripTrackingParams,
            onCheckedChange = { onUpdateConfig(config.copy(stripTrackingParams = it)) },
        )
    }
}

@Composable
private fun ShieldAllowedWebsitesCard(
    config: VedicShieldConfig,
    onUpdateConfig: (VedicShieldConfig) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    var hostInput by remember { mutableStateOf("") }
    var hostError by remember { mutableStateOf<String?>(null) }

    VedicSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        Text(
            text = "Allowed Websites",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = cs.primary,
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = hostInput,
                onValueChange = {
                    hostInput = it
                    hostError = null
                },
                placeholder = { Text("e.g. example.com") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            FilledTonalButton(
                onClick = {
                    val base = VedicShieldEngine.baseHost(hostInput)
                    if (base.isEmpty() || !base.contains('.')) {
                        hostError = "Enter a valid domain like example.com"
                    } else {
                        onUpdateConfig(config.copy(allowedHosts = config.allowedHosts + base))
                        hostInput = ""
                        hostError = null
                    }
                },
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Allow")
            }
        }
        if (hostError != null) {
            Spacer(Modifier.height(4.dp))
            Text(hostError.orEmpty(), style = MaterialTheme.typography.labelSmall, color = cs.error)
        }
        Spacer(Modifier.height(8.dp))
        if (config.allowedHosts.isEmpty()) {
            Text(
                text = "No allowlisted websites yet",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                config.allowedHosts.sorted().forEach { allowed ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = cs.surfaceContainerHigh,
                        border = BorderStroke(0.8.dp, cs.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(allowed, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            IconButton(
                                onClick = {
                                    onUpdateConfig(
                                        config.copy(allowedHosts = config.allowedHosts - allowed),
                                    )
                                },
                                modifier = Modifier.sizeIn(minWidth = 36.dp, minHeight = 36.dp),
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove allowlisted site")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShieldToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
