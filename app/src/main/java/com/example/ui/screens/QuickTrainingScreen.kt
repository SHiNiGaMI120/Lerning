package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.ExpandedCurriculum
import com.example.data.model.CefrLevel
import com.example.data.model.SentenceLessonItem
import com.example.data.model.TargetLanguage

/**
 * Quick training: one tap from the level hub lands straight on a 10-question quiz.
 * A wrong answer immediately shows the correct answer and why.
 */
@Composable
fun QuickTrainingScreen(
    language: TargetLanguage,
    level: CefrLevel,
    onGoToExams: () -> Unit,
    modifier: Modifier = Modifier
) {
    var round by rememberSaveable { mutableIntStateOf(0) }
    val questions = remember(language, level, round) {
        (1..12).flatMap { unit -> ExpandedCurriculum.itemsFor(language, level, unit, "تدريب سريع") }
            .shuffled().take(10)
    }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var chosen by rememberSaveable { mutableIntStateOf(-1) }
    var score by rememberSaveable { mutableIntStateOf(0) }

    if (questions.isEmpty()) {
        Column(modifier.fillMaxSize().padding(24.dp)) { Text("مفيش تدريب للمستوى ده لسه") }
        return
    }

    if (index >= questions.size) {
        Column(
            modifier.fillMaxSize().padding(24.dp).testTag("training_result"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            Text("خلصت الجولة!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            Text(
                "$score من ${questions.size}",
                style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().testTag("training_score")
            )
            Text(
                when {
                    score == questions.size -> "ممتاز، عشرة من عشرة"
                    score >= 7 -> "قريب أوي من العلامة الكاملة"
                    score >= 4 -> "كويس، جرب تاني وهتلاقي نفسك بتتحسن"
                    else -> "بداية، كل غلطة وراها ليه بتتعلمها"
                },
                style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { round += 1; index = 0; chosen = -1; score = 0 },
                modifier = Modifier.fillMaxWidth().testTag("training_again")
            ) { Text("جولة جديدة بأسئلة تانية") }
            OutlinedButton(onClick = onGoToExams, modifier = Modifier.fillMaxWidth().testTag("training_to_exams")) {
                Text("الاختبارات الكاملة")
            }
        }
        return
    }

    val q = questions[index]
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("training_quiz"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("سؤال ${index + 1} من ${questions.size}", style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(q.sentence, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.testTag("training_sentence"))
                    Text(q.comprehensionQuestionAr, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        items(q.optionsAr.size) { oi ->
            val isCorrect = oi == q.correctOptionIndex
            val isChosen = chosen == oi
            val answered = chosen >= 0
            val bg = when {
                !answered -> MaterialTheme.colorScheme.surface
                isCorrect -> MaterialTheme.colorScheme.primaryContainer
                isChosen -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surface
            }
            Card(
                onClick = {
                    if (chosen < 0) {
                        chosen = oi
                        if (isCorrect) score += 1
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = bg),
                border = BorderStroke(
                    if (answered && isCorrect) 2.dp else 1.5.dp,
                    if (answered && isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth().testTag("training_opt_$oi")
            ) {
                Text(q.optionsAr[oi], modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold)
            }
        }
        if (chosen >= 0) {
            item {
                TrainingFeedback(question = q, chosen = chosen)
                Button(
                    onClick = { index += 1; chosen = -1 },
                    modifier = Modifier.fillMaxWidth().testTag("training_next")
                ) { Text(if (index == questions.lastIndex) "النتيجة" else "السؤال اللي بعده") }
            }
        }
    }
}

@Composable
private fun TrainingFeedback(question: SentenceLessonItem, chosen: Int) {
    val correct = chosen == question.correctOptionIndex
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (correct) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
        ),
        modifier = Modifier.testTag("training_feedback")
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                if (correct) "صح!" else "غلط. الصح: ${question.optionsAr[question.correctOptionIndex]}",
                fontWeight = FontWeight.ExtraBold,
                color = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            if (question.expressionNoteAr.isNotBlank()) {
                Text("ليه؟ ${question.expressionNoteAr}", style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.testTag("training_why"))
            }
        }
    }
}
