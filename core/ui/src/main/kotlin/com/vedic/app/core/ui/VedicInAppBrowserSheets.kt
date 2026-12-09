package com.vedic.app.core.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DateFormat
import java.util.Date

/**
 * Recognizable custom brand emblem for every built-in and custom search engine.
 */
@Composable
internal fun BrowserSearchEngineGlyph(
    engine: BrowserSearchEngine,
    isIncognito: Boolean = false,
    isDarkSurface: Boolean = false,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val darkPalette = isIncognito || isDarkSurface
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        when (engine.id) {
            "duckduckgo" -> Canvas(Modifier.fillMaxSize()) { drawDuckDuckGoEmblem() }
            "google" -> Canvas(Modifier.fillMaxSize()) { drawGoogleGEmblem(darkPalette = darkPalette) }
            "google_ai" -> Canvas(Modifier.fillMaxSize()) { drawGoogleAiModeEmblem() }
            "startpage" -> Canvas(Modifier.fillMaxSize()) { drawStartpageEmblem() }
            "brave" -> Canvas(Modifier.fillMaxSize()) { drawBraveLionEmblem() }
            "wikipedia" -> Canvas(Modifier.fillMaxSize()) { drawWikipediaWEmblem(darkPalette = darkPalette) }
            "qwant" -> Canvas(Modifier.fillMaxSize()) { drawQwantQEmblem() }
            else -> {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = CircleShape,
                    color = if (darkPalette) Color(0xFF2B2834) else cs.secondaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = engine.name.firstOrNull()?.uppercase() ?: "?",
                            fontSize = (size.value * 0.50f).sp,
                            fontWeight = FontWeight.Bold,
                            color = if (darkPalette) Color(0xFFF3EFF7) else cs.onSecondaryContainer,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawDuckDuckGoEmblem() {
    val w = size.width
    val h = size.height
    drawCircle(color = Color(0xFFDE5833))
    // Subtle white duck head + neck silhouette
    val bodyPath = Path().apply {
        moveTo(w * 0.28f, h * 0.88f)
        cubicTo(w * 0.24f, h * 0.60f, w * 0.26f, h * 0.25f, w * 0.52f, h * 0.22f)
        cubicTo(w * 0.68f, h * 0.20f, w * 0.72f, h * 0.36f, w * 0.64f, h * 0.48f)
        cubicTo(w * 0.60f, h * 0.62f, w * 0.64f, h * 0.76f, w * 0.68f, h * 0.88f)
        close()
    }
    drawPath(bodyPath, color = Color.White)
    // Green collar bow
    drawCircle(
        color = Color(0xFF65BC46),
        radius = w * 0.11f,
        center = Offset(w * 0.48f, h * 0.76f),
    )
    // Signature yellow-orange duck beak pointing right
    val beakPath = Path().apply {
        moveTo(w * 0.58f, h * 0.40f)
        cubicTo(w * 0.80f, h * 0.36f, w * 0.88f, h * 0.44f, w * 0.84f, h * 0.51f)
        cubicTo(w * 0.78f, h * 0.57f, w * 0.62f, h * 0.55f, w * 0.56f, h * 0.50f)
        close()
    }
    drawPath(beakPath, color = Color(0xFFF5B700))
    // Dark duck eye
    drawCircle(
        color = Color(0xFF1D1B20),
        radius = w * 0.055f,
        center = Offset(w * 0.53f, h * 0.36f),
    )
}

private fun DrawScope.drawGoogleGEmblem(darkPalette: Boolean) {
    val w = size.width
    val h = size.height
    drawCircle(color = if (darkPalette) Color(0xFF202124) else Color.White)
    if (!darkPalette) {
        drawCircle(
            color = Color(0x26000000),
            style = Stroke(width = w * 0.04f),
        )
    }
    val ringPad = w * 0.23f
    val arcSize = Size(w - ringPad * 2f, h - ringPad * 2f)
    val topLeft = Offset(ringPad, ringPad)
    val stroke = Stroke(width = w * 0.16f, cap = StrokeCap.Butt)

    // Red top arc
    drawArc(Color(0xFFEA4335), startAngle = 200f, sweepAngle = 122f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
    // Yellow left arc
    drawArc(Color(0xFFFBBC05), startAngle = 140f, sweepAngle = 62f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
    // Green bottom arc
    drawArc(Color(0xFF34A853), startAngle = 28f, sweepAngle = 114f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
    // Blue right arc
    drawArc(Color(0xFF4285F4), startAngle = -4f, sweepAngle = 36f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
    // Blue G horizontal crossbar
    drawLine(
        color = Color(0xFF4285F4),
        start = Offset(w * 0.50f, h * 0.50f),
        end = Offset(w * 0.84f, h * 0.50f),
        strokeWidth = w * 0.155f,
        cap = StrokeCap.Butt,
    )
}

private fun DrawScope.drawGoogleAiModeEmblem() {
    val w = size.width
    val h = size.height
    drawCircle(color = Color(0xFF141824))
    val ringPad = w * 0.10f
    drawArc(
        brush = Brush.sweepGradient(
            listOf(
                Color(0xFF4285F4),
                Color(0xFF34A853),
                Color(0xFFFBBC05),
                Color(0xFFEA4335),
                Color(0xFF4285F4),
            ),
        ),
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(ringPad, ringPad),
        size = Size(w - ringPad * 2f, h - ringPad * 2f),
        style = Stroke(width = w * 0.11f),
    )
    // Google AI 4-point Gemini sparkle star
    val cx = w * 0.50f
    val cy = h * 0.50f
    val rOuter = w * 0.29f
    val starPath = Path().apply {
        moveTo(cx, cy - rOuter)
        quadraticTo(cx, cy, cx + rOuter, cy)
        quadraticTo(cx, cy, cx, cy + rOuter)
        quadraticTo(cx, cy, cx - rOuter, cy)
        quadraticTo(cx, cy, cx, cy - rOuter)
        close()
    }
    drawPath(
        path = starPath,
        brush = Brush.linearGradient(
            listOf(Color.White, Color(0xFFA8C7FA)),
        ),
    )
}

private fun DrawScope.drawStartpageEmblem() {
    val w = size.width
    val h = size.height
    drawCircle(
        brush = Brush.linearGradient(
            listOf(Color(0xFF6573FF), Color(0xFF4348B8)),
        ),
    )
    val strokeW = w * 0.12f
    val ringPad = w * 0.25f
    drawArc(
        color = Color.White,
        startAngle = 145f,
        sweepAngle = 215f,
        useCenter = false,
        topLeft = Offset(ringPad, ringPad),
        size = Size(w - ringPad * 2f, h - ringPad * 2f),
        style = Stroke(width = strokeW, cap = StrokeCap.Round),
    )
    drawLine(
        color = Color.White,
        start = Offset(w * 0.62f, h * 0.62f),
        end = Offset(w * 0.77f, h * 0.77f),
        strokeWidth = strokeW,
        cap = StrokeCap.Round,
    )
    drawCircle(
        color = Color(0xFF5CE1E6),
        radius = w * 0.085f,
        center = Offset(w * 0.62f, h * 0.36f),
    )
}

private fun DrawScope.drawBraveLionEmblem() {
    val w = size.width
    val h = size.height
    drawCircle(
        brush = Brush.verticalGradient(
            listOf(Color(0xFFFF4D1D), Color(0xFFD92B1C)),
        ),
    )
    // Iconic faceted Brave Lion shield silhouette
    val head = Path().apply {
        moveTo(w * 0.26f, h * 0.30f)
        lineTo(w * 0.36f, h * 0.22f)
        lineTo(w * 0.50f, h * 0.28f)
        lineTo(w * 0.64f, h * 0.22f)
        lineTo(w * 0.74f, h * 0.30f)
        lineTo(w * 0.77f, h * 0.52f)
        lineTo(w * 0.66f, h * 0.74f)
        lineTo(w * 0.50f, h * 0.83f)
        lineTo(w * 0.34f, h * 0.74f)
        lineTo(w * 0.23f, h * 0.52f)
        close()
    }
    drawPath(head, color = Color.White)
    // Inner lion brow + nose bridge accent
    val bridge = Path().apply {
        moveTo(w * 0.35f, h * 0.42f)
        lineTo(w * 0.50f, h * 0.48f)
        lineTo(w * 0.65f, h * 0.42f)
        lineTo(w * 0.56f, h * 0.59f)
        lineTo(w * 0.50f, h * 0.67f)
        lineTo(w * 0.44f, h * 0.59f)
        close()
    }
    drawPath(bridge, color = Color(0xFFFB542B))
}

private fun DrawScope.drawWikipediaWEmblem(darkPalette: Boolean) {
    val w = size.width
    val h = size.height
    val bg = if (darkPalette) Color(0xFF2B2A33) else Color(0xFFF3F1EA)
    val ink = if (darkPalette) Color(0xFFF3EFF7) else Color(0xFF1E1D21)
    drawCircle(color = bg)
    drawCircle(color = ink.copy(alpha = 0.24f), style = Stroke(width = w * 0.04f))
    // Crossed classical W stroke
    val sw = w * 0.095f
    val wPath = Path().apply {
        moveTo(w * 0.22f, h * 0.33f)
        lineTo(w * 0.39f, h * 0.72f)
        lineTo(w * 0.56f, h * 0.33f)
        moveTo(w * 0.44f, h * 0.33f)
        lineTo(w * 0.61f, h * 0.72f)
        lineTo(w * 0.78f, h * 0.33f)
    }
    drawPath(
        path = wPath,
        color = ink,
        style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    // Serif horizontal caps
    drawLine(ink, Offset(w * 0.18f, h * 0.32f), Offset(w * 0.29f, h * 0.32f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
    drawLine(ink, Offset(w * 0.71f, h * 0.32f), Offset(w * 0.82f, h * 0.32f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
}

private fun DrawScope.drawQwantQEmblem() {
    val w = size.width
    val h = size.height
    drawCircle(color = Color(0xFF1D4ED8))
    val ringPad = w * 0.24f
    val strokeW = w * 0.14f
    drawArc(
        brush = Brush.sweepGradient(
            listOf(
                Color(0xFF60A5FA),
                Color(0xFFF472B6),
                Color(0xFFFBBF24),
                Color(0xFF60A5FA),
            ),
        ),
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(ringPad, ringPad),
        size = Size(w - ringPad * 2f, h - ringPad * 2f),
        style = Stroke(width = strokeW),
    )
    drawLine(
        color = Color.White,
        start = Offset(w * 0.58f, h * 0.58f),
        end = Offset(w * 0.78f, h * 0.78f),
        strokeWidth = strokeW,
        cap = StrokeCap.Round,
    )
}

/**
 * Compact Firefox-style inline Search Engine Dropdown chip:
 * - Collapsed pill shows ONLY the search engine icon (+ subtle dropdown arrow), no verbose engine name
 * - Expanded menu shows BOTH each engine's distinctive icon and full engine name
 */
@Composable
internal fun BrowserSearchEngineDropdownChip(
    activeEngine: BrowserSearchEngine,
    allEngines: List<BrowserSearchEngine>,
    isIncognito: Boolean,
    isDarkSurface: Boolean = false,
    onSelectEngine: (BrowserSearchEngine) -> Unit,
    onAddCustomEngine: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(16.dp),
            color = when {
                isIncognito -> Color(0xFF2D273B)
                isDarkSurface -> Color(0xFF222129)
                else -> cs.primaryContainer.copy(alpha = 0.72f)
            },
            modifier = Modifier
                .semantics { contentDescription = "Search engine: ${activeEngine.name}" }
                .testTag("browser_search_engine_dropdown"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                BrowserSearchEngineGlyph(
                    engine = activeEngine,
                    isIncognito = isIncognito,
                    isDarkSurface = isDarkSurface,
                    size = 18.dp,
                )
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "Choose search engine",
                    tint = when {
                        isIncognito -> Color(0xFFCBC4D6)
                        isDarkSurface -> Color(0xFFE6DFD6)
                        else -> cs.onPrimaryContainer
                    },
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            allEngines.forEach { engine ->
                val isSelected = engine.id == activeEngine.id
                DropdownMenuItem(
                    text = {
                        Text(
                            text = engine.name,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                    leadingIcon = {
                        BrowserSearchEngineGlyph(
                            engine = engine,
                            isIncognito = isIncognito,
                            isDarkSurface = isDarkSurface,
                            size = 20.dp,
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = cs.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        onSelectEngine(engine)
                    },
                )
            }
            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
            DropdownMenuItem(
                text = { Text("Add Custom Engine…") },
                leadingIcon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                onClick = {
                    expanded = false
                    onAddCustomEngine()
                },
            )
        }
    }
}

/**
 * Clean, customizable New Tab Start Page for Vedic Research Browser.
 * Defaults to a distraction-free layout with Vedic emblem, search engine dropdown, and search bar.
 */
@Composable
internal fun BrowserNewTabStartPage(
    isIncognito: Boolean,
    preferences: BrowserPreferences,
    bookmarks: List<BrowserBookmark>,
    recentSearchHistory: List<BrowserSearchHistoryEntry>,
    isDarkSurface: Boolean = false,
    isAmoled: Boolean,
    onSelectEngine: (BrowserSearchEngine) -> Unit,
    onToggleIncognitoLock: (Boolean) -> Unit = {},
    onOpenBrowserSettings: (focusCustomEngine: Boolean) -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val activeEngine = preferences.activeSearchEngine()
    var searchInput by remember(isIncognito) { mutableStateOf("") }
    val darkMode = isIncognito || isDarkSurface || isAmoled
    val bgColor = when {
        isIncognito && isAmoled -> Color.Black
        isIncognito -> Color(0xFF14131A)
        isAmoled -> Color.Black
        darkMode -> Color(0xFF111114)
        else -> cs.background
    }
    val cardBg = when {
        isIncognito && isAmoled -> Color(0xFF14121C)
        isIncognito -> Color(0xFF1E1B28)
        isAmoled -> Color(0xFF121216)
        darkMode -> Color(0xFF1C1B20)
        else -> cs.surfaceContainerHigh
    }
    val secondaryCardBg = when {
        isAmoled -> Color(0xFF0D0D11)
        isIncognito -> Color(0xFF1B1824)
        darkMode -> Color(0xFF18171C)
        else -> cs.surfaceContainerLow
    }
    val cardBorderColor = when {
        isIncognito -> Color(0xFF473E5C)
        isAmoled -> Color(0xFF33333D)
        darkMode -> Color(0xFF3A3842)
        else -> cs.outlineVariant.copy(alpha = 0.55f)
    }
    val titleColor = when {
        isIncognito -> Color(0xFFF3EFF7)
        darkMode -> Color(0xFFF4EFE8)
        else -> cs.onBackground
    }
    val mutedColor = when {
        isIncognito -> Color(0xFFCBC4D6)
        darkMode -> Color(0xFFB7AFA5)
        else -> cs.onSurfaceVariant
    }
    val accentColor = when {
        isIncognito -> Color(0xFFD0BCFF)
        darkMode -> Color(0xFFFFB68B)
        else -> cs.primary
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = 18.dp,
                vertical = if (preferences.homeStyle == BrowserHomeStyle.MINIMAL) 44.dp else 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item(key = "ntp_top_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { onOpenBrowserSettings(false) },
                        modifier = Modifier
                            .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                            .testTag("browser_home_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Browser settings",
                            tint = mutedColor,
                        )
                    }
                }
            }

            if (preferences.homeStyle != BrowserHomeStyle.MINIMAL || isIncognito) {
                item(key = "ntp_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = if (preferences.homeStyle == BrowserHomeStyle.CLEAN) 24.dp else 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (isIncognito) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFF2B2438)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VisibilityOff,
                                    contentDescription = "Incognito",
                                    tint = Color(0xFFD0BCFF),
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                            Text(
                                text = "You've gone Incognito",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = titleColor,
                            )
                            Text(
                                text = "Vedic won't save browsing history, searches, cookies, or form entries from private tabs.",
                                style = MaterialTheme.typography.bodySmall,
                                color = mutedColor,
                                modifier = Modifier.padding(horizontal = 12.dp),
                            )
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = cardBg,
                                border = BorderStroke(0.8.dp, cardBorderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleIncognitoLock(!preferences.lockIncognitoWhenLeaving) }
                                    .testTag("browser_incognito_ntp_lock_card"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Lock,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Lock Incognito tabs",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = titleColor,
                                        )
                                        Text(
                                            text = "Ask for fingerprint or passcode when entering or returning",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = mutedColor,
                                        )
                                    }
                                    Switch(
                                        checked = preferences.lockIncognitoWhenLeaving,
                                        onCheckedChange = onToggleIncognitoLock,
                                        modifier = Modifier.testTag("browser_incognito_ntp_lock_switch"),
                                    )
                                }
                            }
                        } else {
                            VedicDynamicAppLogo(
                                size = 58.dp,
                                shape = RoundedCornerShape(18.dp),
                                borderColor = cs.primary.copy(alpha = 0.35f),
                                contentDescription = "Vedic Research Browser",
                            )
                            Text(
                                text = "Vedic Research",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = titleColor,
                            )
                        }
                    }
                }
            }

            item(key = "ntp_search") {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("browser_ntp_search_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BrowserSearchEngineDropdownChip(
                            activeEngine = activeEngine,
                            allEngines = preferences.allSearchEngines(),
                            isIncognito = isIncognito,
                            isDarkSurface = darkMode,
                            onSelectEngine = onSelectEngine,
                            onAddCustomEngine = { onOpenBrowserSettings(true) },
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchInput.isEmpty()) {
                                Text(
                                    text = "Search ${activeEngine.name} or enter URL…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = mutedColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            BasicTextField(
                                value = searchInput,
                                onValueChange = { searchInput = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = titleColor),
                                cursorBrush = SolidColor(accentColor),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        if (searchInput.isNotBlank()) {
                                            onNavigate(searchInput)
                                        }
                                    },
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("browser_ntp_search_input"),
                            )
                        }
                        if (searchInput.isNotBlank()) {
                            IconButton(
                                onClick = { onNavigate(searchInput) },
                                modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = "Search or open",
                                    tint = accentColor,
                                )
                            }
                        }
                    }
                }
            }

            // Recent searches quick chips when non-incognito & in Standard/Clean mode with matches while typing
            if (!isIncognito && searchInput.isNotBlank()) {
                val matchingSearches = recentSearchHistory
                    .filter { it.query.contains(searchInput.trim(), ignoreCase = true) }
                    .take(4)
                if (matchingSearches.isNotEmpty()) {
                    items(matchingSearches, key = { "ntp_hist_${it.id}" }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onNavigate(item.query) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Outlined.History, contentDescription = null, tint = mutedColor, modifier = Modifier.size(16.dp))
                            Text(
                                text = item.query,
                                style = MaterialTheme.typography.bodyMedium,
                                color = titleColor,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Optional Quick Links & User Bookmarks when enabled in Browser Settings / Research Hub mode
            if (!isIncognito && preferences.homeStyle != BrowserHomeStyle.MINIMAL) {
                val userBookmarks = bookmarks.filterNot { it.isSacredPreset }
                if (preferences.showBookmarksOnHome && userBookmarks.isNotEmpty()) {
                    item(key = "ntp_saved_bookmarks_title") {
                        Text(
                            text = "Saved Bookmarks",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor,
                        )
                    }
                    items(userBookmarks.take(6), key = { "ntp_bm_${it.url}" }) { bm ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = secondaryCardBg,
                            border = BorderStroke(0.8.dp, cardBorderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigate(bm.url) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Outlined.Bookmark, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bm.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = titleColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = extractBrowserHost(bm.url),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = mutedColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                if (preferences.showQuickLinksOnHome) {
                    item(key = "ntp_quick_links_title") {
                        Text(
                            text = "Sacred & Scholarly Archives",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor,
                        )
                    }
                    item(key = "ntp_quick_links_grid") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            VEDIC_QUICK_LINKS.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    pair.forEach { link ->
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = secondaryCardBg,
                                            border = BorderStroke(0.8.dp, cardBorderColor),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onNavigate(link.url) },
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Text(
                                                    text = link.title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = titleColor,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = link.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = mutedColor,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Upgraded Mobile Tab Switcher:
 * - Clean `+` icon button instead of "New Tab" full-text button
 * - Dedicated Incognito tab switcher filter + new Incognito tab action
 * - Horizontal swipe-to-close gesture per tab card (paired with 5-second Undo bar in parent)
 * - "Close Others" removed as requested
 */
@Composable
internal fun BrowserTabSwitcherOverlay(
    tabs: List<BrowserTabState>,
    activeTabId: String,
    isIncognitoLocked: Boolean,
    isDarkSurface: Boolean = false,
    isAmoled: Boolean,
    recentlyClosedTabTitle: String?,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onUndoCloseTab: () -> Unit,
    onDuplicateTab: (BrowserTabState) -> Unit,
    onNewTab: (incognito: Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val activeTab = tabs.firstOrNull { it.id == activeTabId }
    var viewingIncognitoSection by remember(activeTab?.isIncognito) {
        mutableStateOf(activeTab?.isIncognito == true)
    }
    val normalTabs = remember(tabs.toList()) { tabs.filterNot { it.isIncognito } }
    val incognitoTabs = remember(tabs.toList()) { tabs.filter { it.isIncognito } }
    val shownTabs = if (viewingIncognitoSection) incognitoTabs else normalTabs

    val darkPalette = viewingIncognitoSection || isDarkSurface || isAmoled
    val bgColor = when {
        viewingIncognitoSection && isAmoled -> Color.Black
        viewingIncognitoSection -> Color(0xFF14131A)
        isAmoled -> Color.Black
        darkPalette -> Color(0xFF111114)
        else -> cs.background
    }
    val headerInk = when {
        viewingIncognitoSection -> Color(0xFFF3EFF7)
        darkPalette -> Color(0xFFF3EDE6)
        else -> cs.onSurface
    }
    val headerMutedInk = when {
        viewingIncognitoSection -> Color(0xFFCBC4D6)
        darkPalette -> Color(0xFFB7AFA5)
        else -> cs.onSurfaceVariant
    }
    val headerAccent = when {
        viewingIncognitoSection -> Color(0xFFD0BCFF)
        darkPalette -> Color(0xFFFFB68B)
        else -> cs.primary
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = bgColor,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                                .testTag("browser_tabs_done_button"),
                        ) {
                            Icon(
                                Icons.Outlined.Close,
                                contentDescription = "Close tab switcher",
                                tint = headerInk,
                            )
                        }
                        FilterChip(
                            selected = !viewingIncognitoSection,
                            onClick = { viewingIncognitoSection = false },
                            label = { Text("${normalTabs.size}") },
                            leadingIcon = { Icon(Icons.Outlined.Public, contentDescription = "Normal tabs", modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("browser_tabs_filter_normal"),
                        )
                        FilterChip(
                            selected = viewingIncognitoSection,
                            onClick = { viewingIncognitoSection = true },
                            label = { Text("${incognitoTabs.size}") },
                            leadingIcon = { Icon(Icons.Outlined.VisibilityOff, contentDescription = "Incognito tabs", modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("browser_tabs_filter_incognito"),
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.sizeIn(minWidth = 42.dp, minHeight = 42.dp),
                        ) {
                            Icon(
                                Icons.Outlined.Settings,
                                contentDescription = "Browser settings",
                                tint = headerMutedInk,
                            )
                        }
                        IconButton(
                            onClick = {
                                viewingIncognitoSection = true
                                onNewTab(true)
                            },
                            modifier = Modifier
                                .sizeIn(minWidth = 42.dp, minHeight = 42.dp)
                                .testTag("browser_tabs_new_incognito_button"),
                        ) {
                            Icon(
                                Icons.Outlined.VisibilityOff,
                                contentDescription = "New Incognito tab",
                                tint = headerAccent,
                            )
                        }
                        FilledTonalIconButton(
                            onClick = { onNewTab(viewingIncognitoSection) },
                            modifier = Modifier
                                .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                                .testTag("browser_tabs_new_tab_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = if (viewingIncognitoSection) "New Incognito tab" else "New tab",
                            )
                        }
                    }
                }

                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))

                if (shownTabs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = if (viewingIncognitoSection) Icons.Outlined.VisibilityOff else Icons.Outlined.Public,
                                contentDescription = null,
                                tint = if (viewingIncognitoSection) Color(0xFFD0BCFF) else cs.primary,
                                modifier = Modifier.size(44.dp),
                            )
                            Text(
                                text = if (viewingIncognitoSection) "No Incognito tabs open" else "No regular tabs open",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (viewingIncognitoSection) Color(0xFFF3EFF7) else cs.onBackground,
                            )
                            FilledTonalButton(onClick = { onNewTab(viewingIncognitoSection) }) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (viewingIncognitoSection) "Open Incognito Tab" else "Open Tab")
                            }
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 84.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(shownTabs, key = { it.id }) { tab ->
                            SwipeableBrowserTabCard(
                                tab = tab,
                                isActive = tab.id == activeTabId,
                                hidePrivatePreview = tab.isIncognito && isIncognitoLocked,
                                isDarkSurface = darkPalette,
                                isAmoled = isAmoled,
                                onSelect = { onSelectTab(tab.id) },
                                onClose = { onCloseTab(tab.id) },
                                onDuplicate = { onDuplicateTab(tab) },
                            )
                        }
                    }
                }
            }

            // 5-Second Undo Notification Banner inside Tab Switcher
            AnimatedVisibility(
                visible = recentlyClosedTabTitle != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cs.inverseSurface,
                    contentColor = cs.inverseOnSurface,
                    tonalElevation = 6.dp,
                    modifier = Modifier.testTag("browser_tab_undo_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Closed ${recentlyClosedTabTitle.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        TextButton(
                            onClick = onUndoCloseTab,
                            modifier = Modifier.testTag("browser_tab_undo_button"),
                        ) {
                            Text(
                                text = "UNDO",
                                fontWeight = FontWeight.Bold,
                                color = cs.inversePrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeableBrowserTabCard(
    tab: BrowserTabState,
    isActive: Boolean,
    hidePrivatePreview: Boolean,
    isDarkSurface: Boolean = false,
    isAmoled: Boolean = false,
    onSelect: () -> Unit,
    onClose: () -> Unit,
    onDuplicate: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val darkCard = tab.isIncognito || isDarkSurface || isAmoled
    val latestOnClose by rememberUpdatedState(onClose)
    val dismissState = rememberSwipeToDismissBoxState()
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.StartToEnd ||
            dismissState.currentValue == SwipeToDismissBoxValue.EndToStart
        ) {
            latestOnClose()
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val activeSwipeDir = dismissState.dismissDirection
            if (activeSwipeDir != SwipeToDismissBoxValue.Settled) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = cs.errorContainer,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp),
                        contentAlignment = if (activeSwipeDir == SwipeToDismissBoxValue.StartToEnd) {
                            Alignment.CenterStart
                        } else {
                            Alignment.CenterEnd
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Swipe to close tab",
                            tint = cs.onErrorContainer,
                        )
                    }
                }
            }
        },
    ) {
        val cardBg = when {
            tab.isIncognito && isActive -> Color(0xFF2B243D)
            tab.isIncognito -> if (isAmoled) Color(0xFF14121C) else Color(0xFF1D1A28)
            darkCard && isActive -> if (isAmoled) Color(0xFF1A1922) else Color(0xFF26232D)
            darkCard -> if (isAmoled) Color(0xFF0E0E12) else Color(0xFF18171C)
            isActive -> cs.primaryContainer.copy(alpha = 0.42f).compositeOver(cs.surface)
            else -> cs.surfaceContainerLow
        }
        val headerStripBg = when {
            tab.isIncognito -> Color(0xFF282238)
            darkCard && isActive -> if (isAmoled) Color(0xFF24222D) else Color(0xFF2E2A36)
            darkCard -> if (isAmoled) Color(0xFF15151B) else Color(0xFF222027)
            isActive -> cs.primaryContainer.copy(alpha = 0.65f).compositeOver(cs.surface)
            else -> cs.surfaceContainerHigh
        }
        val activeInk = when {
            tab.isIncognito -> Color(0xFFD0BCFF)
            darkCard -> Color(0xFFFFB68B)
            else -> cs.primary
        }
        val primaryInk = when {
            tab.isIncognito -> Color(0xFFF3EFF7)
            darkCard -> Color(0xFFF3EDE6)
            else -> cs.onSurface
        }
        val mutedInk = when {
            tab.isIncognito -> Color(0xFFCBC4D6)
            darkCard -> Color(0xFFB7AFA5)
            else -> cs.onSurfaceVariant
        }
        val titleText = when {
            hidePrivatePreview -> "Locked Incognito Tab"
            else -> tab.title.ifBlank { if (tab.isIncognito) "Incognito" else "New Tab" }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = cardBg,
            border = BorderStroke(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) activeInk else if (darkCard) Color(0xFF34343D) else cs.outlineVariant.copy(alpha = 0.55f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .clickable(onClick = onSelect)
                .testTag("browser_tab_card_${tab.id}"),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerStripBg)
                        .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = when {
                            tab.isIncognito -> Icons.Outlined.VisibilityOff
                            tab.isNewTabPage -> Icons.Outlined.Search
                            tab.url.startsWith("https://", ignoreCase = true) -> Icons.Outlined.Lock
                            else -> Icons.Outlined.Public
                        },
                        contentDescription = null,
                        tint = activeInk,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        color = primaryInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close tab $titleText",
                            tint = mutedInk,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = when {
                                hidePrivatePreview -> "Tap to unlock private view"
                                tab.isNewTabPage -> if (tab.isIncognito) "Private Start Page" else "Start Page"
                                else -> extractBrowserHost(tab.url)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = activeInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!tab.isNewTabPage && !hidePrivatePreview) {
                            Text(
                                text = tab.url,
                                style = MaterialTheme.typography.labelSmall,
                                color = mutedInk,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (tab.isDesktopMode) {
                                Icon(
                                    imageVector = Icons.Outlined.DesktopWindows,
                                    contentDescription = "Desktop mode active",
                                    tint = activeInk,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                            if (tab.textZoomPercent != 100) {
                                Text(
                                    text = "${tab.textZoomPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = activeInk,
                                )
                            }
                        }
                        if (!tab.isNewTabPage && !hidePrivatePreview) {
                            IconButton(
                                onClick = onDuplicate,
                                modifier = Modifier.sizeIn(minWidth = 36.dp, minHeight = 36.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Duplicate tab",
                                    tint = mutedInk,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Inline Find-in-Page bar rendered directly beneath the omnibox.
 */
@Composable
internal fun BrowserFindInPageBar(
    query: String,
    activeMatchOrdinal: Int,
    totalMatches: Int,
    onQueryChange: (String) -> Unit,
    onFindPrev: () -> Unit,
    onFindNext: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = cs.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(18.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(text = "Find in page…", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurface),
                    cursorBrush = SolidColor(cs.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onFindNext() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("browser_find_input"),
                )
            }
            if (query.isNotEmpty()) {
                val matchLabel = if (totalMatches > 0) "${activeMatchOrdinal + 1}/$totalMatches" else "0/0"
                Text(text = matchLabel, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
            IconButton(onClick = onFindPrev, enabled = totalMatches > 0, modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp)) {
                Icon(Icons.Outlined.KeyboardArrowUp, contentDescription = "Previous match")
            }
            IconButton(onClick = onFindNext, enabled = totalMatches > 0, modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp)) {
                Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Next match")
            }
            IconButton(onClick = onClose, modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp)) {
                Icon(Icons.Outlined.Close, contentDescription = "Close find in page")
            }
        }
    }
}

/**
 * Combined Bookmarks, Browsing History & Search History bottom sheet with granular Clear Data dialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BrowserBookmarksAndHistorySheet(
    bookmarks: List<BrowserBookmark>,
    history: List<BrowserHistoryEntry>,
    searchHistory: List<BrowserSearchHistoryEntry>,
    onOpenUrl: (String) -> Unit,
    onRunSearchQuery: (String) -> Unit,
    onOpenInNewTab: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onRemoveSearchEntry: (String) -> Unit,
    onClearHistoryData: (range: BrowserHistoryRange, clearBrowsing: Boolean, clearSearch: Boolean, clearSiteData: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    var selectedSection by remember { mutableIntStateOf(0) } // 0 = Bookmarks, 1 = History, 2 = Searches
    var showClearDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(
                    selected = selectedSection == 0,
                    onClick = { selectedSection = 0 },
                    label = { Text("Bookmarks") },
                    leadingIcon = { Icon(Icons.Outlined.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
                FilterChip(
                    selected = selectedSection == 1,
                    onClick = { selectedSection = 1 },
                    label = { Text("History (${history.size})") },
                    leadingIcon = { Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
                FilterChip(
                    selected = selectedSection == 2,
                    onClick = { selectedSection = 2 },
                    label = { Text("Searches (${searchHistory.size})") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
            }

            if (selectedSection != 0 && (history.isNotEmpty() || searchHistory.isNotEmpty())) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.testTag("browser_open_clear_history_dialog"),
                    ) {
                        Text("Clear History…")
                    }
                }
            }

            when (selectedSection) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(bookmarks, key = { "bm_${it.url}" }) { bm ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = cs.surfaceContainerLow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onOpenUrl(bm.url)
                                        onDismiss()
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = bm.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = extractBrowserHost(bm.url),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = cs.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            onOpenInNewTab(bm.url)
                                            onDismiss()
                                        },
                                        modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp),
                                    ) {
                                        Icon(Icons.Outlined.Add, contentDescription = "Open in new tab", modifier = Modifier.size(18.dp))
                                    }
                                    if (!bm.isSacredPreset) {
                                        IconButton(
                                            onClick = { onRemoveBookmark(bm.url) },
                                            modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp),
                                        ) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove bookmark", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (history.isEmpty()) {
                        EmptyHistoryBox("No pages visited yet.")
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(history, key = { "${it.url}_${it.visitedAtMillis}" }) { item ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = cs.surfaceContainerLow,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onOpenUrl(item.url)
                                            onDismiss()
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${extractBrowserHost(item.url)} · ${formatShortTimestamp(item.visitedAtMillis)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = cs.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                onOpenInNewTab(item.url)
                                                onDismiss()
                                            },
                                            modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp),
                                        ) {
                                            Icon(Icons.Outlined.Add, contentDescription = "Open in new tab", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (searchHistory.isEmpty()) {
                        EmptyHistoryBox("No search queries saved yet.")
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(searchHistory, key = { it.id }) { item ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = cs.surfaceContainerLow,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onRunSearchQuery(item.query)
                                            onDismiss()
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Outlined.Search, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.query,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${item.engineId} · ${formatShortTimestamp(item.searchedAtMillis)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = cs.onSurfaceVariant,
                                            )
                                        }
                                        IconButton(
                                            onClick = { onRemoveSearchEntry(item.id) },
                                            modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
                                        ) {
                                            Icon(Icons.Outlined.Close, contentDescription = "Delete search entry", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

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

    if (showClearDialog) {
        BrowserClearHistoryDialog(
            initialSelectBrowsing = selectedSection == 1,
            initialSelectSearch = selectedSection == 2,
            onConfirmClear = onClearHistoryData,
            onDismiss = { showClearDialog = false },
        )
    }
}

@Composable
private fun EmptyHistoryBox(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun formatShortTimestamp(epochMillis: Long): String = runCatching {
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(epochMillis))
}.getOrDefault("")
