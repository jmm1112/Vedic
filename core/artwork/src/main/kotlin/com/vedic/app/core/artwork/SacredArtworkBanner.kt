package com.vedic.app.core.artwork

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import com.vedic.app.core.model.AnimationIntensity
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Contextual scripture artwork banner combining distinct bundled classical Indian paintings
 * matched to each scripture's main characters and spiritual theme with an offline procedural
 * Sacred Mandala Canvas fallback.
 */
@Composable
fun SacredArtworkBanner(
    chapterNumber: Int?,
    sectionTitle: String,
    borderColor: Color,
    modifier: Modifier = Modifier,
    scriptureId: String? = null,
    scriptureCategory: String = "",
    scriptureTitle: String = "",
) {
    val artwork = remember(scriptureId, scriptureCategory, scriptureTitle, chapterNumber) {
        ScriptureArtworkCatalog.resolveForScripture(
            scriptureId = scriptureId,
            scriptureCategory = scriptureCategory,
            scriptureTitle = scriptureTitle,
            chapterNumber = chapterNumber,
        )
    }
    val context = LocalContext.current
    val drawableResId = remember(artwork.drawableName, context.packageName) {
        runCatching {
            val primary = context.resources.getIdentifier(artwork.drawableName, "drawable", context.packageName)
            if (primary != 0) {
                primary
            } else {
                context.resources.getIdentifier(
                    "art_bhagavad_gita_1796662580103",
                    "drawable",
                    context.packageName,
                )
            }
        }.getOrDefault(0)
    }
    val themeConfig = LocalVedicThemeConfig.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val animateEnabled =
        themeConfig.animationIntensity != AnimationIntensity.REDUCED &&
            lifecycleState.isAtLeast(Lifecycle.State.STARTED)

    var showAttributionDialog by remember { mutableStateOf(false) }

    val pulsePhase = if (animateEnabled && drawableResId == 0) {
        val transition = rememberInfiniteTransition(label = "artwork-ambient")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "sun-ray-phase",
        )
        value
    } else {
        0.25f
    }

    val accentColor = Color(artwork.accentHex.toInt())

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(192.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { showAttributionDialog = true },
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, borderColor),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            OfflineSacredCanvas(
                accentColor = accentColor,
                phase = pulsePhase,
                modifier = Modifier.fillMaxSize(),
            )

            if (drawableResId != 0) {
                Image(
                    painter = painterResource(id = drawableResId),
                    contentDescription = "${artwork.title} — ${artwork.charactersOrTheme}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.06f),
                                Color.Black.copy(alpha = 0.24f),
                                Color.Black.copy(alpha = 0.78f),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp),
            ) {
                Text(
                    text = sectionTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFFFE4B5),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    ) {
                        Text(
                            text = artwork.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = artwork.charactersOrTheme,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.58f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "Artwork theme & details",
                                tint = Color(0xFFFFE4B5),
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = artwork.badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAttributionDialog) {
        AlertDialog(
            onDismissRequest = { showAttributionDialog = false },
            title = { Text(artwork.title) },
            text = {
                Text(
                    "Theme & Characters: ${artwork.charactersOrTheme}\n" +
                        "Style & Tradition: ${artwork.tradition}\n" +
                        "Section: $sectionTitle\n" +
                        "Availability: Bundled offline sacred illustration",
                )
            },
            confirmButton = {
                TextButton(onClick = { showAttributionDialog = false }) {
                    Text("Close")
                }
            },
        )
    }
}

@Composable
private fun OfflineSacredCanvas(
    accentColor: Color,
    phase: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.85f),
                    Color(0xFF2B1708),
                    Color(0xFF140B04),
                ),
            ),
        )

        val center = Offset(size.width * 0.78f, size.height * 0.38f)
        val maxR = size.minDimension * 0.48f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFD580).copy(alpha = 0.35f), Color.Transparent),
                center = center,
                radius = maxR * 1.4f,
            ),
            radius = maxR * 1.4f,
            center = center,
        )

        val spokes = 16
        val angleOffset = phase * (2f * PI.toFloat())
        for (i in 0 until spokes) {
            val theta = angleOffset + (i.toFloat() / spokes) * (2f * PI.toFloat())
            val end = Offset(
                x = center.x + cos(theta) * maxR,
                y = center.y + sin(theta) * maxR,
            )
            drawLine(
                color = Color(0xFFFFE5B4).copy(alpha = 0.25f),
                start = center,
                end = end,
                strokeWidth = 2f,
            )
        }
        drawCircle(
            color = Color(0xFFFFE5B4).copy(alpha = 0.38f),
            radius = maxR * 0.68f,
            center = center,
            style = Stroke(width = 2.5f),
        )
        drawCircle(
            color = Color(0xFFFFE5B4).copy(alpha = 0.42f),
            radius = maxR,
            center = center,
            style = Stroke(width = 2f),
        )
    }
}
