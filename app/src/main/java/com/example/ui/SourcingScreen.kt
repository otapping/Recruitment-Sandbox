package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.RecruitmentViewModel
import com.example.ui.SourcedCandidate
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourcingScreen(viewModel: RecruitmentViewModel) {
    val activeAccent by viewModel.selectedThemeAccent.collectAsState()
    val themeColor = when (activeAccent) {
        0 -> Color(0xFF386A20) // Forest Jade
        1 -> Color(0xFF0F52BA) // Sapphire Breeze
        2 -> Color(0xFF702963) // Byzantium Purple
        3 -> Color(0xFFD27D2D) // Sunset Copper
        else -> Color(0xFF38BDF8) // Cosmic Slate
    }

    val context = LocalContext.current
    val activeRole by viewModel.selectedJobRole.collectAsState()
    val sourcedCandidates by viewModel.sourcedCandidatesList.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedPlatformFilter by remember { mutableStateOf("All") } // "All", "LinkedIn", "GitHub", "TechCommunity"
    var selectedStatusFilter by remember { mutableStateOf("All") } // "All", "Sourced", "Contacted", "In Pipeline"
    var scoreThreshold by remember { mutableStateOf(70f) }

    var selectedCandidateForOutreach by remember { mutableStateOf<SourcedCandidate?>(null) }
    var showOutreachDialog by remember { mutableStateOf(false) }
    var outreachChannel by remember { mutableStateOf("InMail") } // "InMail", "Email"
    var outreachTemplateText by remember { mutableStateOf("") }

    // Synchronize current role's templates if changing channels
    LaunchedEffect(selectedCandidateForOutreach, outreachChannel) {
        selectedCandidateForOutreach?.let { cand ->
            val rawTemplate = if (outreachChannel == "InMail") {
                viewModel.customInMailTemplate.value
            } else {
                viewModel.customEmailInviteTemplate.value
            }
            outreachTemplateText = rawTemplate
                .replace("[Candidate Name]", cand.name)
                .replace("[Candidate_Name]", cand.name)
                .replace("[Job Title]", cand.title)
                .replace("[Job_Title]", cand.title)
        }
    }

    // Auto-refresh sourced candidates on screen loading if list is empty
    LaunchedEffect(activeRole) {
        viewModel.refreshSourcedCandidates(activeRole?.title ?: "")
    }

    val filteredCandidates = remember(sourcedCandidates, searchQuery, selectedPlatformFilter, selectedStatusFilter, scoreThreshold) {
        sourcedCandidates.filter { cand ->
            val matchesSearch = cand.name.contains(searchQuery, ignoreCase = true) ||
                    cand.title.contains(searchQuery, ignoreCase = true) ||
                    cand.skills.any { it.contains(searchQuery, ignoreCase = true) }
            val matchesPlatform = selectedPlatformFilter == "All" || cand.sourcePlatform == selectedPlatformFilter
            val matchesStatus = selectedStatusFilter == "All" || cand.status == selectedStatusFilter
            val matchesScore = cand.matchingScore >= scoreThreshold
            matchesSearch && matchesPlatform && matchesStatus && matchesScore
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("sourcing_screen")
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
                                imageVector = Icons.Default.Hub,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "AI Talent Sourcing Pool",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Module 1 • Active Sourcing Sandbox",
                                style = MaterialTheme.typography.labelSmall,
                                color = themeColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (activeRole != null) {
                            "Scanning passive profiles and repositories matching your role \"${activeRole?.title}\" (${activeRole?.targetLevel}). Select candidates to send custom campaigns or import them into the evaluation pipeline."
                        } else {
                            "Scanning global talent pools. Create or select a Job Role in the Workspace first to get highly tailored matches."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Filters Panel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search candidates by name, title, skills...") },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        modifier = Modifier.fillMaxWidth().testTag("sourcing_search_input"),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Platform filter
                        Box(modifier = Modifier.weight(1f)) {
                            var showPlatformDrop by remember { mutableStateOf(false) }
                            OutlinedButton(
                                onClick = { showPlatformDrop = true },
                                modifier = Modifier.fillMaxWidth().testTag("btn_platform_filter")
                            ) {
                                Text(
                                    text = "Source: $selectedPlatformFilter",
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                            DropdownMenu(
                                expanded = showPlatformDrop,
                                onDismissRequest = { showPlatformDrop = false }
                            ) {
                                listOf("All", "LinkedIn", "GitHub", "TechCommunity").forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text(opt) },
                                        onClick = {
                                            selectedPlatformFilter = opt
                                            showPlatformDrop = false
                                        }
                                    )
                                }
                            }
                        }

                        // Status filter
                        Box(modifier = Modifier.weight(1f)) {
                            var showStatusDrop by remember { mutableStateOf(false) }
                            OutlinedButton(
                                onClick = { showStatusDrop = true },
                                modifier = Modifier.fillMaxWidth().testTag("btn_status_filter")
                            ) {
                                Text(
                                    text = "Stage: $selectedStatusFilter",
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                            DropdownMenu(
                                expanded = showStatusDrop,
                                onDismissRequest = { showStatusDrop = false }
                            ) {
                                listOf("All", "Sourced", "Contacted", "In Pipeline").forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text(opt) },
                                        onClick = {
                                            selectedStatusFilter = opt
                                            showStatusDrop = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Score threshold slider
                    Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Minimum Match Score: ${scoreThreshold.toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (scoreThreshold > 70f) {
                                TextButton(
                                    onClick = { scoreThreshold = 70f },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.height(24.dp)
                                ) {
                                    Text("Reset", fontSize = 11.sp)
                                }
                            }
                        }
                        Slider(
                            value = scoreThreshold,
                            onValueChange = { scoreThreshold = it },
                            valueRange = 50f..95f,
                            steps = 8,
                            modifier = Modifier.fillMaxWidth().testTag("sourcing_score_slider")
                        )
                    }
                }
            }

            // Candidates list
            if (filteredCandidates.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "No candidates match active filters",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Try reducing matching score or changing search criteria.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredCandidates, key = { it.id }) { cand ->
                        SourcedCandidateCard(
                            cand = cand,
                            accentColor = themeColor,
                            onSendOutreach = {
                                selectedCandidateForOutreach = cand
                                showOutreachDialog = true
                            },
                            onImportPipeline = {
                                viewModel.updateSourcedCandidateStatus(cand.id, "In Pipeline")
                                Toast.makeText(
                                    context,
                                    "Imported ${cand.name} to evaluations pipeline! Head to the Interview Simulator to test them.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        )
                    }
                }
            }
        }
    }

    // Custom Campaign Outreach Dialog
    if (showOutreachDialog && selectedCandidateForOutreach != null) {
        val cand = selectedCandidateForOutreach!!
        AlertDialog(
            onDismissRequest = {
                showOutreachDialog = false
                selectedCandidateForOutreach = null
            },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Campaign, null, tint = themeColor)
                    Text("Outreach Campaign: ${cand.name}", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Customize and dispatch direct sourcing message templates synchronized with your active job configuration.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)).padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("InMail", "Email").forEach { ch ->
                            val isSel = outreachChannel == ch
                            Button(
                                onClick = { outreachChannel = ch },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSel) themeColor else Color.Transparent,
                                    contentColor = if (isSel) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.weight(1f).height(36.dp),
                                contentPadding = PaddingValues(0.dp),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (ch == "InMail") Icons.Default.ChatBubbleOutline else Icons.Default.MailOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(ch, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = outreachTemplateText,
                        onValueChange = { outreachTemplateText = it },
                        modifier = Modifier.fillMaxWidth().height(160.dp).testTag("outreach_template_input"),
                        label = { Text("Outreach Message Template") },
                        maxLines = 8
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateSourcedCandidateStatus(cand.id, "Contacted")
                        showOutreachDialog = false
                        selectedCandidateForOutreach = null
                        Toast.makeText(context, "Outreach dispatch successfully logged! Status changed to 'Contacted'.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                    modifier = Modifier.testTag("btn_dispatch_outreach")
                ) {
                    Text("Dispatch Campaign")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showOutreachDialog = false
                    selectedCandidateForOutreach = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SourcedCandidateCard(
    cand: SourcedCandidate,
    accentColor: Color,
    onSendOutreach: () -> Unit,
    onImportPipeline: () -> Unit
) {
    val salaryFormat = remember { NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 } }
    val formattedSalary = remember(cand.expectedSalary) { salaryFormat.format(cand.expectedSalary) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sourced_candidate_card_${cand.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Title block
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cand.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = cand.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Business,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = cand.company,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }

                // Matching Score ring
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(accentColor.copy(alpha = 0.12f), CircleShape)
                        .border(1.5.dp, accentColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${cand.matchingScore}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor
                        )
                        Text(
                            text = "match",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Meta tags (Location, Salary, Platform, Experience)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Experience
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${cand.experienceYears} yrs exp",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Expected salary
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Exp: $formattedSalary",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Location
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = cand.location.split(",").firstOrNull() ?: cand.location,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Resume Summary block
            if (cand.resumeSummary.isNotBlank()) {
                Text(
                    text = cand.resumeSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                        .padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Skills chips flow
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                cand.skills.forEach { skill ->
                    Box(
                        modifier = Modifier
                            .background(accentColor.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                            .border(0.5.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = skill,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sourcing Platform & Status Indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val badgeColor = when (cand.sourcePlatform) {
                        "LinkedIn" -> Color(0xFF0A66C2)
                        "GitHub" -> Color(0xFF24292F)
                        else -> Color(0xFFFF5722)
                    }

                    Box(
                        modifier = Modifier
                            .background(badgeColor, RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = cand.sourcePlatform,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    val (statusColor, statusBg) = when (cand.status) {
                        "Sourced" -> Color(0xFF17A2B8) to Color(0xFF17A2B8).copy(alpha = 0.12f)
                        "Contacted" -> Color(0xFFFFC107) to Color(0xFFFFC107).copy(alpha = 0.12f)
                        else -> Color(0xFF28A745) to Color(0xFF28A745).copy(alpha = 0.12f)
                    }

                    Box(
                        modifier = Modifier
                            .background(statusBg, RoundedCornerShape(4.dp))
                            .border(0.5.dp, statusColor.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = cand.status.uppercase(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = statusColor
                        )
                    }
                }

                // Actions buttons
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onSendOutreach,
                        modifier = Modifier.height(32.dp).testTag("btn_outreach_${cand.id}"),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(Icons.Default.Campaign, null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Campaign", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    if (cand.status != "In Pipeline") {
                        Button(
                            onClick = onImportPipeline,
                            modifier = Modifier.height(32.dp).testTag("btn_import_${cand.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Import", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {},
                            modifier = Modifier.height(32.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray, contentColor = Color.DarkGray),
                            enabled = false,
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Icon(Icons.Default.Check, null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Imported", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement
    ) {
        content()
    }
}
