package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.MockTestPaper
import com.example.data.TestAttempt
import com.example.ui.components.AccuracyRadialGauge
import com.example.ui.components.StatusPill
import com.example.ui.components.SubjectAccuracyBars
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiveContainer
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.DrishtiViewModel
import kotlinx.coroutines.delay

@Composable
fun MockTestRunnerScreen(
    paper: MockTestPaper,
    bookmarkedIds: List<String>,
    isBusy: Boolean,
    onToggleBookmark: (String) -> Unit,
    onExit: () -> Unit,
    onSubmit: (Map<String, Int>, Int) -> Unit
) {
    val totalSeconds = paper.durationMinutes * 60
    var remainingSeconds by remember { mutableIntStateOf(totalSeconds) }
    var currentIndex by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }
    val flaggedIds = remember { mutableStateMapOf<String, Boolean>() }
    var showSubmitDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    var autoSubmitted by remember { mutableStateOf(false) }

    BackHandler { showExitDialog = true }

    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
        if (!autoSubmitted) {
            autoSubmitted = true
            onSubmit(selectedAnswers.toMap(), totalSeconds)
        }
    }

    val question = paper.questions[currentIndex]
    val chosenIdx = selectedAnswers[question.id]
    val isFlagged = flaggedIds[question.id] == true
    val isBookmarked = question.id in bookmarkedIds
    val min = remainingSeconds / 60
    val sec = remainingSeconds % 60
    val isLowTime = remainingSeconds <= 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Runner top bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { showExitDialog = true }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = paper.examTrack.shortLabel + " मॉक टेस्ट",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1
                    )
                    Text(
                        text = "प्र. ${currentIndex + 1}/${paper.questions.size} • ${selectedAnswers.size} उत्तर दिले",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = if (isLowTime) LiveContainer else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = if (isLowTime) LiveCrimson else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = String.format("%02d:%02d", min, sec),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isLowTime) LiveCrimson else MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
            }
        }

        // Question palette strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            paper.questions.forEachIndexed { idx, q ->
                val answered = selectedAnswers.containsKey(q.id)
                val flagged = flaggedIds[q.id] == true
                val active = idx == currentIndex
                val bg = when {
                    active -> MaterialTheme.colorScheme.primary
                    flagged -> AmberContainer
                    answered -> SuccessContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val fg = when {
                    active -> Color.White
                    flagged -> AmberStreak
                    answered -> SuccessGreen
                    else -> MaterialTheme.colorScheme.onSurface
                }
                Surface(
                    shape = CircleShape,
                    color = bg,
                    border = BorderStroke(
                        if (active) 2.dp else 1.dp,
                        if (active) GoldBright else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { currentIndex = idx }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = fg
                        )
                    }
                }
            }
        }

        // Question body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = question.subject,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Row {
                            IconButton(onClick = { flaggedIds[question.id] = !isFlagged }) {
                                Icon(
                                    imageVector = Icons.Default.Flag,
                                    contentDescription = "पुनरावलोकनासाठी चिन्हांकित करा",
                                    tint = if (isFlagged) AmberStreak else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onToggleBookmark(question.id) }) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = stringResource(R.string.cd_bookmark),
                                    tint = if (isBookmarked) GoldBright else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "+${paper.positiveMarks.toClean()} गुण  •  -${paper.negativeMarks.toClean()} वजा",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            val marathiLetters = listOf("अ", "ब", "क", "ड")
            question.options.forEachIndexed { optIdx, optionText ->
                val isSelected = chosenIdx == optIdx
                val letter = marathiLetters.getOrElse(optIdx) { ('A' + optIdx).toString() }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            if (isSelected) selectedAnswers.remove(question.id)
                            else selectedAnswers[question.id] = optIdx
                        }
                        .testTag("option_${currentIndex}_$optIdx")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }

        // Bottom controls
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { if (currentIndex > 0) currentIndex-- },
                    enabled = currentIndex > 0,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("मागील")
                }

                if (currentIndex < paper.questions.lastIndex) {
                    Button(
                        onClick = { currentIndex++ },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                    ) {
                        Text("पुढील प्रश्न")
                    }
                } else {
                    Button(
                        onClick = { showSubmitDialog = true },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = NavyDeep),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("submit_test_button")
                    ) {
                        Text("चाचणी सबमिट करा", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showSubmitDialog) {
        val skipped = paper.questions.size - selectedAnswers.size
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            title = { Text("मॉक टेस्ट सबमिट करायची का?") },
            text = {
                Text("तुम्ही ${paper.questions.size} पैकी ${selectedAnswers.size} प्रश्नांची उत्तरे दिली आहेत ($skipped वगळले). तुमचे गुण आणि विषयनिहाय विश्लेषण जतन केले जाईल.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitDialog = false
                        val elapsed = (totalSeconds - remainingSeconds).coerceAtLeast(1)
                        onSubmit(selectedAnswers.toMap(), elapsed)
                    },
                    modifier = Modifier.testTag("confirm_submit_test_button")
                ) {
                    Text("आता सबमिट करा")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) {
                    Text("पुनरावलोकन सुरू ठेवा")
                }
            }
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("चाचणी सोडायची का?") },
            text = { Text("आत्ता बाहेर पडल्यास या सत्रातील तुमची उत्तरे जतन होणार नाहीत.") },
            confirmButton = {
                Button(
                    onClick = { showExitDialog = false; onExit() },
                    colors = ButtonDefaults.buttonColors(containerColor = LiveCrimson)
                ) {
                    Text("बाहेर पडा")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("सुरू ठेवा")
                }
            }
        )
    }
}

