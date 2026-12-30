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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CatalogCourse
import com.example.data.CatalogData
import com.example.data.CourseLesson
import com.example.data.CourseProgress
import com.example.data.ExamTrack
import com.example.data.SubscriptionTier
import com.example.ui.components.DrishtiAsyncImage
import com.example.ui.components.ExamFilterRow
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun CoursesScreen(
    selectedExam: ExamTrack,
    activePlan: SubscriptionTier,
    coursesList: List<CatalogCourse>,
    enrolledCourseIds: List<String>,
    progressMap: Map<String, CourseProgress>,
    onSelectExam: (ExamTrack) -> Unit,
    onOpenCourse: (CatalogCourse) -> Unit,
    onOpenSubscriptionSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val courses = remember(selectedExam, coursesList) {
        coursesList.filter {
            selectedExam == ExamTrack.ALL || it.examTrack == selectedExam
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = NavyPrimary,
                border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onOpenSubscriptionSheet)
                    .testTag("subscription_banner_card")
            ) {
                Box(
                    modifier = Modifier.background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0E2C52), NavyDeep)
                        )
                    )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (activePlan == SubscriptionTier.FREE) "दृष्टी प्रो पास" else activePlan.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                            StatusPill(
                                text = if (activePlan == SubscriptionTier.FREE) "अपग्रेड" else "सक्रिय",
                                containerColor = if (activePlan == SubscriptionTier.FREE) GoldBright else SuccessGreen,
                                contentColor = if (activePlan == SubscriptionTier.FREE) NavyDeep else Color.White
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (activePlan == SubscriptionTier.FREE) {
                                "एकाच सबस्क्रिप्शनमध्ये UPSC, MPSC, पोलीस भरती आणि तलाठीच्या सर्व बॅचेस व सराव चाचण्या अनलॉक करा."
                            } else {
                                "सर्व प्रो व्हिडिओ बॅचेस, PDF वर्ग नोट्स व अमर्याद मॉक टेस्ट सिरीज तुमच्या खात्यासाठी अनलॉक आहेत."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD5DFEC)
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (activePlan == SubscriptionTier.FREE) "₹४९९/महिना पासून सुरू" else "सबस्क्रिप्शन व्यवस्थापित करा",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldBright
                            )
                            Text(
                                text = "प्लॅन्स पहा →",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        item {
            ExamFilterRow(
                selectedTrack = selectedExam,
                onSelect = onSelectExam
            )
        }

        items(courses, key = { it.id }) { course ->
            val progress = progressMap[course.id]
            val isEnrolled = course.id in enrolledCourseIds || progress != null || activePlan != SubscriptionTier.FREE
            val doneCount = progress?.completedLessonIds?.size ?: 0
            val totalLessons = course.lessons.size.coerceAtLeast(1)
            val pct = ((doneCount * 100f) / totalLessons).toInt().coerceIn(0, 100)

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onOpenCourse(course) }
                    .testTag("course_card_${course.id}")
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 8.5f)
                    ) {
                        DrishtiAsyncImage(
                            resId = course.thumbnailRes,
                            contentDescription = course.title,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, NavyDeep.copy(alpha = 0.72f))
                                    )
                                )
                        )
                        StatusPill(
                            text = course.badge,
                            containerColor = GoldBright,
                            contentColor = NavyDeep,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Schedule, null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${course.durationHours} तास • ${course.language}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .size(38.dp)
                                .background(GoldBright, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PlayArrow, null, tint = NavyDeep, modifier = Modifier.size(22.dp))
                        }
                    }

                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = course.examTrack.shortLabel,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, null, tint = GoldBright, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "${course.rating} (${course.learnersLabel})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(course.title, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${course.instructor} • ${course.instructorTitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(10.dp))

                        if (isEnrolled && doneCount > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$totalLessons पैकी $doneCount धडे पूर्ण",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SuccessGreen
                                )
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { pct / 100f },
                                color = SuccessGreen,
                                trackColor = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50.dp))
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (activePlan != SubscriptionTier.FREE) "प्रो पासमध्ये अनलॉक" else "प्रो पासमध्ये समाविष्ट",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (activePlan != SubscriptionTier.FREE) SuccessGreen else MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "अभ्यासक्रम पहा →",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailSheet(
    course: CatalogCourse,
    activePlan: SubscriptionTier,
    isEnrolled: Boolean,
    progress: CourseProgress?,
    onDismiss: () -> Unit,
    onEnroll: (CatalogCourse) -> Unit,
    onToggleLesson: (CatalogCourse, CourseLesson) -> Unit,
    onOpenPlans: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hasFullAccess = activePlan != SubscriptionTier.FREE || isEnrolled
    var activeLesson by remember { mutableStateOf(course.lessons.first()) }
    val completedIds = progress?.completedLessonIds.orEmpty()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(NavyDeep)
            ) {
                DrishtiAsyncImage(
                    resId = course.thumbnailRes,
                    contentDescription = activeLesson.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NavyDeep.copy(alpha = 0.56f))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    StatusPill(
                        text = if (activeLesson.freePreview) "मोफत नमुना" else if (hasFullAccess) "अनलॉक" else "प्रो धडा",
                        containerColor = GoldBright,
                        contentColor = NavyDeep
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = activeLesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 2
                    )
                    Text(
                        text = activeLesson.keyTakeaways,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDCE6F4),
                        maxLines = 2
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(course.title, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "${course.instructor} • ${course.instructorTitle}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = course.overview,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(14.dp))
            if (!hasFullAccess) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onOpenPlans,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = NavyDeep),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("प्रो सदस्यत्व घ्या")
                    }
                    OutlinedButton(
                        onClick = { onEnroll(course) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("मोफत सुरू करा")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            Text(
                text = "अभ्यासक्रम (${course.lessons.size} पैकी ${completedIds.size} पूर्ण)",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))

            course.lessons.forEach { lesson ->
                val isDone = lesson.id in completedIds
                val canWatch = hasFullAccess || lesson.freePreview
                val isCurrent = activeLesson.id == lesson.id

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    else MaterialTheme.colorScheme.surfaceVariant,
                    border = if (isCurrent) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { activeLesson = lesson }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (canWatch) {
                            Checkbox(
                                checked = isDone,
                                onCheckedChange = { onToggleLesson(course, lesson) }
                            )
                        } else {
                            Box(
                                modifier = Modifier.size(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "लॉक केलेला धडा",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${lesson.module} • ${lesson.durationMinutes} मि.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (lesson.freePreview && !hasFullAccess) {
                            StatusPill(
                                text = "मोफत",
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionPlansSheet(
    activePlan: SubscriptionTier,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSelectPlan: (SubscriptionTier) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("दृष्टी व्हिडिओ कोर्स प्लॅन्स", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "एकाच पासमध्ये UPSC, MPSC राज्यसेवा, गट ब व क, पोलीस भरती व तलाठीच्या सर्व बॅचेस.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SubscriptionTier.entries.filter { it != SubscriptionTier.FREE }.forEach { tier ->
                val isCurrent = tier == activePlan
                val isBest = tier == SubscriptionTier.YEARLY
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isBest) NavyPrimary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (isCurrent || isBest) 2.dp else 1.dp,
                        color = if (isCurrent) SuccessGreen else if (isBest) GoldBright else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tier.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isBest) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            StatusPill(
                                text = if (isCurrent) "सक्रिय" else tier.savingsLabel,
                                containerColor = if (isCurrent) SuccessGreen else GoldBright,
                                contentColor = if (isCurrent) Color.White else NavyDeep
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "₹${tier.priceInr}",
                                style = MaterialTheme.typography.displaySmall,
                                color = if (isBest) GoldBright else MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = tier.durationLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isBest) Color(0xFFD5DFEC) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        tier.perks.forEach { perk ->
                            Row(
                                modifier = Modifier.padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isBest) GoldBright else SuccessGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = perk,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isBest) Color(0xFFF0F4FA) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onSelectPlan(tier); onDismiss() },
                            enabled = !isBusy && !isCurrent,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isBest) GoldBright else MaterialTheme.colorScheme.primary,
                                contentColor = if (isBest) NavyDeep else Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("activate_plan_${tier.code.lowercase()}")
                        ) {
                            Text(
                                text = if (isCurrent) "सध्याचा प्लॅन" else "${tier.title} सुरू करा",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (activePlan != SubscriptionTier.FREE) {
                OutlinedButton(
                    onClick = { onSelectPlan(SubscriptionTier.FREE); onDismiss() },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("मोफत पूर्वावलोकनावर परत जा")
                }
            }
        }
    }
}
