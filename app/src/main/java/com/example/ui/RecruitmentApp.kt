package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessageEntity
import com.example.data.JobRoleEntity
import com.example.data.UserEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecruitmentApp(viewModel: RecruitmentViewModel) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsState()
    val usersList by viewModel.usersList.collectAsState()
    var activeTab by remember { mutableStateOf(0) }
    
    val savedRoles by viewModel.savedRoles.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()

    // Color definitions
    val avatarColors = listOf(
        Color(0xFF386A20), // Forest Green
        Color(0xFF0F52BA), // Sapphire Blue
        Color(0xFF702963), // Byzantium Purple
        Color(0xFFD27D2D), // Golden Brown
        Color(0xFF8B0000), // Dark Red
        Color(0xFF008080)  // Teal
    )

    if (currentUser == null) {
        AuthScreen(
            viewModel = viewModel,
            avatarColors = avatarColors,
            usersList = usersList
        )
    } else {
        // --- MAIN WORKSPACE INTERFACE ---
        val user = currentUser!!
        val activeAvatarColor = avatarColors.getOrElse(user.avatarColor) { MaterialTheme.colorScheme.primary }
        var showProfileSelector by remember { mutableStateOf(false) }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Work,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Recruitment Sandbox",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Workspace: ${user.username} (${user.roleTitle})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    actions = {
                        // Switch User / Logout button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(activeAvatarColor)
                                    .clickable { showProfileSelector = !showProfileSelector },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = user.avatarName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            IconButton(
                                onClick = { viewModel.signOut() },
                                modifier = Modifier.testTag("logout_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ExitToApp,
                                    contentDescription = "Sign Out",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ScrollableTabRow(
                        selectedTabIndex = activeTab,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary,
                        edgePadding = 0.dp
                    ) {
                        Tab(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            modifier = Modifier.testTag("tab_generator").height(56.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Workspace", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                        Tab(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            modifier = Modifier.testTag("tab_chat").height(56.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Co-pilot Chat", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                        Tab(
                            selected = activeTab == 2,
                            onClick = { activeTab = 2 },
                            modifier = Modifier.testTag("tab_history").height(56.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Saved Roles (${savedRoles.size})", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                        Tab(
                            selected = activeTab == 3,
                            onClick = { activeTab = 3 },
                            modifier = Modifier.testTag("tab_analytics").height(56.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Analytics", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                        Tab(
                            selected = activeTab == 4,
                            onClick = { activeTab = 4 },
                            modifier = Modifier.testTag("tab_onboarding").height(56.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Onboarding", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                        Tab(
                            selected = activeTab == 5,
                            onClick = { activeTab = 5 },
                            modifier = Modifier.testTag("tab_culture").height(56.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Culture & Quest", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                        Tab(
                            selected = activeTab == 6,
                            onClick = { activeTab = 6 },
                            modifier = Modifier.testTag("tab_compliance").height(56.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Security Sandbox", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                        Tab(
                            selected = activeTab == 7,
                            onClick = { activeTab = 7 },
                            modifier = Modifier.testTag("tab_sourcing").height(56.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Icon(Icons.Default.Hub, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Sourcing Pool", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                        Tab(
                            selected = activeTab == 8,
                            onClick = { activeTab = 8 },
                            modifier = Modifier.testTag("tab_interview_sim").height(56.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Interview Sim", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                        Tab(
                            selected = activeTab == 9,
                            onClick = { activeTab = 9 },
                            modifier = Modifier.testTag("tab_calibration").height(56.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Calibration Matrix", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                        Tab(
                            selected = activeTab == 10,
                            onClick = { activeTab = 10 },
                            modifier = Modifier.testTag("tab_negotiation").height(56.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Icon(Icons.Default.MonetizationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Offer Sandbox", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                        Tab(
                            selected = activeTab == 11,
                            onClick = { activeTab = 11 },
                            modifier = Modifier.testTag("tab_hr_sync").height(56.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("HR Sync Bridge", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Dropdown layout to switch workspace quickly
                if (showProfileSelector) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .align(Alignment.TopCenter),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Switch Workspace Profile",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                IconButton(onClick = { showProfileSelector = false }) {
                                    Icon(Icons.Default.Close, "Close")
                                }
                            }
                            LazyColumn(modifier = Modifier.heightIn(max = 120.dp)) {
                                items(usersList) { userProfile ->
                                    val profileColor = avatarColors.getOrElse(userProfile.avatarColor) { MaterialTheme.colorScheme.primary }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.signInUser(userProfile)
                                                showProfileSelector = false
                                            }
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(profileColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(userProfile.avatarName, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Text(userProfile.username, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(modifier = Modifier.weight(1f))
                                        if (userProfile.id == user.id) {
                                            Icon(Icons.Default.Check, "Active", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
                            
                            Text(
                                text = "🎨 Custom Theme Palette Accent",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            
                            val activeThemeIndex by viewModel.selectedThemeAccent.collectAsState()
                            val themeOptions = listOf(
                                Pair("Jade", Color(0xFF386A20)),
                                Pair("Sapphire", Color(0xFF0F52BA)),
                                Pair("Byzantium", Color(0xFF702963)),
                                Pair("Copper", Color(0xFFD27D2D)),
                                Pair("Cosmic Slate", Color(0xFF38BDF8))
                            )
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                themeOptions.forEachIndexed { idx, (name, color) ->
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { viewModel.updateThemeAccent(idx) }
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                                .border(
                                                    width = if (activeThemeIndex == idx) 3.dp else 0.dp,
                                                    color = if (activeThemeIndex == idx) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (activeThemeIndex == idx) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(name, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }
                }

                when (activeTab) {
                    0 -> GeneratorScreen(
                        viewModel = viewModel,
                        onNavigateToHistory = { activeTab = 2 },
                        onNavigateToChat = { activeTab = 1 }
                    )
                    1 -> ChatScreen(viewModel = viewModel)
                    2 -> SavedRolesScreen(
                        viewModel = viewModel,
                        onRoleLoaded = { activeTab = 0 }
                    )
                    3 -> AnalyticsScreen(viewModel = viewModel)
                    4 -> OnboardingScreen(viewModel = viewModel)
                    5 -> CultureScreen(viewModel = viewModel)
                    6 -> ComplianceScreen(viewModel = viewModel)
                    7 -> SourcingScreen(viewModel = viewModel)
                    8 -> InterviewSimulatorScreen(viewModel = viewModel)
                    9 -> CalibrationMatrixScreen(viewModel = viewModel)
                    10 -> NegotiationPlaygroundScreen(viewModel = viewModel)
                    11 -> HrSyncBridgeScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeneratorScreen(
    viewModel: RecruitmentViewModel,
    onNavigateToHistory: () -> Unit,
    onNavigateToChat: () -> Unit
) {
    val context = LocalContext.current
    val title by viewModel.roleTitle.collectAsState()
    val notes by viewModel.rawNotes.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val generatedJd by viewModel.generatedJd.collectAsState()
    val generatedGuide by viewModel.generatedGuide.collectAsState()
    val generatedOnboard by viewModel.generatedOnboard.collectAsState()
    val selectedRole by viewModel.selectedJobRole.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    // Interactive parameters
    val activeTone by viewModel.tone.collectAsState()
    val activeGuideLength by viewModel.guideLength.collectAsState()
    val activeCulture by viewModel.culture.collectAsState()
    val activeWorkPolicy by viewModel.workPolicy.collectAsState()
    val activeLevel by viewModel.targetLevel.collectAsState()
    val activeSalMin by viewModel.salaryMin.collectAsState()
    val activeSalMax by viewModel.salaryMax.collectAsState()
    val activeSkillsTags by viewModel.skillsTags.collectAsState()
    val customInMailText by viewModel.customInMailTemplate.collectAsState()
    val customEmailInviteText by viewModel.customEmailInviteTemplate.collectAsState()

    var showConfigurator by remember { mutableStateOf(false) }
    var outputTabState by remember { mutableStateOf(0) } // 0 = JD, 1 = Interview Guide, 2 = Onboarding Plan
    var isEditMode by remember { mutableStateOf(false) }
    var editText by remember { mutableStateOf("") }
    var isEvaluationMode by remember { mutableStateOf(false) }
    var isChecklistMode by remember { mutableStateOf(false) }
    var outreachSubTab by remember { mutableStateOf(0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- HERO BRAND BANNER ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Recruitment Sandbox Toolkit",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Customize parameters, set work policies, and draft complete onboarding campaigns instantly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // --- ONE-CLICK PRESET TEMPLATES ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "⚡ Quickstart Sandbox Preset Roles",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = "Tap a preset to populate sandbox parameters instantly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple(
                                "Android Eng", 
                                "Senior Android Engineer", 
                                "Lead design of our Jetpack Compose design system. Ensure Material 3 compliance. Implement offline-first SQLite synchronization with Room and Kotlin Flows. Optimize pipeline performance."
                            ),
                            Triple(
                                "Staff PM", 
                                "Staff Product Manager", 
                                "Define vision for the developer onboarding platform. Align with business goals, write specs, handle agile iterations. Prioritize UI/UX accessibility standards."
                            ),
                            Triple(
                                "Talent Lead", 
                                "Lead Talent Specialist", 
                                "Formulate proactive talent pipeline strategies. Structure modern multi-user simulation exercises, evaluate candidates across inclusive metrics, and scale onboarding campaigns."
                            )
                        ).forEach { (label, presetTitle, presetNotes) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                                    .clickable {
                                        viewModel.onTitleChanged(presetTitle)
                                        viewModel.onNotesChanged(presetNotes)
                                        Toast.makeText(context, "Loaded Preset: $presetTitle", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Star, 
                                        contentDescription = null, 
                                        tint = MaterialTheme.colorScheme.primary, 
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- DEFINE HIRING POSITION CARD ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedRole != null) "Review Saved Role Definition" else "Create New Role Definition",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        if (selectedRole != null) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewModel.toggleBookmark(selectedRole!!) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = if (selectedRole!!.isBookmarked) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = "Star",
                                        tint = if (selectedRole!!.isBookmarked) Color(0xFFFFD700) else MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Text(
                                    "Saved",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { viewModel.onTitleChanged(it) },
                        label = { Text("Target Job Title") },
                        placeholder = { Text("e.g., Senior iOS Engineer") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_title"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { viewModel.onNotesChanged(it) },
                        label = { Text("Raw Notes & Key Responsibilities") },
                        placeholder = { 
                            Text("Describe day-to-day work, target metrics, team structure, or preferred tech stack tools...") 
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .testTag("input_notes"),
                        maxLines = 10
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // --- EXPANDABLE RESUME PARSER AND MATCHER PANEL (PHASE 1) ---
                    var showResumeParser by remember { mutableStateOf(false) }
                    val resumeInput by viewModel.resumeInputText.collectAsState()
                    val isParsingResume by viewModel.isParsingResume.collectAsState()
                    val compatibilityScore by viewModel.compatibilityScore.collectAsState()
                    val parsedResumeAnalysis by viewModel.parsedResumeAnalysis.collectAsState()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showResumeParser = !showResumeParser }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (showResumeParser) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "⚡ AI Resume Matcher & Profile Builder (Phase 1)",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }

                    if (showResumeParser) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.12f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "Paste a candidate's resume/CV below to analyze compatibility against your active Job Description, auto-extract their profile, and prefill evaluation metrics.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                // Quick Presets Row
                                Text(
                                    "Sandbox Presets:",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    listOf("Sarah (Android Dev)", "John (Staff PM)", "Jane (Talent Partner)").forEachIndexed { index, name ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f))
                                                .clickable { viewModel.loadPresetResume(index + 1) }
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                name,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.tertiary
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = resumeInput,
                                    onValueChange = { viewModel.resumeInputText.value = it },
                                    label = { Text("Resume / CV Text Content", fontSize = 11.sp) },
                                    placeholder = { Text("Paste candidate's CV/resume here...") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .testTag("resume_input_field"),
                                    textStyle = MaterialTheme.typography.bodySmall
                                )

                                Button(
                                    onClick = { viewModel.parseAndMatchResume() },
                                    enabled = !isParsingResume && resumeInput.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth().testTag("btn_run_resume_match"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                                ) {
                                    if (isParsingResume) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Gemini Match Analysis...", fontSize = 11.sp)
                                    } else {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("AI Sift & Parse Resume", fontSize = 11.sp)
                                    }
                                }

                                if (parsedResumeAnalysis.isNotEmpty()) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("Aesthetic Match Fit Index", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.tertiary)
                                                Text("$compatibilityScore%", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.tertiary)
                                            }
                                            LinearProgressIndicator(
                                                progress = { compatibilityScore.toFloat() / 100f },
                                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                                color = MaterialTheme.colorScheme.tertiary,
                                                trackColor = MaterialTheme.colorScheme.outlineVariant
                                            )
                                            
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                "Extracted Candidate Profile: ${viewModel.candidateName.value}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                "Sourced profile and alignment scorecard loaded into the candidate evaluation notes under the Interview Guide tab!",
                                                fontSize = 9.sp,
                                                color = MaterialTheme.colorScheme.secondary,
                                                lineHeight = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // --- EXPANDABLE ADVANCED CONFIGURATION ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showConfigurator = !showConfigurator }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (showConfigurator) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Advanced Campaign Customization Parameters",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (showConfigurator) {
                        Spacer(modifier = Modifier.height(12.dp))

                        // Seniority Level Selection
                        Text("Target Level of Experience:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            listOf("Junior", "Mid", "Senior", "Lead", "Director", "Executive").forEach { level ->
                                FilterChip(
                                    selected = activeLevel == level,
                                    onClick = { viewModel.targetLevel.value = level },
                                    label = { Text(level, fontSize = 11.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Workplace Policy Custom Options
                        Text("Work Policy Style:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            listOf("Onsite", "Hybrid", "Fully Remote").forEach { policy ->
                                Box(
                                    modifier = Modifier
                                        .weight(1.0f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (activeWorkPolicy == policy) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                        )
                                        .clickable { viewModel.workPolicy.value = policy }
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = policy,
                                        color = if (activeWorkPolicy == policy) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // LinkedIn Post Tone Customizer
                        Text("Job Description Post Tone:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            listOf("Professional", "Casual", "Bold", "Inclusive", "Tech-Heavy").forEach { styleTone ->
                                FilterChip(
                                    selected = activeTone == styleTone,
                                    onClick = { viewModel.tone.value = styleTone },
                                    label = { Text(styleTone, fontSize = 11.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Interview Questions Selection
                        Text("Interview Questions Pool: $activeGuideLength Qs", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            listOf(5, 10, 15).forEach { len ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (activeGuideLength == len) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                        )
                                        .clickable { viewModel.guideLength.value = len }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "$len Questions",
                                        color = if (activeGuideLength == len) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Salary Band Settings
                        Text("Target Annual Salary Budget (USD):", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = activeSalMin.toString(),
                                onValueChange = { viewModel.salaryMin.value = it.toIntOrNull() ?: 50000 },
                                label = { Text("Minimum", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = activeSalMax.toString(),
                                onValueChange = { viewModel.salaryMax.value = it.toIntOrNull() ?: 250000 },
                                label = { Text("Maximum", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Core Skills Input
                        OutlinedTextField(
                            value = activeSkillsTags,
                            onValueChange = { viewModel.skillsTags.value = it },
                            label = { Text("Core Skill Keywords (Comma Separated)") },
                            placeholder = { Text("e.g., Kotlin, Jetpack Compose, Retrofit, MVVM") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        if (activeSkillsTags.isNotBlank()) {
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                activeSkillsTags.split(",").map { it.trim() }.filter { it.isNotEmpty() }.forEach { tag ->
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                MaterialTheme.colorScheme.secondaryContainer,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            "#$tag",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.generateAssets() },
                            enabled = title.isNotBlank() && notes.isNotBlank() && !isGenerating,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("generate_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Synthesizing Campaign...")
                            } else {
                                Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate Sandbox Assets")
                            }
                        }

                        if (selectedRole != null) {
                            OutlinedButton(
                                onClick = { viewModel.selectRole(null) },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "New Role")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New")
                            }
                        }
                    }
                }
            }
        }

        // --- GENERATING / PROCESSING SCREEN ---
        if (isGenerating) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Synthesizing LinkedIn Job Description, $activeGuideLength Custom Evaluation Rubrics, and Onboarding Milestone Plans...",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // --- RENDER RECRUITMENT CAMPAIGN RESULTS ---
        if (!isGenerating && (generatedJd.isNotEmpty() || generatedGuide.isNotEmpty() || generatedOnboard.isNotEmpty())) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Active Campaign Assets",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Button(
                                onClick = { 
                                    viewModel.saveRole()
                                    Toast.makeText(context, "Hiring campaign committed to Workspace history!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("save_role_button")
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (selectedRole != null) "Save Changes" else "Commit to History")
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Three Tabs instead of Two (adding Onboarding Plan!)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    RoundedCornerShape(10.dp)
                                    )
                                .padding(4.dp)
                        ) {
                            listOf("LinkedIn JD", "Interview Guide", "30-60-90 Plan").forEachIndexed { index, label ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (outputTabState == index) MaterialTheme.colorScheme.primary else Color.Transparent
                                        )
                                        .clickable { outputTabState = index }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (outputTabState == index) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Inclusive Language & Quality Metrics Panel (exclusive feature)
                        if (outputTabState == 0) {
                            val wordCount = generatedJd.split("\\s+".toRegex()).size
                            val readTime = maxOf(1, wordCount / 200)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            "Aesthetic Readability Scorecard",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            "Estimated Read Time: $readTime min | Density: $wordCount words",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                MaterialTheme.colorScheme.primary,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            "Inclusive Grade: A+",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        }

                        val activeText = when (outputTabState) {
                            0 -> generatedJd
                            1 -> generatedGuide
                            else -> generatedOnboard
                        }
                        val activeLabel = when (outputTabState) {
                            0 -> "LinkedIn Job Description"
                            1 -> "Behavioral Interview Guide"
                            else -> "30-60-90 Day Onboarding Roadmap"
                        }

                        LaunchedEffect(outputTabState, activeText) {
                            editText = activeText
                            isEditMode = false
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Draft Asset Content",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isEditMode) {
                                    IconButton(
                                        onClick = {
                                            when (outputTabState) {
                                                0 -> viewModel.updateGeneratedJd(editText)
                                                1 -> viewModel.updateGeneratedGuide(editText)
                                                else -> viewModel.updateGeneratedOnboard(editText)
                                            }
                                            isEditMode = false
                                            Toast.makeText(context, "Asset draft updated successfully!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Check, "Save Draft", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(
                                        onClick = {
                                            editText = activeText
                                            isEditMode = false
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Close, "Cancel Edit", tint = MaterialTheme.colorScheme.error)
                                    }
                                } else {
                                    TextButton(
                                        onClick = { isEditMode = true },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Edit Draft", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // --- INTERACTIVE SYSTEM OVERLAYS (TABS 1 & 2 EXCLUSIVES) ---
                        if (!isEditMode && outputTabState == 1) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        Text("Interactive Candidate Assessment Rubric", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Switch(
                                        checked = isEvaluationMode,
                                        onCheckedChange = { isEvaluationMode = it },
                                        modifier = Modifier.scale(0.8f)
                                    )
                                }
                            }
                        }

                        if (!isEditMode && outputTabState == 2) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        Text("Interactive Milestones Progress Checklist", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Switch(
                                        checked = isChecklistMode,
                                        onCheckedChange = { isChecklistMode = it },
                                        modifier = Modifier.scale(0.8f)
                                    )
                                }
                            }
                        }

                        // --- MAIN DOCUMENT RENDERER ENGINE ---
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (isEditMode) {
                                    OutlinedTextField(
                                        value = editText,
                                        onValueChange = { editText = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 200.dp, max = 400.dp),
                                        textStyle = MaterialTheme.typography.bodyMedium,
                                        placeholder = { Text("Draft content cannot be empty...") }
                                    )
                                } else if (outputTabState == 1 && isEvaluationMode) {
                                    // CANDIDATE SCORING RUBRIC OVERLAY
                                    val candidateName by viewModel.candidateName.collectAsState()
                                    val candidateNotes by viewModel.candidateNotes.collectAsState()
                                    val candidateScores by viewModel.candidateScores.collectAsState()

                                    Text(
                                        "Candidate Simulation Evaluation",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    // --- INTERACTIVE INTERVIEW LAUNCHER (PHASE 2) ---
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 6.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    "Live AI Mock Interview Simulator",
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                                Text(
                                                    "Launch a simulated mock interview with $candidateName inside the Co-pilot chat panel.",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onErrorContainer
                                                )
                                            }
                                            Button(
                                                onClick = {
                                                    viewModel.setSimulationMode(true)
                                                    onNavigateToChat() // Switch tab to ChatScreen!
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Start", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = candidateName,
                                        onValueChange = { viewModel.updateCandidateName(it) },
                                        label = { Text("Candidate Full Name", fontSize = 11.sp) },
                                        placeholder = { Text("e.g. Sarah Jenkins") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyMedium
                                    )

                                    OutlinedTextField(
                                        value = candidateNotes,
                                        onValueChange = { viewModel.updateCandidateNotes(it) },
                                        label = { Text("Interview Evaluation & Synthesis Notes", fontSize = 11.sp) },
                                        placeholder = { Text("Draft strengths, potential alignment, or follow-up feedback...") },
                                        modifier = Modifier.fillMaxWidth().height(80.dp),
                                        textStyle = MaterialTheme.typography.bodyMedium
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Scoring Dimensions Rating", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)

                                    val dimensions = listOf(
                                        "Technical Core Mastery (Compose, Kotlin)",
                                        "Reliability & Thread Safety (Flows, Room)",
                                        "Behavioral & Cross-functional Synergy",
                                        "Culture Fit & Proactive Leadership",
                                        "Problem Solving & Analytical Clarity"
                                    )

                                    dimensions.forEachIndexed { idx, dim ->
                                        val score = candidateScores[idx] ?: 0
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(dim, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                (1..5).forEach { star ->
                                                    Icon(
                                                        imageVector = if (star <= score) Icons.Default.Star else Icons.Default.StarBorder,
                                                        contentDescription = "$star stars",
                                                        tint = if (star <= score) Color(0xFFFFD700) else MaterialTheme.colorScheme.secondary,
                                                        modifier = Modifier
                                                            .size(20.dp)
                                                            .clickable { viewModel.setCandidateScore(idx, star) }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    val totalPossible = dimensions.size * 5
                                    val actualScored = dimensions.indices.sumOf { candidateScores[it] ?: 0 }
                                    val fitPercent = if (totalPossible > 0) (actualScored.toFloat() / totalPossible * 100).toInt() else 0
                                    val fitLabel = when {
                                        fitPercent == 0 -> "Awaiting evaluation scores"
                                        fitPercent < 40 -> "❌ Insufficient Alignment - Poor overall synergy"
                                        fitPercent < 75 -> "⚡ Moderate Potential - Additional review recommended"
                                        else -> "🔥 Outstanding Fit - Strongly recommend immediate offer!"
                                    }

                                    Card(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f))
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                                Text("Total Assessment Fit Index", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                Text("$fitPercent% ($actualScored/25)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                            }
                                            LinearProgressIndicator(
                                                progress = { fitPercent.toFloat() / 100f },
                                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                                color = MaterialTheme.colorScheme.primary,
                                                trackColor = MaterialTheme.colorScheme.outlineVariant
                                            )
                                            Text(fitLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    
                                } else if (outputTabState == 2 && isChecklistMode) {
                                    // ONBOARDING PROGRESS CHECKLIST OVERLAY
                                    val checkedTasksMap by viewModel.onboardingTasksMap.collectAsState()
                                    val onboardingTasks = remember(activeText) {
                                        activeText.lines()
                                            .map { it.trim() }
                                            .filter { line ->
                                                line.startsWith("-") || line.startsWith("*") || line.startsWith("+") || (line.firstOrNull()?.isDigit() ?: false && line.contains("."))
                                            }
                                            .map { line ->
                                                line.replaceFirst("^[-*+0-9.\\s]+".toRegex(), "")
                                                    .replace("**", "")
                                                    .trim()
                                            }
                                            .filter { it.isNotEmpty() }
                                    }

                                    if (onboardingTasks.isEmpty()) {
                                        Text(
                                            text = "No checklist milestones parsed from plan. Toggle checklist mode off or edit the plan to include standardized bullet lists.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    } else {
                                        val totalTasks = onboardingTasks.size
                                        val completedTasks = onboardingTasks.count { checkedTasksMap[it] == true }
                                        val percentage = if (totalTasks > 0) (completedTasks.toFloat() / totalTasks * 100).toInt() else 0

                                        Text(
                                            "Milestone Onboarding Planner",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        Card(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f))
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text("Campaign Onboarding Readiness", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                                    Text("$completedTasks of $totalTasks items achieved", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                                                    Text("$percentage%", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                                }
                                                LinearProgressIndicator(
                                                    progress = { percentage.toFloat() / 100f },
                                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                                    color = MaterialTheme.colorScheme.primary,
                                                    trackColor = MaterialTheme.colorScheme.outlineVariant
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            onboardingTasks.forEach { task ->
                                                val isChecked = checkedTasksMap[task] == true
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable { viewModel.toggleOnboardingTask(task) }
                                                        .padding(vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Checkbox(
                                                        checked = isChecked,
                                                        onCheckedChange = { viewModel.toggleOnboardingTask(task) },
                                                        modifier = Modifier.scale(0.8f)
                                                    )
                                                    Text(
                                                        text = task,
                                                        fontSize = 11.sp,
                                                        color = if (isChecked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                                                        style = if (isChecked) MaterialTheme.typography.bodyMedium.copy(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough) else MaterialTheme.typography.bodyMedium,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    MarkdownRenderer(text = activeText)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // --- OUTREACH & EXPORT MULTI-SHARE CENTER ---
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "📤 Campaign Share & Outreach Center",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(start = 2.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("⚡ Quick Share", "💬 Edit InMail", "📧 Edit Invite").forEachIndexed { index, label ->
                                        val isSelected = outreachSubTab == index
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                                )
                                                .clickable { outreachSubTab = index }
                                                .padding(vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }

                                if (outreachSubTab == 0) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        // InMail outreach template
                                        OutlinedButton(
                                            onClick = {
                                                val finalInMail = customInMailText.ifBlank { viewModel.getFallbackInMailTemplate() }
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                val clip = ClipData.newPlainText("LinkedIn Outreach", finalInMail)
                                                clipboard.setPrimaryClip(clip)
                                                Toast.makeText(context, "Cold LinkedIn Outreach InMail Copied!", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("InMail Copy", fontSize = 10.sp)
                                        }

                                        // Formal Invite Calendar Draft template
                                        OutlinedButton(
                                            onClick = {
                                                val finalInvite = customEmailInviteText.ifBlank { viewModel.getFallbackEmailInviteTemplate() }
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                val clip = ClipData.newPlainText("Interview Invite Draft", finalInvite)
                                                clipboard.setPrimaryClip(clip)
                                                Toast.makeText(context, "Formal Interview Invite Copied to Clipboard!", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Email Invite", fontSize = 10.sp)
                                        }

                                        // Copy raw document text
                                        OutlinedButton(
                                            onClick = {
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                val clip = ClipData.newPlainText(activeLabel, activeText)
                                                clipboard.setPrimaryClip(clip)
                                                Toast.makeText(context, "Full $activeLabel copied successfully!", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Copy Asset", fontSize = 10.sp)
                                        }

                                        // Download text file
                                        OutlinedButton(
                                            onClick = {
                                                try {
                                                    val file = java.io.File(context.getExternalFilesDir(null), "${title.replace(" ", "_")}_${activeLabel.replace(" ", "_")}.txt")
                                                    file.writeText(activeText)
                                                    Toast.makeText(context, "Downloaded text file successfully: ${file.name}", Toast.LENGTH_LONG).show()
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "Saved to clipboard instead due to permissions!", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Download", fontSize = 10.sp)
                                        }
                                    }
                                } else if (outreachSubTab == 1) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(
                                            value = customInMailText,
                                            onValueChange = { viewModel.updateCustomInMailTemplate(it) },
                                            placeholder = { Text("Write your custom InMail invitation here...") },
                                            modifier = Modifier.fillMaxWidth().height(140.dp).testTag("custom_inmail_editor"),
                                            textStyle = MaterialTheme.typography.bodySmall
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Auto-saves & syncs with DB & Cloud", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                            TextButton(
                                                onClick = { viewModel.updateCustomInMailTemplate(viewModel.getFallbackInMailTemplate()) },
                                                contentPadding = PaddingValues(horizontal = 8.dp)
                                            ) {
                                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Reset to Default", fontSize = 9.sp)
                                            }
                                        }
                                    }
                                } else if (outreachSubTab == 2) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(
                                            value = customEmailInviteText,
                                            onValueChange = { viewModel.updateCustomEmailInviteTemplate(it) },
                                            placeholder = { Text("Write your custom email interview invitation here...") },
                                            modifier = Modifier.fillMaxWidth().height(140.dp).testTag("custom_email_editor"),
                                            textStyle = MaterialTheme.typography.bodySmall
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Auto-saves & syncs with DB & Cloud", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                            TextButton(
                                                onClick = { viewModel.updateCustomEmailInviteTemplate(viewModel.getFallbackEmailInviteTemplate()) },
                                                contentPadding = PaddingValues(horizontal = 8.dp)
                                            ) {
                                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Reset to Default", fontSize = 9.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (!isGenerating) {
            // Empty Dashboard Workspace State
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Work,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(72.dp)
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Hiring Suite Workspace Empty",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Fill in a Job Title and notes above, adjust customizable parameters, and click Generate Sandbox Assets to start modeling your talent campaign.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatScreen(viewModel: RecruitmentViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val chatInput by viewModel.chatInput.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    val isSimulating by viewModel.isSimulationMode.collectAsState()
    val title by viewModel.roleTitle.collectAsState()
    
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, isChatLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // --- CO-PILOT CHAT BANNER AND SIMULATOR TOGGLE ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isSimulating) MaterialTheme.colorScheme.errorContainer 
                                 else MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isSimulating) "Interactive Candidate Simulator Active" else "AI Recruiting Co-pilot Chat",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isSimulating) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = if (isSimulating) "Ask interview questions to practice behavioral reviews." 
                               else "Refine JD sections, brainstorm outreach, or plan interview guidelines.",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSimulating) MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                    )
                }
                
                // Toggle Switch for Simulation Mode
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Simulation",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSimulating) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Switch(
                        checked = isSimulating,
                        onCheckedChange = { viewModel.setSimulationMode(it) },
                        modifier = Modifier.scale(0.8f)
                    )
                }
            }
        }

        // Chat Thread
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { message ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    ChatBubble(message = message, activeRole = title)
                    
                    if (isSimulating && message.role == "model" && !message.message.contains("SIMULATION MODE ACTIVATED")) {
                        var evaluatedFeedback by remember { mutableStateOf("") }
                        var suggestedScore by remember { mutableStateOf(0) }
                        var isEvaluating by remember { mutableStateOf(false) }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 40.dp, top = 2.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    isEvaluating = true
                                    val currentIdx = messages.indexOf(message)
                                    val questionText = if (currentIdx > 0) messages[currentIdx - 1].message else "Could you introduce yourself?"
                                    
                                    viewModel.runAIEvaluatorOnAnswer(questionText, message.message) { feedback, rating ->
                                        evaluatedFeedback = feedback
                                        suggestedScore = rating
                                        isEvaluating = false
                                        
                                        val currentNotes = viewModel.candidateNotes.value
                                        val divider = if (currentNotes.isNotBlank()) "\n\n" else ""
                                        viewModel.candidateNotes.value = currentNotes + divider + "**Question:** $questionText\n**AI Rubric Rating:** $rating/5\n**Evaluation:** $feedback"
                                        
                                        val currentScores = viewModel.candidateScores.value.toMutableMap()
                                        val scoreIndex = (0..4).firstOrNull { currentScores[it] == 0 || currentScores[it] == null } ?: 0
                                        currentScores[scoreIndex] = rating
                                        viewModel.setCandidateScore(scoreIndex, rating)
                                        
                                        viewModel.saveRole()
                                    }
                                },
                                modifier = Modifier.testTag("btn_evaluate_${message.id}"),
                                enabled = !isEvaluating && evaluatedFeedback.isEmpty()
                            ) {
                                if (isEvaluating) {
                                    CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Evaluating...", fontSize = 10.sp)
                                } else if (evaluatedFeedback.isNotEmpty()) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Answer Evaluated", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                                } else {
                                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Assess & Score Answer", fontSize = 10.sp)
                                }
                            }
                        }

                        if (evaluatedFeedback.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 40.dp, bottom = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text("AI Suggested Star Rating", fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                        Row {
                                            (1..5).forEach { star ->
                                                Icon(
                                                    imageVector = if (star <= suggestedScore) Icons.Default.Star else Icons.Default.StarBorder,
                                                    contentDescription = null,
                                                    tint = if (star <= suggestedScore) Color(0xFFFFD700) else MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(evaluatedFeedback, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 13.sp)
                                    Text("This rating and synthesis feedback have been automatically compiled to your Evaluation Rubric!", fontSize = 8.sp, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                }
            }
            if (isChatLoading) {
                item {
                    ChatLoadingBubble()
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Input Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = chatInput,
                onValueChange = { viewModel.onChatInputChanged(it) },
                placeholder = { Text(if (isSimulating) "Conduct interview..." else "Ask recruiter co-pilot anything...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent
                ),
                maxLines = 4
            )
            
            IconButton(
                onClick = { viewModel.sendChatMessage() },
                enabled = chatInput.isNotBlank() && !isChatLoading,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (chatInput.isNotBlank() && !isChatLoading) MaterialTheme.colorScheme.primary 
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                    .testTag("chat_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send message",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}



@Composable
fun ChatBubble(message: ChatMessageEntity, activeRole: String) {
    val isUser = message.role == "user"
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiary)
                    .align(Alignment.Top),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 0.dp,
                bottomEnd = if (isUser) 0.dp else 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) 
                                 else MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .widthIn(max = 280.dp)
                .padding(vertical = 2.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isUser) 0.dp else 1.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                MarkdownRenderer(text = message.message)
            }
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .align(Alignment.Top),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "M",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun ChatLoadingBubble() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.tertiary)
                .align(Alignment.Top),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiary,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))

        Card(
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 0.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.widthIn(max = 200.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 1.5.dp)
                Text(
                    text = "Synthesizing answer...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun SavedRolesScreen(
    viewModel: RecruitmentViewModel,
    onRoleLoaded: () -> Unit
) {
    val savedRoles by viewModel.savedRoles.collectAsState()
    var searchPhrase by remember { mutableStateOf("") }
    var showBookmarksOnly by remember { mutableStateOf(false) }

    val filteredRoles = remember(savedRoles, searchPhrase, showBookmarksOnly) {
        savedRoles.filter { role ->
            val matchesSearch = role.title.contains(searchPhrase, ignoreCase = true) ||
                    role.rawNotes.contains(searchPhrase, ignoreCase = true) ||
                    role.skillsTags.contains(searchPhrase, ignoreCase = true)
            val matchesBookmark = !showBookmarksOnly || role.isBookmarked
            matchesSearch && matchesBookmark
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.List,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Hiring Campaign Histories",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Search & Filter Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchPhrase,
                    onValueChange = { searchPhrase = it },
                    placeholder = { Text("Search title, keywords, tags...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, "Search") }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Showing ${filteredRoles.size} of ${savedRoles.size} roles",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Starred Only", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        Switch(
                            checked = showBookmarksOnly,
                            onCheckedChange = { showBookmarksOnly = it },
                            modifier = Modifier.scale(0.7f)
                        )
                    }
                }
            }
        }

        if (filteredRoles.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "No roles match criteria",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredRoles) { role ->
                    SavedRoleCard(
                        role = role,
                        onSelect = { 
                            viewModel.selectRole(role)
                            onRoleLoaded()
                        },
                        onDelete = { 
                            viewModel.deleteRole(role)
                        },
                        onToggleBookmark = {
                            viewModel.toggleBookmark(role)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SavedRoleCard(
    role: JobRoleEntity,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val dateString = remember(role.createdAt) {
        val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        formatter.format(Date(role.createdAt))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .testTag("saved_role_card_${role.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = role.title,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (role.isBookmarked) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Starred",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = role.targetLevel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "$dateString | $role.workPolicy",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (role.isBookmarked) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Bookmark",
                        tint = if (role.isBookmarked) Color(0xFFFFD700) else MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_role_button_${role.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Role",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

/**
 * A highly lightweight but visually polished Markdown parser that processes headers, bold text, and lists.
 */
@Composable
fun MarkdownRenderer(text: String) {
    if (text.isBlank()) return
    val lines = text.split("\n")
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        lines.forEach { line ->
            val trimmedLine = line.trim()
            when {
                // Header 1
                trimmedLine.startsWith("# ") -> {
                    Text(
                        text = trimmedLine.substring(2),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
                // Header 2
                trimmedLine.startsWith("## ") -> {
                    Text(
                        text = trimmedLine.substring(3),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                // Header 3
                trimmedLine.startsWith("### ") -> {
                    Text(
                        text = trimmedLine.substring(4),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                // Bullet points
                trimmedLine.startsWith("* ") || trimmedLine.startsWith("- ") -> {
                    val content = trimmedLine.substring(2)
                    Row(modifier = Modifier.padding(start = 8.dp, top = 2.dp)) {
                        Text(
                            text = "• ", 
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = renderInlineStyles(content),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                // Numbered lists
                trimmedLine.firstOrNull()?.isDigit() == true && trimmedLine.contains(". ") && trimmedLine.indexOf(". ") < 4 -> {
                    val dotIndex = trimmedLine.indexOf(". ")
                    val num = trimmedLine.substring(0, dotIndex + 1)
                    val content = trimmedLine.substring(dotIndex + 2)
                    Row(modifier = Modifier.padding(start = 8.dp, top = 2.dp)) {
                        Text(
                            text = "$num ", 
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = renderInlineStyles(content),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                // Plain line with possible inline bold styling
                else -> {
                    if (trimmedLine.isNotEmpty()) {
                        Text(
                            text = renderInlineStyles(trimmedLine),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}

/**
 * Parses inline **bold** text and converts it into AnnotatedString.
 */
fun renderInlineStyles(content: String) = buildAnnotatedString {
    var index = 0
    while (index < content.length) {
        val boldStart = content.indexOf("**", index)
        if (boldStart != -1) {
            if (boldStart > index) {
                append(content.substring(index, boldStart))
            }
            val boldEnd = content.indexOf("**", boldStart + 2)
            if (boldEnd != -1) {
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(content.substring(boldStart + 2, boldEnd))
                }
                index = boldEnd + 2
            } else {
                append("**")
                index = boldStart + 2
            }
        } else {
            append(content.substring(index))
            break
        }
    }
}
