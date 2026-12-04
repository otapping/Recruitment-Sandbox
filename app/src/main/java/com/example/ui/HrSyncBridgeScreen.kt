package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.RecruitmentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HrSyncBridgeScreen(viewModel: RecruitmentViewModel) {
    val activeAccent by viewModel.selectedThemeAccent.collectAsState()
    val themeColor = when (activeAccent) {
        0 -> Color(0xFF386A20) // Forest Jade
        1 -> Color(0xFF0F52BA) // Sapphire Breeze
        2 -> Color(0xFF702963) // Byzantium Purple
        3 -> Color(0xFFD27D2D) // Sunset Copper
        else -> Color(0xFF38BDF8) // Cosmic Slate
    }

    val context = LocalContext.current
    val candName by viewModel.candidateName.collectAsState()
    val activeRole by viewModel.selectedJobRole.collectAsState()

    val buddyName by viewModel.handoverBuddyName.collectAsState()
    val laptopType by viewModel.handoverLaptopType.collectAsState()
    val startDate by viewModel.handoverStartDate.collectAsState()
    val syncLogs by viewModel.handoverSyncLogs.collectAsState()
    val isSyncing by viewModel.isHandoverSyncing.collectAsState()
    val completed by viewModel.handoverCompleted.collectAsState()
    val roadmap by viewModel.handoverRoadmapGenerated.collectAsState()

    val candidateDisplayName = candName.ifBlank { "Diana Prince" }
    val roleTitle = activeRole?.title ?: "Senior Android Engineer"

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("handover_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = themeColor.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(themeColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Automated HR Sync & Handover",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Module 5 • Secure Workday Handshake & Day 1-5 Roadmap",
                                style = MaterialTheme.typography.labelSmall,
                                color = themeColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Synchronize candidate payroll, contracts, Okta logins, and Slack configurations securely to Workday, then generate an interactive first-week roadmap.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Configuration details before Syncing
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Settings, null, tint = themeColor)
                                Text("Onboarding & Handover Setup", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }

                            // Buddy Assignment input
                            OutlinedTextField(
                                value = buddyName,
                                onValueChange = { viewModel.handoverBuddyName.value = it },
                                label = { Text("Assign Onboarding Peer Buddy") },
                                placeholder = { Text("E.g. Clark Kent") },
                                modifier = Modifier.fillMaxWidth().testTag("buddy_input"),
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Person, null, tint = themeColor) }
                            )

                            // Start Date
                            OutlinedTextField(
                                value = startDate,
                                onValueChange = { viewModel.handoverStartDate.value = it },
                                label = { Text("Target Start Date (YYYY-MM-DD)") },
                                placeholder = { Text("2026-08-01") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.DateRange, null, tint = themeColor) }
                            )

                            // Laptop selection drop buttons
                            Column {
                                Text("Select Reserved Corporate Workstation Laptop:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val computers = listOf("MacBook Pro 16\" (M3 Max)", "Dell XPS 15 (i9, 64GB)", "ThinkPad P1 Gen 6")
                                    computers.forEach { pc ->
                                        val isSelected = laptopType == pc
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) themeColor else MaterialTheme.colorScheme.surfaceVariant)
                                                .border(
                                                    BorderStroke(1.dp, if (isSelected) themeColor else Color.Transparent),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable { viewModel.handoverLaptopType.value = pc }
                                                .padding(vertical = 10.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = pc,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    viewModel.executeHandoversSyncBridge(candidateDisplayName, roleTitle)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                                enabled = !isSyncing && buddyName.isNotBlank() && startDate.isNotBlank(),
                                modifier = Modifier.fillMaxWidth().testTag("btn_trigger_sync")
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Establishing Workday Handshake...")
                                } else {
                                    Icon(Icons.Default.Power, null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Execute Secure API Sync Handover")
                                }
                            }
                        }
                    }
                }

                // Interactive Scrolling API Log Terminal
                if (syncLogs.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("sync_logs_terminal"),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(modifier = Modifier.size(10.dp).background(Color(0xFFFF5F56), CircleShape))
                                        Box(modifier = Modifier.size(10.dp).background(Color(0xFFFFBD2E), CircleShape))
                                        Box(modifier = Modifier.size(10.dp).background(Color(0xFF27C93F), CircleShape))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "sec-integration-handshake.log",
                                            color = Color.LightGray,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }

                                    Badge(
                                        containerColor = if (completed) Color(0xFF27C93F) else themeColor,
                                        modifier = Modifier.padding(2.dp)
                                    ) {
                                        Text(
                                            text = if (completed) "STABLE" else "TUNNELING",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Divider(color = Color.DarkGray, thickness = 1.dp)
                                Spacer(modifier = Modifier.height(10.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    syncLogs.forEach { log ->
                                        Text(
                                            text = log,
                                            color = if (log.contains("✅") || log.contains("COMPLETE")) Color(0xFF27C93F) else Color(0xFF9CDCFE),
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Interactive Guided Roadmap
                if (completed && roadmap.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("onboarding_roadmap_panel"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, themeColor.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.RocketLaunch, null, tint = themeColor)
                                    Text(
                                        text = "Generated First-Week Roadmap Guide",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = themeColor
                                    )
                                }

                                Text(
                                    text = "Onboarding checklist customized for $candidateDisplayName's fast-integration ramp-up starting $startDate:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Divider(color = themeColor.copy(alpha = 0.2f))

                                // Days list representation
                                roadmap.forEach { milestone ->
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .background(themeColor, RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = milestone.day,
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            Text(
                                                text = milestone.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Column(
                                            modifier = Modifier.padding(start = 16.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            milestone.activities.forEach { act ->
                                                Row(
                                                    verticalAlignment = Alignment.Top,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text("•", color = themeColor, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        text = act,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                }

                                Button(
                                    onClick = {
                                        Toast.makeText(context, "Roadmap PDF Export Simulated! Sent copy to buddy $buddyName.", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.Share, null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Export Guided Onboarding Roadmap")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
