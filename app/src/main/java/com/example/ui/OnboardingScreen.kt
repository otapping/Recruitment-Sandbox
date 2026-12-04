package com.example.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.JobRoleEntity
import java.util.Locale

@Composable
fun OnboardingScreen(viewModel: RecruitmentViewModel) {
    val savedRoles by viewModel.savedRoles.collectAsState()
    val activeThemeIndex by viewModel.selectedThemeAccent.collectAsState()
    val themeColor = when (activeThemeIndex) {
        0 -> Color(0xFF386A20) // Jade
        1 -> Color(0xFF0F52BA) // Sapphire
        2 -> Color(0xFF702963) // Byzantium
        3 -> Color(0xFFD27D2D) // Copper
        else -> Color(0xFF38BDF8) // Cosmic Slate
    }

    var activeSubTab by remember { mutableStateOf(0) } // 0 = Offer & HR Bridge, 1 = Journey & Checklist, 2 = Swag, Equipment & Culture

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .testTag("onboarding_screen")
        ) {
            // Header Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = themeColor.copy(alpha = 0.12f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(themeColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.RocketLaunch,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "🚀 Onboarding & HR Systems Bridge",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Sign digital offer letters, select hardware, track packages, and sync core HR structures.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Tabs Row
            TabRow(
                selectedTabIndex = activeSubTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = themeColor,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Tab(
                    selected = activeSubTab == 0,
                    onClick = { activeSubTab = 0 },
                    text = { Text("Offer & HR", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.BorderColor, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = activeSubTab == 1,
                    onClick = { activeSubTab = 1 },
                    text = { Text("Task Checklist", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = activeSubTab == 2,
                    onClick = { activeSubTab = 2 },
                    text = { Text("Swag & Culture", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (activeSubTab) {
                0 -> OfferAndHrTab(viewModel, savedRoles, themeColor)
                1 -> JourneyAndChecklistTab(viewModel, themeColor)
                2 -> SwagEquipmentAndCultureTab(viewModel, themeColor)
            }
        }
    }
}

@Composable
fun OfferAndHrTab(
    viewModel: RecruitmentViewModel,
    savedRoles: List<JobRoleEntity>,
    themeColor: Color
) {
    val context = LocalContext.current
    
    // States
    val offerCandName by viewModel.offerCandidateName.collectAsState()
    val offerSalaryVal by viewModel.offerSalary.collectAsState()
    val offerTitleVal by viewModel.offerTitle.collectAsState()
    val offerStartDateVal by viewModel.offerStartDate.collectAsState()
    val offerSigned by viewModel.offerSignatureSigned.collectAsState()
    val isAccepted by viewModel.isOfferAccepted.collectAsState()

    val hrStatus by viewModel.hrHandoverStatus.collectAsState()
    val hrLogs by viewModel.hrHandoverLogs.collectAsState()

    val candidatesList = savedRoles.filter { it.candidateName.isNotBlank() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // --- 1. DIGITAL OFFER LETTERS & SECURE E-SIGN ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📜 Interactive Digital Offer Letter & Secure E-Sign",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    Text(
                        text = "Customize terms, select candidate, and sign on-screen to generate contract agreements.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (candidatesList.isEmpty()) {
                        Text(
                            text = "⚠️ No candidates found in database. Go to Workspace or Chat to evaluate a candidate first.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        // Dropdown selection for candidates
                        var dropdownExpanded by remember { mutableStateOf(false) }
                        Column(modifier = Modifier.padding(bottom = 8.dp)) {
                            Text("Select Target Candidate", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Box {
                                OutlinedButton(
                                    onClick = { dropdownExpanded = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (offerCandName.isBlank()) "Choose Candidate" else offerCandName, color = themeColor)
                                }
                                DropdownMenu(expanded = dropdownExpanded, onDismissRequest = { dropdownExpanded = false }) {
                                    candidatesList.forEach { cand ->
                                        DropdownMenuItem(
                                            text = { Text(cand.candidateName) },
                                            onClick = {
                                                viewModel.offerCandidateName.value = cand.candidateName
                                                viewModel.offerTitle.value = cand.title
                                                viewModel.offerSalary.value = cand.salaryMax
                                                dropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = offerTitleVal,
                        onValueChange = { viewModel.offerTitle.value = it },
                        label = { Text("Job Title", fontSize = 11.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = offerStartDateVal,
                            onValueChange = { viewModel.offerStartDate.value = it },
                            label = { Text("Start Date (YYYY-MM-DD)", fontSize = 11.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 8.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = offerSalaryVal.toString(),
                            onValueChange = { viewModel.offerSalary.value = it.toIntOrNull() ?: 100000 },
                            label = { Text("Salary ($ / Year)", fontSize = 11.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 8.dp),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // CONTRACT DRAFT VIEW
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "OFFER CONTRACT: COMPLIANT CONTRACT DRAFT",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = themeColor,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            Text(
                                text = "This document hereby formalizes our intent to employ ${if (offerCandName.isBlank()) "[Candidate Name]" else offerCandName} for the position of $offerTitleVal starting on $offerStartDateVal. Standard base compensation is set at $${String.format("%,d", offerSalaryVal)} annually, alongside standard healthcare tier choices, 401k matching, and standard offline storage access.",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                lineHeight = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // HAND-DRAWN SIGNATURE PAD CANVAS
                    Text(
                        text = "✍️ Interactive E-Sign Drawing Canvas (Drag Finger to Sign):",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    // Path states for drawing signature
                    val drawPoints = remember { mutableStateListOf<Offset>() }
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .border(2.dp, if (offerSigned) themeColor else Color.Gray, RoundedCornerShape(8.dp))
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        if (!offerSigned) {
                                            drawPoints.add(offset)
                                        }
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        if (!offerSigned) {
                                            drawPoints.add(change.position)
                                        }
                                    }
                                )
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (drawPoints.size > 1) {
                                val p = Path().apply {
                                    moveTo(drawPoints[0].x, drawPoints[0].y)
                                    for (i in 1 until drawPoints.size) {
                                        lineTo(drawPoints[i].x, drawPoints[i].y)
                                    }
                                }
                                drawPath(
                                    path = p,
                                    color = Color(0xFF1E293B),
                                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                                )
                            } else if (offerSigned) {
                                // Draw a mock verified digital signature path
                                drawLine(
                                    color = themeColor,
                                    start = Offset(40f, 60f),
                                    end = Offset(140f, 40f),
                                    strokeWidth = 6f,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = themeColor,
                                    start = Offset(140f, 40f),
                                    end = Offset(240f, 80f),
                                    strokeWidth = 6f,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = themeColor,
                                    start = Offset(240f, 80f),
                                    end = Offset(340f, 30f),
                                    strokeWidth = 6f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        if (drawPoints.isEmpty() && !offerSigned) {
                            Text(
                                text = "Sign here by dragging your finger",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }

                        if (offerSigned) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                                    .background(themeColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("VERIFIED SECURE", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = themeColor)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                drawPoints.clear()
                                viewModel.resetOfferLetter()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Clear pad")
                        }

                        Button(
                            onClick = {
                                if (offerCandName.isBlank()) {
                                    Toast.makeText(context, "Select a candidate first!", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                viewModel.signOfferLetter()
                                Toast.makeText(context, "Contract Signed & Offer Accepted!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                            modifier = Modifier.weight(1f),
                            enabled = !offerSigned
                        ) {
                            Icon(Icons.Default.Gesture, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Lock Signature", color = Color.White)
                        }
                    }
                }
            }
        }

        // --- 2. AUTOMATED HR SYSTEMS HANDOVER ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🔄 Automated HR System Handover Tunnel",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    Text(
                        text = "Synchronize the finalized candidate profile to BambooHR and Workday servers instantly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (offerCandName.isBlank()) {
                        Text(
                            text = "⚠️ Customize and sign an offer letter first to activate sync handover.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else {
                        Button(
                            onClick = { viewModel.pushToHrSystems(offerCandName, offerTitleVal) },
                            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                            modifier = Modifier.fillMaxWidth(),
                            enabled = hrStatus != "Syncing"
                        ) {
                            if (hrStatus == "Syncing") {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Establishing Tunnel Handshake...", color = Color.White)
                            } else {
                                Icon(Icons.Default.Backup, null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sync Finalized Record to BambooHR / Workday", color = Color.White)
                            }
                        }
                    }

                    // Logs feedback
                    if (hrLogs.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0F172A), RoundedCornerShape(8.dp)) // Dark terminal logs
                                .padding(8.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                hrLogs.forEach { log ->
                                    Text(
                                        text = log,
                                        fontSize = 9.sp,
                                        color = if (log.contains("COMPLETE")) Color(0xFF10B981) else Color(0xFF94A3B8),
                                        fontWeight = if (log.contains("COMPLETE")) FontWeight.Bold else FontWeight.Normal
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
fun JourneyAndChecklistTab(
    viewModel: RecruitmentViewModel,
    themeColor: Color
) {
    val firstDayTasks by viewModel.firstDayTasks.collectAsState()
    val completedCount = firstDayTasks.count { it.second }
    val progressPercent = if (firstDayTasks.isNotEmpty()) completedCount.toFloat() / firstDayTasks.size else 0f

    var activeMilestone by remember { mutableStateOf(0) } // 0 = Day 1, 1 = Week 1, 2 = Month 1, 3 = Month 3

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // --- ONBOARDING MILESTONES TIMELINE ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📅 Interactive Onboarding Milestones Timeline",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    Text(
                        text = "Track structured goals and progress checkins across the entire first year.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    val milestones = listOf(
                        Pair("Day 1", "Hardware Setup & Security Keys"),
                        Pair("Week 1", "Codebase Dive & First PR"),
                        Pair("Month 1", "Core Architecture Autonomy"),
                        Pair("Month 3", "First Full Feature Lead")
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(milestones) { idx, (title, description) ->
                            Card(
                                modifier = Modifier
                                    .width(130.dp)
                                    .clickable { activeMilestone = idx }
                                    .border(
                                        width = if (activeMilestone == idx) 2.dp else 1.dp,
                                        color = if (activeMilestone == idx) themeColor else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(10.dp)
                                    ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (activeMilestone == idx) themeColor.copy(alpha = 0.08f) else MaterialTheme.colorScheme.background
                                )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .background(if (activeMilestone == idx) themeColor else Color.LightGray, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (activeMilestone == idx) {
                                                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(10.dp))
                                            }
                                        }
                                        Text(title, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (activeMilestone == idx) themeColor else MaterialTheme.colorScheme.onSurface)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(description, fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary, maxLines = 2, lineHeight = 11.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Milestone expanded content
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        val milestoneInfo = when (activeMilestone) {
                            0 -> Triple(
                                "Day 1 Active Strategy Plan",
                                "• Receive hardware courier welcome swag box.\n• Walkthrough the secure IT credentials handover portal.\n• Provision Okta, Slack, and complete direct deposit compliance.",
                                "Status: Pre-arrival checks completed."
                            )
                            1 -> Triple(
                                "Week 1 Core Team Onboarding",
                                "• Meet your assigned Digital Buddy James Dev.\n• Complete the local architecture briefing and walkthrough.\n• Merge your first ticket to develop branch, verifying full linter and unit tests pass.",
                                "Status: Buddy scheduled."
                            )
                            2 -> Triple(
                                "Month 1 Project Integration",
                                "• Establish complete autonomy over your team's specialized component stack.\n• Participate in bi-weekly design sprints & product strategy specs.\n• Complete first-month Onboarding Pulse Satisfaction Survey.",
                                "Status: Pending Day 30 milestones."
                            )
                            else -> Triple(
                                "Month 3 Full Sourcing Impact",
                                "• Spearhead full feature deployment, orchestrating modular architecture cleanups.\n• Present first core component review board deck.\n• Take over secondary rotation buddies for incoming team hires.",
                                "Status: Goal target."
                            )
                        }

                        Column {
                            Text(milestoneInfo.first, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = themeColor)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(milestoneInfo.second, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 14.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(milestoneInfo.third, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = themeColor)
                        }
                    }
                }
            }
        }

        // --- FIRST-DAY CHECKLIST TRACKER ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📋 First-Day Checklist Tracker",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = themeColor
                        )
                        Box(
                            modifier = Modifier
                                .background(themeColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${(progressPercent * 100).toInt()}% Done",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColor
                            )
                        }
                    }
                    Text(
                        text = "Check off mandatory milestones on Day 1. Celebratory states unlock when complete.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Linear Progress Meter
                    LinearProgressIndicator(
                        progress = { progressPercent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = themeColor,
                        trackColor = themeColor.copy(alpha = 0.2f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    firstDayTasks.forEachIndexed { idx, (task, isDone) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleFirstDayTask(idx) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Checkbox(
                                checked = isDone,
                                onCheckedChange = { viewModel.toggleFirstDayTask(idx) },
                                colors = CheckboxDefaults.colors(checkedColor = themeColor)
                            )
                            Text(
                                text = task,
                                fontSize = 11.sp,
                                fontWeight = if (isDone) FontWeight.Normal else FontWeight.Medium,
                                color = if (isDone) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (completedCount == firstDayTasks.size) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF386A20).copy(alpha = 0.12f)),
                            border = BorderStroke(1.dp, Color(0xFF386A20))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Celebration, "Complete", tint = Color(0xFF386A20))
                                Text(
                                    text = "🎉 All Day 1 Onboarding Tasks completed! New Hire is fully compliant and optimized for engineering contribution.",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF386A20)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SwagEquipmentAndCultureTab(
    viewModel: RecruitmentViewModel,
    themeColor: Color
) {
    val context = LocalContext.current

    // States
    val laptop by viewModel.selectedHardwareLaptop.collectAsState()
    val phone by viewModel.selectedHardwarePhone.collectAsState()
    val access by viewModel.selectedHardwareAccessories.collectAsState()
    val reserved by viewModel.isHardwareReserved.collectAsState()

    val buddyName by viewModel.selectedBuddyName.collectAsState()
    val assignedBuddyVal by viewModel.assignedBuddy.collectAsState()

    val healthTier by viewModel.benefitsHealthTier.collectAsState()
    val match401k by viewModel.benefitsRetirement401kMatch.collectAsState()

    val jargonQuery by viewModel.jargonSearchQuery.collectAsState()
    val jargonList by viewModel.glossaryJargon.collectAsState()

    val filteredJargon = jargonList.filter {
        it.first.contains(jargonQuery, ignoreCase = true) || it.second.contains(jargonQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // --- HARDWARE SELECTION HUB ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "💻 Hardware Provisioning Selector Hub",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    Text(
                        text = "Customize the engineering and mobility setup, reserving inventory securely.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Laptop selector
                    Text("Select Primary Workstation", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    listOf("MacBook Pro 16\" (M3 Max, 36GB RAM)", "Lenovo ThinkPad X1 Carbon (Gen 12, Ubuntu)", "Dell XPS 15 (i9, Windows 11)").forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { if (!reserved) viewModel.selectedHardwareLaptop.value = item }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = laptop == item,
                                onClick = { if (!reserved) viewModel.selectedHardwareLaptop.value = item },
                                enabled = !reserved,
                                colors = RadioButtonDefaults.colors(selectedColor = themeColor)
                            )
                            Text(item, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Phone selector
                    Text("Select Corporate Mobility Device", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    listOf("Pixel 8 Pro", "iPhone 15 Pro Max", "No Phone Required").forEach { phoneItem ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { if (!reserved) viewModel.selectedHardwarePhone.value = phoneItem }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = phone == phoneItem,
                                onClick = { if (!reserved) viewModel.selectedHardwarePhone.value = phoneItem },
                                enabled = !reserved,
                                colors = RadioButtonDefaults.colors(selectedColor = themeColor)
                            )
                            Text(phoneItem, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (reserved) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = themeColor.copy(alpha = 0.12f)),
                            border = BorderStroke(1.dp, themeColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, "Reserved", tint = themeColor)
                                Text(
                                    text = "Inventory Secured! Workstation ($laptop) & Device ($phone) are locked and queued for shipping.",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeColor
                                )
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                viewModel.reserveHardware()
                                Toast.makeText(context, "Hardware workstation queue locked successfully!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Lock, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lock hardware setup", color = Color.White)
                        }
                    }
                }
            }
        }

        // --- WELCOME BOX DELIVERY TRACKER ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📦 Welcome Swag Box Shipment Tracker",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    Text(
                        text = "Monitors regional courier delivery dispatch updates for new hires.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    val steps = listOf("Sourced", "Swag Packed", "Dispatched", "Out for Delivery", "Delivered")
                    val currentStep = if (reserved) 3 else 1 // progress depends on hardware choice

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        steps.forEachIndexed { idx, step ->
                            val active = idx <= currentStep
                            val stepColor = if (active) themeColor else Color.LightGray
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(stepColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (idx < currentStep) {
                                        Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    } else {
                                        Text("${idx + 1}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(step, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = stepColor)
                            }
                        }
                    }
                }
            }
        }

        // --- INTERACTIVE BENEFITS CALCULATOR ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📊 Interactive Paycheck & Benefits Selection Slider",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    Text(
                        text = "Adjust health plan premium tires and 401k matching to calculate dynamic deductions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Healthcare dropdown
                    Text("Select Healthcare Plan Premium", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    val tiers = listOf("Standard Premium (PPO) - $120/mo", "Basic HDHP (HSA compliant) - $40/mo", "Executive Gold Comprehensive - $280/mo")
                    var expandedTiers by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(
                            onClick = { expandedTiers = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(healthTier, color = themeColor)
                        }
                        DropdownMenu(expanded = expandedTiers, onDismissRequest = { expandedTiers = false }) {
                            tiers.forEach { t ->
                                DropdownMenuItem(
                                    text = { Text(t) },
                                    onClick = {
                                        viewModel.benefitsHealthTier.value = t
                                        expandedTiers = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Select 401(k) Salary Contribution: ${String.format(Locale.getDefault(), "%.1f", match401k)}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColor,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Slider(
                        value = match401k,
                        onValueChange = { viewModel.benefitsRetirement401kMatch.value = it },
                        valueRange = 0f..15f,
                        steps = 29,
                        colors = SliderDefaults.colors(thumbColor = themeColor, activeTrackColor = themeColor)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Deduction results
                    val monthlyHealthCost = when {
                        healthTier.contains("HDHP") -> 40
                        healthTier.contains("Gold") -> 280
                        else -> 120
                    }
                    val annualSalary = 125000f
                    val monthlyGross = annualSalary / 12f
                    val monthly401kCost = monthlyGross * (match401k / 100f)
                    val remainingTakehome = monthlyGross - monthlyHealthCost - monthly401kCost

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("PAYCHECK IMPACT (ESTIMATED MONTHLY)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = themeColor)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Gross Salary", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text(String.format(Locale.getDefault(), "$%,.2f", monthlyGross), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Health Insurance Deduction", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text(String.format(Locale.getDefault(), "-$%,.2f", monthlyHealthCost.toFloat()), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("401(k) Pre-tax Match", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text(String.format(Locale.getDefault(), "-$%,.2f", monthly401kCost), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Estimated Takehome", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = themeColor)
                                Text(String.format(Locale.getDefault(), "$%,.2f", remainingTakehome), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = themeColor)
                            }
                        }
                    }
                }
            }
        }

        // --- BUDDY SYSTEM ASSIGNMENT ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "👥 Digital Buddy Match & Alignment",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    Text(
                        text = "Assign an experienced team guide to assist new hires during week 1 setup.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    val guides = listOf(
                        Triple("James Dev (Lead Guide)", "Jetpack Compose • 96% Compatibility", "James roasts custom espresso, loves structural architecture."),
                        Triple("Elena Petrova (Design Lead)", "M3 Accessibility • 88% Compatibility", "Elena loves visual polish and high-altitude paragliding.")
                    )

                    guides.forEach { (name, skill, desc) ->
                        val isAssigned = assignedBuddyVal == name
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .border(
                                    width = if (isAssigned) 2.dp else 1.dp,
                                    color = if (isAssigned) themeColor else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .background(
                                    if (isAssigned) themeColor.copy(alpha = 0.05f) else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.assignBuddy(name) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text(skill, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = themeColor)
                                Text(desc, fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary, maxLines = 1)
                            }
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(if (isAssigned) themeColor else Color.LightGray, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isAssigned) {
                                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- GLOSSARY OF JARGON ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                var newAcronym by remember { mutableStateOf("") }
                var newDefinition by remember { mutableStateOf("") }

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📖 Glossary of In-House Acronym Jargon",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    Text(
                        text = "Search common abbreviations, policy acronyms, or define team-specific jargon instantly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = jargonQuery,
                        onValueChange = { viewModel.jargonSearchQuery.value = it },
                        placeholder = { Text("Search jargon (e.g. OKR, SLA)", fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(16.dp)) }
                    )

                    // Add jargon inline
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newAcronym,
                            onValueChange = { newAcronym = it },
                            placeholder = { Text("Acronym", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = newDefinition,
                            onValueChange = { newDefinition = it },
                            placeholder = { Text("Definition details", fontSize = 11.sp) },
                            modifier = Modifier.weight(1.8f),
                            singleLine = true
                        )
                        IconButton(
                            onClick = {
                                if (newAcronym.isNotBlank() && newDefinition.isNotBlank()) {
                                    viewModel.addGlossaryItem(newAcronym, newDefinition)
                                    newAcronym = ""
                                    newDefinition = ""
                                    Toast.makeText(context, "Added glossary jargon!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Icon(Icons.Default.AddCircle, "Add", tint = themeColor)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    filteredJargon.take(4).forEach { (acronym, def) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = acronym,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = themeColor,
                                modifier = Modifier.width(60.dp)
                            )
                            Text(
                                text = def,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // --- INTERACTIVE OFFICE WAYFINDER MAP (CANVAS COMPONENT) ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                var highlightedRoom by remember { mutableStateOf("Reception") }
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Map, null, tint = themeColor)
                        Text(
                            text = "🗺️ Office Wayfinder Interactive Blueprint Map",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = themeColor
                        )
                    }
                    Text(
                        text = "Tap blueprint rooms to display description detail, Wayfinder assistance triggers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Draw a vector blueprint canvas
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .background(Color(0xFF0F172A), RoundedCornerShape(10.dp)) // Slate Dark Wayfinder
                    ) {
                        // Drawing grid blueprint
                        drawLine(Color.DarkGray, Offset(0f, size.height/2f), Offset(size.width, size.height/2f), strokeWidth = 2f)
                        drawLine(Color.DarkGray, Offset(size.width/3f, 0f), Offset(size.width/3f, size.height), strokeWidth = 2f)
                        drawLine(Color.DarkGray, Offset(size.width*2f/3f, 0f), Offset(size.width*2f/3f, size.height), strokeWidth = 2f)

                        // Rooms highlighted overlays
                        when (highlightedRoom) {
                            "Reception" -> {
                                drawRect(
                                    color = themeColor.copy(alpha = 0.45f),
                                    topLeft = Offset(0f, 0f),
                                    size = Size(size.width/3f, size.height/2f)
                                )
                            }
                            "Cafeteria" -> {
                                drawRect(
                                    color = themeColor.copy(alpha = 0.45f),
                                    topLeft = Offset(size.width/3f, 0f),
                                    size = Size(size.width/3f, size.height/2f)
                                )
                            }
                            "Dev Den" -> {
                                drawRect(
                                    color = themeColor.copy(alpha = 0.45f),
                                    topLeft = Offset(size.width*2f/3f, 0f),
                                    size = Size(size.width/3f, size.height/2f)
                                )
                            }
                            "Executive Board" -> {
                                drawRect(
                                    color = themeColor.copy(alpha = 0.45f),
                                    topLeft = Offset(0f, size.height/2f),
                                    size = Size(size.width/3f, size.height/2f)
                                )
                            }
                            "Relax Lounge" -> {
                                drawRect(
                                    color = themeColor.copy(alpha = 0.45f),
                                    topLeft = Offset(size.width/3f, size.height/2f),
                                    size = Size(size.width*2f/3f, size.height/2f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Reception", "Cafeteria", "Dev Den", "Executive Board", "Relax Lounge").forEach { room ->
                            val active = highlightedRoom == room
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) themeColor else MaterialTheme.colorScheme.background)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                                    .clickable { highlightedRoom = room }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = room,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val roomDetail = when (highlightedRoom) {
                        "Reception" -> "Room 101 (First Floor): Security badging desk & visitor arrivals."
                        "Cafeteria" -> "M3 Diner (Second Floor): Fresh organic espresso, pastries, lunches."
                        "Dev Den" -> "The Sandbox (Floor 3, East Wing): High-end monitors, custom keyboard stations, and snack racks."
                        "Executive Board" -> "The Citadel (Floor 4): Board strategy reviews, leadership alignment syncs."
                        else -> "Calm Lounge (Floor 1): Breathing mats, noise-isolated audio spheres."
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
                    ) {
                        Text(
                            text = roomDetail,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}
