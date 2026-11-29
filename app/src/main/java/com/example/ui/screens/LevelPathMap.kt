package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.core.LevelMap
import com.example.data.model.CurriculumUnit

// Bright, friendly palette (same on every theme so the map always feels cheerful)
private val SkyTop = Color(0xFFBFE9FF)
private val SkyBottom = Color(0xFFE6F9D5)
private val DoneGreen = Color(0xFF58CC02)
private val DoneGreenDark = Color(0xFF3E9F00)
private val NowOrange = Color(0xFFFFB020)
private val NowOrangeDark = Color(0xFFE08A00)
private val OpenBlue = Color(0xFF4FB3FF)
private val OpenBlueDark = Color(0xFF2A8FDB)
private val LockedGrey = Color(0xFFD9DEE5)
private val LockedGreyDark = Color(0xFFB4BCC8)
private val Ink = Color(0xFF2B3A4A)

private val stageEmojis = listOf("🌱", "🍎", "🚀", "🏝️", "🎈", "🍕", "🎵", "🧩", "🌈", "🏆", "💎", "👑")

/** One stage on the map. */
data class MapStage(val number: Int, val title: String, val done: Int, val total: Int, val locked: Boolean, val current: Boolean) {
    val complete: Boolean get() = total > 0 && done >= total
}

/**
 * Cheerful path map: a sky-colored board, a winding trail, big 3D-style round nodes.
 * The current stage pulses. Every tap gives feedback (open stage -> lessons, locked -> hint).
 */
