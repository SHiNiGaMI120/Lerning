package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CefrLevel
import com.example.data.model.UserProfile

/**
 * The single, ordered entry point of the app: one continue card, four sections, two quick rows.
 * Everything else lives inside its own section, so a learner never has to guess where to go.
 */
@Composable
fun HomeOverviewScreen(
    profile: UserProfile,
    activeLesson: ActiveLessonResume,
    dueCardsCount: Int,
    storyCount: Int,
    onContinueLesson: (ActiveLessonResume) -> Unit,
    onNavigate: (LingoDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val level = profile.currentLevelEnum()
    val firstName = profile.displayName.trim().ifBlank { "صاحبي" }.substringBefore(" ")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_overview_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { HomeStatusRow(level = level, streakDays = profile.streakDays) }

        item {
            Column {
                Text(
                    text = "أهلاً $firstName",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "النهاردة درس واحد بس ويومك يبقى تمام",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            ContinueLessonCard(
                lesson = activeLesson,
                onClick = { onContinueLesson(activeLesson) }
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeSectionCard(
                        title = "القصص",
                        subtitle = if (storyCount > 0) "$storyCount قصة على قد مستواك" else "قصص على قد مستواك",
                        icon = Icons.Filled.AutoStories,
                        tint = MaterialTheme.colorScheme.primary,
                        container = MaterialTheme.colorScheme.primaryContainer,
                        testTag = "home_section_stories",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(LingoDestination.STORIES) }
                    )
                    HomeSectionCard(
                        title = "الاختبارات",
                        subtitle = "اختبر اللي اتعلمته",
                        icon = Icons.Filled.FactCheck,
                        tint = MaterialTheme.colorScheme.secondary,
                        container = MaterialTheme.colorScheme.secondaryContainer,
                        testTag = "home_section_tests",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(LingoDestination.TESTS) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeSectionCard(
                        title = "النطق",
                        subtitle = "سجّل صوتك واتحسن",
                        icon = Icons.Filled.Mic,
                        tint = MaterialTheme.colorScheme.tertiary,
                        container = MaterialTheme.colorScheme.tertiaryContainer,
                        testTag = "home_section_pronunciation",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(LingoDestination.PRONUNCIATION) }
                    )
                    HomeSectionCard(
                        title = "المراجعة",
                        subtitle = if (dueCardsCount > 0) "$dueCardsCount جملة مستحقة" else "ثبّت اللي حفظته",
                        icon = Icons.Filled.Replay,
                        tint = MaterialTheme.colorScheme.primary,
                        container = MaterialTheme.colorScheme.primaryContainer,
                        testTag = "home_section_review",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(LingoDestination.REVIEW) }
                    )
                }
            }
        }

        item {
            HomeQuickRow(
                title = "المدرس الذكي",
                subtitle = "اتكلم واغلط واتعلم",
                icon = Icons.Filled.AutoAwesome,
                testTag = "home_quick_tutor",
                onClick = { onNavigate(LingoDestination.AI_TUTOR) }
            )
        }

        item {
            HomeQuickRow(
                title = "المسار الكامل",
                subtitle = "شوف كل الدروس بالترتيب",
                icon = Icons.Filled.EmojiEvents,
                testTag = "home_quick_path",
                onClick = { onNavigate(LingoDestination.LEARNING) }
            )
        }
    }
}

@Composable
private fun HomeStatusRow(level: CefrLevel, streakDays: Long) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                )
                .padding(horizontal = 14.dp, vertical = 7.dp)
                .testTag("home_level_chip"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "مستواك ${level.code}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Row(
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50)
                )
                .padding(horizontal = 12.dp, vertical = 7.dp)
                .testTag("home_streak_chip"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.LocalFireDepartment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (streakDays == 1L) "يوم واحد" else "$streakDays أيام",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun ContinueLessonCard(lesson: ActiveLessonResume, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_continue_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = if (lesson.hasPriorProgress) "كمّل درسك" else "ابدأ أول درس",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = lesson.lessonTitleAr,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${lesson.unitTitleAr} · 5 دقايق",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .background(color = MaterialTheme.colorScheme.onPrimary, shape = RoundedCornerShape(16.dp))
                    .padding(horizontal = 20.dp, vertical = 11.dp)
                    .testTag("home_continue_button")
            ) {
                Text(
                    text = "يلا نكمّل",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun HomeSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    container: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .height(112.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(color = container, shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HomeQuickRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronLeft,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
