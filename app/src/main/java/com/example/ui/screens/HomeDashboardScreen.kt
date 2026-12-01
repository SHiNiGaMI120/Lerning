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
    SKILLS("skills", "المهارات الأربع"),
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
fun HomeDashboardScreen(
    profile: UserProfile,
    reviewCards: List<ReviewCard>,
    lessonProgress: List<LessonProgress>,
    examAttempts: List<ExamAttempt>,
    pronunciationLogs: List<PronunciationLog>,
    isAdmin: Boolean,
    tutorMessages: List<TutorMessage> = emptyList(),
    onSwitchLanguage: (TargetLanguage) -> Unit,
    onContinueLastLesson: (ActiveLessonResume) -> Unit,
    onNavigate: (LingoDestination) -> Unit
) {
    val activeLang = profile.currentLanguageEnum()
    val now = System.currentTimeMillis()
    val dueCardsCount = reviewCards.count { it.language == activeLang.code && it.nextReviewEpochMs <= now }
    val enLessonsDone = lessonProgress.count { it.language == "EN" && it.completed }
    val esLessonsDone = lessonProgress.count { it.language == "ES" && it.completed }
    val avgPronunciation = if (pronunciationLogs.isEmpty()) 0 else {
        pronunciationLogs.map {
            (it.accuracyScore + it.stressScore + it.rhythmScore + it.fluencyScore + it.clarityScore) / 5
        }.average().toInt()
    }
    val activeLesson = remember(profile, lessonProgress) {
        resolveActiveLesson(profile, lessonProgress)
    }
    val greetingHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val greetingText = when (greetingHour) {
        in 5..11 -> stringResource(R.string.home_greeting_morning, profile.displayName)
        in 12..17 -> stringResource(R.string.home_greeting_afternoon, profile.displayName)
        else -> stringResource(R.string.home_greeting_evening, profile.displayName)
    }
    val dailyGoalMinutes = profile.dailyGoalMinutes.coerceAtLeast(5L)
    val dailyPrefs = androidx.compose.ui.platform.LocalContext.current
        .getSharedPreferences("lingo_daily_progress", android.content.Context.MODE_PRIVATE)
    val todayMinutes = com.example.core.DailyProgress.todayMinutes(dailyPrefs, profile.userId, profile.listeningMinutes, System.currentTimeMillis())
    val dailyProgressRatio = (todayMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)

    var showExplore by remember { mutableStateOf(false) }
    val dailySteps = dailyJourneyCompletion(activeLang.code, lessonProgress, pronunciationLogs, tutorMessages, reviewCards, now)
    val nextIndex = dailySteps.indexOfFirst { !it }
    val startNextStep: () -> Unit = {
        when (nextIndex) {
            0 -> onContinueLastLesson(activeLesson)
            1 -> onNavigate(LingoDestination.PRONUNCIATION)
            2 -> onNavigate(LingoDestination.AI_TUTOR)
            3 -> onNavigate(LingoDestination.REVIEW)
            else -> onNavigate(LingoDestination.PROGRESS)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).testTag("home_dashboard_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(greetingText, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("خطوة صغيرة. فرق كبير.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StudioPill("🔥 ${profile.streakDays} يوم", MaterialTheme.colorScheme.secondary)
            }
        }
        item {
            Card(shape = RoundedCornerShape(32.dp), modifier = Modifier.fillMaxWidth().testTag("home_greeting_banner")) {
                Column(
                    Modifier.background(Brush.linearGradient(listOf(Color(0xFF2E9E2E), Color(0xFF45B52F), Color(0xFF6CCB3A)))).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Color.White.copy(alpha = .16f), shape = CircleShape) {
                            Text("${activeLang.arabicName}  •  ${profile.currentLevelEnum().code}", Modifier.padding(horizontal = 12.dp, vertical = 5.dp), color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                        Text("${dailySteps.count { it }} من ٤ النهارده", color = Color.White.copy(alpha = .88f), style = MaterialTheme.typography.labelMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("كلمة جديدة.\nعالم أكبر.", color = Color.White, fontSize = 30.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold)
                            Text(activeLesson.unitTitleAr, color = Color.White.copy(alpha = .84f), style = MaterialTheme.typography.bodySmall)
                        }
                        LumoCompanion(Modifier.size(116.dp))
                    }
                    Button(onClick = startNextStep, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("home_next_step_button"),
                        shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = LingoInk)) {
                        Text(when (nextIndex) { 0 -> "يلا نبدأ الدرس"; 1 -> "خلّي صوتك أوضح"; 2 -> "جاهز نتكلم؟"; 3 -> "ثبّت اللي اتعلمته"; else -> "شوف إنجازك النهارده" }, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
        item {
            StudioSectionTitle("رحلة النهارده", "٤ محطات، على مهلك")
            Spacer(Modifier.height(14.dp))
            val labels = listOf("اكتشف", "انطق", "اتكلم", "افتكر")
            val icons = listOf(Icons.Filled.AutoStories, Icons.Filled.GraphicEq, Icons.Filled.Headphones, Icons.Filled.Replay)
            val actions: List<() -> Unit> = listOf({ onContinueLastLesson(activeLesson) }, { onNavigate(LingoDestination.PRONUNCIATION) }, { onNavigate(LingoDestination.AI_TUTOR) }, { onNavigate(LingoDestination.REVIEW) })
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                labels.forEachIndexed { index, title ->
                    val current = index == nextIndex
                    val done = dailySteps[index]
                    Card(onClick = actions[index], modifier = Modifier.weight(1f).testTag("home_journey_step_$index"), shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow)) {
                        Column(Modifier.fillMaxWidth().padding(vertical = 15.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Icon(if (done) Icons.Filled.CheckCircle else icons[index], contentDescription = if (done) "مكتمل" else null,
                                tint = if (current) MaterialTheme.colorScheme.onPrimary else if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp))
                            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (current) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
        item {
            Card(onClick = { onNavigate(LingoDestination.AI_TUTOR) }, shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = LingoPeach), modifier = Modifier.fillMaxWidth().testTag("home_voice_studio")) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("مساحتك للكلام", style = MaterialTheme.typography.labelSmall, color = LingoInk.copy(alpha = .72f))
                        Text("اتكلم. اغلط. اتعلّم.", style = MaterialTheme.typography.titleLarge, color = LingoInk, fontWeight = FontWeight.ExtraBold)
                        Text("مدرس صبور أو كابتن صارم؟ أنت تختار.", style = MaterialTheme.typography.bodySmall, color = LingoInk)
                    }
                    Surface(shape = CircleShape, color = LingoInk) { Icon(Icons.Filled.GraphicEq, null, tint = Color.White, modifier = Modifier.padding(16.dp).size(28.dp)) }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StudioFeatureCard("$dueCardsCount للمراجعة", "خلي الكلمات تفضل معاك", Icons.Filled.Replay, MaterialTheme.colorScheme.primary,
                    { onNavigate(LingoDestination.REVIEW) }, Modifier.weight(1f))
                StudioFeatureCard("${profile.xp} XP", resolveLearnerRank(profile.xp), Icons.Filled.EmojiEvents, MaterialTheme.colorScheme.secondary,
                    { onNavigate(LingoDestination.PROGRESS) }, Modifier.weight(1f))
            }
        }
        item { DailyQuickChallengeCard(activeLang, profile.currentLevelEnum()) { onContinueLastLesson(activeLesson) } }
        if (isAdmin) item {
            TextButton(onClick = { onNavigate(LingoDestination.ADMIN) }, modifier = Modifier.fillMaxWidth()) { Text("لوحة الإدارة والمحتوى") }
        }
        item {
            OutlinedButton(onClick = { showExplore = !showExplore }, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().testTag("home_explore_toggle")) {
                Text(if (showExplore) "إخفاء الأقسام الإضافية" else "استكشف عالمك: قصص، فيديوهات، اختبارات", style = MaterialTheme.typography.labelMedium)
            }
        }
        if (showExplore) {
            item {
                StudioSectionTitle("اختار مغامرتك", "نفس الهدف، بأكتر من طريقة")
                Spacer(Modifier.height(12.dp))
                FeatureTileGrid(listOf(
                    Triple(LingoDestination.STORIES, Icons.Filled.AutoStories, "عيش الحكاية واختر نهايتها"),
                    Triple(LingoDestination.VIDEOS, Icons.Filled.OndemandVideo, "اسمع اللغة في الحياة"),
                    Triple(LingoDestination.SKILLS, Icons.Filled.Bolt, "تمرّن على المهارات الأربع"),
                    Triple(LingoDestination.TESTS, Icons.Filled.FactCheck, "اختبر اللي اتعلمته"),
                    Triple(LingoDestination.SETTINGS, Icons.Filled.Settings, "لغتك ولهجتك على ذوقك")
                ), onNavigate)
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LanguageTrackCard("الإنجليزية", if (profile.englishDialect == "en-GB") "بريطانية UK" else "أمريكية US", profile.englishLevel, profile.englishSubLevel.toInt().coerceIn(1, 10), enLessonsDone, EnglishRoyalBlue, activeLang == TargetLanguage.EN,
                        { onSwitchLanguage(TargetLanguage.EN); onNavigate(LingoDestination.LEARNING) }, Modifier.weight(1f).testTag("track_english_card"))
                    LanguageTrackCard("الإسبانية", if (profile.spanishDialect == "es-MX") "لاتينية MX" else "أوروبية ES", profile.spanishLevel, profile.spanishSubLevel.toInt().coerceIn(1, 10), esLessonsDone, SpanishTerracotta, activeLang == TargetLanguage.ES,
                        { onSwitchLanguage(TargetLanguage.ES); onNavigate(LingoDestination.LEARNING) }, Modifier.weight(1f).testTag("track_spanish_card"))
                }
            }
        }
    }
}

private fun resolveLearnerRank(xp: Long): String = when {
    xp >= 1500L -> "أسطورة الطلاقة"
    xp >= 700L -> "نجم اللغات"
    xp >= 250L -> "متحدث صاعد"
    else -> "مستكشف اللغات"
}

@Composable
private fun DailyQuickChallengeCard(
    language: TargetLanguage,
    level: CefrLevel,
    onPlayFullLesson: () -> Unit
) {
    val daySeed = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    var roundOffset by remember(language, level) { mutableIntStateOf(0) }
    var pickedOption by remember(language, level, roundOffset) { mutableStateOf<Int?>(null) }
    var correctStreak by remember(language, level) { mutableIntStateOf(0) }

    val challengeItem = remember(language, level, daySeed, roundOffset) {
        val unitNum = ((daySeed + roundOffset) % 12) + 1
        val lessonNum = ((daySeed / 2 + roundOffset) % 10) + 1
        val items = CurriculumCatalog.sentencesFor(language, level, unitNum, lessonNum)
        items.getOrElse((daySeed + roundOffset) % items.size.coerceAtLeast(1)) { items.first() }
    }

    ElevatedCard(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_daily_quick_challenge")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "تحدّي الـ 30 ثانية السريع",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "سؤال خاطف في ${language.arabicName} (${level.code})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (correctStreak > 0) {
                    StatusPill(
                        text = "سلسلة $correctStreak ✓",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LtrTargetText(challengeItem.sentence, bold = true)
                    Text(
                        text = challengeItem.comprehensionQuestionAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                challengeItem.optionsAr.forEachIndexed { idx, opt ->
                    val isPicked = pickedOption == idx
                    val isCorrect = idx == challengeItem.correctOptionIndex
                    val bgColor = when {
                        pickedOption == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        isPicked && isCorrect -> MaterialTheme.colorScheme.primaryContainer
                        isPicked -> MaterialTheme.colorScheme.errorContainer
                        isCorrect -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = bgColor,
                        border = if (isPicked) BorderStroke(
                            1.5.dp,
                            if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        ) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = pickedOption == null) {
                                pickedOption = idx
                                if (idx == challengeItem.correctOptionIndex) {
                                    correctStreak += 1
                                } else {
                                    correctStreak = 0
                                }
                            }
                            .testTag("home_challenge_opt_$idx")
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isPicked || (pickedOption != null && isCorrect)) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            if (pickedOption != null) {
                val won = pickedOption == challengeItem.correctOptionIndex
                Surface(
                    color = if (won) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (won) "ممتاز! إجابة دقيقة وسريعة!" else "المعنى الصحيح: ${challengeItem.arabicTranslation}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (won) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        if (challengeItem.expressionNoteAr.isNotBlank()) {
                            Text(
                                text = challengeItem.expressionNoteAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { roundOffset += 1 },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("home_challenge_next_btn")
                    ) {
                        Text("تحدّي آخر ↻")
                    }
                    Button(
                        onClick = onPlayFullLesson,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("العب الدرس الكامل")
                    }
                }
            }
        }
    }
}

@Composable
private fun GuidedDailyJourneyCard(
    step1Done: Boolean,
    step2Done: Boolean,
    step3Done: Boolean,
    step4Done: Boolean,
    dueCardsCount: Int,
    onStep1: () -> Unit,
    onStep2: () -> Unit,
    onStep3: () -> Unit,
    onStep4: () -> Unit,
    onNextStep: () -> Unit
) {
    val completedSteps = listOf(step1Done, step2Done, step3Done, step4Done).count { it }
    val nextStepIndex = listOf(step1Done, step2Done, step3Done, step4Done).indexOfFirst { !it }.let {
        it
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_guided_daily_journey")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (completedSteps == 4) "برافو! خلصت خطة النهارده 🎉" else "خطة النهارده، خطوة بخطوة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "درس، نطق، محادثة، مراجعة. الإنجاز بيتحسب من تدريبك الفعلي النهارده.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = "$completedSteps من 4",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            LinearProgressIndicator(
                progress = { completedSteps / 4f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(100.dp))
            )

            Button(onClick = onNextStep, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("home_next_step_button")) {
                Text(when (nextStepIndex) {
                    0 -> "ابدأ درس النهارده"
                    1 -> "الخطوة الجاية: درّب نطقك"
                    2 -> "الخطوة الجاية: المدرس الذكي"
                    3 -> "الخطوة الجاية: المراجعة"
                    else -> "شوف تقدمك وإنجازاتك"
                })
            }

            GuidedStepRow(
                number = 1,
                title = "العب درس اليوم التفاعلي",
                subtitle = "اسمع الجملة وركّبها بنفسك",
                done = step1Done,
                highlighted = nextStepIndex == 0,
                onClick = onStep1,
                testTag = "guided_step_1"
            )
            GuidedStepRow(
                number = 2,
                title = "درّب نطقك بصوتك",
                subtitle = "سجّل جملة وشوف إيه محتاج يتحسن",
                done = step2Done,
                highlighted = nextStepIndex == 1,
                onClick = onStep2,
                testTag = "guided_step_2"
            )
            GuidedStepRow(
                number = 3,
                title = "تحدّث مع المدرس الذكي",
                subtitle = "طبّق اللي اتعلمته في حوار قصير",
                done = step3Done,
                highlighted = nextStepIndex == 2,
                onClick = onStep3,
                testTag = "guided_step_3"
            )
            GuidedStepRow(
                number = 4,
                title = if (dueCardsCount > 0) "راجع $dueCardsCount جملة مستحقة الآن" else "ثبّت اللي اتعلمته بالمراجعة",
                subtitle = if (dueCardsCount > 0) "راجع جملة وقيّم تذكّرك ليها" else "لو لسه مفيش بطاقات، احفظ جملة من الدرس الأول",
                done = step4Done,
                highlighted = nextStepIndex == 3,
                onClick = onStep4,
                testTag = "guided_step_4"
            )
        }
    }
}

@Composable
private fun GuidedStepRow(
    number: Int,
    title: String,
    subtitle: String,
    done: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = when {
            highlighted -> MaterialTheme.colorScheme.primaryContainer
            done -> MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
            else -> MaterialTheme.colorScheme.surface
        },
        border = if (highlighted) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            done -> MaterialTheme.colorScheme.primary
                            highlighted -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (done) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = "مكتمل",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "$number",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (highlighted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = when {
                    done -> "تم ✓"
                    highlighted -> "ابدأ ←"
                    else -> "افتح"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun FeatureTileGrid(
    items: List<Triple<LingoDestination, ImageVector, String>>,
    onNavigate: (LingoDestination) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { (dest, icon, sub) ->
                    QuickFeatureTile(
                        title = dest.labelAr,
                        subtitle = sub,
                        icon = icon,
                        onClick = { onNavigate(dest) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hub_tile_${dest.route}")
                    )
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ContinueLearningHeroCard(
    activeLesson: ActiveLessonResume,
    onContinueClick: () -> Unit,
    onOpenTutorClick: () -> Unit
) {
    val langAccent = if (activeLesson.language == TargetLanguage.EN) EnglishRoyalBlue else SpanishTerracotta
    val unitProgress = (activeLesson.unitCompletedLessons / 10f).coerceIn(0.05f, 1f)

    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_continue_learning_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Accent top header strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                langAccent.copy(alpha = 0.14f)
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (activeLesson.hasPriorProgress) {
                                    stringResource(R.string.home_continue_badge)
                                } else {
                                    "ابدأ درسك الأول الآن"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${activeLesson.language.arabicName} • الوحدة ${activeLesson.unitNumber} من 12",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }

                    StatusPill(
                        text = "${activeLesson.level.code} • ليفل ${activeLesson.subLevel}/10",
                        containerColor = langAccent.copy(alpha = 0.16f),
                        contentColor = langAccent
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = activeLesson.unitTitleAr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = activeLesson.lessonTitleAr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (activeLesson.previewSentence.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LtrTargetText(
                                text = activeLesson.previewSentence,
                                color = MaterialTheme.colorScheme.onSurface,
                                bold = true
                            )
                            Text(
                                text = activeLesson.previewArabic,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تقدم الوحدة ${activeLesson.unitNumber}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${activeLesson.unitCompletedLessons} / 10 دروس",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { unitProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(100.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onContinueClick,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("home_continue_learning_btn")
                    ) {
                        Text(
                            text = stringResource(R.string.home_continue_cta),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.size(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenTutorClick,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("home_open_tutor_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = stringResource(R.string.home_tutor_quick_cta),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(stringResource(R.string.home_tutor_quick_cta))
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageTrackCard(
    title: String,
    dialect: String,
    level: String,
    subLevel: Int,
    lessonsDone: Int,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progressPct = ((lessonsDone % 20) * 5).coerceIn(if (lessonsDone > 0) 5 else 0, 100)
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            else MaterialTheme.colorScheme.surface
        ),
        border = if (selected) BorderStroke(1.5.dp, accent.copy(alpha = 0.55f)) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 1.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                StatusPill(
                    text = level,
                    containerColor = accent.copy(alpha = 0.16f),
                    contentColor = accent
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dialect,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (selected) {
                    Text(
                        text = stringResource(R.string.home_active_track_badge),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            LinearProgressIndicator(
                progress = { (subLevel / 10f).coerceIn(0.1f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(100.dp)),
                color = accent,
                trackColor = accent.copy(alpha = 0.18f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$lessonsDone درس • ليفل $subLevel/10",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$progressPct%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun StatMiniCard(
    icon: ImageVector,
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun QuickFeatureTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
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
