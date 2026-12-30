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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CatalogData
import com.example.data.ExamTrack
import com.example.data.MockTestPaper
import com.example.data.TestAttempt
import com.example.ui.components.AccuracyRadialGauge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExamFilterRow
import com.example.ui.components.ScoreTrendLineChart
import com.example.ui.components.StatusPill
import com.example.ui.components.SubjectAccuracyBars
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.GoldBright
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoContainer
import com.example.ui.theme.LiveContainer
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.DrishtiViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun TestsAndAnalyticsScreen(
    selectedExam: ExamTrack,
    attempts: List<TestAttempt>,
    onSelectExam: (ExamTrack) -> Unit,
    onStartTest: (MockTestPaper) -> Unit,
    onReviewAttempt: (TestAttempt) -> Unit,
    onDeleteAttempt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var segment by remember { mutableIntStateOf(0) } // 0 = Series, 1 = Analytics, 2 = History

    val papers = remember(selectedExam) {
        CatalogData.mockTests.filter {
            selectedExam == ExamTrack.ALL || it.examTrack == selectedExam
        }
    }

    val subjectStats = remember(attempts) {
        DrishtiViewModel.computeSubjectAnalytics(attempts)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = segment == 0,
                        onClick = { segment = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 3),
                        modifier = Modifier.testTag("tests_tab_series")
                    ) {
                        Text("चाचण्या")
                    }
                    SegmentedButton(
                        selected = segment == 1,
                        onClick = { segment = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 3),
                        modifier = Modifier.testTag("tests_tab_analytics")
                    ) {
                        Text("विश्लेषण")
                    }
                    SegmentedButton(
                        selected = segment == 2,
                        onClick = { segment = 2 },
                        shape = SegmentedButtonDefaults.itemShape(2, 3),
                        modifier = Modifier.testTag("tests_tab_history")
                    ) {
                        Text("इतिहास (${attempts.size})")
                    }
                }
            }
        }

        when (segment) {
            0 -> {
                item {
                    ExamFilterRow(
                        selectedTrack = selectedExam,
                        onSelect = onSelectExam
                    )
                }
                items(papers, key = { it.id }) { paper ->
                    val latest = attempts.firstOrNull { it.testId == paper.id }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onStartTest(paper) }
                            .testTag("mock_test_card_${paper.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusPill(
                                        text = paper.examTrack.shortLabel,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    paper.badge?.let { badge ->
                                        StatusPill(
                                            text = badge,
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                                latest?.let {
                                    StatusPill(
                                        text = "मागील: ${it.accuracyPercent}%",
                                        containerColor = SuccessContainer,
                                        contentColor = SuccessGreen
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(paper.title, style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = paper.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MetaIconLabel(Icons.Default.Quiz, "${paper.questions.size} प्रश्न")
                                    MetaIconLabel(Icons.Default.Schedule, "${paper.durationMinutes} मि.")
                                    Text(
                                        text = "+${paper.positiveMarks.toClean()} / -${paper.negativeMarks.toClean()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = { onStartTest(paper) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("start_test_${paper.id}")
                                ) {
                                    Text(if (latest == null) "सुरू करा" else "पुन्हा द्या")
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                if (attempts.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            EmptyStateCard(
                                icon = Icons.Default.Analytics,
                                title = "अजून विश्लेषण उपलब्ध नाही",
                                subtitle = "अचूकता मीटर, प्रगती आलेख आणि विषयनिहाय विश्लेषण पाहण्यासाठी तुमची पहिली मॉक टेस्ट पूर्ण करा.",
                                ctaLabel = "पहिली मॉक टेस्ट सुरू करा",
                                onCtaClick = { onStartTest(CatalogData.mockTests.first()) }
                            )
                        }
                    }
                } else {
                    val totalCorrect = attempts.sumOf { it.correctCount }.toInt()
                    val totalWrong = attempts.sumOf { it.wrongCount }.toInt()
                    val totalAttempted = totalCorrect + totalWrong
                    val overallAccuracy = if (totalAttempted == 0) 0 else ((totalCorrect * 100) / totalAttempted)
                    val totalQuestions = attempts.sumOf { it.totalQuestions }.toInt()
                    val totalSeconds = attempts.sumOf { it.durationSeconds }.toInt()
                    val avgSecPerQ = if (totalAttempted == 0) 0 else (totalSeconds / totalAttempted)
                    val bestAccuracy = attempts.maxOfOrNull { it.accuracyPercent.toInt() } ?: 0

                    val trendAttempts = attempts.take(6).reversed()
                    val trendValues = trendAttempts.map { it.accuracyPercent.toInt() }
                    val trendLabels = trendAttempts.mapIndexed { idx, _ -> "च${idx + 1}" }

                    val strongest = subjectStats.firstOrNull()
                    val weakest = subjectStats.lastOrNull()?.takeIf { subjectStats.size > 1 }

                    // Accuracy overview card
                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AccuracyRadialGauge(
                                    accuracyPercent = overallAccuracy,
                                    label = "अचूकता"
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    AnalyticsStatRow("पूर्ण चाचण्या", "${attempts.size}", InfoBlue)
                                    AnalyticsStatRow("बरोबर / चूक", "$totalCorrect / $totalWrong", SuccessGreen)
                                    AnalyticsStatRow("सरासरी वेग", "${avgSecPerQ} से./प्र.", AmberStreak)
                                    AnalyticsStatRow("सर्वोत्तम अचूकता", "$bestAccuracy%", MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }

                    // Trend chart card
                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.TrendingUp, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("अचूकता प्रगती", style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    text = "मागील ${trendAttempts.size} मॉक टेस्टचे परिणाम",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(10.dp))
                                ScoreTrendLineChart(
                                    accuracyPoints = trendValues,
                                    labels = trendLabels
                                )
                            }
                        }
                    }

                    // Strength & Weak Spot insights
                    if (strongest != null) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = SuccessContainer,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text("सर्वोच्च विषय", style = MaterialTheme.typography.labelMedium, color = SuccessGreen)
                                        Spacer(Modifier.height(4.dp))
                                        Text(strongest.subject, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                                        Text("${strongest.accuracyPercent}% अचूकता", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                                    }
                                }
                                if (weakest != null) {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (weakest.accuracyPercent < 50) LiveContainer else AmberContainer,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.WarningAmber,
                                                    contentDescription = null,
                                                    tint = if (weakest.accuracyPercent < 50) LiveCrimson else AmberStreak,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    "सुधारणेची गरज",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (weakest.accuracyPercent < 50) LiveCrimson else AmberStreak
                                                )
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(weakest.subject, style = MaterialTheme.typography.titleMedium, color = NavyDeep)
                                            Text(
                                                "${weakest.accuracyPercent}% अचूकता",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (weakest.accuracyPercent < 50) LiveCrimson else AmberStreak
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Subject mastery bars
                    if (subjectStats.isNotEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("विषयनिहाय प्रगती", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "सर्व प्रयत्नांमधून $totalQuestions प्रश्नांचे विश्लेषण",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(14.dp))
                                    SubjectAccuracyBars(subjects = subjectStats)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                if (attempts.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            EmptyStateCard(
                                icon = Icons.Default.History,
                                title = "अजून चाचणी इतिहास नाही",
                                subtitle = "सबमिट केलेल्या चाचण्या आणि त्यांची स्पष्टीकरणे येथे जतन होतील.",
                                ctaLabel = "टेस्ट सिरीज पहा",
                                onCtaClick = { segment = 0 }
                            )
                        }
                    }
                } else {
                    items(attempts, key = { it.id }) { attempt ->
                        val dateStr = attempt.createdAt?.toDate()?.let {
                            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(it)
                        } ?: "आत्ताच"

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onReviewAttempt(attempt) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .background(
                                            when {
                                                attempt.accuracyPercent >= 75 -> SuccessContainer
                                                attempt.accuracyPercent >= 45 -> AmberContainer
                                                else -> LiveContainer
                                            },
                                            RoundedCornerShape(14.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${attempt.accuracyPercent}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            attempt.accuracyPercent >= 75 -> SuccessGreen
                                            attempt.accuracyPercent >= 45 -> AmberStreak
                                            else -> LiveCrimson
                                        }
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(attempt.testTitle, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "गुण ${attempt.score.toClean()}/${attempt.maxScore.toClean()} • ${attempt.correctCount}✓ ${attempt.wrongCount}✗ ${attempt.skippedCount}–",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "$dateStr • स्पष्टीकरणासाठी टॅप करा",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                IconButton(onClick = { onDeleteAttempt(attempt.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "चाचणी नोंद हटवा",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaIconLabel(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(3.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AnalyticsStatRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}

fun Double.toClean(): String =
    if (this % 1.0 == 0.0) this.toInt().toString() else String.format(Locale.US, "%.2f", this)
