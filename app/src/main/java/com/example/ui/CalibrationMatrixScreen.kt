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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.RecruitmentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalibrationMatrixScreen(viewModel: RecruitmentViewModel) {
    val activeAccent by viewModel.selectedThemeAccent.collectAsState()
    val themeColor = when (activeAccent) {
        0 -> Color(0xFF386A20) // Forest Jade
        1 -> Color(0xFF0F52BA) // Sapphire Breeze
        2 -> Color(0xFF702963) // Byzantium Purple
        3 -> Color(0xFFD27D2D) // Sunset Copper
        else -> Color(0xFF38BDF8) // Cosmic Slate
    }

    val context = LocalContext.current
    val candidates by viewModel.calibrationCandidates.collectAsState()
    val scorecards by viewModel.calibrationScorecardLogs.collectAsState()
    
    val selectedCandId by viewModel.selectedCalibrationCandidateId.collectAsState()
    val activeReviewerRole by viewModel.activeReviewerRole.collectAsState()
    val feedbackText by viewModel.activeReviewerFeedbackText.collectAsState()
    
    val techScore by viewModel.activeTechScore.collectAsState()
    val designScore by viewModel.activeDesignScore.collectAsState()
    val leadershipScore by viewModel.activeLeadershipScore.collectAsState()
    val cultureScore by viewModel.activeCultureScore.collectAsState()

    val currentCandidate = candidates.find { it.id == selectedCandId } ?: candidates.first()

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("evaluation_matrix_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Title Card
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
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Candidate Calibration Matrix",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Module 3 • Multi-Reviewer Consensus & Scores",
                                style = MaterialTheme.typography.labelSmall,
                                color = themeColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Calibrate and aggregate feedback from engineering, design, and management. Compute collaborative scores and align hiring bar standards before extending an offer.",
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
                // Candidate Selector Row
                item {
                    Text(
                        text = "Select Active Candidate to Calibrate",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        candidates.forEach { cand ->
                            val isSelected = cand.id == selectedCandId
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { viewModel.selectedCalibrationCandidateId.value = cand.id }
                                    .testTag("candidate_card_${cand.id}"),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) themeColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) themeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(if (isSelected) themeColor else MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cand.name.take(1),
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = cand.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "★ ${cand.averageRating}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (cand.averageRating >= 4.0f) themeColor else Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }

                // Selected Candidate Aggregate Overview
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = currentCandidate.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = currentCandidate.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Badge(
                                    containerColor = themeColor,
                                    modifier = Modifier.padding(4.dp)
                                ) {
                                    Text(
                                        text = "Aggregate Score: ${currentCandidate.averageRating} / 5.0",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Divider(color = MaterialTheme.colorScheme.outlineVariant)

                            // Multi-axis Aggregate Rating Bars
                            val relevantScorecards = scorecards.filter { it.candidateId == currentCandidate.id }
                            val techAvg = relevantScorecards.map { it.techRating }.average().toFloat().let { if (it.isNaN()) 4f else it }
                            val designAvg = relevantScorecards.map { it.designRating }.average().toFloat().let { if (it.isNaN()) 4f else it }
                            val leadershipAvg = relevantScorecards.map { it.leadershipRating }.average().toFloat().let { if (it.isNaN()) 4f else it }
                            val cultureAvg = relevantScorecards.map { it.cultureRating }.average().toFloat().let { if (it.isNaN()) 4f else it }

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Aggregate Skill Calibration Matrix:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, color = themeColor)
                                
                                val axes = listOf(
                                    Triple("Technical Execution", techAvg, "Coding capability, language fluency & memory management"),
                                    Triple("System Architecture", designAvg, "Modular encapsulation, API structuring & edge reliability"),
                                    Triple("Leadership Synergy", leadershipAvg, "Empathy, mentoring foundations & project coordination"),
                                    Triple("Culture & Value Fit", cultureAvg, "Curiosity, execution velocity & professional integrity")
                                )

                                axes.forEach { (name, score, desc) ->
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                                Text(desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            Text(
                                                text = String.format("%.1f/5", score),
                                                fontWeight = FontWeight.Bold,
                                                color = themeColor,
                                                fontSize = 14.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { score / 5f },
                                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                            color = themeColor,
                                            trackColor = themeColor.copy(alpha = 0.15f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Add Review Scorecard
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.AddComment, null, tint = themeColor)
                                Text("Log Collaborative Scorecard", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }

                            // Reviewer Role Selector Buttons
                            Column {
                                Text("Select Your Reviewer Role:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val roles = listOf("Tech Lead", "Product Manager", "Principal Architect", "Senior Recruiter")
                                    roles.forEach { role ->
                                        val isSelected = activeReviewerRole == role
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) themeColor else MaterialTheme.colorScheme.surfaceVariant)
                                                .clickable { viewModel.activeReviewerRole.value = role }
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = role,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            // Rating Sliders
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Technical Execution Slider
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Technical Execution", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text("Deep language/framework fluency", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text("★ $techScore", fontWeight = FontWeight.Bold, color = themeColor)
                                    }
                                    Slider(
                                        value = techScore.toFloat(),
                                        onValueChange = { viewModel.activeTechScore.value = it.toInt() },
                                        valueRange = 1f..5f,
                                        steps = 3,
                                        colors = SliderDefaults.colors(
                                            thumbColor = themeColor,
                                            activeTrackColor = themeColor,
                                            inactiveTrackColor = themeColor.copy(alpha = 0.2f)
                                        )
                                    )
                                }

                                // System Architecture Slider
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("System Architecture", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text("Isolation & Clean Code architecture", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text("★ $designScore", fontWeight = FontWeight.Bold, color = themeColor)
                                    }
                                    Slider(
                                        value = designScore.toFloat(),
                                        onValueChange = { viewModel.activeDesignScore.value = it.toInt() },
                                        valueRange = 1f..5f,
                                        steps = 3,
                                        colors = SliderDefaults.colors(
                                            thumbColor = themeColor,
                                            activeTrackColor = themeColor,
                                            inactiveTrackColor = themeColor.copy(alpha = 0.2f)
                                        )
                                    )
                                }

                                // Leadership & Mentor Slider
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Leadership & Mentor", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text("Strategic team synergy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text("★ $leadershipScore", fontWeight = FontWeight.Bold, color = themeColor)
                                    }
                                    Slider(
                                        value = leadershipScore.toFloat(),
                                        onValueChange = { viewModel.activeLeadershipScore.value = it.toInt() },
                                        valueRange = 1f..5f,
                                        steps = 3,
                                        colors = SliderDefaults.colors(
                                            thumbColor = themeColor,
                                            activeTrackColor = themeColor,
                                            inactiveTrackColor = themeColor.copy(alpha = 0.2f)
                                        )
                                    )
                                }

                                // Culture & Principles Slider
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Culture & Principles", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Text("Mission alignment & high standards", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text("★ $cultureScore", fontWeight = FontWeight.Bold, color = themeColor)
                                    }
                                    Slider(
                                        value = cultureScore.toFloat(),
                                        onValueChange = { viewModel.activeCultureScore.value = it.toInt() },
                                        valueRange = 1f..5f,
                                        steps = 3,
                                        colors = SliderDefaults.colors(
                                            thumbColor = themeColor,
                                            activeTrackColor = themeColor,
                                            inactiveTrackColor = themeColor.copy(alpha = 0.2f)
                                        )
                                    )
                                }
                            }

                            // Feedback Constructive Critique Field
                            OutlinedTextField(
                                value = feedbackText,
                                onValueChange = { viewModel.activeReviewerFeedbackText.value = it },
                                label = { Text("Constructive Appraisal Feedback Comment") },
                                placeholder = { Text("Describe specific strengths, growth areas, and cultural impact observations...") },
                                modifier = Modifier.fillMaxWidth().height(100.dp).testTag("reviewer_feedback_input"),
                                maxLines = 4
                            )

                            Button(
                                onClick = {
                                    if (feedbackText.isNotBlank()) {
                                        viewModel.submitCalibrationScorecard(
                                            candidateId = currentCandidate.id,
                                            name = currentCandidate.name,
                                            reviewerRole = activeReviewerRole,
                                            feedback = feedbackText.trim()
                                        )
                                        Toast.makeText(context, "Appraisal Scorecard Saved Successfully!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Please write a concise constructive comment first.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                                modifier = Modifier.fillMaxWidth().testTag("btn_submit_scorecard"),
                                enabled = feedbackText.isNotBlank()
                            ) {
                                Icon(Icons.Default.Save, null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Log Reviewer Appraisal Scorecard")
                            }
                        }
                    }
                }

                // Historic Scorecard Logs for Selected Candidate
                item {
                    val candidateLogs = scorecards.filter { it.candidateId == currentCandidate.id }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Historic Appraisals (${candidateLogs.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (candidateLogs.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = "No reviewers have registered feedback for this candidate yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            candidateLogs.forEach { log ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .background(themeColor, CircleShape)
                                                )
                                                Text(
                                                    text = log.reviewerRole,
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                            
                                            // Show compact rating average
                                            val scoreAvg = (log.techRating + log.designRating + log.leadershipRating + log.cultureRating) / 4.0f
                                            Badge(containerColor = themeColor.copy(alpha = 0.12f)) {
                                                Text(
                                                    text = "★ ${String.format("%.1f", scoreAvg)}",
                                                    fontWeight = FontWeight.Bold,
                                                    color = themeColor,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = log.feedbackComment,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Tech: ${log.techRating}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            Text("•", color = Color.Gray)
                                            Text("Arch: ${log.designRating}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            Text("•", color = Color.Gray)
                                            Text("Lead: ${log.leadershipRating}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            Text("•", color = Color.Gray)
                                            Text("Culture: ${log.cultureRating}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
