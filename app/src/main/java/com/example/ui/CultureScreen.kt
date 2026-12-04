package com.example.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CultureScreen(viewModel: RecruitmentViewModel) {
    val activeAccent by viewModel.selectedThemeAccent.collectAsState()
    val themeColor = when (activeAccent) {
        0 -> Color(0xFF386A20) // Forest Jade
        1 -> Color(0xFF0F52BA) // Sapphire Breeze
        2 -> Color(0xFF702963) // Byzantium Purple
        3 -> Color(0xFFD27D2D) // Sunset Copper
        else -> Color(0xFF38BDF8) // Cosmic Slate
    }

    var activeSubTab by remember { mutableStateOf(0) } // 0 = Culture Trivia, 1 = Team Quest Simulator

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .testTag("culture_screen")
        ) {
            // Header Card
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
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Culture Game",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🏆 Culture & Onboarding Quest",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Test your knowledge on company culture, software craftsmanship, ethics, and values.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Global Quest Badges & Points HUD
            QuestHudPanel(viewModel, themeColor)

            // Sub tabs selection
            TabRow(
                selectedTabIndex = activeSubTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = themeColor,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Tab(
                    selected = activeSubTab == 0,
                    onClick = { activeSubTab = 0 },
                    text = { Text("Culture Trivia", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.Help, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = activeSubTab == 1,
                    onClick = { activeSubTab = 1 },
                    text = { Text("Quest Simulator", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.Gamepad, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (activeSubTab) {
                0 -> TriviaTabContent(viewModel, themeColor)
                1 -> QuestTabContent(viewModel, themeColor)
            }
        }
    }
}

@Composable
fun QuestHudPanel(viewModel: RecruitmentViewModel, themeColor: Color) {
    val totalScore by viewModel.cultureQuestScore.collectAsState()
    val badges by viewModel.unlockedBadges.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "TOTAL QUEST POINTS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = "Points", tint = Color(0xFFFFD700), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$totalScore pts",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = themeColor
                    )
                }
            }

            VerticalDivider(modifier = Modifier.height(36.dp), color = MaterialTheme.colorScheme.outlineVariant)

            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    text = "UNLOCKED BADGES",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                if (badges.isEmpty()) {
                    Text(
                        text = "No badges earned yet. Go play!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        badges.forEach { b ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(themeColor.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = b,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = themeColor,
                                    maxLines = 1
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
fun TriviaTabContent(viewModel: RecruitmentViewModel, themeColor: Color) {
    val currentIdx by viewModel.currentTriviaIndex.collectAsState()
    val score by viewModel.triviaScore.collectAsState()
    val isFinished by viewModel.isTriviaFinished.collectAsState()
    val feedback by viewModel.questFeedback.collectAsState()

    val context = LocalContext.current
    val totalQuestions = viewModel.triviaQuestions.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        if (!isFinished) {
            val q = viewModel.triviaQuestions.getOrNull(currentIdx)
            if (q != null) {
                // Progress Gauge
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Question ${currentIdx + 1} of $totalQuestions",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Correct: $score",
                                style = MaterialTheme.typography.bodySmall,
                                color = themeColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (currentIdx + 1).toFloat() / totalQuestions },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = themeColor,
                            trackColor = themeColor.copy(alpha = 0.15f)
                        )
                    }
                }

                // Question Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = q.question,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Options List
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        q.options.forEachIndexed { optIdx, optText ->
                            val isSelected = feedback.isNotBlank() && optIdx == q.correctIdx
                            val optionBorderColor = if (feedback.isNotBlank()) {
                                if (optIdx == q.correctIdx) Color(0xFF4CAF50) else Color.Transparent
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("trivia_option_$optIdx")
                                    .border(
                                        width = if (feedback.isNotBlank()) 2.dp else 1.dp,
                                        color = optionBorderColor,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable(enabled = feedback.isBlank()) {
                                        viewModel.answerTrivia(optIdx)
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFF4CAF50).copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(themeColor.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ('A'.code + optIdx).toChar().toString(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = themeColor
                                        )
                                    }
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Feedback Box
                if (feedback.isNotBlank()) {
                    item {
                        val isCorrect = feedback.contains("Correct")
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCorrect) Color(0xFF4CAF50).copy(alpha = 0.12f) else Color(0xFFE53935).copy(alpha = 0.12f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                        contentDescription = null,
                                        tint = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFE53935)
                                    )
                                    Text(
                                        text = if (isCorrect) "Awesome Job!" else "Not Quite!",
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = feedback,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        viewModel.questFeedback.value = ""
                                        // If finished, the answerTrivia handles transitions. Otherwise we can proceed.
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Continue", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Celebration screen
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("🎉 Quiz Complete! 🎉", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = themeColor)

                        Icon(Icons.Default.MilitaryTech, contentDescription = "Medal", tint = Color(0xFFFFD700), modifier = Modifier.size(72.dp))

                        Text(
                            text = "You scored $score out of $totalQuestions correctly!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Earned +${score * 100} overall points! You have unlocked the exclusive 'Culture Trivia Master' badge in your sandbox profile.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Button(
                            onClick = { viewModel.restartTrivia() },
                            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                            modifier = Modifier.fillMaxWidth().testTag("restart_trivia_btn")
                        ) {
                            Text("Retake Trivia Quiz", color = Color.White)
                        }
                    }
                }
            }
        }

        // Show Core Enterprise Values Showcase
        item {
            CoreValuesShowcase(themeColor)
        }
    }
}

@Composable
fun QuestTabContent(viewModel: RecruitmentViewModel, themeColor: Color) {
    val activeStep by viewModel.activeQuestStep.collectAsState()
    val points by viewModel.questPointsEarned.collectAsState()
    val feedback by viewModel.questFeedback.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = themeColor.copy(alpha = 0.05f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, tint = themeColor)
                    Text(
                        text = "Navigate realistic workplace scenarios. Make ethical and qualitative choices to earn up to +350 pts!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (activeStep < 2) {
            item {
                Text(
                    text = "Scenario ${activeStep + 1} of 2",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (activeStep == 0) {
                            Text(
                                text = "🚩 Production Issue Dilemma",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = themeColor
                            )
                            Text(
                                text = "You notice a critical software bug in production right before your lunch break. What action do you propose?",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            QuestOptionButton(
                                label = "Option A: Deploy a quick hotfix patch immediately without running test suites to save time.",
                                onClick = { viewModel.handleQuestChoice(0, 0) },
                                testTagId = "quest_0_a"
                            )
                            QuestOptionButton(
                                label = "Option B: Alert the team, write a local JVM test to reproduce it, patch it, verify via 'compile_applet', and request peer review.",
                                onClick = { viewModel.handleQuestChoice(0, 1) },
                                testTagId = "quest_0_b"
                            )
                        } else {
                            Text(
                                text = "🔒 Sensitive Data Share Request",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = themeColor
                            )
                            Text(
                                text = "A senior hiring manager messages you on Slack requesting a candidate's personal phone number and direct address details over raw Slack message.",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            QuestOptionButton(
                                label = "Option A: Paste it immediately to Slack to maintain the 24-Hour feedback speed SLA.",
                                onClick = { viewModel.handleQuestChoice(1, 0) },
                                testTagId = "quest_1_a"
                            )
                            QuestOptionButton(
                                label = "Option B: Direct them to retrieve it through secure database access permissions, or offer a PII-masked profile alternative.",
                                onClick = { viewModel.handleQuestChoice(1, 1) },
                                testTagId = "quest_1_b"
                            )
                        }
                    }
                }
            }
        } else {
            // Quest Completed Screen
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("🎮 Quest Completed! 🎮", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = themeColor)

                        Icon(Icons.Default.Verified, contentDescription = "Shield Badge", tint = Color(0xFF4CAF50), modifier = Modifier.size(72.dp))

                        Text(
                            text = "You earned +$points points on this quest trial!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "You have proven your alignment with high-quality automated testing (Robolectric) and GDPR/PII compliance regulations.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Button(
                            onClick = { viewModel.resetQuest() },
                            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                            modifier = Modifier.fillMaxWidth().testTag("restart_quest_btn")
                        ) {
                            Text("Reset Quest & Replay Scenarios", color = Color.White)
                        }
                    }
                }
            }
        }

        // Output Feedback from Choice
        if (feedback.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (feedback.contains("Perfect") || feedback.contains("Outstanding")) Color(0xFF4CAF50).copy(alpha = 0.12f) else Color(0xFFFF9800).copy(alpha = 0.12f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = if (feedback.contains("Perfect") || feedback.contains("Outstanding")) Icons.Default.Info else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (feedback.contains("Perfect") || feedback.contains("Outstanding")) Color(0xFF4CAF50) else Color(0xFFFF9800)
                            )
                            Text(
                                text = "Dilemma Evaluation",
                                fontWeight = FontWeight.Bold,
                                color = if (feedback.contains("Perfect") || feedback.contains("Outstanding")) Color(0xFF2E7D32) else Color(0xFFE65100)
                            )
                        }
                        Text(text = feedback, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        
                        Button(
                            onClick = { viewModel.questFeedback.value = "" },
                            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Acknowledge", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuestOptionButton(label: String, onClick: () -> Unit, testTagId: String) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag(testTagId),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.DoubleArrow, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label, fontSize = 12.sp, textAlign = TextAlign.Start, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun CoreValuesShowcase(themeColor: Color) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "✨ Our Core Engineering Pillars",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = themeColor,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            val pillars = listOf(
                Triple(Icons.Default.Memory, "Quality Over Shortcuts", "Write high-fidelity local unit tests (Robolectric) to prevent regressions on live builds."),
                Triple(Icons.Default.Security, "Privacy-First Compliance", "Actively protect candidate PII, complying with rigorous GDPR guidelines."),
                Triple(Icons.Default.Speed, "24-Hour Feedback SLA", "Maintain responsiveness, providing candidates qualitative updates promptly."),
                Triple(Icons.Default.Group, "Collaborative Code Review", "Submit pristine pull requests, running linter/tests locally before code merges.")
            )

            pillars.forEachIndexed { index, (icon, title, desc) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(themeColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = themeColor, modifier = Modifier.size(16.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                    }
                }
                if (index < pillars.size - 1) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}
