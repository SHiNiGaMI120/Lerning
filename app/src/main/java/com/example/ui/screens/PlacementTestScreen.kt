package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.PlacementTestCatalog
import com.example.data.model.CefrLevel
import com.example.ui.components.LtrTargetText

/**
 * Placement test: 25 questions across A1..C1. The result sets the starting level,
 * so nobody has to guess where to begin.
 */
@Composable
fun PlacementTestScreen(
    currentLevel: CefrLevel,
    onApplyLevel: (CefrLevel) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val questions = remember { PlacementTestCatalog.questions }
    var index by rememberSaveable { mutableStateOf(0) }
    var answers by remember { mutableStateOf(List(questions.size) { -1 }) }
    var finished by rememberSaveable { mutableStateOf(false) }

    BackHandler { onClose() }

    if (finished) {
        val correctByLevel = CefrLevel.entries
            .filter { it != CefrLevel.C2 }
            .associateWith { level ->
                questions.withIndex().count { (i, q) -> q.level == level && answers[i] == q.correctIndex }
            }
        val result = PlacementTestCatalog.levelForAnswers(correctByLevel)
        LazyColumn(
            modifier = modifier.fillMaxSize().testTag("placement_result"),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "قفل") }
                    Text("نتيجة اختبار المستوى", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth().testTag("placement_level_card")
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("مستواك: ${result.code}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                        Text(result.arabicTitle, style = MaterialTheme.typography.titleMedium)
                        Text(result.summaryAr, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                Text("تفصيل الإجابات", fontWeight = FontWeight.Bold)
            }
            items(CefrLevel.entries.filter { it != CefrLevel.C2 }.size) { i ->
                val level = CefrLevel.entries.filter { it != CefrLevel.C2 }[i]
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(level.code, fontWeight = FontWeight.Bold, modifier = Modifier.width(48.dp))
                    Text(
                        "${correctByLevel[level] ?: 0} من ${questions.count { it.level == level }} صح",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        if ((correctByLevel[level] ?: 0) >= 3) "تمام" else "محتاج تدريب",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                Button(
                    onClick = { onApplyLevel(result) },
                    modifier = Modifier.fillMaxWidth().testTag("placement_apply")
                ) { Text("ابدأ من مستوى ${result.code}") }
            }
            item {
                Text(
                    "لو حسّيت إن المستوى مش مظبوط، تقدر تغيّره في أي وقت من الرئيسية.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
        return
    }

    val question = questions[index]
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp).testTag("placement_question"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "قفل") }
            Text("سؤال ${index + 1} من ${questions.size}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(question.level.code, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
        }
        LinearProgressIndicator(
            progress = { (index + 1).toFloat() / questions.size },
            modifier = Modifier.fillMaxWidth()
        )
        Text(question.promptAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) { LtrTargetText(question.sentence, bold = true) }
        }
        val chosen = answers[index]
        question.options.forEachIndexed { optionIndex, option ->
            val isCorrect = optionIndex == question.correctIndex
            val container = when {
                chosen < 0 -> MaterialTheme.colorScheme.surface
                isCorrect -> MaterialTheme.colorScheme.primaryContainer
                chosen == optionIndex -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surface
            }
            Card(
                onClick = {
                    if (answers[index] < 0) {
                        answers = answers.toMutableList().also { it[index] = optionIndex }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = container),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().testTag("placement_option_$optionIndex")
            ) {
                Text(option, Modifier.padding(14.dp), style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (chosen >= 0) {
            Text(
                question.explanationAr,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = {
                if (index == questions.lastIndex) finished = true else index += 1
            },
            enabled = chosen >= 0,
            modifier = Modifier.fillMaxWidth().testTag("placement_next")
        ) { Text(if (index == questions.lastIndex) "شوف نتيجتك" else "التالي") }
    }
}
