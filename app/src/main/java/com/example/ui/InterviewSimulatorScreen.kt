package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun InterviewSimulatorScreen(viewModel: RecruitmentViewModel) {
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
    val candName by viewModel.candidateName.collectAsState()
    val candNotes by viewModel.candidateNotes.collectAsState()
    
    val selectedQuestionIndex by viewModel.activeSimulatorQuestionIndex.collectAsState()
    val answerText by viewModel.activeSimulatorAnswerText.collectAsState()
    val feedbackText by viewModel.activeSimulatorFeedbackText.collectAsState()
    val scoresMap by viewModel.activeSimulatorScoresMap.collectAsState()
    val isEvaluating by viewModel.isSimulatorEvaluating.collectAsState()

    var manualCandidateName by remember { mutableStateOf("") }

    // Parse questions from active interview guide or fall back to high-quality template questions
    val interviewGuide = activeRole?.interviewGuide ?: ""
    val questionsList = remember(interviewGuide, activeRole?.title) {
        if (interviewGuide.isBlank()) {
            listOf(
                "Could you walk me through your technical background and experience with our core stack?",
                "How do you approach managing architectural trade-offs between rapid shipping and long-term codebase health?",
                "Describe a situation where you had a significant technical disagreement with a team member. How was it resolved?",
                "How do you ensure accessibility and Material 3 design systems are strictly met when constructing user interfaces?",
                "What strategies do you use to diagnose and debug performance/rendering latency issues in production?"
            )
        } else {
            val lines = interviewGuide.split("\n")
            val parsed = lines.filter { line ->
                val trimmed = line.trim()
                trimmed.startsWith("Question:") || trimmed.startsWith("Q:") || trimmed.startsWith("- Question") || (trimmed.firstOrNull()?.isDigit() == true && trimmed.contains("."))
            }.map { line ->
                line.replace(Regex("^\\s*-\\s*Question\\s*\\d*:\\s*|^\\s*Question:\\s*|^\\s*Q:\\s*|^\\s*\\d+\\.\\s*"), "").trim()
            }
            if (parsed.isEmpty()) {
                lines.filter { it.trim().length > 30 && it.contains("?") }.map { it.trim() }.take(5).ifEmpty {
                    listOf(
                        "Could you walk me through your technical background and experience with our core stack?",
                        "How do you approach managing architectural trade-offs between rapid shipping and long-term codebase health?",
                        "Describe a situation where you had a significant technical disagreement with a team member. How was it resolved?",
                        "How do you ensure accessibility and Material 3 design systems are strictly met when constructing user interfaces?",
                        "What strategies do you use to diagnose and debug performance/rendering latency issues in production?"
                    )
                }
            } else parsed
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("interview_simulator_screen")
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
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Interactive Interview Simulator",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Module 2 • Live AI Evaluation Scorecards",
                                style = MaterialTheme.typography.labelSmall,
                                color = themeColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Practice interview evaluations by asking questions from your guide, typing candidate responses, and generating multi-axis AI scores.",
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
                // Candidate Identity Setup
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Person, null, tint = themeColor)
                                Text("Active Candidate Identity", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }

                            if (candName.isNotBlank()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(themeColor.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Selected Pipeline Candidate:", style = MaterialTheme.typography.labelSmall, color = themeColor)
                                        Text(candName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                                        if (activeRole != null) {
                                            Text("Applying for: ${activeRole?.title}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }

                                    IconButton(
                                        onClick = { viewModel.updateCandidateName("") },
                                        modifier = Modifier.testTag("btn_clear_candidate")
                                    ) {
                                        Icon(Icons.Default.Close, "Clear Profile")
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        "No candidate active in evaluation pipeline. Import a candidate from 'AI Sourcing Pool' tab, or write a temporary sandbox name below:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = manualCandidateName,
                                            onValueChange = { manualCandidateName = it },
                                            placeholder = { Text("E.g. Diana Prince") },
                                            modifier = Modifier.weight(1f).testTag("manual_candidate_input"),
                                            singleLine = true
                                        )

                                        Button(
                                            onClick = {
                                                if (manualCandidateName.isNotBlank()) {
                                                    viewModel.updateCandidateName(manualCandidateName.trim())
                                                    manualCandidateName = ""
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                                            enabled = manualCandidateName.isNotBlank(),
                                            modifier = Modifier.testTag("btn_register_candidate")
                                        ) {
                                            Text("Register")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Question Selection & Simulator Input
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.QuestionAnswer, null, tint = themeColor)
                                Text("Select Guide Question", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }

                            // Dynamic Questions dropdown or picker list
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                questionsList.forEachIndexed { idx, q ->
                                    val isSelected = selectedQuestionIndex == idx
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) themeColor.copy(alpha = 0.12f) else Color.Transparent)
                                            .border(1.dp, if (isSelected) themeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                            .clickable { viewModel.activeSimulatorQuestionIndex.value = idx }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(if (isSelected) themeColor else MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${idx + 1}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Text(
                                            text = q,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Candidate response entry
                            Text("Candidate's Response response:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            
                            OutlinedTextField(
                                value = answerText,
                                onValueChange = { viewModel.activeSimulatorAnswerText.value = it },
                                modifier = Modifier.fillMaxWidth().height(120.dp).testTag("simulator_answer_input"),
                                placeholder = { Text("Type what the candidate said, or click 'Generate Sample Answer' to simulate a mock response...") },
                                maxLines = 6
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Generate Sample Answer sandbox aid
                                TextButton(
                                    onClick = {
                                        val activeQ = questionsList.getOrNull(selectedQuestionIndex) ?: ""
                                        val roleTitle = activeRole?.title ?: "Software Developer"
                                        viewModel.activeSimulatorAnswerText.value = "Regarding $activeQ, my strategy is built on first establishing clear module isolation. For instance, in our ${roleTitle} projects, I prioritize structured state flows using unidirectional events. This ensures that memory consumption and rendering cycles are highly predictable under heavy concurrent workloads. Additionally, I run localized JVM testing early in our CI/CD pipelines to discover side-effects before deployment."
                                        Toast.makeText(context, "Pre-populated sample candidate answer!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("btn_sample_answer")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Simulate Sample Answer", fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        val activeQ = questionsList.getOrNull(selectedQuestionIndex) ?: ""
                                        viewModel.evaluateSimulatorAnswerWithAI(activeQ, answerText)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                                    enabled = !isEvaluating && answerText.isNotBlank() && candName.isNotBlank(),
                                    modifier = Modifier.testTag("btn_evaluate_simulator")
                                ) {
                                    if (isEvaluating) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Assessing...")
                                    } else {
                                        Icon(Icons.Default.Check, null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Evaluate Stage")
                                    }
                                }
                            }
                            
                            if (candName.isBlank() && answerText.isNotBlank()) {
                                Text(
                                    text = "⚠️ Register a candidate name at the top of the screen before running the AI assessment.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }

                // AI Appraisal Scorecard Results
                if (scoresMap.isNotEmpty() || feedbackText.isNotBlank()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("appraisal_scorecard_results"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, themeColor.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.TrendingUp, null, tint = themeColor)
                                    Text("AI Performance Scorecard", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = themeColor)
                                }

                                // Interactive Multi-axis Score charts
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    scoresMap.forEach { (axis, stars) ->
                                        Column {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(axis, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    for (i in 1..5) {
                                                        Icon(
                                                            imageVector = Icons.Default.Star,
                                                            contentDescription = null,
                                                            tint = if (i <= stars) Color(0xFFFFD700) else Color.LightGray.copy(alpha = 0.5f),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            // Progress bar representation
                                            LinearProgressIndicator(
                                                progress = { stars / 5f },
                                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                                color = themeColor,
                                                trackColor = themeColor.copy(alpha = 0.15f)
                                            )
                                        }
                                    }
                                }

                                Divider(color = themeColor.copy(alpha = 0.2f), thickness = 1.dp)

                                // Constructive critique text
                                Text("Constructive AI Assessment Critique:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                
                                Text(
                                    text = feedbackText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                        .fillMaxWidth()
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.resetInterviewSimulator()
                                            Toast.makeText(context, "Simulator scorecard cleared! Ready for next question.", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.outline)
                                    ) {
                                        Text("Clear Card")
                                    }
                                }
                            }
                        }
                    }
                }

                // Historic Activity & Evaluation Log for the Candidate
                if (candName.isNotBlank() && candNotes.isNotBlank()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.History, null, tint = themeColor)
                                    Text("Hiring Assessment Trails (${candName})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                }

                                Text(
                                    text = candNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
