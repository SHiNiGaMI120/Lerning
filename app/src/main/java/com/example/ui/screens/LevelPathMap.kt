package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.LevelMap

/** One stage on the map. */
data class MapStage(val number: Int, val title: String, val done: Int, val total: Int, val locked: Boolean, val current: Boolean) {
    val complete: Boolean get() = total > 0 && done >= total
}

/**
 * Duolingo-style path: stages on a winding trail, connected by a dashed line.
 * Done stages show a check, the current one a play arrow, later ones a lock.
 */
@Composable
fun LevelPathMap(
    stages: List<MapStage>,
    selectedStage: Int,
    onStageClick: (MapStage) -> Unit,
    modifier: Modifier = Modifier
) {
    val rowH = 112.dp
    val node = 68.dp
    val lineColor = MaterialTheme.colorScheme.outlineVariant
    val doneLineColor = MaterialTheme.colorScheme.primary
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(rowH * stages.size.coerceAtLeast(1))
            .testTag("level_path_map")
    ) {
        val w = maxWidth
        Canvas(modifier = Modifier.matchParentSize()) {
            val rowPx = with(density) { rowH.toPx() }
            fun cx(i: Int) = size.width * LevelMap.pathX(i)
            fun cy(i: Int) = rowPx * i + rowPx * 0.42f
            for (i in 0 until stages.size - 1) {
                drawLine(
                    color = if (stages[i].complete) doneLineColor else lineColor,
                    start = Offset(cx(i), cy(i)),
                    end = Offset(cx(i + 1), cy(i + 1)),
                    strokeWidth = with(density) { 6.dp.toPx() },
                    cap = StrokeCap.Round,
                    pathEffect = if (stages[i].complete) null else PathEffect.dashPathEffect(floatArrayOf(18f, 16f))
                )
            }
        }
        stages.forEachIndexed { i, stage ->
            val bg = when {
                stage.complete -> MaterialTheme.colorScheme.primary
                stage.current -> MaterialTheme.colorScheme.tertiary
                stage.locked -> MaterialTheme.colorScheme.surfaceVariant
                else -> MaterialTheme.colorScheme.secondaryContainer
            }
            val fg = when {
                stage.complete -> MaterialTheme.colorScheme.onPrimary
                stage.current -> MaterialTheme.colorScheme.onTertiary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            val ringed = stage.number == selectedStage
            Box(
                modifier = Modifier
                    .offset(x = w * LevelMap.pathX(i) - node / 2, y = rowH * i + rowH * 0.42f - node / 2)
                    .size(node)
                    .clip(CircleShape)
                    .background(bg)
                    .then(if (ringed) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier)
                    .clickable(enabled = !stage.locked) { onStageClick(stage) }
                    .testTag("map_stage_${stage.number}"),
                contentAlignment = Alignment.Center
            ) {
                when {
                    stage.complete -> Icon(Icons.Filled.Check, contentDescription = "مرحلة مكتملة", tint = fg, modifier = Modifier.size(30.dp))
                    stage.locked -> Icon(Icons.Filled.Lock, contentDescription = "مرحلة مقفلة", tint = fg, modifier = Modifier.size(26.dp))
                    stage.current -> Icon(Icons.Filled.PlayArrow, contentDescription = "المرحلة الحالية", tint = fg, modifier = Modifier.size(34.dp))
                    else -> Text("${stage.number}", color = fg, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleLarge)
                }
            }
            Text(
                text = "${stage.number}. ${stage.title}  ${stage.done}/${stage.total}",
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                color = if (stage.locked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .offset(x = w * LevelMap.pathX(i) - 60.dp, y = rowH * i + rowH * 0.42f + node / 2 + 2.dp)
                    .width(120.dp)
            )
        }
    }
}
