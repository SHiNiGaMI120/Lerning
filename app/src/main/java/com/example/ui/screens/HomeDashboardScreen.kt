package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import com.example.ui.components.*
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.unit.sp
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.WeekKey
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.model.CefrLevel
import com.example.data.model.ExamAttempt
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LessonProgress
import com.example.data.model.PronunciationLog
import com.example.data.model.ReviewCard
import com.example.data.model.TargetLanguage
import com.example.data.model.TutorMessage
import com.example.data.model.UserProfile
import com.example.ui.components.LtrTargetText
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.EnglishRoyalBlue
import com.example.ui.theme.SpanishTerracotta
import com.google.firebase.Timestamp
import java.util.Calendar

enum class LingoDestination(val route: String, val labelAr: String) {
    HOME("home", "التدريب"),
    LEARNING("learning", "المسار"),
    STORIES("stories", "القصص التفاعلية"),
    VIDEOS("videos", "فيديوهات حقيقية"),
    PRONUNCIATION("pronunciation", "مختبر النطق"),
    AI_TUTOR("ai_tutor", "المدرس الذكي"),
    TESTS("tests", "الاختبارات"),
    REVIEW("review", "المراجعة الذكية"),
    GAMES("games", "الألعاب"),
    LISTENING("listening", "الاستماع"),
    TRAINING("training", "تدريب سريع"),
    READING("reading", "قصص للقراءة"),
    PLACEMENT("placement", "اختبار المستوى"),
    PROGRESS("progress", "أنا"),
    SETTINGS("settings", "الإعدادات"),
    ADMIN("admin", "لوحة الإدارة")
}

data class ActiveLessonResume(
    val language: TargetLanguage,
    val level: CefrLevel,
    val subLevel: Int,
    val unitNumber: Int,
    val lessonNumber: Int,
    val unitTitleAr: String,
    val lessonTitleAr: String,
    val themeTagAr: String,
    val previewSentence: String,
    val previewArabic: String,
    val unitCompletedLessons: Int,
    val hasPriorProgress: Boolean
)

internal fun resolveActiveLesson(
    profile: UserProfile,
    lessonProgress: List<LessonProgress>
): ActiveLessonResume {
    val activeLang = profile.currentLanguageEnum()
    val activeLevel = profile.currentLevelEnum()
    val subLevel = profile.currentSubLevel()

    val relevantLessons = lessonProgress.filter {
        it.language == activeLang.code &&
            it.cefrLevel == activeLevel.code &&
            it.contentType == "lesson"
    }
    val latest = relevantLessons.maxByOrNull { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }

    val (targetUnit, targetLesson) = if (latest == null) {
        1 to 1
    } else if (latest.completed) {
        val nextLesson = latest.lessonNumber.toInt() + 1
        if (nextLesson <= 10) {
            latest.unitNumber.toInt().coerceIn(1, 12) to nextLesson
        } else {
            (latest.unitNumber.toInt() + 1).coerceIn(1, 12) to 1
        }
    } else {
        latest.unitNumber.toInt().coerceIn(1, 12) to latest.lessonNumber.toInt().coerceIn(1, 10)
    }

    val units = CurriculumCatalog.unitsFor(activeLang, activeLevel)
    val unitObj = units.firstOrNull { it.number == targetUnit } ?: units.first()
    val lessonTitle = unitObj.lessonTitlesAr.getOrElse(targetLesson - 1) { "الدرس $targetLesson" }
    val previewItem = CurriculumCatalog.sentencesFor(activeLang, activeLevel, targetUnit, targetLesson).firstOrNull()
    val completedInUnit = relevantLessons.count {
        it.completed && it.unitNumber.toInt() == targetUnit
    }.coerceIn(0, 10)

    return ActiveLessonResume(
        language = activeLang,
        level = activeLevel,
        subLevel = subLevel,
        unitNumber = targetUnit,
        lessonNumber = targetLesson,
        unitTitleAr = unitObj.titleAr,
        lessonTitleAr = lessonTitle,
        themeTagAr = unitObj.themeTagAr,
        previewSentence = previewItem?.sentence.orEmpty(),
        previewArabic = previewItem?.arabicTranslation.orEmpty(),
        unitCompletedLessons = completedInUnit,
        hasPriorProgress = latest != null
    )
}

