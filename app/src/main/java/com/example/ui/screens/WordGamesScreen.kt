package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.GameWord
import com.example.data.curriculum.GamesCatalog
import com.example.data.model.CefrLevel

private enum class GameKind { MATCH, LETTERS }

/** Two quick word games on 8 sets per level: match word to meaning, and build the word from letters. */
@Composable
fun WordGamesScreen(level: CefrLevel, modifier: Modifier = Modifier) {
    val sets = remember(level) { GamesCatalog.sets(level) }
    var kindName by rememberSaveable { mutableStateOf<String?>(null) }
    var setIndex by rememberSaveable { mutableStateOf(0) }
    val kind = kindName?.let { GameKind.valueOf(it) }

    if (sets.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("مفيش كلمات للمستوى ده لسه") }
        return
    }

    if (kind == null) {
        LazyColumn(
            modifier = modifier.fillMaxSize().testTag("games_menu"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("ألعاب ${level.code}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("${sets.size} مجموعة، كل مجموعة 5 كلمات", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item { GameMenuCard("وصّل الكلمة بمعناها", "5 كلمات و5 معاني، وصّلهم بسرعة", "game_match") { kindName = GameKind.MATCH.name; setIndex = 0 } }
            item { GameMenuCard("ركّب الكلمة", "المعنى قدامك والحروف متلخبطة", "game_letters") { kindName = GameKind.LETTERS.name; setIndex = 0 } }
        }
        return
    }

    val words = sets[setIndex.coerceIn(0, sets.lastIndex)]
    Column(modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("مجموعة ${setIndex + 1} من ${sets.size}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("القايمة", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("games_back_to_menu").clickableNoRipple { kindName = null })
        }
        Spacer(Modifier.height(12.dp))
        val onNext = { if (setIndex < sets.lastIndex) setIndex += 1 else { kindName = null; setIndex = 0 } }
        if (kind == GameKind.MATCH) {
            MatchGame(words = words, isLast = setIndex == sets.lastIndex, onNext = onNext, key = "m$setIndex")
        } else {
            LettersGame(words = words, isLast = setIndex == sets.lastIndex, onNext = onNext, key = "l$setIndex")
        }
    }
}

@Composable
private fun GameMenuCard(title: String, subtitle: String, tag: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag(tag),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MatchGame(words: List<GameWord>, isLast: Boolean, onNext: () -> Unit, key: String) {
    val arabicOrder = remember(key) { words.shuffled() }
    var selectedEn by remember(key) { mutableStateOf<String?>(null) }
    var matched by remember(key) { mutableStateOf(setOf<String>()) }
    var message by remember(key) { mutableStateOf("اختار كلمة إنجليزي وبعدها معناها") }
    var wrongCount by remember(key) { mutableStateOf(0) }
    val done = matched.size == words.size

    Column(Modifier.fillMaxSize().testTag("match_game"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(message, style = MaterialTheme.typography.bodyMedium,
            color = if (message.startsWith("غلط")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.testTag("match_message"))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                words.forEach { w ->
                    GameChip(
                        text = w.en,
                        state = when {
                            w.en in matched -> ChipState.DONE
                            selectedEn == w.en -> ChipState.SELECTED
                            else -> ChipState.NORMAL
                        },
                        tag = "match_en_${w.en}"
                    ) { if (w.en !in matched) { selectedEn = w.en; message = "دلوقتي اختار معناها" } }
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                arabicOrder.forEach { w ->
                    GameChip(
                        text = w.ar,
                        state = if (w.en in matched) ChipState.DONE else ChipState.NORMAL,
                        tag = "match_ar_${w.en}"
                    ) {
                        val en = selectedEn
                        if (w.en in matched) return@GameChip
                        if (en == null) {
                            message = "اختار الكلمة الإنجليزي الأول"
                        } else if (en == w.en) {
                            matched = matched + en
                            selectedEn = null
                            message = "تمام!"
                        } else {
                            val right = words.first { it.en == en }
                            wrongCount += 1
                            selectedEn = null
                            message = "غلط. ${right.en} معناها ${right.ar}، و${w.ar} هي ${words.first { it.ar == w.ar }.en}"
                        }
                    }
                }
            }
        }
        if (done) {
            Text(if (wrongCount == 0) "ممتاز، من غير أي غلطة" else "خلصت المجموعة، غلطت $wrongCount مرة",
                fontWeight = FontWeight.ExtraBold, modifier = Modifier.testTag("match_done"))
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth().testTag("match_next")) {
                Text(if (isLast) "خلّصت كل المجموعات" else "المجموعة اللي بعدها")
            }
        }
    }
}

@Composable
private fun LettersGame(words: List<GameWord>, isLast: Boolean, onNext: () -> Unit, key: String) {
    var index by remember(key) { mutableStateOf(0) }
    var score by remember(key) { mutableStateOf(0) }
    if (index >= words.size) {
        Column(Modifier.fillMaxSize().testTag("letters_done"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("خلصت المجموعة: $score من ${words.size} من أول مرة", fontWeight = FontWeight.ExtraBold)
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth().testTag("letters_next")) {
                Text(if (isLast) "خلّصت كل المجموعات" else "المجموعة اللي بعدها")
            }
        }
        return
    }
    val word = words[index]
    val letters = remember(key, index) {
        val chars = word.en.lowercase().toList()
        var shuffled = chars.shuffled()
        var tries = 0
        while (shuffled == chars && tries < 5) { shuffled = chars.shuffled(); tries += 1 }
        shuffled
    }
    var usedIdx by remember(key, index) { mutableStateOf(listOf<Int>()) }
    var result by remember(key, index) { mutableStateOf<Boolean?>(null) }
    var firstTry by remember(key, index) { mutableStateOf(true) }
    val built = usedIdx.map { letters[it] }.joinToString("")

    Column(Modifier.fillMaxSize().testTag("letters_game"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("كلمة ${index + 1} من ${words.size}", style = MaterialTheme.typography.labelMedium)
        Text(word.ar, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
        Box(
            Modifier.fillMaxWidth().height(56.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(built.ifEmpty { "..." }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center, modifier = Modifier.testTag("letters_answer"))
        }
        letters.indices.toList().chunked(6).forEach { rowIdx ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowIdx.forEach { i ->
                    val used = i in usedIdx
                    GameChip(text = letters[i].toString(), state = if (used) ChipState.DONE else ChipState.NORMAL,
                        tag = "letter_$i", modifier = Modifier.width(46.dp)) {
                        if (!used && result == null) {
                            usedIdx = usedIdx + i
                            if (usedIdx.size == letters.size) {
                                val ok = usedIdx.map { letters[it] }.joinToString("") == word.en.lowercase()
                                result = ok
                                if (ok && firstTry) score += 1
                                if (!ok) firstTry = false
                            }
                        }
                    }
                }
            }
        }
        when (result) {
            true -> {
                Text("صح! ${word.en} = ${word.ar}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)
                Button(onClick = { index += 1 }, modifier = Modifier.fillMaxWidth().testTag("letters_continue")) { Text("كمّل") }
            }
            false -> {
                Text("غلط. الكلمة الصح: ${word.en}", color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.ExtraBold, modifier = Modifier.testTag("letters_wrong"))
                Button(onClick = { usedIdx = emptyList(); result = null }, modifier = Modifier.fillMaxWidth().testTag("letters_retry")) { Text("جرّب تاني") }
            }
            null -> {
                if (usedIdx.isNotEmpty()) {
                    Button(onClick = { usedIdx = usedIdx.dropLast(1) }, modifier = Modifier.testTag("letters_undo")) { Text("امسح حرف") }
                }
            }
        }
    }
}

private enum class ChipState { NORMAL, SELECTED, DONE }

@Composable
private fun GameChip(
    text: String,
    state: ChipState,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val container = when (state) {
        ChipState.NORMAL -> MaterialTheme.colorScheme.surface
        ChipState.SELECTED -> MaterialTheme.colorScheme.primaryContainer
        ChipState.DONE -> MaterialTheme.colorScheme.surfaceVariant
    }
    Card(
        onClick = onClick,
        enabled = state != ChipState.DONE,
        modifier = modifier.fillMaxWidth().height(48.dp).testTag(tag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = container, disabledContainerColor = container),
        border = BorderStroke(
            if (state == ChipState.SELECTED) 2.dp else 1.5.dp,
            if (state == ChipState.SELECTED) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text,
                fontWeight = FontWeight.Bold,
                color = if (state == ChipState.DONE) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier =
    this.then(Modifier.clickable(onClick = onClick))
