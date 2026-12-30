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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogBook
import com.example.data.CatalogCourse
import com.example.data.CatalogData
import com.example.data.CourseProgress
import com.example.data.ExamTrack
import com.example.data.LiveClassSession
import com.example.data.LiveStatus
import com.example.data.SubscriptionTier
import com.example.data.TestAttempt
import com.example.data.UserProfile
import com.example.ui.components.DrishtiAsyncImage
import com.example.ui.components.ExamFilterRow
import com.example.ui.components.PulsingLiveBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.GoldBright
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun HomeScreen(
    profile: UserProfile?,
    selectedExam: ExamTrack,
    booksList: List<CatalogBook>,
    coursesList: List<CatalogCourse>,
    sessionsList: List<LiveClassSession>,
    bannerSubtitle: String,
    progressList: List<CourseProgress>,
    attempts: List<TestAttempt>,
    onSelectExam: (ExamTrack) -> Unit,
    onNavigateTab: (Int) -> Unit,
    onOpenBook: (CatalogBook) -> Unit,
    onOpenCourse: (CatalogCourse) -> Unit,
    onOpenLiveSession: (LiveClassSession) -> Unit,
    onStartQuickMock: () -> Unit,
    onOpenPlans: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePlan = SubscriptionTier.fromCode(profile?.activePlan)
    val firstName = profile?.displayName?.trim()?.split(" ")?.firstOrNull().orEmpty().ifBlank { "विद्यार्थी" }

    val filteredBooks = booksList.filter {
        selectedExam == ExamTrack.ALL || it.examTrack == selectedExam
    }.ifEmpty { booksList }

    val liveNowSession = sessionsList.firstOrNull { it.status == LiveStatus.LIVE_NOW }
        ?: sessionsList.first()

    val avgAccuracy = if (attempts.isEmpty()) 0 else {
        attempts.map { it.accuracyPercent.toInt() }.average().toInt()
    }

    val continueProgress = progressList.maxByOrNull { it.updatedAt?.toDate()?.time ?: 0L }
    val continueCourse = continueProgress?.let { p -> coursesList.firstOrNull { it.id == p.courseId } }
        ?: coursesList.first()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .aspectRatio(16f / 9.2f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(NavyPrimary)
            ) {
                DrishtiAsyncImage(
                    resId = R.drawable.img_hero_exam_prep,
                    contentDescription = "स्पर्धा परीक्षा अभ्यास बॅनर",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    NavyDeep.copy(alpha = 0.94f),
                                    NavyPrimary.copy(alpha = 0.78f),
                                    NavyDeep.copy(alpha = 0.25f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = if (activePlan == SubscriptionTier.FREE) "मोफत प्लॅन" else activePlan.title,
                            containerColor = GoldBright,
                            contentColor = NavyDeep
                        )
                        StatusPill(
                            text = "${profile?.studyStreak ?: 1} दिवस सातत्य",
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = Color.White
                        )
                    }

                    Column(modifier = Modifier.fillMaxWidth(0.78f)) {
                        Text(
                            text = "नमस्कार, $firstName",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = bannerSubtitle.ifBlank { "तुमच्या ध्येय परीक्षेसाठी पुस्तके, लाईव्ह वर्ग व विश्लेषण एकाच ठिकाणी." },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFDCE6F4),
                            maxLines = 2
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onStartQuickMock,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldBright,
                                contentColor = NavyDeep
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(38.dp)
                                .testTag("hero_start_mock_button")
                        ) {
                            Text(
                                text = "सराव चाचणी घ्या",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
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

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeKpiTile(
                    icon = Icons.Default.LocalFireDepartment,
                    value = "${profile?.studyStreak ?: 1} दि.",
                    label = "सातत्य",
                    tint = AmberStreak,
                    bg = AmberContainer,
                    modifier = Modifier.weight(1f)
                )
                HomeKpiTile(
                    icon = Icons.Default.Quiz,
                    value = attempts.size.toString(),
                    label = "चाचण्या",
                    tint = InfoBlue,
                    bg = InfoContainer,
                    modifier = Modifier.weight(1f)
                )
                HomeKpiTile(
                    icon = Icons.Default.Analytics,
                    value = if (attempts.isEmpty()) "—" else "$avgAccuracy%",
                    label = "अचूकता",
                    tint = SuccessGreen,
                    bg = SuccessContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickHubCard(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        title = "पुस्तक भांडार",
                        subtitle = "${booksList.size} पुस्तके • प्रिंट/PDF",
                        onClick = { onNavigateTab(1) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickHubCard(
                        icon = Icons.Default.PlayCircle,
                        title = "व्हिडिओ कोर्सेस",
                        subtitle = "प्रो बॅचेस व PYQ",
                        onClick = { onNavigateTab(2) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickHubCard(
                        icon = Icons.Default.LiveTv,
                        title = "लाईव्ह क्लासेस",
                        subtitle = "वेळापत्रक व शंका निरसन",
                        onClick = { onNavigateTab(3) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickHubCard(
                        icon = Icons.Default.Analytics,
                        title = "चाचण्या व विश्लेषण",
                        subtitle = "प्रगती आलेख व उत्तरे",
                        onClick = { onNavigateTab(4) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "सध्या सुरू लाईव्ह वर्ग",
                actionLabel = "वेळापत्रक",
                onActionClick = { onNavigateTab(3) }
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOpenLiveSession(liveNowSession) }
                    .testTag("home_live_now_card")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 104.dp, height = 84.dp)
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        DrishtiAsyncImage(
                            resId = liveNowSession.thumbnailRes,
                            contentDescription = liveNowSession.title,
                            modifier = Modifier.fillMaxSize()
                        )
                        PulsingLiveBadge(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${liveNowSession.examTrack.shortLabel} • ${liveNowSession.subject}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = liveNowSession.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${liveNowSession.educator} • ${liveNowSession.learnersCount} विद्यार्थी पाहत आहेत",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = if (continueProgress != null) "अभ्यास पुढे सुरू ठेवा" else "विशेष व्हिडिओ बॅच",
                actionLabel = "सर्व कोर्सेस",
                onActionClick = { onNavigateTab(2) }
            )
            Spacer(Modifier.height(10.dp))
            val completed = continueProgress?.completedLessonIds?.size ?: 0
            val total = continueCourse.lessons.size.coerceAtLeast(1)
            val progressFrac = (completed.toFloat() / total).coerceIn(0f, 1f)

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onOpenCourse(continueCourse) }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DrishtiAsyncImage(
                            resId = continueCourse.thumbnailRes,
                            contentDescription = continueCourse.title,
                            modifier = Modifier
                                .size(width = 96.dp, height = 72.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill(
                                text = continueCourse.examTrack.shortLabel,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = continueCourse.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = continueCourse.instructor,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (completed > 0) "$total पैकी $completed धडे पूर्ण" else "${continueCourse.durationHours} तास • ${continueCourse.lessons.size} प्रमुख विभाग",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (completed > 0) "${(progressFrac * 100).toInt()}%" else "मोफत नमुना",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { if (completed > 0) progressFrac else 0.12f },
                        color = GoldBright,
                        trackColor = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50.dp))
                    )
                }
            }
        }

        if (activePlan == SubscriptionTier.FREE) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = NavyPrimary,
                    border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenPlans() }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(GoldBright.copy(alpha = 0.18f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "दृष्टी प्रो पास",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "सर्व व्हिडिओ बॅचेस, लाईव्ह नोट्स व पुस्तकांवर १५% सूट मिळवा.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD5DFEC)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        StatusPill(
                            text = "₹४९९/महिना",
                            containerColor = GoldBright,
                            contentColor = NavyDeep
                        )
                    }
                }
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SuccessContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "${activePlan.title} सक्रिय आहे — सर्व प्रो बॅचेस व चाचण्या सुरू आहेत.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SuccessGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "लोकप्रिय परीक्षा पुस्तके",
                actionLabel = "सर्व पहा",
                onActionClick = { onNavigateTab(1) }
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredBooks, key = { it.id }) { book ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .width(172.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenBook(book) }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(106.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                DrishtiAsyncImage(
                                    resId = book.imageRes,
                                    contentDescription = book.title,
                                    modifier = Modifier.fillMaxSize()
                                )
                                book.badge?.let { badge ->
                                    StatusPill(
                                        text = badge,
                                        containerColor = NavyDeep.copy(alpha = 0.88f),
                                        contentColor = GoldBright,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(6.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = book.author,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "₹${book.price}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "₹${book.mrp}",
                                        style = MaterialTheme.typography.labelSmall,
                                        textDecoration = TextDecoration.LineThrough,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${book.rating}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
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
private fun HomeKpiTile(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(bg, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun QuickHubCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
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
}
