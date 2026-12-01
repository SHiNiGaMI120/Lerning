package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.core.SpeechEngine
import com.example.data.curriculum.ReadingStoriesCatalog
import com.example.data.model.CefrLevel
import com.example.data.model.ReadingStory
import com.example.data.model.UserProfile
import com.example.ui.theme.LatinFontFamily

/**
 * Reading library: 100 short stories by level. Tap any word to see its meaning,
 * hear it, and save it to My Words. Ends with one comprehension question.
 */
@Composable
fun ReadingStoriesScreen(
    profile: UserProfile,
    speechEngine: SpeechEngine,
    completedStoryIds: Set<String>,
    onSaveWord: (String, String, String) -> Unit,
    onStoryCompleted: (ReadingStory) -> Unit,
    onOpenInteractiveStories: () -> Unit,
    onOpenVideos: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentLevel = profile.currentLevelEnum()
    var levelCode by rememberSaveable { mutableStateOf(currentLevel.code) }
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    val level = CefrLevel.fromCode(levelCode)
    val stories = remember(level) { ReadingStoriesCatalog.forLevel(level) }
    val open = openId?.let { ReadingStoriesCatalog.byId(it) }

    DisposableEffect(Unit) {
        onDispose { speechEngine.stopSpeaking() }
    }

    if (open != null) {
        BackHandler { openId = null }
        StoryReader(
            story = open,
            dialectCode = profile.currentDialectCode(),
            speechEngine = speechEngine,
            alreadyDone = completedStoryIds.contains(open.id),
            onBack = { openId = null },
            onSaveWord = onSaveWord,
            onCompleted = { onStoryCompleted(open) },
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("reading_stories_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("مكتبة القصص", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text(
                "١٠٠ قصة قصيرة. دوس على أي كلمة تشوف معناها بالعربي وتسمعها وتضيفها لكلماتي.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CefrLevel.entries.filter { it != CefrLevel.C2 }.forEach { lvl ->
                    val count = remember(lvl) { ReadingStoriesCatalog.countFor(lvl) }
                    FilterChip(
                        selected = lvl == level,
                        onClick = { levelCode = lvl.code },
                        label = { Text("${lvl.code} · $count") },
                        modifier = Modifier.testTag("reading_level_${lvl.code}")
                    )
                }
            }
        }
        item {
            Text(
                "${stories.size} قصة في مستوى ${level.code} — ${level.arabicTitle}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        items(stories) { story ->
            val done = completedStoryIds.contains(story.id)
            Card(
                onClick = { openId = story.id },
                modifier = Modifier.fillMaxWidth().testTag("reading_story_${story.id}"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (done) Icons.Filled.Check else Icons.Filled.AutoStories,
                            contentDescription = null,
                            tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(story.titleAr, fontWeight = FontWeight.ExtraBold)
                        Text(
                            story.titleTarget,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = LatinFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "${story.genreAr} · ${story.lines.size} جمل" + if (done) " · خلصتها" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            HorizontalDivider(Modifier.padding(vertical = 6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onOpenInteractiveStories, modifier = Modifier.weight(1f).testTag("reading_open_interactive")) {
                    Icon(Icons.Filled.AutoStories, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("قصص تفاعلية")
                }
                OutlinedButton(onClick = onOpenVideos, modifier = Modifier.weight(1f).testTag("reading_open_videos")) {
                    Icon(Icons.Filled.OndemandVideo, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("فيديوهات")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoryReader(
    story: ReadingStory,
    dialectCode: String,
    speechEngine: SpeechEngine,
    alreadyDone: Boolean,
    onBack: () -> Unit,
    onSaveWord: (String, String, String) -> Unit,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showTranslation by rememberSaveable { mutableStateOf(true) }
    var tappedWord by remember { mutableStateOf<String?>(null) }
    var tappedSentence by remember { mutableStateOf("") }
    var answeredIndex by rememberSaveable { mutableStateOf(-1) }
    var finished by rememberSaveable { mutableStateOf(alreadyDone) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("reading_story_reader"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("reading_back")) {
                    Icon(Icons.Filled.Close, contentDescription = "رجوع")
                }
                Column(Modifier.weight(1f)) {
                    Text(story.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Text(
                        story.titleTarget,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = LatinFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        speechEngine.speak(
                            text = story.lines.joinToString(" ") { it.target },
                            dialectCode = dialectCode
                        )
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "اسمع القصة", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Translate, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("الترجمة تحت كل جملة", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                Switch(checked = showTranslation, onCheckedChange = { showTranslation = it }, modifier = Modifier.testTag("reading_translation_switch"))
            }
        }
        items(story.lines) { line ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            line.target.split(" ").filter { it.isNotBlank() }.forEach { raw ->
                                val word = raw.trim()
                                Text(
                                    text = word,
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = LatinFontFamily),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clickable {
                                            tappedWord = word
                                            tappedSentence = line.target
                                            speechEngine.speak(word, dialectCode)
                                        }
                                        .padding(vertical = 2.dp, horizontal = 2.dp)
                                )
                            }
                        }
                    }
                    if (showTranslation) {
                        Text(line.arabic, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = { speechEngine.speak(line.target, dialectCode, slow = true) },
                            modifier = Modifier.testTag("reading_slow_line")
                        ) {
                            Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("بالراحة")
                        }
                        TextButton(onClick = { onSaveWord(line.target, line.arabic, "من قصة: ${story.titleAr}") }) {
                            Text("احفظ الجملة")
                        }
                    }
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth().testTag("reading_question")
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("سؤال الفهم", fontWeight = FontWeight.ExtraBold)
                    Text(story.questionAr, style = MaterialTheme.typography.bodyMedium)
                    story.optionsAr.forEachIndexed { index, option ->
                        val isCorrect = index == story.correctOptionIndex
                        val chosen = answeredIndex == index
                        val container = when {
                            answeredIndex < 0 -> MaterialTheme.colorScheme.surface
                            isCorrect -> MaterialTheme.colorScheme.primaryContainer
                            chosen -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surface
                        }
                        Card(
                            onClick = {
                                if (answeredIndex < 0) {
                                    answeredIndex = index
                                    if (isCorrect) {
                                        finished = true
                                        onCompleted()
                                    }
                                }
                            },
                            colors = CardDefaults.cardColors(containerColor = container),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("reading_option_$index")
                        ) {
                            Text(option, Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (answeredIndex >= 0) {
                        val right = answeredIndex == story.correctOptionIndex
                        Text(
                            if (right) "صح عليك! خلصت القصة" else "الإجابة الصح: ${story.optionsAr[story.correctOptionIndex]}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        if (finished) {
            item {
                Text(
                    "خلصت القصة. الكلمات اللي حفظتها موجودة في كلماتي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }

    val word = tappedWord
    if (word != null) {
        val meaning = ReadingStoriesCatalog.meaningOf(word)
        AlertDialog(
            onDismissRequest = { tappedWord = null },
            title = {
                Text(
                    word,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = LatinFontFamily),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(meaning ?: "الكلمة دي مش في القاموس لسه، بس تقدر تحفظها وتشوفها بعدين.", style = MaterialTheme.typography.bodyLarge)
                    Text(tappedSentence, style = MaterialTheme.typography.bodySmall.copy(fontFamily = LatinFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveWord(word, meaning ?: "", "كلمة من قصة: ${story.titleAr}")
                        tappedWord = null
                    },
                    modifier = Modifier.testTag("reading_save_word")
                ) { Text("أضف لكلماتي") }
            },
            dismissButton = {
                TextButton(onClick = { tappedWord = null }) { Text("تمام") }
            }
        )
    }
}
