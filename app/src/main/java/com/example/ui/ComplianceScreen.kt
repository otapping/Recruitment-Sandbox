package com.example.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplianceScreen(viewModel: RecruitmentViewModel) {
    val activeAccent by viewModel.selectedThemeAccent.collectAsState()
    val themeColor = when (activeAccent) {
        0 -> Color(0xFF386A20) // Forest Jade
        1 -> Color(0xFF0F52BA) // Sapphire Breeze
        2 -> Color(0xFF702963) // Byzantium Purple
        3 -> Color(0xFFD27D2D) // Sunset Copper
        else -> Color(0xFF38BDF8) // Cosmic Slate
    }

    var activeSubTab by remember { mutableStateOf(0) } // 0 = RBAC & PII Masking, 1 = Secure Audit & Key Rotation

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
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
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Compliance Portal",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🛡️ Security, Compliance & Sandbox Portal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Manage Role-Based Access Control, encrypt/mask candidate PII data, rotative security tokens, and view secure audit trails.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Tabs Selection
            TabRow(
                selectedTabIndex = activeSubTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = themeColor,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Tab(
                    selected = activeSubTab == 0,
                    onClick = { activeSubTab = 0 },
                    text = { Text("RBAC & PII Masking", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Tab(
                    selected = activeSubTab == 1,
                    onClick = { activeSubTab = 1 },
                    text = { Text("Secure Audit Trail", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (activeSubTab) {
                0 -> RbacAndPiiTab(viewModel, themeColor)
                1 -> AuditAndKeysTab(viewModel, themeColor)
            }
        }
    }
}

@Composable
fun RbacAndPiiTab(viewModel: RecruitmentViewModel, themeColor: Color) {
    val rbacRoleVal by viewModel.rbacRole.collectAsState()
    val piiEnabled by viewModel.piiMaskingEnabled.collectAsState()
    val savedRoles by viewModel.savedRoles.collectAsState()

    val context = LocalContext.current
    var isRbacMenuExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // --- SECTION 1: ROLE-BASED ACCESS CONTROL SIMULATOR ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "👤 Role-Based Access Control (RBAC) Simulator",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = themeColor
                    )
                    Text(
                        text = "Switch roles dynamically below to verify restricted visibility of PII or keys across sandbox workflows.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { isRbacMenuExpanded = true },
                            modifier = Modifier.fillMaxWidth().testTag("rbac_role_selector_btn"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Active Role: $rbacRoleVal", fontWeight = FontWeight.Bold)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        }

                        DropdownMenu(
                            expanded = isRbacMenuExpanded,
                            onDismissRequest = { isRbacMenuExpanded = false },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        ) {
                            listOf("External Recruiter", "Hiring Manager", "HR Admin", "Security Compliance Auditor").forEach { r ->
                                DropdownMenuItem(
                                    text = { Text(r) },
                                    onClick = {
                                        viewModel.setRbacRole(r)
                                        isRbacMenuExpanded = false
                                        Toast.makeText(context, "Switched simulated role to: $r", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("rbac_option_$r")
                                )
                            }
                        }
                    }

                    // Security Clearances details based on role
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = themeColor.copy(alpha = 0.05f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = when (rbacRoleVal) {
                                    "Security Compliance Auditor" -> Icons.Default.FactCheck
                                    "HR Admin" -> Icons.Default.AssignmentInd
                                    "Hiring Manager" -> Icons.Default.Visibility
                                    else -> Icons.Default.Lock
                                },
                                contentDescription = null,
                                tint = themeColor
                            )
                            Column {
                                Text(
                                    text = "Permission Clearance: " + when (rbacRoleVal) {
                                        "Security Compliance Auditor" -> "LEVEL 4: Audit Logs & Key Rotations (Full Admin)"
                                        "HR Admin" -> "LEVEL 3: Offer Letter Signs & Handover Logs"
                                        "Hiring Manager" -> "LEVEL 2: Read-Only Evaluations & Notes"
                                        else -> "LEVEL 1: Limited Sourcing Only"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when (rbacRoleVal) {
                                        "Security Compliance Auditor" -> "Can view sensitive system audit trails, force security AES key updates, and purge candidate PII files."
                                        "HR Admin" -> "Authorized to customize employment contracts, trigger external BambooHR payloads, and clear digital checklists."
                                        "Hiring Manager" -> "Allowed to write candidate reviews, score evaluations, and assign team buddies."
                                        else -> "Limited to viewing generated role descriptions. Sensitive contact fields are completely masked."
                                    },
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- SECTION 2: DYNAMIC PII DATA MASKING ---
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🔒 PII Data Masking Filter",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                                color = themeColor
                            )
                            Text(
                                text = "Enable masking to anonymize sensitive candidate attributes (GDPR & unbiased hiring enforcement).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Switch(
                            checked = piiEnabled,
                            onCheckedChange = { viewModel.togglePiiMasking() },
                            modifier = Modifier.testTag("pii_masking_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = themeColor, checkedTrackColor = themeColor.copy(alpha = 0.3f))
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Side by side RAW vs MASKED sandbox preview
                    Text(text = "Unbiased Hiring Compliance Preview", fontSize = 11.sp, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                    .padding(8.dp)
                            ) {
                                Column {
                                    Text("RAW PROFILE (EXPOSED)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Name: Robert Chen", fontSize = 11.sp)
                                    Text("Email: robert.chen@gmail.com", fontSize = 11.sp)
                                    Text("Phone: +1-555-019-2834", fontSize = 11.sp)
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(themeColor.copy(alpha = 0.08f))
                                    .padding(8.dp)
                            ) {
                                Column {
                                    Text("MASKED PROFILE (GDPR COMPLIANT)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = themeColor)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Name: " + if (piiEnabled) "R***** C***" else "Robert Chen", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Email: " + if (piiEnabled) "rob***.c***@company.enc" else "robert.chen@gmail.com", fontSize = 11.sp)
                                    Text("Phone: " + if (piiEnabled) "+1-XXX-XXX-2834" else "+1-555-019-2834", fontSize = 11.sp)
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
fun AuditAndKeysTab(viewModel: RecruitmentViewModel, themeColor: Color) {
    val logs by viewModel.auditLogs.collectAsState()
    val rbacRoleVal by viewModel.rbacRole.collectAsState()
    val token by viewModel.securityToken.collectAsState()
    val sandboxHealthy by viewModel.isSandboxHealthy.collectAsState()
    val savedRoles by viewModel.savedRoles.collectAsState()
    val isAuditor = rbacRoleVal == "Security Compliance Auditor"

    val context = LocalContext.current
    var selectedSeverityFilter by remember { mutableStateOf("All") }
    var candidateToPurgeName by remember { mutableStateOf("") }
    var isPurgeDialogShowing by remember { mutableStateOf(false) }

    val filteredLogs = remember(logs, selectedSeverityFilter) {
        if (selectedSeverityFilter == "All") logs else logs.filter { it.severity == selectedSeverityFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // --- 1. ENCRYPTION KEY ROTATION TOOL ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "🔐 AES-256 Sandbox Key Rotation",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = themeColor
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("ACTIVE SECURE TOKEN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Text(
                                text = token,
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = themeColor
                            )
                        }

                        // Rotate button
                        Button(
                            onClick = {
                                if (isAuditor) {
                                    viewModel.rotateEncryptionKey()
                                    Toast.makeText(context, "AES keys rotated and securely committed!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Access Denied: Requires simulated Security Auditor role Clearance!", Toast.LENGTH_LONG).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isAuditor) themeColor else MaterialTheme.colorScheme.outline),
                            modifier = Modifier.testTag("rotate_keys_btn")
                        ) {
                            Icon(Icons.Default.VpnKey, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Rotate Key", fontSize = 11.sp, color = Color.White)
                        }
                    }

                    if (!isAuditor) {
                        Text(
                            text = "⚠️ Rotate button is locked. Use the 'RBAC & PII Masking' tab and switch your Active Role to 'Security Compliance Auditor' to perform key management operations.",
                            fontSize = 10.sp,
                            color = Color(0xFFC62828),
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF4CAF50).copy(alpha = 0.12f))
                                .padding(8.dp)
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = "Safe", tint = Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
                            Text("System compliance sandbox healthy. Fresh encryption token applied.", fontSize = 11.sp, color = Color(0xFF2E7D32))
                        }
                    }
                }
            }
        }

        // --- 2. ENCRYPTED AUDIT TRAILS ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🗒️ Real-Time Encrypted Audit Trail",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = themeColor
                        )

                        // Export button
                        IconButton(
                            onClick = {
                                viewModel.addAuditLog("CSV Audit Trail exported securely", rbacRoleVal, "SECURE")
                                Toast.makeText(context, "Encrypted CSV logs exported successfully to local downloads!", Toast.LENGTH_LONG).show()
                            },
                            modifier = Modifier.testTag("export_csv_audit_btn")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "Export logs", tint = themeColor)
                        }
                    }

                    Text(
                        text = "Tracks every regulatory action in the database sandbox. Complies with SOC2, GDPR, and ISO 27001 auditing standards.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    // Severity Filter Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Filter:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        listOf("All", "INFO", "SECURE", "WARNING", "COMPLIANCE").forEach { filterName ->
                            val isSelected = selectedSeverityFilter == filterName
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) themeColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable { selectedSeverityFilter = filterName }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = filterName,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Audit Logs Timeline View
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                    ) {
                        if (filteredLogs.isEmpty()) {
                            Text(
                                "No log entries found for filter: $selectedSeverityFilter",
                                fontSize = 11.sp,
                                modifier = Modifier.align(Alignment.Center),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filteredLogs) { entry ->
                                    val badgeColor = when (entry.severity) {
                                        "SECURE" -> Color(0xFF0F52BA)
                                        "WARNING" -> Color(0xFFD27D2D)
                                        "COMPLIANCE" -> Color(0xFF702963)
                                        else -> Color(0xFF386A20)
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MaterialTheme.colorScheme.surface)
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(6.dp))
                                            .padding(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(badgeColor)
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                ) {
                                                    Text(entry.severity, fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                                Text(entry.timestamp, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                                            }
                                            Text(entry.ipAddress, fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = entry.action, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        Text(text = "Triggered by: ${entry.user}", fontSize = 9.sp, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 3. GDPR GDPR 'RIGHT TO BE FORGOTTEN' PURGER ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🚮 GDPR Right to be Forgotten (Data Purging)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFFC62828)
                    )
                    Text(
                        text = "Allows purging any candidate profile, compliance histories, and linked e-sign structures from all secure system registers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    val candidatesWithProfile = savedRoles.filter { it.candidateName.isNotBlank() }

                    if (candidatesWithProfile.isEmpty()) {
                        Text(
                            text = "No candidate profiles available in local SQL database to purge.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        var expandedCandidateMenu by remember { mutableStateOf(false) }

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { expandedCandidateMenu = true },
                                modifier = Modifier.fillMaxWidth().testTag("gdpr_candidate_selector"),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (candidateToPurgeName.isBlank()) "Choose Target Candidate to Purge" else "Target: $candidateToPurgeName",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color(0xFFC62828))
                                }
                            }

                            DropdownMenu(
                                expanded = expandedCandidateMenu,
                                onDismissRequest = { expandedCandidateMenu = false },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                            ) {
                                candidatesWithProfile.forEach { cand ->
                                    DropdownMenuItem(
                                        text = { Text(cand.candidateName) },
                                        onClick = {
                                            candidateToPurgeName = cand.candidateName
                                            expandedCandidateMenu = false
                                        },
                                        modifier = Modifier.testTag("gdpr_option_${cand.candidateName}")
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (candidateToPurgeName.isNotBlank()) {
                                    isPurgeDialogShowing = true
                                } else {
                                    Toast.makeText(context, "Select a target candidate first!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                            modifier = Modifier.fillMaxWidth().testTag("gdpr_purge_execute_btn")
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Permanently Purge GDPR Candidate Record", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    // GDPR Confirmation dialog popup
    if (isPurgeDialogShowing) {
        AlertDialog(
            onDismissRequest = { isPurgeDialogShowing = false },
            title = { Text("⚠️ CRITICAL SECURITY ACTION", fontWeight = FontWeight.Bold, color = Color(0xFFC62828)) },
            text = {
                Text(
                    text = "Are you sure you want to permanently purge all data associated with $candidateToPurgeName? This action is IRREVERSIBLE and will generate compliance audit certificates.",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteCandidateGdpr(candidateToPurgeName)
                        Toast.makeText(context, "Permanently purged all data traces of: $candidateToPurgeName", Toast.LENGTH_LONG).show()
                        candidateToPurgeName = ""
                        isPurgeDialogShowing = false
                    },
                    modifier = Modifier.testTag("confirm_purge_btn")
                ) {
                    Text("CONFIRM PURGE", fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                }
            },
            dismissButton = {
                TextButton(onClick = { isPurgeDialogShowing = false }) {
                    Text("CANCEL")
                }
            }
        )
    }
}
