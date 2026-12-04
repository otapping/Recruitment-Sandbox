package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun NegotiationPlaygroundScreen(viewModel: RecruitmentViewModel) {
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

    val baseSalary by viewModel.negotiationBaseSalary.collectAsState()
    val equityShares by viewModel.negotiationEquity.collectAsState()
    val signOnBonus by viewModel.negotiationBonus.collectAsState()
    val counterOfferText by viewModel.negotiationCounterOffer.collectAsState()
    val responseText by viewModel.negotiationResponseText.collectAsState()
    val isNegotiating by viewModel.isNegotiating.collectAsState()
    val acceptanceProb by viewModel.negotiationAcceptanceProb.collectAsState()

    val candidateDisplayName = candName.ifBlank { "Diana Prince" }
    val roleTitle = activeRole?.title ?: "Senior Android Engineer"

    // Est. stock value calculation
    val stockEstValue = equityShares * 2.5f
    val totalEstimatedCompensation = baseSalary + stockEstValue + signOnBonus

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("negotiation_screen")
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
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Compensation Negotiation Sandbox",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Module 4 • Live Offer Construct & Equity Adjustments",
                                style = MaterialTheme.typography.labelSmall,
                                color = themeColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Fine-tune compensation parameters, balance cash vs. stock, evaluate acceptance probability against market rates, and simulate AI negotiation counters.",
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
                // Active Target Candidate details
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(themeColor.copy(alpha = 0.12f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Badge, null, tint = themeColor)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Active Offer Target:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = themeColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = candidateDisplayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Proposed Role: $roleTitle",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Offer Builder Sliders
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.SettingsSuggest, null, tint = themeColor)
                                Text("Construct Compensation Package", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }

                            // Base Salary
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Base Salary (Annual USD)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = String.format("$%,d", baseSalary),
                                        fontWeight = FontWeight.Bold,
                                        color = themeColor,
                                        fontSize = 16.sp
                                    )
                                }
                                Slider(
                                    value = baseSalary.toFloat(),
                                    onValueChange = {
                                        viewModel.negotiationBaseSalary.value = it.toInt()
                                        viewModel.calculateAcceptanceProbability()
                                    },
                                    valueRange = 80000f..250000f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = themeColor,
                                        activeTrackColor = themeColor
                                    ),
                                    modifier = Modifier.testTag("salary_slider")
                                )
                                Text("Target Range: $80,000 - $250,000", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            // Stock Equity Options
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Stock Options / Equity Shares", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = String.format("%,d Shares (Est. $%,d)", equityShares, stockEstValue.toInt()),
                                        fontWeight = FontWeight.Bold,
                                        color = themeColor,
                                        fontSize = 16.sp
                                    )
                                }
                                Slider(
                                    value = equityShares.toFloat(),
                                    onValueChange = {
                                        viewModel.negotiationEquity.value = it.toInt()
                                        viewModel.calculateAcceptanceProbability()
                                    },
                                    valueRange = 1000f..40000f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = themeColor,
                                        activeTrackColor = themeColor
                                    ),
                                    modifier = Modifier.testTag("equity_slider")
                                )
                                Text("Vesting schedule: 4-year standard with 1-year cliff.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            // Sign-on Bonus
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Sign-on Cash Bonus", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = String.format("$%,d", signOnBonus),
                                        fontWeight = FontWeight.Bold,
                                        color = themeColor,
                                        fontSize = 16.sp
                                    )
                                }
                                Slider(
                                    value = signOnBonus.toFloat(),
                                    onValueChange = {
                                        viewModel.negotiationBonus.value = it.toInt()
                                        viewModel.calculateAcceptanceProbability()
                                    },
                                    valueRange = 0f..50000f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = themeColor,
                                        activeTrackColor = themeColor
                                    )
                                )
                                Text("Paid on first regular bi-weekly cycle.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // Total Compensation Visual Breakdown & Acceptance Prob
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        border = BorderStroke(1.dp, themeColor.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Annual Package Financial Breakdown",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = themeColor
                            )

                            // Aggregate Values & Ratios
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Total Compensation Projection:", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = String.format("$%,d", totalEstimatedCompensation.toInt()),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Acceptance Probability:", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = "$acceptanceProb%",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (acceptanceProb >= 75) themeColor else Color(0xFFD27D2D)
                                    )
                                }
                            }

                            // Dynamic progress bar ratio split
                            val totalCompF = totalEstimatedCompensation.toFloat()
                            val basePct = if (totalCompF > 0) baseSalary.toFloat() / totalCompF else 0f
                            val equityPct = if (totalCompF > 0) stockEstValue / totalCompF else 0f
                            val bonusPct = if (totalCompF > 0) signOnBonus.toFloat() / totalCompF else 0f

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(CircleShape)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(basePct.coerceAtLeast(0.01f))
                                            .fillMaxHeight()
                                            .background(themeColor)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(equityPct.coerceAtLeast(0.01f))
                                            .fillMaxHeight()
                                            .background(themeColor.copy(alpha = 0.5f))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(bonusPct.coerceAtLeast(0.01f))
                                            .fillMaxHeight()
                                            .background(Color(0xFFFFD700))
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(modifier = Modifier.size(8.dp).background(themeColor, CircleShape))
                                        Text("Base Cash (${(basePct * 100).toInt()}%)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(modifier = Modifier.size(8.dp).background(themeColor.copy(alpha = 0.5f), CircleShape))
                                        Text("Stock Equity (${(equityPct * 100).toInt()}%)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(modifier = Modifier.size(8.dp).background(Color(0xFFFFD700), CircleShape))
                                        Text("Bonus (${(bonusPct * 100).toInt()}%)", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                // Interactive Negotiation AI Simulator
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.QuestionAnswer, null, tint = themeColor)
                                Text("Live Negotiation Advisor", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }

                            Text(
                                text = "Type the candidate's salary counter-offer, concerns, or remote flexibility requests to simulate candidate reaction scripts and strategic persuasion templates:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = counterOfferText,
                                onValueChange = { viewModel.negotiationCounterOffer.value = it },
                                placeholder = { Text("E.g. I have a competing offer of $150,000 cash. Can we match that or add an extra $10k sign-on bonus?") },
                                modifier = Modifier.fillMaxWidth().height(90.dp).testTag("counter_offer_input"),
                                maxLines = 3
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        viewModel.negotiationCounterOffer.value = "I'm excited about this project, but I am worried about the cost of living index since I am relocating to the office hub. Is there any relocation aid or bonus adjustment?"
                                    }
                                ) {
                                    Icon(Icons.Default.Lightbulb, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Inject Sample Concern", fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        if (counterOfferText.isNotBlank()) {
                                            viewModel.simulateNegotiationWithAI(counterOfferText)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                                    enabled = !isNegotiating && counterOfferText.isNotBlank(),
                                    modifier = Modifier.testTag("btn_negotiate_package")
                                ) {
                                    if (isNegotiating) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Analyzing Counter...")
                                    } else {
                                        Icon(Icons.Default.AutoAwesome, null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Simulate Counters")
                                    }
                                }
                            }

                            // Simulation Result
                            if (responseText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                                Spacer(modifier = Modifier.height(6.dp))
                                
                                Text(
                                    text = "AI-Powered Counter & Recruiter Advices:",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = themeColor
                                )

                                Text(
                                    text = responseText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .border(BorderStroke(1.dp, themeColor.copy(alpha = 0.15f)), RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = {
                                            viewModel.negotiationResponseText.value = ""
                                            viewModel.negotiationCounterOffer.value = ""
                                        }
                                    ) {
                                        Text("Clear Scenario")
                                    }
                                }
                            }
                        }
                    }
                }

                // Lock Offer package action
                item {
                    Button(
                        onClick = {
                            // Update values in the overall offering pipeline
                            viewModel.offerSalary.value = baseSalary
                            viewModel.offerTitle.value = roleTitle
                            viewModel.offerCandidateName.value = candidateDisplayName
                            Toast.makeText(context, "Hiring package integrated with candidate's main onboarding file! Directing to Onboarding tab.", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_save_package_pipeline")
                    ) {
                        Icon(Icons.Default.DoneAll, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Integrate & Freeze Negotiation Package")
                    }
                }
            }
        }
    }
}
