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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.ExamTrack
import com.example.data.LiveClassNote
import com.example.data.LiveClassSession
import com.example.data.LiveStatus
import com.example.ui.components.DrishtiAsyncImage
import com.example.ui.components.ExamFilterRow
import com.example.ui.components.PulsingLiveBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoldBright
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@Composable
fun LiveScreen(
    selectedExam: ExamTrack,
    sessionsList: List<LiveClassSession>,
    remindedLiveIds: List<String>,
    savedNotes: List<LiveClassNote>,
    onSelectExam: (ExamTrack) -> Unit,
    onToggleReminder: (LiveClassSession) -> Unit,
    onOpenSession: (LiveClassSession) -> Unit,
    modifier: Modifier = Modifier
) {
    val sessions = remember(selectedExam, sessionsList) {
        sessionsList.filter {
            selectedExam == ExamTrack.ALL || it.examTrack == selectedExam
        }
    }
    val liveNow = sessions.filter { it.status == LiveStatus.LIVE_NOW }
    val upcoming = sessions.filter { it.status == LiveStatus.UPCOMING }
    val recorded = sessions.filter { it.status == LiveStatus.RECORDED }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ExamFilterRow(
                selectedTrack = selectedExam,
                onSelect = onSelectExam
            )
        }

        if (liveNow.isNotEmpty()) {
            items(liveNow, key = { it.id }) { session ->
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, GoldBright.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onOpenSession(session) }
                        .testTag("live_now_featured_${session.id}")
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        ) {
                            DrishtiAsyncImage(
                                resId = session.thumbnailRes,
                                contentDescription = session.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, NavyDeep.copy(alpha = 0.85f))
                                        )
                                    )
                            )
                            PulsingLiveBadge(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = NavyDeep.copy(alpha = 0.75f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.People, null, tint = GoldBright, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${session.learnersCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "${session.examTrack.shortLabel} • ${session.subject}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldBright
                                )
                                Text(
                                    text = session.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(session.educator, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = session.timeLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onOpenSession(session) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("वर्गात सामील व्हा")
                            }
                        }
                    }
                }
            }
        }

        if (upcoming.isNotEmpty()) {
            item {
                SectionHeader(title = "आगामी लाईव्ह वेळापत्रक")
            }
            items(upcoming, key = { it.id }) { session ->
                val isReminded = session.id in remindedLiveIds
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenSession(session) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DrishtiAsyncImage(
                            resId = session.thumbnailRes,
                            contentDescription = session.title,
                            modifier = Modifier
                                .size(width = 86.dp, height = 78.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill(
                                text = session.timeLabel,
                                containerColor = InfoContainer,
                                contentColor = InfoBlue
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = session.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${session.educator} • ${session.durationMinutes} मि.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onToggleReminder(session) },
                            modifier = Modifier.testTag("remind_live_${session.id}")
                        ) {
                            Icon(
                                imageVector = if (isReminded) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                                contentDescription = stringResource(R.string.cd_reminder),
                                tint = if (isReminded) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        if (recorded.isNotEmpty()) {
            item {
                SectionHeader(title = "मागील लाईव्ह रेकॉर्डिंग्ज")
            }
            items(recorded, key = { it.id }) { session ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenSession(session) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 90.dp, height = 72.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            DrishtiAsyncImage(
                                resId = session.thumbnailRes,
                                contentDescription = session.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            Icon(
                                imageVector = Icons.Default.PlayCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(30.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2
                            )
                            Text(
                                text = "${session.educator} • ${session.timeLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (savedNotes.isNotEmpty()) {
            item {
                SectionHeader(title = "तुमच्या लाईव्ह नोट्स व शंका (${savedNotes.size})")
            }
            items(savedNotes.take(5), key = { it.id }) { note ->
                val badgeLabel = if (note.noteType == "DOUBT") "शंका" else "नोंद"
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = badgeLabel,
                                containerColor = if (note.noteType == "DOUBT") InfoContainer else SuccessContainer,
                                contentColor = if (note.noteType == "DOUBT") InfoBlue else SuccessGreen
                            )
                            Text(
                                text = note.classTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(note.text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveClassroomSheet(
    session: LiveClassSession,
    notesForSession: List<LiveClassNote>,
    isReminded: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onToggleReminder: (LiveClassSession) -> Unit,
    onSaveNote: (LiveClassSession, String, String, () -> Unit) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var noteTypeIndex by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf("") }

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
                    resId = session.thumbnailRes,
                    contentDescription = session.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NavyDeep.copy(alpha = 0.62f))
                )
                if (session.status == LiveStatus.LIVE_NOW) {
                    PulsingLiveBadge(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(session.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        text = "${session.educator} • ${session.timeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldBright
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = session.topicSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (session.status == LiveStatus.UPCOMING) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { onToggleReminder(session) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (isReminded) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (isReminded) "स्मरणपत्र सुरू आहे — बंद करण्यासाठी दाबा" else "लाईव्ह सुरू झाल्यावर आठवण करा")
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("महत्त्वाचे मुद्दे", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    session.keyBoardNotes.forEach { bullet ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(bullet, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("शंका विचारा किंवा अभ्यास नोंद जतन करा", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = noteTypeIndex == 0,
                    onClick = { noteTypeIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) {
                    Icon(Icons.Default.QuestionAnswer, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("शंका")
                }
                SegmentedButton(
                    selected = noteTypeIndex == 1,
                    onClick = { noteTypeIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) {
                    Icon(Icons.Default.Bookmark, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("अभ्यास नोंद")
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 500) text = it },
                    placeholder = {
                        Text(if (noteTypeIndex == 0) "तुमचा प्रश्न येथे लिहा..." else "महत्त्वाचा मुद्दा जतन करा...")
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("live_note_input")
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    enabled = text.isNotBlank() && !isBusy,
                    onClick = {
                        val type = if (noteTypeIndex == 0) "DOUBT" else "NOTE"
                        onSaveNote(session, text, type) { text = "" }
                    },
                    modifier = Modifier
                        .background(
                            if (text.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(12.dp)
                        )
                        .testTag("live_note_send_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "पाठवा",
                        tint = if (text.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (notesForSession.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                notesForSession.forEach { item ->
                    val typeMr = if (item.noteType == "DOUBT") "शंका" else "अभ्यास नोंद"
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = typeMr,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.noteType == "DOUBT") InfoBlue else SuccessGreen
                                )
                                Text(item.text, style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { onDeleteNote(item.id) }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "नोंद हटवा",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
