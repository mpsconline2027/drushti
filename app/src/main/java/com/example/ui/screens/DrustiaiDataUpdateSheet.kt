package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BookFormat
import com.example.data.DrustiaiConfig
import com.example.data.ExamTrack
import com.example.data.LiveStatus
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoContainer
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DrustiaiDataUpdateSheet(
    config: DrustiaiConfig?,
    remoteBookCount: Int,
    remoteCourseCount: Int,
    remoteLiveCount: Int,
    isAdmin: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSaveBanner: (String, String, String) -> Unit,
    onSaveBook: (
        bookId: String,
        title: String,
        subtitle: String,
        examTrack: ExamTrack,
        format: BookFormat,
        price: Int,
        mrp: Int,
        edition: String
    ) -> Unit,
    onSaveLiveSession: (
        sessionId: String,
        title: String,
        subject: String,
        examTrack: ExamTrack,
        status: LiveStatus,
        timeLabel: String,
        durationMinutes: Int
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tab by remember { mutableIntStateOf(0) }

    var bannerTitle by remember(config) { mutableStateOf(config?.bannerTitle.orEmpty().ifBlank { "दृष्टी AI" }) }
    var bannerSubtitle by remember(config) {
        mutableStateOf(
            config?.bannerSubtitle.orEmpty()
                .ifBlank { "तुमच्या ध्येय परीक्षेसाठी पुस्तके, लाईव्ह वर्ग व विश्लेषण एकाच ठिकाणी." }
        )
    }
    var versionLabel by remember(config) { mutableStateOf(config?.versionLabel.orEmpty().ifBlank { "२०२६.१" }) }

    var bookId by remember { mutableStateOf("bk_custom_1") }
    var bookTitle by remember { mutableStateOf("") }
    var bookSubtitle by remember { mutableStateOf("") }
    var bookExam by remember { mutableStateOf(ExamTrack.MPSC) }
    var bookFormat by remember { mutableStateOf(BookFormat.PAPERBACK) }
    var bookPrice by remember { mutableStateOf("399") }
    var bookMrp by remember { mutableStateOf("550") }
    var bookEdition by remember { mutableStateOf("२०२६ आवृत्ती") }

    var liveId by remember { mutableStateOf("live_custom_1") }
    var liveTitle by remember { mutableStateOf("") }
    var liveSubject by remember { mutableStateOf("सामान्य ज्ञान") }
    var liveExam by remember { mutableStateOf(ExamTrack.MPSC) }
    var liveStatus by remember { mutableStateOf(LiveStatus.UPCOMING) }
    var liveTime by remember { mutableStateOf("आज • रात्री ८:३० वा.") }
    var liveDuration by remember { mutableStateOf("60") }

    var errorText by remember { mutableStateOf<String?>(null) }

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("दृष्टी AI डेटा अपडेट पाथ", style = MaterialTheme.typography.headlineSmall)
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = InfoContainer,
                border = BorderStroke(1.dp, InfoBlue.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Firestore डेटा पाथ:",
                        style = MaterialTheme.typography.labelMedium,
                        color = InfoBlue
                    )
                    Text(
                        text = "drustiai/data\n• drustiai/data/books/{bookId}\n• drustiai/data/courses/{courseId}\n• drustiai/data/live/{sessionId}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SuccessContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CloudDone, null, tint = SuccessGreen, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "सिंक स्थिती: पुस्तके ($remoteBookCount) • कोर्सेस ($remoteCourseCount) • लाईव्ह ($remoteLiveCount)",
                        style = MaterialTheme.typography.labelLarge,
                        color = SuccessGreen
                    )
                }
            }

            if (!isAdmin) {
                Text(
                    text = "या पाथवरून (drustiai/data) नवीन पुस्तके, कोर्सेस आणि लाईव्ह वर्ग रिअल-टाइम अपडेट केले जातात. डेटा संपादन केवळ ॲडमिन खात्यासाठी उपलब्ध आहे.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = tab == 0,
                        onClick = { tab = 0; errorText = null },
                        shape = SegmentedButtonDefaults.itemShape(0, 3)
                    ) { Text("बॅनर") }
                    SegmentedButton(
                        selected = tab == 1,
                        onClick = { tab = 1; errorText = null },
                        shape = SegmentedButtonDefaults.itemShape(1, 3)
                    ) { Text("पुस्तक") }
                    SegmentedButton(
                        selected = tab == 2,
                        onClick = { tab = 2; errorText = null },
                        shape = SegmentedButtonDefaults.itemShape(2, 3)
                    ) { Text("लाईव्ह") }
                }

                when (tab) {
                    0 -> {
                        OutlinedTextField(
                            value = bannerTitle,
                            onValueChange = { bannerTitle = it.take(120); errorText = null },
                            label = { Text("शीर्षक (Banner Title)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = bannerSubtitle,
                            onValueChange = { bannerSubtitle = it.take(220); errorText = null },
                            label = { Text("मुख्य संदेश (Home Subtitle)") },
                            minLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = versionLabel,
                            onValueChange = { versionLabel = it.take(40); errorText = null },
                            label = { Text("आवृत्ती (Version)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onSaveBanner(bannerTitle.trim(), bannerSubtitle.trim(), versionLabel.trim())
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("drustiai_save_banner_button")
                        ) {
                            Icon(Icons.Default.CloudUpload, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (isBusy) "अपडेट होत आहे..." else "drustiai/data अपडेट करा", fontWeight = FontWeight.Bold)
                        }
                    }

                    1 -> {
                        OutlinedTextField(
                            value = bookId,
                            onValueChange = { bookId = it.filter { c -> c.isLetterOrDigit() || c == '_' || c == '-' }.take(64) },
                            label = { Text("पुस्तक ID (उदा. bk_mpsc_2026)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = bookTitle,
                            onValueChange = { bookTitle = it.take(150); errorText = null },
                            label = { Text("पुस्तकाचे नाव") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = bookSubtitle,
                            onValueChange = { bookSubtitle = it.take(200) },
                            label = { Text("उपशीर्षक") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ExamTrack.entries.filter { it != ExamTrack.ALL }.forEach { track ->
                                FilterChip(
                                    selected = track == bookExam,
                                    onClick = { bookExam = track },
                                    label = { Text(track.shortLabel) }
                                )
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BookFormat.entries.forEach { fmt ->
                                FilterChip(
                                    selected = fmt == bookFormat,
                                    onClick = { bookFormat = fmt },
                                    label = { Text(fmt.label) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = bookPrice,
                                onValueChange = { bookPrice = it.filter { c -> c.isDigit() }.take(5) },
                                label = { Text("किंमत ₹") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = bookMrp,
                                onValueChange = { bookMrp = it.filter { c -> c.isDigit() }.take(5) },
                                label = { Text("MRP ₹") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = bookEdition,
                            onValueChange = { bookEdition = it.take(80) },
                            label = { Text("आवृत्ती") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val priceVal = bookPrice.toIntOrNull() ?: 0
                                val mrpVal = bookMrp.toIntOrNull() ?: priceVal
                                when {
                                    bookId.isBlank() -> errorText = "कृपया वैध पुस्तक ID टाका."
                                    bookTitle.isBlank() -> errorText = "कृपया पुस्तकाचे नाव टाका."
                                    else -> {
                                        errorText = null
                                        onSaveBook(
                                            bookId,
                                            bookTitle.trim(),
                                            bookSubtitle.trim(),
                                            bookExam,
                                            bookFormat,
                                            priceVal,
                                            mrpVal,
                                            bookEdition.trim().ifBlank { "२०२६ आवृत्ती" }
                                        )
                                    }
                                }
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("drustiai_save_book_button")
                        ) {
                            Icon(Icons.Default.CloudUpload, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (isBusy) "सेव्ह होत आहे..." else "पुस्तक अपडेट करा", fontWeight = FontWeight.Bold)
                        }
                    }

                    2 -> {
                        OutlinedTextField(
                            value = liveId,
                            onValueChange = { liveId = it.filter { c -> c.isLetterOrDigit() || c == '_' || c == '-' }.take(64) },
                            label = { Text("लाईव्ह वर्ग ID (उदा. live_new_1)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = liveTitle,
                            onValueChange = { liveTitle = it.take(150); errorText = null },
                            label = { Text("वर्गाचा विषय / शीर्षक") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = liveSubject,
                            onValueChange = { liveSubject = it.take(80) },
                            label = { Text("विषय (उदा. राज्यशास्त्र)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ExamTrack.entries.filter { it != ExamTrack.ALL }.forEach { track ->
                                FilterChip(
                                    selected = track == liveExam,
                                    onClick = { liveExam = track },
                                    label = { Text(track.shortLabel) }
                                )
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LiveStatus.entries.forEach { st ->
                                FilterChip(
                                    selected = st == liveStatus,
                                    onClick = { liveStatus = st },
                                    label = { Text(st.label) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = liveTime,
                                onValueChange = { liveTime = it.take(80) },
                                label = { Text("वेळ") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.4f)
                            )
                            OutlinedTextField(
                                value = liveDuration,
                                onValueChange = { liveDuration = it.filter { c -> c.isDigit() }.take(3) },
                                label = { Text("मिनिटे") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                        Button(
                            onClick = {
                                val mins = (liveDuration.toIntOrNull() ?: 60).coerceIn(1, 600)
                                when {
                                    liveId.isBlank() -> errorText = "कृपया वैध लाईव्ह वर्ग ID टाका."
                                    liveTitle.isBlank() -> errorText = "कृपया वर्गाचे शीर्षक टाका."
                                    else -> {
                                        errorText = null
                                        onSaveLiveSession(
                                            liveId,
                                            liveTitle.trim(),
                                            liveSubject.trim().ifBlank { "सामान्य ज्ञान" },
                                            liveExam,
                                            liveStatus,
                                            liveTime.trim().ifBlank { "आज" },
                                            mins
                                        )
                                    }
                                }
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("drustiai_save_live_button")
                        ) {
                            Icon(Icons.Default.CloudUpload, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (isBusy) "सेव्ह होत आहे..." else "लाईव्ह वर्ग अपडेट करा", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
