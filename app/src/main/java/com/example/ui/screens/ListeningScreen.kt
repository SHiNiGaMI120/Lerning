package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.example.core.SpeechEngine
import com.example.data.curriculum.Dialogue
import com.example.data.curriculum.ListeningCatalog
import com.example.data.model.CefrLevel

/** Listening practice: 15 short dialogues per level, spoken by the device TTS, with a quiz. */
@Composable
fun ListeningScreen(
    level: CefrLevel,
    dialectCode: String,
    speechEngine: SpeechEngine,
    modifier: Modifier = Modifier
) {
    val dialogues = remember(level) { ListeningCatalog.dialogues(level) }
    var openIndex by rememberSaveable { mutableStateOf(-1) }

    DisposableEffect(Unit) {
        onDispose { speechEngine.stopSpeaking() }
    }

    if (dialogues.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("مفيش حوارات للمستوى ده لسه") }
        return
    }

    val open = dialogues.getOrNull(openIndex)
    if (open == null) {
        LazyColumn(
            modifier = modifier.fillMaxSize().testTag("listening_menu"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("استماع ${level.code}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("${dialogues.size} حوار، اسمع وبعدين جاوب على الأسئلة", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(dialogues.size) { i ->
                val d = dialogues[i]
                Card(
                    onClick = { openIndex = i },
                    modifier = Modifier.fillMaxWidth().testTag("listening_dialogue_$i"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("${i + 1}. ${d.titleAr}", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
                        Text("${d.enLines.size} جمل · ${d.questions.size} أسئلة", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        return
    }

    DialogueView(
        dialogue = open,
        index = openIndex,
        total = dialogues.size,
        dialectCode = dialectCode,
        speechEngine = speechEngine,
        onBack = { speechEngine.stopSpeaking(); openIndex = -1 },
        modifier = modifier
    )
}

@Composable
private fun DialogueView(
    dialogue: Dialogue,
    index: Int,
    total: Int,
    dialectCode: String,
    speechEngine: SpeechEngine,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var slow by rememberSaveable { mutableStateOf(false) }
    var showAr by rememberSaveable { mutableStateOf(false) }
    var answers by rememberSaveable { mutableStateOf("") } // "0:1,1:2" questionIndex:chosenOption
    val answered = answers.split(",").filter { it.contains(":") }
        .mapNotNull { p ->
            val a = p.split(":")
            val qi = a.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
            val oi = a.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
            qi to oi
        }.toMap()

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("listening_detail"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("حوار ${index + 1} من $total", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("كل الحوارات", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("listening_back").clickable { onBack() }.padding(4.dp))
            }
            Text(dialogue.titleAr, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { speechEngine.speak(dialogue.fullText, dialectCode, slow) },
                    modifier = Modifier.weight(1f).testTag("listening_play")
                ) { Text(if (slow) "اسمع (بطيء)" else "اسمع") }
                OutlinedButton(onClick = { slow = !slow }, modifier = Modifier.testTag("listening_slow")) {
                    Text(if (slow) "سرعة عادية" else "أبطئه")
                }
                OutlinedButton(onClick = { speechEngine.stopSpeaking() }, modifier = Modifier.testTag("listening_stop")) { Text("قف") }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    dialogue.enLines.forEach { Text(it, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium) }
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(onClick = { showAr = !showAr }, modifier = Modifier.testTag("listening_toggle_ar")) {
                        Text(if (showAr) "خبي الترجمة" else "ورّيني الترجمة")
                    }
                    if (showAr) {
                        dialogue.arLines.forEach {
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        item { Text("أسئلة الفهم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold) }
        items(dialogue.questions.size) { qi ->
            val q = dialogue.questions[qi]
            val chosen = answered[qi]
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.testTag("listening_q_$qi")
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${qi + 1}. ${q.questionAr}", fontWeight = FontWeight.Bold)
                    q.options.forEachIndexed { oi, opt ->
                        val isCorrect = oi == q.correctIndex
                        val isChosen = chosen == oi
                        val bg = when {
                            chosen == null -> MaterialTheme.colorScheme.surfaceVariant
                            isCorrect -> MaterialTheme.colorScheme.primaryContainer
                            isChosen -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        Card(
                            onClick = {
                                if (chosen == null) answers = if (answers.isEmpty()) "$qi:$oi" else "$answers,$qi:$oi"
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = bg),
                            modifier = Modifier.fillMaxWidth().testTag("listening_q_${qi}_opt_$oi")
                        ) {
                            Text(opt, modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Medium)
                        }
                    }
                    if (chosen != null) {
                        Text(
                            if (chosen == q.correctIndex) "صح!" else "غلط. الصح: ${q.options[q.correctIndex]}",
                            color = if (chosen == q.correctIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.testTag("listening_q_${qi}_feedback")
                        )
                    }
                }
            }
        }
        item {
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth().testTag("listening_done")) { Text("ارجع لكل الحوارات") }
        }
    }
}
