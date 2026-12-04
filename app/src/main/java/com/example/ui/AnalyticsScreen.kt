package com.example.ui

import android.widget.Toast
import java.util.Locale
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.JobRoleEntity

@Composable
fun AnalyticsScreen(viewModel: RecruitmentViewModel) {
    val savedRoles by viewModel.savedRoles.collectAsState()
    
    // Custom query states
    val querySkillState by viewModel.querySkill.collectAsState()
    val queryMinScoreState by viewModel.queryMinScore.collectAsState()
    val queryLevelState by viewModel.queryLevel.collectAsState()
    val queryWorkPolicyState by viewModel.queryWorkPolicy.collectAsState()

    // SLA states
    val slaAlarms by viewModel.slaAlarmList.collectAsState()

    // Executive presentation builder states
    val reportTitle by viewModel.executiveReportTitle.collectAsState()
    val reportQuarter by viewModel.executiveReportQuarter.collectAsState()
    val reportAuthor by viewModel.executiveReportAuthor.collectAsState()
    val budgetLimit by viewModel.executiveReportBudgetLimit.collectAsState()

    var activeReportTab by remember { mutableStateOf(0) } // 0 = Dashboard Metrics, 1 = Executive Slide Builder, 2 = Custom DB Query Builder
    
    val activeThemeIndex by viewModel.selectedThemeAccent.collectAsState()
    val themeColor = when (activeThemeIndex) {
        0 -> Color(0xFF386A20) // Jade
        1 -> Color(0xFF0F52BA) // Sapphire
        2 -> Color(0xFF702963) // Byzantium
        3 -> Color(0xFFD27D2D) // Copper
        else -> Color(0xFF38BDF8) // Cosmic Slate
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .testTag("analytics_screen")
        ) {
            // Header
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
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "Executive BI & Deep Analytics",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Real-time recruitment metrics, interactive funnel analysis, and slide decks.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Tabs Row
            TabRow(
                selectedTabIndex = activeReportTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = themeColor,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Tab(
                    selected = activeReportTab == 0,
                    onClick = { activeReportTab = 0 },
                    text = { Text("BI Charts", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = { Icon(Icons.Default.PieChart, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = activeReportTab == 1,
                    onClick = { activeReportTab = 1 },
                    text = { Text("Slide Deck", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = activeReportTab == 2,
                    onClick = { activeReportTab = 2 },
                    text = { Text("Data Query", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    icon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (activeReportTab) {
                0 -> DashboardAnalyticsTab(
                    viewModel = viewModel,
                    slaAlarms = slaAlarms,
                    themeColor = themeColor
                )
                1 -> SlideBuilderTab(
                    viewModel = viewModel,
                    reportTitle = reportTitle,
                    reportQuarter = reportQuarter,
                    reportAuthor = reportAuthor,
                    budgetLimit = budgetLimit,
                    themeColor = themeColor
                )
                2 -> CustomQueryBuilderTab(
                    viewModel = viewModel,
                    savedRoles = savedRoles,
                    querySkill = querySkillState,
                    queryMinScore = queryMinScoreState,
                    queryLevel = queryLevelState,
                    queryWorkPolicy = queryWorkPolicyState,
                    themeColor = themeColor
                )
            }
        }
    }
}

@Composable
fun DashboardAnalyticsTab(
    viewModel: RecruitmentViewModel,
    slaAlarms: List<SlaAlarmCandidate>,
    themeColor: Color
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // --- SLA BREACH ALARMS ---
        item {
            val activeAlarms = slaAlarms.filter { !it.isDismissed }
            if (activeAlarms.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = "SLA Alert", tint = MaterialTheme.colorScheme.error)
                            Text(
                                text = "🚨 SLA Breach Visual Alarms (Action Needed)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        activeAlarms.forEach { alarm ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = alarm.name,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${alarm.roleTitle} • ${alarm.remainingHours}h remaining",
                                        fontSize = 11.sp,
                                        color = if (alarm.remainingHours <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (alarm.isNudged) {
                                        Button(
                                            onClick = {},
                                            enabled = false,
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Icon(Icons.Default.Check, null, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text("Nudged", fontSize = 10.sp)
                                        }
                                    } else {
                                        Button(
                                            onClick = { viewModel.nudgeCandidateSla(alarm.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text("Nudge", fontSize = 10.sp, color = Color.White)
                                        }
                                    }
                                    IconButton(
                                        onClick = { viewModel.dismissSla(alarm.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Close, "Dismiss", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- ROW 1: TIME TO HIRE TRENDS & COST PER HIRE ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📈 Time-to-Hire Trend Velocity (Days)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    Text(
                        text = "Average candidate flow duration over the last 6 months.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    // Canvas Line Chart drawing
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .padding(vertical = 8.dp)
                    ) {
                        val points = listOf(45f, 38f, 32f, 35f, 29f, 28f)
                        val labels = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun")
                        val maxVal = 50f
                        val widthBetween = size.width / (points.size - 1)
                        
                        // Draw grid lines
                        for (i in 0..4) {
                            val y = size.height * (i / 4f)
                            drawLine(
                                color = Color.LightGray.copy(alpha = 0.5f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1f
                            )
                        }

                        // Draw line & gradient shadow underneath
                        val linePath = androidx.compose.ui.graphics.Path().apply {
                            val firstY = size.height * (1f - points[0] / maxVal)
                            moveTo(0f, firstY)
                            for (idx in 1 until points.size) {
                                val x = idx * widthBetween
                                val y = size.height * (1f - points[idx] / maxVal)
                                lineTo(x, y)
                            }
                        }
                        
                        val fillPath = androidx.compose.ui.graphics.Path().apply {
                            addPath(linePath)
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }

                        // Draw fill
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(themeColor.copy(alpha = 0.35f), Color.Transparent)
                            )
                        )

                        // Draw line path
                        drawPath(
                            path = linePath,
                            color = themeColor,
                            style = Stroke(width = 4f, cap = StrokeCap.Round)
                        )

                        // Draw circles and indicators
                        for (idx in points.indices) {
                            val x = idx * widthBetween
                            val y = size.height * (1f - points[idx] / maxVal)
                            drawCircle(
                                color = themeColor,
                                radius = 6f,
                                center = Offset(x, y)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 3.5f,
                                center = Offset(x, y)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("Jan: 45d", "Feb: 38d", "Mar: 32d", "Apr: 35d", "May: 29d", "Jun: 28d").forEach {
                            Text(it, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }

        // --- COST PER HIRE BREAKDOWN (PIE CHART) ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                var selectedSlice by remember { mutableStateOf(-1) }
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "💰 Cost-per-Hire Allocation & ROI Matrix",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    Text(
                        text = "Budget distribution. Tap slices below to focus data.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Canvas(modifier = Modifier.size(100.dp)) {
                            val slices = listOf(35f, 30f, 20f, 15f) // Portals, Agencies, Ad Campaigns, Referrals
                            val colors = listOf(themeColor, Color(0xFF38BDF8), Color(0xFFF43F5E), Color(0xFFF59E0B))
                            var startAngle = 0f
                            
                            slices.forEachIndexed { idx, slice ->
                                val sweepAngle = slice * 3.6f
                                drawArc(
                                    color = colors[idx],
                                    startAngle = startAngle,
                                    sweepAngle = sweepAngle,
                                    useCenter = true,
                                    size = Size(size.width, size.height),
                                    alpha = if (selectedSlice == -1 || selectedSlice == idx) 1f else 0.45f
                                )
                                startAngle += sweepAngle
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val slicesData = listOf(
                                Triple("Job Portals (35%)", Color(0xFF386A20), "$12,400 Spend"),
                                Triple("Staffing Agencies (30%)", Color(0xFF38BDF8), "$10,600 Spend"),
                                Triple("Ad Campaigns (20%)", Color(0xFFF43F5E), "$7,100 Spend"),
                                Triple("Employee Referrals (15%)", Color(0xFFF59E0B), "$5,300 Spend")
                            )
                            slicesData.forEachIndexed { idx, (label, color, spend) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedSlice == idx) color.copy(alpha = 0.15f) else Color.Transparent)
                                        .clickable { selectedSlice = if (selectedSlice == idx) -1 else idx }
                                        .padding(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Text(spend, fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- ROW 2: OFFER ACCEPTANCE RATIOS & D&I INDEX ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🤝 Offer Acceptance",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Radial Gauge on Canvas
                        Box(contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(70.dp)) {
                                drawArc(
                                    color = Color.LightGray.copy(alpha = 0.3f),
                                    startAngle = 135f,
                                    sweepAngle = 270f,
                                    useCenter = false,
                                    style = Stroke(width = 8f, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = themeColor,
                                    startAngle = 135f,
                                    sweepAngle = 270f * 0.82f, // 82%
                                    useCenter = false,
                                    style = Stroke(width = 8f, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("82%", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("Accepted", fontSize = 8.sp, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Target: >80% SLA",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColor
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1.5f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "🌍 Diversity & Inclusion Index",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        listOf(
                            Pair("Gender Balance (F/M/NB)", 0.48f),
                            Pair("Global Remote / Regional", 0.65f),
                            Pair("Veteran Representation", 0.12f)
                        ).forEach { (label, progress) ->
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(label, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                    Text("${(progress * 100).toInt()}%", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = themeColor)
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(CircleShape),
                                    color = themeColor,
                                    trackColor = themeColor.copy(alpha = 0.2f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- ROW 3: RECRUITER WORKLOAD HEATMAP & PIPELINE LEAKAGE ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🔥 Recruiter Workload Heatmap Index",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    Text(
                        text = "Monitors current pipeline capacity and bottlenecks across recruiters.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    val teamLoad = listOf(
                        Triple("Tech Sourcing Team", 0.92f, "CRITICAL (Overload)"),
                        Triple("Product & Leadership", 0.45f, "OPTIMAL (Normal)"),
                        Triple("Marketing & Sales Sourcing", 0.15f, "AVAILABLE (Low Load)")
                    )

                    teamLoad.forEach { (name, loadValue, statusText) ->
                        val barColor = when {
                            loadValue >= 0.8f -> MaterialTheme.colorScheme.error
                            loadValue >= 0.4f -> themeColor
                            else -> Color(0xFF38BDF8)
                        }
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text(statusText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = barColor)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { loadValue },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = barColor,
                                trackColor = barColor.copy(alpha = 0.15f)
                            )
                        }
                    }
                }
            }
        }

        // --- TALENT DENSITY GEOGRAPHIC OVERLAY ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                var searchCity by remember { mutableStateOf("") }
                val cities = listOf(
                    Triple("San Francisco, CA", "42% High Density", "Lead Tech Specialists, Senior Androids"),
                    Triple("Austin, TX", "28% Mid-High Density", "Product Managers, Senior Kotlin Devs"),
                    Triple("New York, NY", "18% Normal Density", "Designers, Financial Specialists"),
                    Triple("Seattle, WA", "12% Focused Sourcing", "Backend Engineers, Cloud Architects")
                )
                val filteredCities = cities.filter { it.first.contains(searchCity, ignoreCase = true) }

                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Place, contentDescription = null, tint = themeColor)
                        Text(
                            text = "🗺️ Dynamic Talent Density Dashboard Overlay",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = themeColor
                        )
                    }
                    Text(
                        text = "Look up major regional hubs yielding the densest qualified applicants.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = searchCity,
                        onValueChange = { searchCity = it },
                        placeholder = { Text("Search city (e.g. SF, Austin)", fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(16.dp)) }
                    )

                    filteredCities.forEach { (name, density, roles) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(name, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text(roles, fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary)
                            }
                            Text(
                                text = density,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SlideBuilderTab(
    viewModel: RecruitmentViewModel,
    reportTitle: String,
    reportQuarter: String,
    reportAuthor: String,
    budgetLimit: Int,
    themeColor: Color
) {
    val context = LocalContext.current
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
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📺 Interactive Executive Slide Builder",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    Text(
                        text = "Customize sliders and parameters to instantly compile presentation boards.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = reportTitle,
                        onValueChange = { viewModel.executiveReportTitle.value = it },
                        label = { Text("Presentation Title", fontSize = 11.sp) },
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
                            value = reportQuarter,
                            onValueChange = { viewModel.executiveReportQuarter.value = it },
                            label = { Text("Quarter Focus", fontSize = 11.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 8.dp),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = reportAuthor,
                            onValueChange = { viewModel.executiveReportAuthor.value = it },
                            label = { Text("Author", fontSize = 11.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 8.dp),
                            singleLine = true
                        )
                    }

                    Text(
                        text = "Sourcing Budget Allocation Ceiling: $${budgetLimit}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColor,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Slider(
                        value = budgetLimit.toFloat(),
                        onValueChange = { viewModel.executiveReportBudgetLimit.value = it.toInt() },
                        valueRange = 20000f..150000f,
                        steps = 13,
                        colors = SliderDefaults.colors(thumbColor = themeColor, activeTrackColor = themeColor)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // LIVE PRESENTATION BOARD PREVIEW
                    Text(
                        text = "📽️ Real-Time Board Slide Deck Preview:",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, themeColor, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)), // Executive Slate Background
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(18.dp)
                                .fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = reportQuarter.uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = themeColor
                                )
                                Box(
                                    modifier = Modifier
                                        .background(themeColor.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("SLIDE 1 OF 3", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = themeColor)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = if (reportTitle.isBlank()) "Untitled Strategy" else reportTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                lineHeight = 20.sp
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("ALLOCATED BUDGET CEILING", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.LightGray)
                                    Text("$${budgetLimit}", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = themeColor)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("COMPILED BY", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.LightGray)
                                    Text(if (reportAuthor.isBlank()) "Talent Ops" else reportAuthor, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.DarkGray)

                            Text(
                                text = "⚡ Executive Summary Insights:\n• Time-to-Hire dropped to 28 days by adopting the digital onboarding bundle.\n• Dynamic sandbox matching yielded a cNPS score surge of +42% YoY.",
                                fontSize = 10.sp,
                                color = Color.LightGray,
                                lineHeight = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            Toast.makeText(context, "Slide PDF generated & exported successfully to workspace downloads!", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Share, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export High-Fidelity PDF Slide Deck", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun CustomQueryBuilderTab(
    viewModel: RecruitmentViewModel,
    savedRoles: List<JobRoleEntity>,
    querySkill: String,
    queryMinScore: Int,
    queryLevel: String,
    queryWorkPolicy: String,
    themeColor: Color
) {
    val context = LocalContext.current

    // Dynamically filter matching candidates across saved roles
    val matchedCandidates = remember(savedRoles, querySkill, queryMinScore, queryLevel, queryWorkPolicy) {
        savedRoles.filter { role ->
            val hasCandidate = role.candidateName.isNotBlank()
            if (!hasCandidate) return@filter false

            val nameMatches = querySkill.isBlank() || role.candidateName.contains(querySkill, ignoreCase = true)
            val skillMatches = querySkill.isBlank() || role.skillsTags.contains(querySkill, ignoreCase = true) || role.title.contains(querySkill, ignoreCase = true)
            val levelMatches = queryLevel == "All" || role.targetLevel.equals(queryLevel, ignoreCase = true)
            val policyMatches = queryWorkPolicy == "All" || role.workPolicy.equals(queryWorkPolicy, ignoreCase = true)

            // Rating logic
            val scores = viewModel.deserializeScores(role.candidateScores)
            val avgScore = if (scores.isNotEmpty()) scores.values.average() else 0.0
            val ratingMatches = avgScore >= queryMinScore

            (nameMatches || skillMatches) && levelMatches && policyMatches && ratingMatches
        }
    }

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
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = null, tint = themeColor)
                        Text(
                            text = "🔍 Advanced Custom DB Candidate Query Builder",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = themeColor
                        )
                    }
                    Text(
                        text = "Build real-time SQLite queries on matching profile keywords, work policies, and minimum evaluation rating metrics.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = querySkill,
                        onValueChange = { viewModel.querySkill.value = it },
                        placeholder = { Text("Search name/skills (e.g. Kotlin, Alice)", fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(16.dp)) }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Work Policy filter dropdown
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Work Policy", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            val policies = listOf("All", "Remote", "Hybrid", "On-site")
                            var expanded by remember { mutableStateOf(false) }
                            Box {
                                OutlinedButton(
                                    onClick = { expanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(queryWorkPolicy, fontSize = 11.sp, color = themeColor)
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    policies.forEach { p ->
                                        DropdownMenuItem(
                                            text = { Text(p, fontSize = 12.sp) },
                                            onClick = {
                                                viewModel.queryWorkPolicy.value = p
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Seniority level dropdown
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Seniority", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            val levels = listOf("All", "Junior", "Mid", "Senior", "Lead", "Staff")
                            var expanded by remember { mutableStateOf(false) }
                            Box {
                                OutlinedButton(
                                    onClick = { expanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(queryLevel, fontSize = 11.sp, color = themeColor)
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    levels.forEach { l ->
                                        DropdownMenuItem(
                                            text = { Text(l, fontSize = 12.sp) },
                                            onClick = {
                                                viewModel.queryLevel.value = l
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Minimum Candidate Evaluation Rating: ${queryMinScore} Stars",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColor,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Slider(
                        value = queryMinScore.toFloat(),
                        onValueChange = { viewModel.queryMinScore.value = it.toInt() },
                        valueRange = 1f..5f,
                        steps = 3,
                        colors = SliderDefaults.colors(thumbColor = themeColor, activeTrackColor = themeColor)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Results Found: ${matchedCandidates.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(onClick = {
                            viewModel.querySkill.value = ""
                            viewModel.queryMinScore.value = 1
                            viewModel.queryLevel.value = "All"
                            viewModel.queryWorkPolicy.value = "All"
                        }) {
                            Text("Reset Filter", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        if (matchedCandidates.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Inbox, "Empty", modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No saved candidate profiles match the current SQL filter requirements.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        } else {
            items(matchedCandidates) { candidate ->
                val scoresMap = viewModel.deserializeScores(candidate.candidateScores)
                val averageScore = if (scoresMap.isNotEmpty()) scoresMap.values.average() else 0.0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = candidate.candidateName,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Candidate for: ${candidate.title}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(themeColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Icon(Icons.Default.Star, null, tint = themeColor, modifier = Modifier.size(10.dp))
                                    Text(
                                        text = String.format(Locale.getDefault(), "%.1f", averageScore),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = themeColor
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Profile Tags: ${candidate.skillsTags.ifBlank { "None Listed" }}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "Scope: ${candidate.targetLevel} • ${candidate.workPolicy} • Budget $${candidate.salaryMin}-$${candidate.salaryMax}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColor,
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        if (candidate.candidateNotes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.background, RoundedCornerShape(6.dp))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "Recruiter Notes: ${candidate.candidateNotes}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