@Composable
fun AttemptReviewScreen(
    attempt: TestAttempt,
    bookmarkedIds: List<String>,
    onToggleBookmark: (String) -> Unit,
    onClose: () -> Unit,
    onRetake: (MockTestPaper) -> Unit
) {
    BackHandler { onClose() }

    val paper = remember(attempt.testId) { CatalogData.findTestById(attempt.testId) }
    val subjects = remember(attempt) { DrishtiViewModel.computeSubjectAnalytics(listOf(attempt)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back))
                }
                Text(
                    text = "निकाल अहवाल",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                if (paper != null) {
                    TextButton(onClick = { onRetake(paper) }) {
                        Text("पुन्हा द्या")
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(attempt.testTitle, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            AccuracyRadialGauge(
                                accuracyPercent = attempt.accuracyPercent.toInt(),
                                label = "अचूकता"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "गुण: ${attempt.score.toClean()} / ${attempt.maxScore.toClean()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "बरोबर: ${attempt.correctCount}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SuccessGreen
                                )
                                Text(
                                    text = "चूक: ${attempt.wrongCount}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LiveCrimson
                                )
                                Text(
                                    text = "वगळले: ${attempt.skippedCount}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (subjects.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("विषयनिहाय विश्लेषण", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(12.dp))
                            SubjectAccuracyBars(subjects = subjects)
                        }
                    }
                }
            }

            if (paper != null) {
                item {
                    Text(
                        text = "स्पष्टीकरण व उत्तरे",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                itemsIndexed(paper.questions, key = { _, q -> q.id }) { idx, q ->
                    val chosen = attempt.answersMap[q.id]?.toInt()
                    val isCorrect = chosen == q.correctIndex
                    val isSkipped = chosen == null
                    val saved = q.id in bookmarkedIds

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            when {
                                isCorrect -> SuccessGreen.copy(alpha = 0.5f)
                                isSkipped -> MaterialTheme.colorScheme.outlineVariant
                                else -> LiveCrimson.copy(alpha = 0.5f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(
                                        text = when {
                                            isCorrect -> "बरोबर"
                                            isSkipped -> "वगळले"
                                            else -> "चूक"
                                        },
                                        containerColor = when {
                                            isCorrect -> SuccessContainer
                                            isSkipped -> MaterialTheme.colorScheme.surfaceVariant
                                            else -> LiveContainer
                                        },
                                        contentColor = when {
                                            isCorrect -> SuccessGreen
                                            isSkipped -> MaterialTheme.colorScheme.onSurfaceVariant
                                            else -> LiveCrimson
                                        }
                                    )
                                    Text(q.subject, style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(onClick = { onToggleBookmark(q.id) }) {
                                    Icon(
                                        imageVector = if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = stringResource(R.string.cd_bookmark),
                                        tint = if (saved) GoldBright else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "प्र. ${idx + 1}. ${q.prompt}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "बरोबर उत्तर: ${q.options[q.correctIndex]}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (chosen != null && !isCorrect) {
                                Spacer(Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Cancel, null, tint = LiveCrimson, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "तुमचे उत्तर: ${q.options.getOrElse(chosen) { "—" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LiveCrimson
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = q.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