@Composable
fun LevelPathMap(
    stages: List<MapStage>,
    onStageClick: (MapStage) -> Unit,
    modifier: Modifier = Modifier
) {
    val rowH = 118.dp
    val node = 84.dp
    val density = LocalDensity.current
    val pulse = rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f, targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "pulseScale"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(SkyTop, SkyBottom)))
            .testTag("level_path_map")
    ) {
        val w = maxWidth
        val totalH = rowH * stages.size.coerceAtLeast(1) + 24.dp
        Box(modifier = Modifier.fillMaxWidth().height(totalH)) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val rowPx = with(density) { rowH.toPx() }
                val margin = with(density) { 12.dp.toPx() + 42.dp.toPx() }
                fun cx(i: Int) = margin + (size.width - 2 * margin) * LevelMap.pathX(i)
                fun cy(i: Int) = rowPx * i + with(density) { 12.dp.toPx() } + with(density) { 42.dp.toPx() }
                for (i in 0 until stages.size - 1) {
                    val a = Offset(cx(i), cy(i))
                    val b = Offset(cx(i + 1), cy(i + 1))
                    drawLine(Color.White, a, b, strokeWidth = with(density) { 16.dp.toPx() }, cap = StrokeCap.Round)
                    drawLine(
                        color = if (stages[i].complete) DoneGreen else LockedGreyDark,
                        start = a, end = b,
                        strokeWidth = with(density) { 6.dp.toPx() },
                        cap = StrokeCap.Round,
                        pathEffect = if (stages[i].complete) null else PathEffect.dashPathEffect(floatArrayOf(4f, 22f))
                    )
                }
            }
            val sideMargin = 12.dp + node / 2
            stages.forEachIndexed { i, stage ->
                val face = when {
                    stage.complete -> DoneGreen
                    stage.current -> NowOrange
                    stage.locked -> LockedGrey
                    else -> OpenBlue
                }
                val edge = when {
                    stage.complete -> DoneGreenDark
                    stage.current -> NowOrangeDark
                    stage.locked -> LockedGreyDark
                    else -> OpenBlueDark
                }
                val centerX = sideMargin + (w - sideMargin * 2) * LevelMap.pathX(i)
                val topY = 12.dp + rowH * i
                val emoji = when {
                    stage.complete -> "✅"
                    stage.locked -> "🔒"
                    else -> stageEmojis[(stage.number - 1) % stageEmojis.size]
                }
                // 3D-style node: darker disc under, bright face on top
                Box(
                    modifier = Modifier
                        .offset(x = centerX - node / 2, y = topY)
                        .size(node)
                        .scale(if (stage.current) pulse.value else 1f)
                        .clickable { onStageClick(stage) }
                        .testTag("map_stage_${stage.number}"),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(Modifier.align(Alignment.BottomCenter).size(node).offset(y = 0.dp).clip(CircleShape).background(edge))
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(node - 8.dp)
                            .clip(CircleShape)
                            .background(face)
                            .border(3.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 34.sp)
                    }
                }
                if (stage.current) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = Color.White,
                        modifier = Modifier.offset(x = centerX - 30.dp, y = topY - 10.dp)
                    ) {
                        Text("ابدأ!", color = NowOrangeDark, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp))
                    }
                }
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier
                        .offset(x = centerX - 62.dp, y = topY + node + 2.dp)
                        .width(124.dp)
                ) {
                    Text(
                        text = "${stage.number}. ${stage.title}",
                        color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center, maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

/** Opens when a stage is tapped: its lessons in order, plus the AI bonus challenge. */
@Composable
fun StageDialog(
    unit: CurriculumUnit,
    stage: MapStage,
    completedIds: Set<String>,
    nextUnit: Int,
    nextLesson: Int,
    generating: Boolean,
    generateError: String?,
    onDismiss: () -> Unit,
    onStartLesson: (lessonNumber: Int, title: String) -> Unit,
    onGenerateBonus: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(28.dp), color = Color.White) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stageEmojis[(unit.number - 1) % stageEmojis.size], fontSize = 30.sp)
                    Column(Modifier.weight(1f)) {
                        Text("المرحلة ${unit.number}", color = DoneGreenDark, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        Text(unit.titleAr, color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }
                    Text("${stage.done}/${stage.total}", color = Ink, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(
                    progress = { if (stage.total == 0) 0f else (stage.done.toFloat() / stage.total).coerceIn(0f, 1f) },
                    color = DoneGreen, trackColor = LockedGrey,
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(100.dp))
                )
                if (stage.locked) {
                    Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFFFF3D6)) {
                        Text("🔒 خلّص المرحلة اللي قبلها الأول عشان تفتح دي", color = Ink, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(12.dp))
                    }
                }
                unit.lessonTitlesAr.forEachIndexed { idx, title ->
                    val no = idx + 1
                    val id = "${unit.language.code.lowercase()}_${unit.cefrLevel.code.lowercase()}_u${unit.number}_l$no"
                    val done = completedIds.contains(id)
                    val locked = LevelMap.isLessonLocked(unit.number, no, done, nextUnit, nextLesson)
                    val isNext = unit.number == nextUnit && no == nextLesson
                    val bg = when { done -> Color(0xFFE3F8CC); isNext -> Color(0xFFFFEFC7); locked -> Color(0xFFF2F4F7); else -> Color(0xFFE4F3FF) }
                    Surface(
                        shape = RoundedCornerShape(18.dp), color = bg,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                            .clickable(enabled = !locked) { onStartLesson(no, title) }
                            .testTag("lesson_u${unit.number}_l$no")
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(if (done) "⭐" else if (locked) "🔒" else if (isNext) "▶️" else "🎯", fontSize = 22.sp)
                            Text(title, color = if (locked) Color(0xFF8A94A3) else Ink,
                                fontWeight = if (isNext) FontWeight.ExtraBold else FontWeight.SemiBold,
                                modifier = Modifier.weight(1f))
                            if (isNext) Text("العب", color = NowOrangeDark, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                if (!stage.locked) {
                    OutlinedButton(
                        onClick = onGenerateBonus, enabled = !generating, shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("generate_unit_lesson_u${unit.number}")
                    ) {
                        if (generating) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("جاري تجهيز تحدي جديد...")
                        } else {
                            Text("✨ تحدي إضافي بالذكاء الاصطناعي")
                        }
                    }
                    if (generateError != null) Text(generateError, color = Color(0xFFB3261E))
                }
                Button(
                    onClick = onDismiss, shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DoneGreen),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("تمام", fontWeight = FontWeight.ExtraBold) }
            }
        }
    }
}

/** Shown right after the last lesson of a stage is completed. */
@Composable
fun StageCelebrationDialog(stageNumber: Int, onContinue: () -> Unit) {
    Dialog(onDismissRequest = onContinue) {
        Surface(shape = RoundedCornerShape(28.dp), color = Color.White) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("🎉🏆🎉", fontSize = 44.sp)
                Text("مبروك!", color = DoneGreenDark, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp)
                Text("خلّصت المرحلة $stageNumber", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("المرحلة اللي بعدها اتفتحت 🔓", color = Ink)
                Button(
                    onClick = onContinue, shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DoneGreen),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("stage_celebration_continue")
                ) { Text("كمّل 🚀", fontWeight = FontWeight.ExtraBold) }
            }
        }
    }
}
