package com.example.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FirebaseService
import com.example.data.UserEntity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: RecruitmentViewModel,
    avatarColors: List<Color>,
    usersList: List<UserEntity>
) {
    val context = LocalContext.current
    val firebaseStatus by viewModel.firebaseStatus.collectAsState()
    val isFirebaseActive = firebaseStatus == "Active"

    // Form states
    var isSignUpMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var roleTitle by remember { mutableStateOf("Talent Acquisition Lead") }
    var selectedColorIndex by remember { mutableStateOf(0) }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val personaOptions = listOf(
        "Talent Acquisition Lead",
        "Engineering Manager",
        "Startup Founder",
        "HR Generalist",
        "Executive Recruiter"
    )
    var personaDropdownExpanded by remember { mutableStateOf(false) }

    // Google Sign-In Setup
    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken("315486790691-exampleclientid.apps.googleusercontent.com") // Placeholder, overrides gracefully on configuration
            .build()
    }
    val googleSignInClient = remember { GoogleSignIn.getClient(context, gso) }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isLoading = true
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken != null) {
                viewModel.signInWithGoogle(idToken) { success, error ->
                    isLoading = false
                    if (success) {
                        Toast.makeText(context, "Welcome, ${account.displayName}!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Google Authentication failed: $error", Toast.LENGTH_LONG).show()
                    }
                }
            } else {
                // ID Token is null (might happen in offline/development emulators)
                viewModel.simulateGoogleSignIn { success, msg ->
                    isLoading = false
                    Toast.makeText(context, msg ?: "Logged in successfully", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: ApiException) {
            // Failed to login with Google APIs (common in browser container environment)
            // Fallback cleanly to simulator mode as required by the non-blocking UX guideline
            viewModel.simulateGoogleSignIn { success, msg ->
                isLoading = false
                Toast.makeText(context, "SSO Emulator Mode: Signed in as Demo Google User.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Branded Logo Header
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Work,
                        contentDescription = "App Logo",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = "Recruitment Sandbox",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Build optimized job specs, custom interview guides, and onboarding roadmaps backed by multi-user isolation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                // Main Authentication Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Title / Form Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isSignUpMode) "Create Account" else "Sign In",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            TextButton(
                                onClick = { isSignUpMode = !isSignUpMode }
                            ) {
                                Text(
                                    text = if (isSignUpMode) "Have an account? Sign In" else "New user? Sign Up",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Input fields
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            placeholder = { Text("recruiter@company.com") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_email_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = if (passwordVisible) "Hide password" else "Show password"
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input")
                        )

                        // Registration Specific Fields
                        AnimatedVisibility(
                            visible = isSignUpMode,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Your Full Name") },
                                    placeholder = { Text("e.g. Sarah Jenkins") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_name_input")
                                )

                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = roleTitle,
                                        onValueChange = {},
                                        label = { Text("Recruitment Role") },
                                        readOnly = true,
                                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                                        trailingIcon = {
                                            IconButton(onClick = { personaDropdownExpanded = true }) {
                                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { personaDropdownExpanded = true }
                                            .testTag("auth_role_input")
                                    )
                                    DropdownMenu(
                                        expanded = personaDropdownExpanded,
                                        onDismissRequest = { personaDropdownExpanded = false }
                                    ) {
                                        personaOptions.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(option) },
                                                onClick = {
                                                    roleTitle = option
                                                    personaDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "Choose Theme Accent Color",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    avatarColors.forEachIndexed { index, color ->
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                                .border(
                                                    width = if (selectedColorIndex == index) 3.dp else 0.dp,
                                                    color = if (selectedColorIndex == index) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    shape = CircleShape
                                                )
                                                .clickable { selectedColorIndex = index }
                                        )
                                    }
                                }
                            }
                        }

                        // Submit Button
                        Button(
                            onClick = {
                                if (email.isBlank() || password.isBlank()) {
                                    Toast.makeText(context, "Please enter email and password", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                isLoading = true
                                if (isSignUpMode) {
                                    val displayName = name.ifBlank { email.substringBefore("@") }
                                    viewModel.signUpWithEmail(
                                        email = email,
                                        password = password,
                                        username = displayName,
                                        roleTitle = roleTitle,
                                        avatarColor = selectedColorIndex
                                    ) { success, error ->
                                        isLoading = false
                                        if (success) {
                                            Toast.makeText(context, "Profile registered successfully!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Signup failed: $error", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                } else {
                                    viewModel.signInWithEmail(email, password) { success, error ->
                                        isLoading = false
                                        if (success) {
                                            Toast.makeText(context, "Logged in successfully!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Sign in failed: $error", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            },
                            enabled = !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("auth_submit_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(if (isSignUpMode) "Register & Open Sandbox" else "Sign In to Sandbox")
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 4.dp))

                        // Google SSO Button
                        Button(
                            onClick = {
                                try {
                                    googleSignInLauncher.launch(googleSignInClient.signInIntent)
                                } catch (e: Exception) {
                                    isLoading = true
                                    viewModel.simulateGoogleSignIn { success, msg ->
                                        isLoading = false
                                        Toast.makeText(context, "SSO Simulator Active: $msg", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF2F2F2),
                                contentColor = Color(0xFF1F1F1F)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .border(1.dp, Color(0xFFCCCCCC), RoundedCornerShape(24.dp))
                                .testTag("google_sso_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "Google Logo",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Continue with Google",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }

                // Switch workspace list
                if (usersList.isNotEmpty()) {
                    Text(
                        text = "Or quickly switch to a local active workspace:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Medium
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 140.dp)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(usersList) { user ->
                                val userColor = avatarColors.getOrElse(user.avatarColor) { MaterialTheme.colorScheme.primary }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { viewModel.signInUser(user) }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(userColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = user.avatarName,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = user.username,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${user.roleTitle} ${if (!user.email.isNullOrBlank()) "(${user.email})" else ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Configuration Guidance Banner / Custom Project Settings
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isFirebaseActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isFirebaseActive) Icons.Default.CloudQueue else Icons.Default.CloudOff,
                                contentDescription = "Cloud status",
                                tint = if (isFirebaseActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Firebase Sync Status: $firebaseStatus",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFirebaseActive) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = if (isFirebaseActive) {
                                        "Connected! Your profiles, job roles, and chat history automatically sync across sessions."
                                    } else {
                                        "Running offline locally. Configure custom Firebase credentials or set up '.env' / 'google-services.json' to exit Sandbox Mode."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Expandable Custom Configuration Panel
                        var showConfigForm by remember { mutableStateOf(false) }

                        if (isFirebaseActive) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    viewModel.disconnectFirebase(context)
                                    Toast.makeText(context, "Switched to Local Sandbox Mode", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().height(36.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Default.CloudOff, contentDescription = "Disconnect", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Disconnect Cloud Sync", fontSize = 12.sp)
                            }
                        } else {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(8.dp))

                            if (!showConfigForm) {
                                OutlinedButton(
                                    onClick = { showConfigForm = true },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().height(36.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Icon(Icons.Default.Settings, contentDescription = "Configure", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Configure Custom Firebase Project", fontSize = 12.sp)
                                }
                            } else {
                                var customApiKey by remember { mutableStateOf("") }
                                var customAppId by remember { mutableStateOf("") }
                                var customProjectId by remember { mutableStateOf("") }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Enter Firebase Credentials:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    OutlinedTextField(
                                        value = customApiKey,
                                        onValueChange = { customApiKey = it },
                                        label = { Text("API Key") },
                                        placeholder = { Text("AIzaSy...") },
                                        singleLine = true,
                                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp),
                                        modifier = Modifier.fillMaxWidth().testTag("firebase_api_key_input")
                                    )

                                    OutlinedTextField(
                                        value = customAppId,
                                        onValueChange = { customAppId = it },
                                        label = { Text("Application ID") },
                                        placeholder = { Text("1:123456789:android:abcdef...") },
                                        singleLine = true,
                                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp),
                                        modifier = Modifier.fillMaxWidth().testTag("firebase_app_id_input")
                                    )

                                    OutlinedTextField(
                                        value = customProjectId,
                                        onValueChange = { customProjectId = it },
                                        label = { Text("Project ID") },
                                        placeholder = { Text("my-recruitment-app") },
                                        singleLine = true,
                                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp),
                                        modifier = Modifier.fillMaxWidth().testTag("firebase_project_id_input")
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedButton(
                                            onClick = { showConfigForm = false },
                                            modifier = Modifier.weight(1f).height(36.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text("Cancel", fontSize = 12.sp)
                                        }

                                        Button(
                                            onClick = {
                                                if (customApiKey.isBlank() || customAppId.isBlank() || customProjectId.isBlank()) {
                                                    Toast.makeText(context, "Please fill in all Firebase fields!", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    val success = viewModel.configureFirebaseDynamically(
                                                        context, customApiKey.trim(), customAppId.trim(), customProjectId.trim()
                                                    )
                                                    if (success) {
                                                        Toast.makeText(context, "Firebase connected and active!", Toast.LENGTH_SHORT).show()
                                                        showConfigForm = false
                                                    } else {
                                                        Toast.makeText(context, "Initialization failed! Verify inputs.", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            },
                                            modifier = Modifier.weight(1.5f).height(36.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Icon(Icons.Default.CloudQueue, contentDescription = "Connect", modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Apply & Sync", fontSize = 12.sp)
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