@Composable
fun ProgressGamificationScreen(
    profile: UserProfile,
    lessonProgress: List<LessonProgress>,
    examAttempts: List<ExamAttempt>,
    pronunciationLogs: List<PronunciationLog>,
    reviewCards: List<ReviewCard>,
    leaderboardEntries: List<LeaderboardEntry>,
    onToggleLeaderboardOptIn: (Boolean) -> Unit,
    onClaimWeeklyChallenge: (String, Long) -> Unit
) {
    val passedExams = examAttempts.filter { it.passed }
    val avgListening = examAttempts.map { it.listeningScore }.average().takeIf { !it.isNaN() }?.toInt() ?: 0
    val avgSpeaking = examAttempts.map { it.speakingScore }.average().takeIf { !it.isNaN() }?.toInt() ?: 0
    val avgReading = examAttempts.map { it.readingScore }.average().takeIf { !it.isNaN() }?.toInt() ?: 0
    val avgWriting = examAttempts.map { it.writingScore }.average().takeIf { !it.isNaN() }?.toInt() ?: 0
    val claimedIds = lessonProgress.map { it.id }.toSet()
    val isOptedIntoLeaderboard = leaderboardEntries.any { it.userId == profile.userId }

    // Weekly challenges only count activity from the current ISO week and can
    // be claimed once per week (claim markers are week-keyed, e.g.
    // "weekly_2026-W47_lessons_3").
    val currentWeekKey = WeekKey.current()
    val weekStartMillis = WeekKey.currentWeekStartMillis()
    fun isThisWeek(timestamp: Timestamp?): Boolean =
        timestamp != null && timestamp.toDate().time >= weekStartMillis

    data class WeeklyChallengeUi(
        val id: String,
        val title: String,
        val current: Int,
        val target: Int,
        val rewardXp: Long
    )

    val weeklyChallenges = listOf(
        WeeklyChallengeUi("lessons_3", "أكمل 3 دروس جمل أو قصص أو فيديوهات", lessonProgress.count { it.completed && !it.id.startsWith("weekly_") && isThisWeek(it.createdAt) }, 3, 60L),
        WeeklyChallengeUi("pron_2", "سجّل وحلّل نطقك مرتين في مختبر النطق", pronunciationLogs.count { isThisWeek(it.createdAt) }, 2, 50L),
        WeeklyChallengeUi("fsrs_5", "احفظ 5 جمل في المراجعة الذكية FSRS", reviewCards.count { isThisWeek(it.createdAt) }, 5, 50L),
        WeeklyChallengeUi("exam_pass", "اجتز اختبار CEFR بنسبة ≥80%", passedExams.count { isThisWeek(it.createdAt) }, 1, 100L)
    )

    val progressPrefs = androidx.compose.ui.platform.LocalContext.current
        .getSharedPreferences("lingo_daily_progress", android.content.Context.MODE_PRIVATE)
    val progressTodayMinutes = com.example.core.DailyProgress.todayMinutes(progressPrefs, profile.userId, profile.listeningMinutes, System.currentTimeMillis())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "لوحة التقدم والتحفيز",
                subtitle = "السلسلة اليومية التلقائية • التحديات الأسبوعية • لوحة المتصدرين الاختيارية",
                badge = "${profile.xp} XP"
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("الهدف اليومي: ${profile.dailyGoalMinutes} دقيقة", fontWeight = FontWeight.Bold)
                        Text("السلسلة: ${profile.streakDays} يوم 🔥", fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { (progressTodayMinutes.toFloat() / profile.dailyGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(100.dp))
                    )
                    Text(
                        text = "الدروس المكتملة: ${profile.completedLessonsCount} • البطاقات المحفوظة: ${reviewCards.size} • تدريبات النطق: ${pronunciationLogs.size}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    val statsNow = System.currentTimeMillis()
                    val reviewSummary = com.example.core.ProgressStats.reviewSummary(
                        reviewCards.map { it.masteryScore }, reviewCards.map { it.nextReviewEpochMs }, statsNow
                    )
                    val activeDays = com.example.core.ProgressStats.activeDaysLast7(
                        (lessonProgress.mapNotNull { it.createdAt?.toDate()?.time } +
                            pronunciationLogs.mapNotNull { it.createdAt?.toDate()?.time } +
                            reviewCards.mapNotNull { it.updatedAt?.toDate()?.time }),
                        statsNow
                    )
                    Text(
                        text = "المراجعة: ${reviewSummary.due} مستحقة الآن • ${reviewSummary.mastered} متقنة • ${reviewSummary.learning} قيد التعلم • متوسط الإتقان ${reviewSummary.avgMastery}%",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "أيام النشاط في آخر 7 أيام: $activeDays من 7",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Weekly Challenges Section
        item {
            SectionHeader("التحديات الأسبوعية", "أنجز التحديات لاستلام نقاط XP إضافية وتثبيت مستواك")
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                weeklyChallenges.forEach { ch ->
                    val reached = ch.current >= ch.target
                    val claimed = claimedIds.contains("weekly_${currentWeekKey}_${ch.id}")
                    val progress = (ch.current.toFloat() / ch.target.coerceAtLeast(1)).coerceIn(0f, 1f)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (claimed) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ch.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                StatusPill("+${ch.rewardXp} XP")
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(100.dp))
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "التقدم: ${ch.current.coerceAtMost(ch.target)} / ${ch.target}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                when {
                                    claimed -> Text("تم الاستلام ✓", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                    reached -> Button(
                                        onClick = { onClaimWeeklyChallenge(ch.id, ch.rewardXp) },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("claim_challenge_${ch.id}")
                                    ) {
                                        Text("استلام المكافأة")
                                    }
                                    else -> Text("قيد التنفيذ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Optional Opt-In Leaderboard Section
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().testTag("leaderboard_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("لوحة المتصدرين الاختيارية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "خصوصيتك أولًا: فعّل الزر للمشاركة باسمك ونقاطك فقط",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isOptedIntoLeaderboard,
                            onCheckedChange = onToggleLeaderboardOptIn,
                            modifier = Modifier.testTag("leaderboard_opt_in_switch")
                        )
                    }

                    if (leaderboardEntries.isEmpty()) {
                        Text(
                            text = "كن أول المشاركين في لوحة المتصدرين بتفعيل زر المشاركة أعلاه!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            leaderboardEntries.take(10).forEachIndexed { idx, entry ->
                                val isMe = entry.userId == profile.userId
                                val medal = when (idx) {
                                    0 -> "🥇"
                                    1 -> "🥈"
                                    2 -> "🥉"
                                    else -> "#${idx + 1}"
                                }
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isMe) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(medal, fontWeight = FontWeight.Bold)
                                            Column {
                                                Text(
                                                    text = if (isMe) "${entry.displayName} (أنت)" else entry.displayName,
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                                Text(
                                                    text = "${entry.activeLanguage} • ${entry.activeLevel} • سلسلة ${entry.streakDays} يوم",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        StatusPill("${entry.xp} XP")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("أداء المهارات الأربع في الاختبارات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    SkillProgressBar("الاستماع (Listening)", avgListening)
                    SkillProgressBar("التحدث (Speaking)", avgSpeaking)
                    SkillProgressBar("القراءة (Reading)", avgReading)
                    SkillProgressBar("الكتابة (Writing)", avgWriting)
                }
            }
        }

        item {
            SectionHeader("الشارات والشهادات المكتسبة", "تُفتح المكافآت بالتقدم الحقيقي في التعلم")
            Spacer(Modifier.height(8.dp))
            val badges = listOf(
                Triple("بداية الطلاقة", "أكمل أول درس بالجمل", lessonProgress.isNotEmpty()),
                Triple("صوت واثق", "أكمل تحليل نطق بالذكاء الاصطناعي", pronunciationLogs.isNotEmpty()),
                Triple("ذاكرة فولاذية", "احفظ 3 جمل في FSRS", reviewCards.size >= 3),
                Triple("شهادة اجتياز CEFR", "اجتز اختبارًا بنسبة ≥80%", passedExams.isNotEmpty())
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                badges.forEach { (title, desc, unlocked) ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (unlocked) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = if (unlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, fontWeight = FontWeight.Bold)
                                Text(desc, style = MaterialTheme.typography.bodySmall)
                            }
                            FilterChip(
                                selected = unlocked,
                                onClick = {},
                                label = { Text(if (unlocked) "مكتسبة" else "قيد التقدم") }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkillProgressBar(label: String, percent: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text("$percent%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        LinearProgressIndicator(
            progress = { (percent / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(100.dp))
        )
    }
}
