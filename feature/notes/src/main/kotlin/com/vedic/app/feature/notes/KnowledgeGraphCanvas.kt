package com.vedic.app.feature.notes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.data.notes.KnowledgeGraphData
import com.vedic.app.data.notes.KnowledgeGraphNode
import com.vedic.app.data.notes.KnowledgeGraphNodeKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KnowledgeGraphCard(
    graph: KnowledgeGraphData,
    onOpenNote: (String) -> Unit,
    onOpenVerse: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    VedicSurfaceCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Personal Knowledge Graph (${graph.nodes.size} nodes · ${graph.edges.size} links)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            panOffset += dragAmount
                        }
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f) + panOffset
                    val radius = (minOf(size.width, size.height) * 0.36f).coerceAtLeast(48f)
                    val positions = mutableMapOf<String, Offset>()

                    graph.nodes.forEachIndexed { idx, node ->
                        val angle = (2.0 * PI * idx) / graph.nodes.size.coerceAtLeast(1)
                        val r = when (node.kind) {
                            KnowledgeGraphNodeKind.NOTE -> radius * 0.65f
                            KnowledgeGraphNodeKind.VERSE -> radius * 1.0f
                            KnowledgeGraphNodeKind.TAG -> radius * 0.4f
                            KnowledgeGraphNodeKind.NOTEBOOK -> radius * 0.85f
                        }
                        positions[node.id] = Offset(
                            x = center.x + (r * cos(angle)).toFloat(),
                            y = center.y + (r * sin(angle)).toFloat(),
                        )
                    }

                    graph.edges.forEach { edge ->
                        val p1 = positions[edge.sourceId]
                        val p2 = positions[edge.targetId]
                        if (p1 != null && p2 != null) {
                            drawLine(
                                color = outlineColor,
                                start = p1,
                                end = p2,
                                strokeWidth = 2.5f,
                            )
                        }
                    }

                    graph.nodes.forEach { node ->
                        val pos = positions[node.id] ?: return@forEach
                        val nodeColor = when (node.kind) {
                            KnowledgeGraphNodeKind.NOTE -> primaryColor
                            KnowledgeGraphNodeKind.VERSE -> tertiaryColor
                            KnowledgeGraphNodeKind.TAG -> secondaryColor
                            KnowledgeGraphNodeKind.NOTEBOOK -> outlineColor
                        }
                        drawCircle(
                            color = nodeColor,
                            radius = if (node.kind == KnowledgeGraphNodeKind.NOTE) 16f else 11f,
                            center = pos,
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                graph.nodes.forEach { node: KnowledgeGraphNode ->
                    AssistChip(
                        onClick = {
                            node.noteId?.let(onOpenNote)
                            node.targetUrn?.let(onOpenVerse)
                        },
                        label = { Text(node.label) },
                    )
                }
            }
        }
    }
}
