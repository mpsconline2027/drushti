package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import com.example.data.ExamTrack
import com.example.data.StudyMedium
import com.example.data.SubscriptionTier
import com.example.data.UserProfile
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileSheet(
    profile: UserProfile?,
    emailFallback: String,
    orderCount: Int,
    attemptCount: Int,
    onDismiss: () -> Unit,
    onSelectTargetExam: (ExamTrack) -> Unit,
    onSelectMedium: (StudyMedium) -> Unit,
    onOpenPlans: () -> Unit,
    onOpenDataPath: () -> Unit,
    onSignOut: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val displayName = profile?.displayName ?: "विद्यार्थी"
    val email = profile?.email?.ifBlank { emailFallback } ?: emailFallback
    val activePlan = SubscriptionTier.fromCode(profile?.activePlan)
    val targetExam = ExamTrack.fromCode(profile?.targetExam)
    val medium = StudyMedium.fromCode(profile?.medium)
    val bookmarks = profile?.bookmarkedQuestionIds.orEmpty()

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                val initials = displayName.trim().split(" ").filter { it.isNotBlank() }
                    .take(2).joinToString("") { it.first().uppercase() }.ifBlank { "वि" }
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(NavyPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.headlineSmall,
                        color = GoldBright
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(displayName, style = MaterialTheme.typography.titleLarge)
                    if (email.isNotBlank()) {
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "$attemptCount चाचण्या • $orderCount पुस्तक ऑर्डर्स",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Active Subscription Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = NavyPrimary,
                border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.WorkspacePremium, null, tint = GoldBright, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activePlan.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(
                            text = if (activePlan == SubscriptionTier.FREE) "सर्व प्रो बॅचेससाठी अपग्रेड करा" else "सक्रिय सदस्यता लाभ उपलब्ध",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD5DFEC)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GoldBright,
                        onClick = { onDismiss(); onOpenPlans() }
                    ) {
                        Text(
                            text = "प्लॅन्स",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyDeep,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("मुख्य ध्येय परीक्षा", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ExamTrack.entries.filter { it != ExamTrack.ALL }.forEach { track ->
                    FilterChip(
                        selected = track == targetExam,
                        onClick = { onSelectTargetExam(track) },
                        label = { Text(track.shortLabel) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("अभ्यासाचे माध्यम", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StudyMedium.entries.forEach { m ->
                    FilterChip(
                        selected = m == medium,
                        onClick = { onSelectMedium(m) },
                        label = { Text(m.label) }
                    )
                }
            }

            if (bookmarks.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bookmark, null, tint = GoldBright, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("बुकमार्क केलेले प्रश्न (${bookmarks.size})", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                bookmarks.take(4).forEach { qId ->
                    val q = CatalogData.allQuestionsById[qId]
                    if (q != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                StatusPill(
                                    text = q.subject,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(q.prompt, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            OutlinedButton(
                onClick = { onDismiss(); onOpenDataPath() },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_drustiai_path_button")
            ) {
                Icon(Icons.Default.Sync, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("डेटा अपडेट पाथ (drustiai/data)")
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LiveCrimson),
                border = BorderStroke(1.dp, LiveCrimson.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.sign_out))
            }
        }
    }
}
