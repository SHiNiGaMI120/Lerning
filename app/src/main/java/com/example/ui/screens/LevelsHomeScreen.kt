package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CefrLevel
import com.example.data.model.LessonProgress
import com.example.data.model.UserProfile

/** Home = the levels. Tapping a level opens a hub with only that level's sections. */
@Composable
fun LevelsHomeScreen(
    profile: UserProfile,
    lessonProgress: List<LessonProgress>,
    activeLesson: ActiveLessonResume,
    dueCardsCount: Int,
    storyCountForLevel: (CefrLevel) -> Int,
    openedLevel: CefrLevel?,
    onOpenLevel: (CefrLevel?) -> Unit,
    onContinueLesson: (ActiveLessonResume) -> Unit,
    onGoToLevelSection: (CefrLevel, LingoDestination) -> Unit,
    onNavigate: (LingoDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = profile.currentLanguageEnum()
    val doneByLevel = CefrLevel.entries.associateWith { level ->
        lessonProgress.count { it.language == lang.code && it.cefrLevel == level.code && it.completed && it.contentType == "lesson" }
    }
    if (openedLevel != null) {
        BackHandler { onOpenLevel(null) }
        LevelHub(
            level = openedLevel,
            isCurrent = openedLevel == profile.currentLevelEnum(),
            lessonsDone = doneByLevel[openedLevel] ?: 0,
            storyCount = storyCountForLevel(openedLevel),
            dueCardsCount = dueCardsCount,
            onBack = { onOpenLevel(null) },
            onGo = { dest -> onGoToLevelSection(openedLevel, dest) },
            modifier = modifier
        )
        return
    }
    val current = profile.currentLevelEnum()
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("levels_home_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "أهلاً ${profile.displayName.trim().ifBlank { "صاحبي" }.substringBefore(" ")}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    modifier = Modifier.background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp).testTag("home_streak_chip"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.LocalFireDepartment, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (profile.streakDays == 1L) "يوم واحد" else "${profile.streakDays} أيام",
                        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        item {
            Card(
                onClick = { onContinueLesson(activeLesson) },
                modifier = Modifier.fillMaxWidth().testTag("home_continue_card"),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text(
                        if (activeLesson.hasPriorProgress) "كمّل من وقفت" else "ابدأ أول درس",
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        "${activeLesson.level.code} · ${activeLesson.lessonTitleAr}",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        Modifier.background(MaterialTheme.colorScheme.onPrimary, RoundedCornerShape(16.dp))
                            .padding(horizontal = 18.dp, vertical = 10.dp).testTag("home_continue_button")
                    ) {
                        Text("يلا نكمّل", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        item {
            Card(
                onClick = { onNavigate(LingoDestination.PLACEMENT) },
                modifier = Modifier.fillMaxWidth().testTag("home_placement_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.FactCheck, null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("مش عارف مستواك؟", fontWeight = FontWeight.ExtraBold)
                        Text("اختبار ٢٥ سؤال في دقيقتين ويقولك تبدأ منين", style = MaterialTheme.typography.labelMedium)
                    }
                    Icon(Icons.Filled.ChevronLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Text("اختار مستواك", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(top = 6.dp))
        }
        items(CefrLevel.entries.filter { it != CefrLevel.C2 }) { level ->
            val isCurrent = level == current
            Card(
                onClick = { onOpenLevel(level) },
                modifier = Modifier.fillMaxWidth().testTag("level_card_${level.code}"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(if (isCurrent) 2.dp else 1.5.dp,
                    if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(48.dp).background(
                            if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                            RoundedCornerShape(15.dp)),
                        contentAlignment = Alignment.Center
                    ) { Text(level.code, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(level.arabicTitle + if (isCurrent) " · مستواك" else "", fontWeight = FontWeight.ExtraBold)
                        val done = doneByLevel[level] ?: 0
                        Text(if (done > 0) "خلّصت $done درس" else "لسه مبدأتش",
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Filled.ChevronLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Card(
                onClick = { onNavigate(LingoDestination.AI_TUTOR) },
                modifier = Modifier.fillMaxWidth().testTag("home_quick_tutor"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.FitnessCenter, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text("المدرس الذكي", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Icon(Icons.Filled.ChevronLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun LevelHub(
    level: CefrLevel,
    isCurrent: Boolean,
    lessonsDone: Int,
    storyCount: Int,
    dueCardsCount: Int,
    onBack: () -> Unit,
    onGo: (LingoDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("level_hub_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text("كل حاجة في ${level.code}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text(level.summaryAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { HubRow("القصص", if (storyCount > 0) "$storyCount قصة · دوس على أي كلمة" else "قصص قصيرة للقراءة", Icons.Filled.AutoStories, true, "hub_stories") { onGo(LingoDestination.READING) } }
        item { HubRow("الدروس", if (lessonsDone > 0) "خلّصت $lessonsDone درس" else "المسار بالترتيب", Icons.Filled.Map, true, "hub_lessons") { onGo(LingoDestination.LEARNING) } }
        item { HubRow("التدريب", "كويز سريع ١٠ أسئلة", Icons.Filled.FactCheck, true, "hub_practice") { onGo(LingoDestination.TRAINING) } }
        item { HubRow("الألعاب", "وصّل وركّب الكلمات", Icons.Filled.SportsEsports, true, "hub_games") { onGo(LingoDestination.GAMES) } }
        item { HubRow("الاستماع", "حوارات وأسئلة فهم", Icons.Filled.Headphones, true, "hub_listening") { onGo(LingoDestination.LISTENING) } }
        item { HubRow("كلماتي", if (dueCardsCount > 0) "$dueCardsCount للمراجعة" else "راجع اللي حفظته", Icons.Filled.Replay, true, "hub_words") { onGo(LingoDestination.REVIEW) } }
        item { HubRow("النطق", "سجّل صوتك", Icons.Filled.EmojiEvents, true, "hub_pronunciation") { onGo(LingoDestination.PRONUNCIATION) } }
    }
}

@Composable
private fun HubRow(title: String, subtitle: String, icon: ImageVector, enabled: Boolean, tag: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().testTag(tag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(38.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.ExtraBold,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (enabled) Icon(Icons.Filled.ChevronLeft, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
