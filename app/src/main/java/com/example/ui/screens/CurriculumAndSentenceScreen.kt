package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.AudioClipRecorder
import com.example.core.SpeechEngine
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.model.CefrLevel
import com.example.data.model.CmsContentItem
import com.example.data.model.Dialect
import com.example.data.model.LessonProgress
import com.example.data.model.SentenceLessonItem
import com.example.data.model.TargetLanguage
import com.example.data.model.UserProfile
import com.example.ui.components.AudioSpeedButtons
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LtrTargetText
import com.example.ui.components.StatusPill
import com.example.ui.viewmodel.AiOpState
import com.example.ui.viewmodel.AiTutorViewModel

private data class NextGameLessonTarget(
    val unitNumber: Int,
    val lessonNumber: Int,
    val unitTitleAr: String,
    val lessonTitleAr: String,
    val completedCountInLevel: Int
)

@Composable
fun CurriculumAndSentenceScreen(
    profile: UserProfile,
    lessonProgress: List<LessonProgress>,
    cmsItems: List<CmsContentItem>,
    aiViewModel: AiTutorViewModel,
    speechEngine: SpeechEngine,
    audioRecorder: AudioClipRecorder,
    resumeLessonRequest: ActiveLessonResume? = null,
    onConsumeResumeRequest: () -> Unit = {},
    onSwitchLanguage: (TargetLanguage) -> Unit,
    onSelectDialect: (Dialect) -> Unit,
    onSelectLevel: (TargetLanguage, CefrLevel) -> Unit,
    onSelectSubLevel: (TargetLanguage, Int) -> Unit,
    onSaveToReview: (SentenceLessonItem, String) -> Unit,
    onCompleteLesson: (String, TargetLanguage, CefrLevel, Int, Int, Int) -> Unit,
    onPracticeInPronunciation: (String) -> Unit
) {
    val activeLang = profile.currentLanguageEnum()
    val activeLevel = profile.currentLevelEnum()
    val activeDialect = Dialect.fromCode(profile.currentDialectCode(), activeLang)
    val currentSubLevel = profile.currentSubLevel()

    val units = remember(activeLang, activeLevel) {
        CurriculumCatalog.unitsFor(activeLang, activeLevel)
    }
    val completedIds = remember(lessonProgress) {
        lessonProgress.filter { it.completed }.map { it.id }.toSet()
    }
    val nextTarget = remember(units, completedIds, activeLang, activeLevel) {
        findNextLessonTarget(units, completedIds, activeLang, activeLevel)
    }

    fun stageOf(u: com.example.data.model.CurriculumUnit): MapStage {
        val total = u.lessonTitlesAr.size
        val doneN = (1..total).count { lNo ->
            completedIds.contains("${activeLang.code.lowercase()}_${activeLevel.code.lowercase()}_u${u.number}_l$lNo")
        }
        val complete = total > 0 && doneN >= total
        return MapStage(
            number = u.number, title = u.titleAr, done = doneN, total = total,
            locked = com.example.core.LevelMap.isStageLocked(u.number, complete, nextTarget.unitNumber),
            current = u.number == nextTarget.unitNumber && !complete
        )
    }
    var stageDialogUnit by remember { mutableIntStateOf(0) }
    var celebrateStage by remember { mutableIntStateOf(0) }
    val stagesCompleteNow = units.count { stageOf(it).complete }
    var lastStagesComplete by remember(activeLang, activeLevel) { mutableIntStateOf(-1) }
    LaunchedEffect(stagesCompleteNow, activeLang, activeLevel) {
        if (lastStagesComplete >= 0 && stagesCompleteNow > lastStagesComplete) celebrateStage = stagesCompleteNow
        lastStagesComplete = stagesCompleteNow
    }

    var selectedUnitNumber by remember(activeLang, activeLevel) {
        mutableIntStateOf(nextTarget.unitNumber)
    }
    var selectedLessonNumber by remember(activeLang, activeLevel) {
        mutableIntStateOf(nextTarget.lessonNumber)
    }
    var activeLessonTitle by remember { mutableStateOf(nextTarget.lessonTitleAr) }
    var activeSentenceStudio by remember { mutableStateOf<List<SentenceLessonItem>?>(null) }
    var generatingUnitNo by remember { mutableIntStateOf(0) }
    var showTrackSettings by remember { mutableStateOf(false) }

    LaunchedEffect(resumeLessonRequest) {
        val req = resumeLessonRequest ?: return@LaunchedEffect
        selectedUnitNumber = req.unitNumber
        selectedLessonNumber = req.lessonNumber
        activeLessonTitle = req.lessonTitleAr
        activeSentenceStudio = CurriculumCatalog.sentencesFor(
            language = req.language,
            level = req.level,
            unitNumber = req.unitNumber,
            lessonNumber = req.lessonNumber
        )
        onConsumeResumeRequest()
    }

    val aiUnitLessonState by aiViewModel.generatedUnitLessonState.collectAsStateWithLifecycle()

    val publishedSentencesFromCms = remember(cmsItems, activeLang, activeLevel) {
        cmsItems.filter {
            it.published &&
                it.contentType == "sentence" &&
                it.language == activeLang.code &&
                it.cefrLevel == activeLevel.code
        }
    }

    if (activeSentenceStudio != null) {
        LessonGameView(
            lessonTitleAr = activeLessonTitle,
            sentences = activeSentenceStudio!!,
            dialect = activeDialect,
            speechEngine = speechEngine,
            audioRecorder = audioRecorder,
            onSaveToReview = { item -> onSaveToReview(item, activeDialect.code) },
            onPracticePronunciation = onPracticeInPronunciation,
            onCompleteLesson = { score ->
                val progressId = "${activeLang.code.lowercase()}_${activeLevel.code.lowercase()}_u${selectedUnitNumber}_l${selectedLessonNumber}"
                onCompleteLesson(progressId, activeLang, activeLevel, selectedUnitNumber, selectedLessonNumber, score)
                activeSentenceStudio = null
            },
            onBack = {
                audioRecorder.resetClip()
                activeSentenceStudio = null
            }
        )
        return
    }

    units.firstOrNull { it.number == stageDialogUnit }?.let { dlgUnit ->
        StageDialog(
            unit = dlgUnit,
            stage = stageOf(dlgUnit),
            completedIds = completedIds,
            nextUnit = nextTarget.unitNumber,
            nextLesson = nextTarget.lessonNumber,
            generating = aiUnitLessonState is AiOpState.Loading && generatingUnitNo == dlgUnit.number,
            generateError = if (aiUnitLessonState is AiOpState.Error && generatingUnitNo == dlgUnit.number)
                (aiUnitLessonState as AiOpState.Error).message else null,
            onDismiss = { stageDialogUnit = 0 },
            onStartLesson = { lessonNo, title ->
                selectedUnitNumber = dlgUnit.number
                selectedLessonNumber = lessonNo
                activeLessonTitle = title
                activeSentenceStudio = CurriculumCatalog.sentencesFor(activeLang, activeLevel, dlgUnit.number, lessonNo)
                stageDialogUnit = 0
            },
            onGenerateBonus = {
                generatingUnitNo = dlgUnit.number
                selectedUnitNumber = dlgUnit.number
                selectedLessonNumber = currentSubLevel
                activeLessonTitle = "تحدي الذكاء الاصطناعي • ${dlgUnit.titleAr}"
                aiViewModel.generateUnitLesson(
                    language = activeLang,
                    dialect = activeDialect,
                    cefrLevel = activeLevel,
                    unitNumber = dlgUnit.number,
                    unitTitleAr = dlgUnit.titleAr,
                    subLevel = currentSubLevel
                ) { freshSentences ->
                    activeSentenceStudio = freshSentences
                    stageDialogUnit = 0
                }
            }
        )
    }
    if (celebrateStage > 0) {
        StageCelebrationDialog(stageNumber = celebrateStage, onContinue = { celebrateStage = 0 })
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1) Active Level Hero Game Card (First thing the user sees — clear Level 1 entry)
        item {
            ElevatedCard(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.SportsEsports,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "رحلة التعلّم باللعب",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "${activeLang.arabicName} (${activeDialect.arabicLabel}) • ${activeLevel.code}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        StatusPill("ليفل $currentSubLevel / 10")
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "كيف تلعب؟ كل درس 3 جولات سريعة: استمع وافهم ← ركّب الكلمات كاللعبة ← اجتز تحدي الفهم واجمع النجوم!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    // Progress inside current CEFR level
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "تقدمك في مستوى ${activeLevel.code}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${nextTarget.completedCountInLevel} / 120 درس مكتمل",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (nextTarget.completedCountInLevel / 120f).coerceIn(0.03f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(100.dp))
                        )
                    }

                    // Primary Play Next Lesson CTA
                    Button(
                        onClick = {
                            selectedUnitNumber = nextTarget.unitNumber
                            selectedLessonNumber = nextTarget.lessonNumber
                            activeLessonTitle = nextTarget.lessonTitleAr
                            activeSentenceStudio = CurriculumCatalog.sentencesFor(
                                activeLang,
                                activeLevel,
                                nextTarget.unitNumber,
                                nextTarget.lessonNumber
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("play_next_lesson_btn")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "العب الآن: الوحدة ${nextTarget.unitNumber} • الدرس ${nextTarget.lessonNumber}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    // Compact Settings Toggle (keeps the map clean and uncluttered)
                    OutlinedButton(
                        onClick = { showTrackSettings = !showTrackSettings },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("toggle_track_settings_btn")
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (showTrackSettings) "إخفاء إعدادات اللغة والمستوى" else "تغيير اللغة أو اللهجة أو المستوى (${activeLevel.code})",
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            if (showTrackSettings) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 2) Collapsible Track Settings Panel (Language, Dialect, CEFR A1-C2, 10 SubLevels)
        item {
            AnimatedVisibility(visible = showTrackSettings) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("اختر اللغة واللهجة:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TargetLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = activeLang == lang,
                                    onClick = { onSwitchLanguage(lang) },
                                    label = { Text("${lang.arabicName} (${lang.nativeName})") },
                                    modifier = Modifier.testTag("lang_chip_${lang.code}")
                                )
                            }
                        }
                        val dialects = Dialect.entries.filter { it.language == activeLang }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            dialects.forEach { dialect ->
                                FilterChip(
                                    selected = activeDialect == dialect,
                                    onClick = { onSelectDialect(dialect) },
                                    label = { Text(dialect.arabicLabel) },
                                    modifier = Modifier.testTag("dialect_chip_${dialect.code}")
                                )
                            }
                        }

                        HorizontalDivider()

                        Text("مستوى CEFR (من A1 للمبتدئ حتى C2):", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CefrLevel.entries) { level ->
                                FilterChip(
                                    selected = activeLevel == level,
                                    onClick = { onSelectLevel(activeLang, level) },
                                    label = { Text("${level.code} • ${level.arabicTitle}") },
                                    modifier = Modifier.testTag("cefr_chip_${level.code}")
                                )
                            }
                        }
                        Text(
                            text = "معيار ${activeLevel.code}: ${activeLevel.summaryAr}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        HorizontalDivider()

                        Text("سُلّم الليفلات داخل ${activeLevel.code} (الليفل $currentSubLevel / 10):", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items((1..10).toList()) { sub ->
                                val isCurrent = sub == currentSubLevel
                                val isPassed = sub < currentSubLevel
                                FilterChip(
                                    selected = isCurrent,
                                    onClick = { onSelectSubLevel(activeLang, sub) },
                                    label = {
                                        Text(
                                            text = if (isPassed) "✓ ليفل $sub" else "ليفل $sub",
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    modifier = Modifier.testTag("sublevel_chip_$sub")
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3) Admin-Published Cloud CMS Sentences (if any exist for this track/level)
        if (publishedSentencesFromCms.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("إضافات حصرية من مكتبة المنصة السحابية", fontWeight = FontWeight.Bold)
                        publishedSentencesFromCms.forEach { cms ->
                            LtrTargetText(cms.bodyText, bold = true)
                            Text(cms.arabicTranslation, style = MaterialTheme.typography.bodySmall)
                            if (cms.grammarNote.isNotBlank()) {
                                Text("شرح: ${cms.grammarNote}", style = MaterialTheme.typography.labelSmall)
                            }
                            AudioSpeedButtons(
                                onPlayNormal = { speechEngine.speak(cms.bodyText, activeDialect.code, slow = false) },
                                onPlaySlow = { speechEngine.speak(cms.bodyText, activeDialect.code, slow = true) }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }

        // 4) Stepping Game Map Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Filled.Flag,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "خريطة المراحل (${activeLevel.code})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    text = "12 مرحلة × 10 دروس",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Game map: tap a stage to open its lessons right away
        item(key = "level_path_map") {
            val stages = units.map { u -> stageOf(u) }
            LevelPathMap(
                stages = stages,
                onStageClick = { stageDialogUnit = it.number }
            )
        }
    }
}

private fun findNextLessonTarget(
    units: List<com.example.data.model.CurriculumUnit>,
    completedIds: Set<String>,
    language: TargetLanguage,
    level: CefrLevel
): NextGameLessonTarget {
    var totalCompleted = 0
    var firstIncomplete: NextGameLessonTarget? = null

    units.forEach { unit ->
        unit.lessonTitlesAr.forEachIndexed { idx, lessonTitle ->
            val lessonNo = idx + 1
            val progressId = "${language.code.lowercase()}_${level.code.lowercase()}_u${unit.number}_l$lessonNo"
            if (completedIds.contains(progressId)) {
                totalCompleted++
            } else if (firstIncomplete == null) {
                firstIncomplete = NextGameLessonTarget(
                    unitNumber = unit.number,
                    lessonNumber = lessonNo,
                    unitTitleAr = unit.titleAr,
                    lessonTitleAr = lessonTitle,
                    completedCountInLevel = 0
                )
            }
        }
    }

    val fallbackUnit = units.firstOrNull()
    val chosen = firstIncomplete ?: NextGameLessonTarget(
        unitNumber = fallbackUnit?.number ?: 1,
        lessonNumber = 1,
        unitTitleAr = fallbackUnit?.titleAr ?: "الوحدة 1",
        lessonTitleAr = fallbackUnit?.lessonTitlesAr?.firstOrNull() ?: "الدرس 1",
        completedCountInLevel = totalCompleted
    )
    return chosen.copy(completedCountInLevel = totalCompleted)
}
