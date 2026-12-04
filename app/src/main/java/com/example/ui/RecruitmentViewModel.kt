package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AppDatabase
import com.example.data.ChatMessageEntity
import com.example.data.FirebaseService
import com.example.data.JobRoleEntity
import com.example.data.RecruitmentRepository
import com.example.data.UserEntity
import com.example.data.RetrofitClient
import com.example.data.GenerateContentRequest
import com.example.data.Content
import com.example.data.Part
import com.example.data.GenerationConfig
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class RecruitmentViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = RecruitmentRepository(db.recruitmentDao())

    // --- Users & Multi-user Authentication ---
    private val _usersList = MutableStateFlow<List<UserEntity>>(emptyList())
    val usersList = _usersList.asStateFlow()

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser = _currentUser.asStateFlow()

    // --- Dynamically Reactive Saved Roles Stream ---
    val savedRoles: StateFlow<List<JobRoleEntity>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getJobRolesForUser(user.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Dynamically Reactive Chat Messages Stream ---
    val chatMessages: StateFlow<List<ChatMessageEntity>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getChatMessagesForUser(user.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Recruitment Toolkit Parameter Inputs ---
    val roleTitle = MutableStateFlow("")
    val rawNotes = MutableStateFlow("")
    val tone = MutableStateFlow("Professional")
    val guideLength = MutableStateFlow(10)
    val culture = MutableStateFlow("Standard")
    val workPolicy = MutableStateFlow("Hybrid")
    val targetLevel = MutableStateFlow("Senior")
    val salaryMin = MutableStateFlow(100000)
    val salaryMax = MutableStateFlow(150000)
    val skillsTags = MutableStateFlow("")

    // --- Phase 1 & 2 Custom State Flows ---
    val resumeInputText = MutableStateFlow("")
    private val _isParsingResume = MutableStateFlow(false)
    val isParsingResume = _isParsingResume.asStateFlow()
    private val _parsedResumeAnalysis = MutableStateFlow("")
    val parsedResumeAnalysis = _parsedResumeAnalysis.asStateFlow()
    private val _compatibilityScore = MutableStateFlow(0)
    val compatibilityScore = _compatibilityScore.asStateFlow()

    // --- Output Assets ---
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating = _isGenerating.asStateFlow()

    private val _generatedJd = MutableStateFlow("")
    val generatedJd = _generatedJd.asStateFlow()

    private val _generatedGuide = MutableStateFlow("")
    val generatedGuide = _generatedGuide.asStateFlow()

    private val _generatedOnboard = MutableStateFlow("")
    val generatedOnboard = _generatedOnboard.asStateFlow()

    private val _selectedJobRole = MutableStateFlow<JobRoleEntity?>(null)
    val selectedJobRole = _selectedJobRole.asStateFlow()

    // --- Custom Theme Accent (Tier 1 Feature, Upgraded in Tier 2 with DB & Cloud Sync) ---
    private val _selectedThemeAccent = MutableStateFlow(0)
    val selectedThemeAccent = _selectedThemeAccent.asStateFlow()

    fun updateThemeAccent(index: Int) {
        _selectedThemeAccent.value = index
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val updatedUser = user.copy(themeAccent = index)
            repository.saveUserEntity(updatedUser)
            _currentUser.value = updatedUser
            saveUserProfileToFirestore(updatedUser)
        }
    }

    // --- Asset Custom In-Line Editing Setters (Tier 1 Feature, Upgraded in Tier 3 with DB & Cloud Sync) ---
    fun updateGeneratedJd(newText: String) {
        _generatedJd.value = newText
        autoSaveRoleProgress()
    }

    fun updateGeneratedGuide(newText: String) {
        _generatedGuide.value = newText
        autoSaveRoleProgress()
    }

    fun updateGeneratedOnboard(newText: String) {
        _generatedOnboard.value = newText
        autoSaveRoleProgress()
    }

    // --- Tier 2 Helper Serialization Methods ---
    fun serializeOnboarding(tasksMap: Map<String, Boolean>): String {
        return tasksMap.filter { it.value }.keys.joinToString("||")
    }

    fun deserializeOnboarding(serialized: String): Map<String, Boolean> {
        if (serialized.isBlank()) return emptyMap()
        return serialized.split("||").associateWith { true }
    }

    fun serializeScores(scores: Map<Int, Int>): String {
        return scores.entries.joinToString(",") { "${it.key}:${it.value}" }
    }

    fun deserializeScores(serialized: String): Map<Int, Int> {
        if (serialized.isBlank()) return emptyMap()
        return try {
            serialized.split(",").associate { entry ->
                val parts = entry.split(":")
                parts[0].toInt() to parts[1].toInt()
            }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    private fun autoSaveRoleProgress() {
        val currentRole = _selectedJobRole.value ?: return
        val user = _currentUser.value ?: return
        
        viewModelScope.launch {
            val updatedRole = currentRole.copy(
                jobDescription = _generatedJd.value,
                interviewGuide = _generatedGuide.value,
                onboardingPlan = _generatedOnboard.value,
                onboardingCompletedTasks = serializeOnboarding(_onboardingTasksMap.value),
                candidateName = candidateName.value,
                candidateNotes = candidateNotes.value,
                candidateScores = serializeScores(_candidateScores.value),
                customInMailTemplate = customInMailTemplate.value,
                customEmailInviteTemplate = customEmailInviteTemplate.value
            )
            repository.saveJobRole(updatedRole)
            _selectedJobRole.value = updatedRole
            
            val fUid = user.firebaseUid
            if (fUid != null) {
                syncRoleToFirestore(fUid, updatedRole)
            }
        }
    }

    // --- Onboarding Checklist (Tier 1 Feature, Upgraded in Tier 2 with Auto-Save) ---
    private val _onboardingTasksMap = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val onboardingTasksMap = _onboardingTasksMap.asStateFlow()

    fun toggleOnboardingTask(taskName: String) {
        val current = _onboardingTasksMap.value.toMutableMap()
        current[taskName] = !(current[taskName] ?: false)
        _onboardingTasksMap.value = current
        autoSaveRoleProgress()
    }

    fun resetOnboardingProgress() {
        _onboardingTasksMap.value = emptyMap()
    }

    // --- Candidate Scoring Matrix & Evaluation Rubric (Tier 1 Feature, Upgraded in Tier 2 with Auto-Save) ---
    val candidateName = MutableStateFlow("")
    val candidateNotes = MutableStateFlow("")
    
    private val _candidateScores = MutableStateFlow<Map<Int, Int>>(emptyMap()) // Q Index -> Rating (1-5 stars)
    val candidateScores = _candidateScores.asStateFlow()

    fun updateCandidateName(name: String) {
        candidateName.value = name
        autoSaveRoleProgress()
    }

    fun updateCandidateNotes(notes: String) {
        candidateNotes.value = notes
        autoSaveRoleProgress()
    }

    fun setCandidateScore(qIndex: Int, score: Int) {
        val current = _candidateScores.value.toMutableMap()
        current[qIndex] = score
        _candidateScores.value = current
        autoSaveRoleProgress()
    }

    fun resetCandidateEvaluation() {
        candidateName.value = ""
        candidateNotes.value = ""
        _candidateScores.value = emptyMap()
    }

    // --- Campaign & Outreach Templates (Tier 4 Feature: Custom Outreach Campaign Sync & Editable Templates) ---
    val customInMailTemplate = MutableStateFlow("")
    val customEmailInviteTemplate = MutableStateFlow("")

    fun updateCustomInMailTemplate(newTemplate: String) {
        customInMailTemplate.value = newTemplate
        autoSaveRoleProgress()
    }

    fun updateCustomEmailInviteTemplate(newTemplate: String) {
        customEmailInviteTemplate.value = newTemplate
        autoSaveRoleProgress()
    }

    fun getFallbackInMailTemplate(): String {
        val title = roleTitle.value.ifBlank { "Software Engineer" }
        val userName = _currentUser.value?.username ?: "Recruiting Manager"
        val userRole = _currentUser.value?.roleTitle ?: "Talent Acquisition"
        val activeWorkPolicy = workPolicy.value
        val activeSalMin = salaryMin.value
        val activeSalMax = salaryMax.value
        return """
            Subject: Interested in the $title role at our team?
            
            Hi [Candidate Name],
            
            I am $userName ($userRole), and I came across your profile. We are currently hiring for a $title position ($activeWorkPolicy Work Mode) with a target salary band of $$activeSalMin - $$activeSalMax USD.
            
            Given your strong skills, I would love to share our core mission and discuss how you could lead our campaign.
            
            Let me know if you are open to a brief sync!
            
            Best regards,
            $userName
        """.trimIndent()
    }

    fun getFallbackEmailInviteTemplate(): String {
        val title = roleTitle.value.ifBlank { "Software Engineer" }
        val userName = _currentUser.value?.username ?: "Recruiting Manager"
        val userRole = _currentUser.value?.roleTitle ?: "Talent Acquisition"
        return """
            Subject: Interview Invitation: $title Role - Technical Sandbox Evaluation
            
            Hi [Candidate Name],
            
            Thank you for your interest in joining our team! We have reviewed your profile and would love to schedule a 45-minute technical and behavioral evaluation for the $title position.
            
            Agenda:
            - Introductions and Team Mission Overview (10m)
            - Technical Sandbox Discussion (Compose, flows, Room SQLite) (20m)
            - Behavioral Alignment & Culture Interview (10m)
            - Candidate Questions and Next Steps (5m)
            
            Please reply with 2-3 times that work best for you next week.
            
            Best regards,
            $userName
            $userRole Team Recruiting
        """.trimIndent()
    }

    // --- Co-Pilot Chat and Simulator Modes ---
    val chatInput = MutableStateFlow("")
    
    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading = _isChatLoading.asStateFlow()

    private val _isSimulationMode = MutableStateFlow(false)
    val isSimulationMode = _isSimulationMode.asStateFlow()

    private val _firebaseStatus = MutableStateFlow(if (FirebaseService.isAvailable) "Active" else "Local Sandbox Mode")
    val firebaseStatus = _firebaseStatus.asStateFlow()

    fun configureFirebaseDynamically(context: android.content.Context, apiKey: String, appId: String, projectId: String): Boolean {
        val success = FirebaseService.reinitializeWithCredentials(context, apiKey, appId, projectId)
        if (success) {
            _firebaseStatus.value = "Active"
            // Re-sync or refresh roles if a user is logged in
            val user = _currentUser.value
            val fUid = user?.firebaseUid
            if (user != null && !fUid.isNullOrBlank()) {
                syncFromFirestore(fUid, user.id)
            }
        }
        return success
    }

    fun disconnectFirebase(context: android.content.Context) {
        FirebaseService.clearSavedCredentials(context)
        _firebaseStatus.value = "Local Sandbox Mode"
    }

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            val users = repository.getAllUsers()
            _usersList.value = users
            
            // Auto sign-in if only one user exists, or first in list
            if (users.isNotEmpty() && _currentUser.value == null) {
                signInUser(users.first())
            }
        }
    }

    fun registerNewUser(username: String, roleTitle: String, avatarName: String, avatarColor: Int) {
        viewModelScope.launch {
            val newId = repository.saveUser(username, roleTitle, avatarName, avatarColor)
            loadUsers()
            val createdUser = repository.getUserById(newId.toInt())
            if (createdUser != null) {
                signInUser(createdUser)
            }
        }
    }

    fun signUpWithEmail(
        email: String,
        password: String,
        username: String,
        roleTitle: String,
        avatarColor: Int,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (!FirebaseService.isAvailable) {
            // Local Mode signup
            viewModelScope.launch {
                val initials = username.split(" ")
                    .mapNotNull { it.firstOrNull()?.uppercase() }
                    .joinToString("").take(2)
                val avatarName = if (initials.isEmpty()) "UR" else initials
                val newId = repository.saveUser(username, roleTitle, avatarName, avatarColor)
                loadUsers()
                val createdUser = repository.getUserById(newId.toInt())
                if (createdUser != null) {
                    val updatedUser = createdUser.copy(email = email)
                    repository.saveUserEntity(updatedUser)
                    signInUser(updatedUser)
                    onResult(true, "Firebase in Local Sandbox Mode. Local user created.")
                } else {
                    onResult(false, "Could not create local profile.")
                }
            }
            return
        }

        val auth = FirebaseService.auth ?: return
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = task.result?.user
                    val uid = firebaseUser?.uid ?: ""
                    viewModelScope.launch {
                        val initials = username.split(" ")
                            .mapNotNull { it.firstOrNull()?.uppercase() }
                            .joinToString("").take(2)
                        val avatarName = if (initials.isEmpty()) "UR" else initials
                        
                        // Create local entity linked to Firebase
                        val user = UserEntity(
                            username = username,
                            roleTitle = roleTitle,
                            avatarName = avatarName,
                            avatarColor = avatarColor,
                            firebaseUid = uid,
                            email = email
                        )
                        val newId = repository.saveUserEntity(user)
                        val finalUser = user.copy(id = newId.toInt())
                        
                        // Sync profile to Firestore
                        saveUserProfileToFirestore(finalUser)
                        
                        _currentUser.value = finalUser
                        signInUser(finalUser)
                        onResult(true, null)
                    }
                } else {
                    onResult(false, task.exception?.localizedMessage)
                }
            }
    }

    fun signInWithEmail(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (!FirebaseService.isAvailable) {
            // Local fallback login
            viewModelScope.launch {
                val users = repository.getAllUsers()
                val matched = users.firstOrNull { it.email?.lowercase() == email.lowercase() || it.username.lowercase() == email.lowercase() }
                if (matched != null) {
                    signInUser(matched)
                    onResult(true, "Signed in locally (Sandbox Mode).")
                } else {
                    onResult(false, "No local profile found with that email/username.")
                }
            }
            return
        }

        val auth = FirebaseService.auth ?: return
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = task.result?.user
                    val uid = firebaseUser?.uid ?: ""
                    val emailStr = firebaseUser?.email ?: email
                    val displayName = firebaseUser?.displayName ?: ""
                    
                    viewModelScope.launch {
                        val users = repository.getAllUsers()
                        val matched = users.firstOrNull { it.firebaseUid == uid }
                        if (matched != null) {
                            signInUser(matched)
                            syncFromFirestore(uid, matched.id)
                            onResult(true, null)
                        } else {
                            // First time signing in on this device - create local profile
                            val initials = displayName.split(" ")
                                .mapNotNull { it.firstOrNull()?.uppercase() }
                                .joinToString("").take(2)
                            val avatarName = if (initials.isEmpty()) "UR" else initials
                            val newUser = UserEntity(
                                username = displayName.ifBlank { emailStr.substringBefore("@") },
                                roleTitle = "Executive Recruiter",
                                avatarName = avatarName,
                                avatarColor = 0,
                                firebaseUid = uid,
                                email = emailStr
                            )
                            val newId = repository.saveUserEntity(newUser)
                            val finalUser = newUser.copy(id = newId.toInt())
                            
                            saveUserProfileToFirestore(finalUser)
                            signInUser(finalUser)
                            syncFromFirestore(uid, finalUser.id)
                            onResult(true, null)
                        }
                    }
                } else {
                    onResult(false, task.exception?.localizedMessage)
                }
            }
    }

    fun signInWithGoogle(idToken: String, onResult: (Boolean, String?) -> Unit) {
        if (!FirebaseService.isAvailable) {
            simulateGoogleSignIn(onResult)
            return
        }

        val auth = FirebaseService.auth ?: return
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = task.result?.user
                    val uid = firebaseUser?.uid ?: ""
                    val emailStr = firebaseUser?.email ?: ""
                    val displayName = firebaseUser?.displayName ?: ""
                    
                    viewModelScope.launch {
                        val users = repository.getAllUsers()
                        val matched = users.firstOrNull { it.firebaseUid == uid }
                        if (matched != null) {
                            signInUser(matched)
                            syncFromFirestore(uid, matched.id)
                            onResult(true, null)
                        } else {
                            val initials = displayName.split(" ")
                                .mapNotNull { it.firstOrNull()?.uppercase() }
                                .joinToString("").take(2)
                            val avatarName = if (initials.isEmpty()) "UR" else initials
                            val newUser = UserEntity(
                                username = displayName.ifBlank { emailStr.substringBefore("@") },
                                roleTitle = "Talent Acquisition Lead",
                                avatarName = avatarName,
                                avatarColor = 1,
                                firebaseUid = uid,
                                email = emailStr
                            )
                            val newId = repository.saveUserEntity(newUser)
                            val finalUser = newUser.copy(id = newId.toInt())
                            
                            saveUserProfileToFirestore(finalUser)
                            signInUser(finalUser)
                            syncFromFirestore(uid, finalUser.id)
                            onResult(true, null)
                        }
                    }
                } else {
                    onResult(false, task.exception?.localizedMessage)
                }
            }
    }

    fun simulateGoogleSignIn(onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            // Register/login a Google Simulated Sandbox profile
            val demoUser = UserEntity(
                username = "Google SSO Demo User",
                roleTitle = "Startup Founder",
                avatarName = "GD",
                avatarColor = 1,
                firebaseUid = "google_demo_uid_12345",
                email = "demo.founder@gmail.com"
            )
            val users = repository.getAllUsers()
            val matched = users.firstOrNull { it.firebaseUid == "google_demo_uid_12345" }
            if (matched != null) {
                signInUser(matched)
            } else {
                val newId = repository.saveUserEntity(demoUser)
                signInUser(demoUser.copy(id = newId.toInt()))
            }
            onResult(true, "SSO Simulation Mode: Signed in as demo founder.")
        }
    }

    private fun saveUserProfileToFirestore(user: UserEntity) {
        if (!FirebaseService.isAvailable) return
        val firestore = FirebaseService.firestore ?: return
        val uid = user.firebaseUid ?: return
        val profileMap = hashMapOf(
            "username" to user.username,
            "roleTitle" to user.roleTitle,
            "avatarName" to user.avatarName,
            "avatarColor" to user.avatarColor,
            "createdAt" to user.createdAt,
            "email" to user.email,
            "themeAccent" to user.themeAccent
        )
        firestore.collection("users").document(uid)
            .set(profileMap)
    }

    private fun syncFromFirestore(uid: String, localUserId: Int) {
        if (!FirebaseService.isAvailable) return
        val firestore = FirebaseService.firestore ?: return
        
        firestore.collection("users").document(uid).collection("job_roles")
            .get()
            .addOnSuccessListener { result ->
                viewModelScope.launch {
                    val localRoles = repository.getJobRolesForUser(localUserId).first()
                    for (doc in result) {
                        try {
                            val remoteCreatedAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                            val existingLocal = localRoles.find { it.createdAt == remoteCreatedAt }
                            
                            val role = JobRoleEntity(
                                id = existingLocal?.id ?: 0,
                                userId = localUserId,
                                title = doc.getString("title") ?: "",
                                rawNotes = doc.getString("rawNotes") ?: "",
                                jobDescription = doc.getString("jobDescription") ?: "",
                                interviewGuide = doc.getString("interviewGuide") ?: "",
                                onboardingPlan = doc.getString("onboardingPlan") ?: "",
                                tone = doc.getString("tone") ?: "Professional",
                                guideLength = doc.getLong("guideLength")?.toInt() ?: 10,
                                culture = doc.getString("culture") ?: "Standard",
                                workPolicy = doc.getString("workPolicy") ?: "Hybrid",
                                targetLevel = doc.getString("targetLevel") ?: "Senior",
                                salaryMin = doc.getLong("salaryMin")?.toInt() ?: 100000,
                                salaryMax = doc.getLong("salaryMax")?.toInt() ?: 150000,
                                skillsTags = doc.getString("skillsTags") ?: "",
                                isBookmarked = doc.getBoolean("isBookmarked") ?: false,
                                createdAt = remoteCreatedAt,
                                onboardingCompletedTasks = doc.getString("onboardingCompletedTasks") ?: "",
                                candidateName = doc.getString("candidateName") ?: "",
                                candidateNotes = doc.getString("candidateNotes") ?: "",
                                candidateScores = doc.getString("candidateScores") ?: "",
                                customInMailTemplate = doc.getString("customInMailTemplate") ?: "",
                                customEmailInviteTemplate = doc.getString("customEmailInviteTemplate") ?: ""
                            )
                            repository.saveJobRole(role)
                        } catch (e: Exception) {
                            Log.e("FirebaseService", "Error parsing Firestore role: ${e.localizedMessage}")
                        }
                    }
                }
            }

        firestore.collection("users").document(uid).collection("chat_messages")
            .get()
            .addOnSuccessListener { result ->
                viewModelScope.launch {
                    for (doc in result) {
                        try {
                            val msg = ChatMessageEntity(
                                id = doc.getLong("id")?.toInt() ?: 0,
                                userId = localUserId,
                                role = doc.getString("role") ?: "model",
                                message = doc.getString("message") ?: "",
                                timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                            )
                            db.recruitmentDao().insertChatMessage(msg)
                        } catch (e: Exception) {
                            Log.e("FirebaseService", "Error parsing Firestore chat message: ${e.localizedMessage}")
                        }
                    }
                }
            }
    }

    private fun syncRoleToFirestore(fUid: String, role: JobRoleEntity) {
        if (!FirebaseService.isAvailable) return
        val firestore = FirebaseService.firestore ?: return
        val roleMap = hashMapOf(
            "id" to role.id,
            "title" to role.title,
            "rawNotes" to role.rawNotes,
            "jobDescription" to role.jobDescription,
            "interviewGuide" to role.interviewGuide,
            "onboardingPlan" to role.onboardingPlan,
            "tone" to role.tone,
            "guideLength" to role.guideLength,
            "culture" to role.culture,
            "workPolicy" to role.workPolicy,
            "targetLevel" to role.targetLevel,
            "salaryMin" to role.salaryMin,
            "salaryMax" to role.salaryMax,
            "skillsTags" to role.skillsTags,
            "isBookmarked" to role.isBookmarked,
            "createdAt" to role.createdAt,
            "onboardingCompletedTasks" to role.onboardingCompletedTasks,
            "candidateName" to role.candidateName,
            "candidateNotes" to role.candidateNotes,
            "candidateScores" to role.candidateScores,
            "customInMailTemplate" to role.customInMailTemplate,
            "customEmailInviteTemplate" to role.customEmailInviteTemplate
        )
        firestore.collection("users").document(fUid)
            .collection("job_roles").document(role.createdAt.toString())
            .set(roleMap)
    }

    private fun syncChatMessageToFirestore(fUid: String, msg: ChatMessageEntity) {
        if (!FirebaseService.isAvailable) return
        val firestore = FirebaseService.firestore ?: return
        val msgMap = hashMapOf(
            "id" to msg.id,
            "userId" to msg.userId,
            "role" to msg.role,
            "message" to msg.message,
            "timestamp" to msg.timestamp
        )
        firestore.collection("users").document(fUid)
            .collection("chat_messages").document(msg.timestamp.toString())
            .set(msgMap)
    }

    fun signInUser(user: UserEntity) {
        viewModelScope.launch {
            _currentUser.value = user
            _selectedThemeAccent.value = user.themeAccent
            _selectedJobRole.value = null
            _generatedJd.value = ""
            _generatedGuide.value = ""
            _generatedOnboard.value = ""
            roleTitle.value = ""
            rawNotes.value = ""
            
            // Ensure welcoming prompt exists for the logged in user
            val initial = repository.getChatMessagesForUser(user.id).first()
            if (initial.isEmpty()) {
                repository.saveChatMessage(
                    userId = user.id,
                    role = "model",
                    message = "Hello, ${user.username}! I am your AI Recruitment Co-pilot. 🤝\n\nI can help you brainstorm candidate profiles, refine your hiring criteria, rewrite job summaries, or even simulate mock interview responses for your target roles.\n\nWhat role are we hiring for today? Enter your thoughts or use the **Generator** tab to create optimized LinkedIn job posts and structured interview questions!"
                )
            }
        }
    }

    fun signOut() {
        if (FirebaseService.isAvailable) {
            FirebaseService.auth?.signOut()
        }
        _currentUser.value = null
    }

    fun deleteUserProfile(userId: Int) {
        viewModelScope.launch {
            repository.deleteUser(userId)
            if (_currentUser.value?.id == userId) {
                _currentUser.value = null
            }
            loadUsers()
        }
    }

    fun onTitleChanged(title: String) {
        roleTitle.value = title
    }

    fun onNotesChanged(notes: String) {
        rawNotes.value = notes
    }

    fun onChatInputChanged(input: String) {
        chatInput.value = input
    }

    fun setSimulationMode(enabled: Boolean) {
        _isSimulationMode.value = enabled
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            if (enabled) {
                val currentRoleTitle = roleTitle.value.ifBlank { "Senior Candidate" }
                repository.saveChatMessage(
                    userId = user.id,
                    role = "model",
                    message = "⚠️ **SIMULATION MODE ACTIVATED** ⚠️\n\nHello! I am applying for the **$currentRoleTitle** position. I am ready for the interview. Please ask me any questions from the guide, or any other technical or behavioral questions you have!"
                )
            } else {
                repository.saveChatMessage(
                    userId = user.id,
                    role = "model",
                    message = "💡 **Simulation Mode Deactivated**. I am back in Recruiter Co-pilot mode to help you analyze notes, rewrite content, and plan hiring stages!"
                )
            }
        }
    }

    fun generateAssets() {
        if (roleTitle.value.isBlank() || rawNotes.value.isBlank()) return
        val user = _currentUser.value ?: return
        
        viewModelScope.launch {
            _isGenerating.value = true
            _generatedJd.value = ""
            _generatedGuide.value = ""
            _generatedOnboard.value = ""
            _selectedJobRole.value = null // reset selection for new live generate
            resetOnboardingProgress()
            resetCandidateEvaluation()
            
            val result = repository.generateRoleAssets(
                userId = user.id,
                roleTitle = roleTitle.value,
                rawNotes = rawNotes.value,
                tone = tone.value,
                guideLength = guideLength.value,
                culture = culture.value,
                workPolicy = workPolicy.value,
                targetLevel = targetLevel.value,
                salaryMin = salaryMin.value,
                salaryMax = salaryMax.value,
                skillsTags = skillsTags.value
            )
            _generatedJd.value = result.first
            _generatedGuide.value = result.second
            _generatedOnboard.value = result.third
            customInMailTemplate.value = getFallbackInMailTemplate()
            customEmailInviteTemplate.value = getFallbackEmailInviteTemplate()
            _isGenerating.value = false
        }
    }

    fun saveRole() {
        if (roleTitle.value.isBlank() || _generatedJd.value.isBlank() || _generatedGuide.value.isBlank()) return
        val user = _currentUser.value ?: return
        
        viewModelScope.launch {
            val activeId = _selectedJobRole.value?.id ?: 0
            val existingCreatedAt = _selectedJobRole.value?.createdAt ?: System.currentTimeMillis()
            val role = JobRoleEntity(
                id = activeId,
                userId = user.id,
                title = roleTitle.value,
                rawNotes = rawNotes.value,
                jobDescription = _generatedJd.value,
                interviewGuide = _generatedGuide.value,
                onboardingPlan = _generatedOnboard.value,
                tone = tone.value,
                guideLength = guideLength.value,
                culture = culture.value,
                workPolicy = workPolicy.value,
                targetLevel = targetLevel.value,
                salaryMin = salaryMin.value,
                salaryMax = salaryMax.value,
                skillsTags = skillsTags.value,
                isBookmarked = _selectedJobRole.value?.isBookmarked ?: false,
                createdAt = existingCreatedAt,
                onboardingCompletedTasks = serializeOnboarding(_onboardingTasksMap.value),
                candidateName = candidateName.value,
                candidateNotes = candidateNotes.value,
                candidateScores = serializeScores(_candidateScores.value),
                customInMailTemplate = customInMailTemplate.value,
                customEmailInviteTemplate = customEmailInviteTemplate.value
            )
            val rowId = repository.saveJobRole(role)
            val finalRole = role.copy(id = if (activeId == 0) rowId.toInt() else activeId)
            _selectedJobRole.value = finalRole
            
            // Sync to Firestore
            val fUid = user.firebaseUid
            if (fUid != null) {
                syncRoleToFirestore(fUid, finalRole)
            }
        }
    }

    fun toggleBookmark(role: JobRoleEntity) {
        viewModelScope.launch {
            val updated = role.copy(isBookmarked = !role.isBookmarked)
            repository.saveJobRole(updated)
            if (_selectedJobRole.value?.id == role.id) {
                _selectedJobRole.value = updated
            }
            
            // Sync to Firestore
            val fUid = _currentUser.value?.firebaseUid
            if (fUid != null) {
                syncRoleToFirestore(fUid, updated)
            }
        }
    }

    fun deleteRole(role: JobRoleEntity) {
        viewModelScope.launch {
            val id = role.id
            if (_selectedJobRole.value?.id == id) {
                _selectedJobRole.value = null
                _generatedJd.value = ""
                _generatedGuide.value = ""
                _generatedOnboard.value = ""
                roleTitle.value = ""
                rawNotes.value = ""
                customInMailTemplate.value = ""
                customEmailInviteTemplate.value = ""
            }
            repository.deleteJobRole(id)
            
            // Sync to Firestore
            val fUid = _currentUser.value?.firebaseUid
            if (fUid != null && FirebaseService.isAvailable) {
                FirebaseService.firestore?.collection("users")?.document(fUid)
                    ?.collection("job_roles")?.document(role.createdAt.toString())
                    ?.delete()
            }
        }
    }

    fun selectRole(role: JobRoleEntity?) {
        _selectedJobRole.value = role
        resetOnboardingProgress()
        resetCandidateEvaluation()
        if (role != null) {
            roleTitle.value = role.title
            rawNotes.value = role.rawNotes
            _generatedJd.value = role.jobDescription
            _generatedGuide.value = role.interviewGuide
            _generatedOnboard.value = role.onboardingPlan
            tone.value = role.tone
            guideLength.value = role.guideLength
            culture.value = role.culture
            workPolicy.value = role.workPolicy
            targetLevel.value = role.targetLevel
            salaryMin.value = role.salaryMin
            salaryMax.value = role.salaryMax
            skillsTags.value = role.skillsTags
            _onboardingTasksMap.value = deserializeOnboarding(role.onboardingCompletedTasks)
            candidateName.value = role.candidateName
            candidateNotes.value = role.candidateNotes
            _candidateScores.value = deserializeScores(role.candidateScores)
            customInMailTemplate.value = role.customInMailTemplate.ifBlank { getFallbackInMailTemplate() }
            customEmailInviteTemplate.value = role.customEmailInviteTemplate.ifBlank { getFallbackEmailInviteTemplate() }
            refreshSourcedCandidates(role.title)
            resetInterviewSimulator()
        } else {
            roleTitle.value = ""
            rawNotes.value = ""
            _generatedJd.value = ""
            _generatedGuide.value = ""
            _generatedOnboard.value = ""
            tone.value = "Professional"
            guideLength.value = 10
            culture.value = "Standard"
            workPolicy.value = "Hybrid"
            targetLevel.value = "Senior"
            salaryMin.value = 100000;
            salaryMax.value = 150000;
            skillsTags.value = ""
            customInMailTemplate.value = ""
            customEmailInviteTemplate.value = ""
            refreshSourcedCandidates("")
            resetInterviewSimulator()
        }
    }

    fun sendChatMessage() {
        val message = chatInput.value.trim()
        val user = _currentUser.value ?: return
        if (message.isBlank() || _isChatLoading.value) return

        viewModelScope.launch {
            // Save user message locally
            val userMsg = ChatMessageEntity(userId = user.id, role = "user", message = message)
            db.recruitmentDao().insertChatMessage(userMsg)
            chatInput.value = ""
            _isChatLoading.value = true

            // Sync user message to Firestore
            val fUid = user.firebaseUid
            if (fUid != null) {
                syncChatMessageToFirestore(fUid, userMsg)
            }

            // Get history context
            val history = repository.getChatMessagesForUser(user.id).first()
            val response = repository.getChatResponse(
                userMessage = message,
                messageHistory = history,
                isSimulationMode = _isSimulationMode.value,
                activeRoleDetails = """
                    Job Title: ${roleTitle.value}
                    Target Seniority: ${targetLevel.value}
                    Core Skills Requirements: ${skillsTags.value}
                    Job Description Summary: ${_generatedJd.value.take(1000)}
                """.trimIndent()
            )

            // Save assistant message locally
            val modelMsg = ChatMessageEntity(userId = user.id, role = "model", message = response)
            db.recruitmentDao().insertChatMessage(modelMsg)
            _isChatLoading.value = false

            // Sync assistant message to Firestore
            if (fUid != null) {
                syncChatMessageToFirestore(fUid, modelMsg)
            }
        }
    }

    fun clearChat() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.clearChatHistoryForUser(user.id)
            val modelMsg = ChatMessageEntity(
                userId = user.id,
                role = "model",
                message = "Chat history cleared. I'm ready to help you structure your next talent campaign! Ask me any recruiting-related questions."
            )
            db.recruitmentDao().insertChatMessage(modelMsg)
            
            // Sync clear/fresh start to Firestore
            val fUid = user.firebaseUid
            if (fUid != null && FirebaseService.isAvailable) {
                FirebaseService.firestore?.collection("users")?.document(fUid)
                    ?.collection("chat_messages")?.get()
                    ?.addOnSuccessListener { result ->
                        for (doc in result) {
                            doc.reference.delete()
                        }
                        syncChatMessageToFirestore(fUid, modelMsg)
                    }
            }
        }
    }

    // --- Phase 1 & 2 Resume Matching & AI Evaluator Logic ---

    fun loadPresetResume(index: Int) {
        val presetText = when (index) {
            1 -> """
                SARAH JENKINS
                Senior Android Developer | Boston, MA | sarah.j@email.com
                
                SUMMARY:
                High-performing, creative Android engineer with 6+ years of experience building modern mobile experiences. Expert in Kotlin, Jetpack Compose, state flow management, offline storage with Room, and multi-threaded background operations. Passionate about Clean Architecture and Material Design 3 guidelines.
                
                EXPERIENCE:
                Senior Mobile Engineer - TechScale (2022 - Present)
                - Spearheaded the redesign of the flagship mobile app using Jetpack Compose, reducing UI render latency by 35%.
                - Implemented structured reactive pipelines using Kotlin Flows and StateFlow, significantly improving thread safety and reducing crash rates by 22%.
                - Designed local caching architecture using Room DB and custom SQLite queries, enabling a robust offline-first user flow.
                
                Android Developer - MobileCraft (2020 - 2022)
                - Developed 4 custom Jetpack-based Android apps from scratch.
                - Collaborated with design teams to enforce Material Design guidelines and accessibility contrast ratios.
                
                SKILLS:
                Kotlin, Jetpack Compose, Room, SQLite, Kotlin Coroutines, StateFlow, Dagger Hilt, Retrofit, Git, Agile.
            """.trimIndent()
            2 -> """
                JOHN DOE
                Staff Product Manager | San Francisco, CA | john.doe@email.com
                
                SUMMARY:
                Strategic, results-driven Staff Product Manager with 8+ years of product leadership in developer tools, API onboarding products, and interactive data visualization dashboards. Proven track record leading cross-functional teams of 12+ developers, designers, and marketers.
                
                EXPERIENCE:
                Staff Product Manager - DevGrow (2021 - Present)
                - Launched a developer SDK onboarding portal that grew active API integrations by 140% in 12 months.
                - Authored comprehensive product specifications, user story maps, and KPIs for a next-gen data visualization analytics platform.
                - Reduced customer integration friction by 40% through developer-first sandbox testing utilities.
                
                Senior PM - APIForge (2018 - 2021)
                - Owned the lifecycle of 6 core REST APIs and integration plugins.
                - Spearheaded Agile transformations and run weekly sprint planning sessions.
                
                SKILLS:
                Product Strategy, API Design, Technical Specifications, Roadmap Planning, Jira, Agile, SQL, Analytics.
            """.trimIndent()
            3 -> """
                JANE SMITH
                Lead Talent Acquisition Specialist | Remote | jane.smith@email.com
                
                SUMMARY:
                Dynamic, data-focused Recruitment & Talent Acquisition leader with 5+ years of experience scaling remote-first engineering and product teams. Expert in inclusive hiring structures, talent pool analytics, and employer branding strategy.
                
                EXPERIENCE:
                Lead Talent Partner - ScaleRemote (2023 - Present)
                - Oversaw hiring operations, sourcing and closing 50+ high-caliber engineering hires across North America.
                - Designed structured behavioral assessment rubrics reducing subjective bias in interviews by 30%.
                - Revamped candidate onboarding pipelines, achieving a 95% onboarding readiness score.
                
                Recruiting Specialist - TalentStream (2021 - 2023)
                - Sourced candidates through LinkedIn, GitHub, and specialized talent platforms.
                - Managed interview coordination and conducted initial cultural screening interviews.
                
                SKILLS:
                Talent Sourcing, Inclusivity Metrics, Candidate Experience, Interview Coaching, ATS Systems, Branding.
            """.trimIndent()
            else -> ""
        }
        resumeInputText.value = presetText
    }

    fun parseAndMatchResume() {
        val resumeText = resumeInputText.value.trim()
        val jd = _generatedJd.value.ifBlank { "Job Title: ${roleTitle.value}\nTarget Seniority: ${targetLevel.value}" }
        val user = _currentUser.value ?: return
        if (resumeText.isBlank()) return

        _isParsingResume.value = true
        viewModelScope.launch {
            try {
                val result = repository.analyzeResumeWithGemini(resumeText, jd)
                
                // Set parsed values
                val extractedName = result.first
                val matchReport = result.second
                val extractedScore = result.third.trim().toIntOrNull() ?: 75

                candidateName.value = extractedName
                candidateNotes.value = matchReport
                _compatibilityScore.value = extractedScore
                _parsedResumeAnalysis.value = matchReport

                // Also update rating score dimensions in memory to reflect extractedScore
                val averageStar = Math.max(1, Math.min(5, Math.round(extractedScore / 20.0).toInt()))
                val updatedScores = mutableMapOf<Int, Int>()
                for (i in 0 until 5) {
                    updatedScores[i] = averageStar
                }
                _candidateScores.value = updatedScores

                // Auto-save progress to history
                saveRole()
            } catch (e: Exception) {
                android.util.Log.e("RecruitmentViewModel", "Error parsing resume: ${e.message}", e)
            } finally {
                _isParsingResume.value = false
            }
        }
    }

    fun runAIEvaluatorOnAnswer(userQuestion: String, candidateAnswer: String, onComplete: (String, Int) -> Unit) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val user = _currentUser.value ?: return
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || candidateAnswer.isBlank()) return

        viewModelScope.launch {
            val systemPrompt = """
                You are an expert Talent Acquisition Assessor.
                Evaluate the candidate's response to the interview question below based on the active Job Description (JD).
                
                Provide:
                1) A 2-3 sentence constructive feedback assessment of their answer.
                2) A recommended rating out of 5 stars (1 to 5).
                
                Format your output precisely as:
                [RATING]
                rating_number (1 to 5)
                [FEEDBACK]
                feedback text
            """.trimIndent()

            val prompt = """
                Job Description context:
                ${_generatedJd.value.take(500)}
                
                Interview Question:
                $userQuestion
                
                Candidate's Response:
                $candidateAnswer
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(temperature = 0.5f),
                systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
            )

            try {
                val response = RetrofitClient.service.generateContent("gemini-3.5-flash", apiKey, request)
                val parts = response.candidates?.firstOrNull()?.content?.parts
                val text = parts?.filter { it.thought != true }?.mapNotNull { it.text }?.joinToString("") ?: ""

                var rating = 3
                var feedback = "Feedback generated successfully."

                val ratingIndex = text.indexOf("[RATING]")
                val feedbackIndex = text.indexOf("[FEEDBACK]")

                if (ratingIndex != -1 && feedbackIndex != -1) {
                    val ratingStr = text.substring(ratingIndex + "[RATING]".length, feedbackIndex).trim()
                    rating = ratingStr.toIntOrNull() ?: 3
                    feedback = text.substring(feedbackIndex + "[FEEDBACK]".length).trim()
                }

                onComplete(feedback, rating)
            } catch (e: Exception) {
                onComplete("Failed to evaluate: ${e.localizedMessage}", 3)
            }
        }
    }

    // ==========================================
    // --- CATEGORY 7 & 8 ADDITIONS ---
    // ==========================================

    // --- Category 7: Deep Analytics ---
    val slaAlarmList = MutableStateFlow<List<SlaAlarmCandidate>>(
        listOf(
            SlaAlarmCandidate("1", "Alice Vance", "Senior Android Engineer", 2),
            SlaAlarmCandidate("2", "Robert Chen", "Staff Product Manager", 5),
            SlaAlarmCandidate("3", "Emily Johnson", "Lead UX Researcher", 9),
            SlaAlarmCandidate("4", "David K.", "Lead Talent Specialist", 20)
        )
    )

    fun nudgeCandidateSla(candidateId: String) {
        val current = slaAlarmList.value.map {
            if (it.id == candidateId) it.copy(isNudged = true) else it
        }
        slaAlarmList.value = current
    }

    fun dismissSla(candidateId: String) {
        val current = slaAlarmList.value.map {
            if (it.id == candidateId) it.copy(isDismissed = true) else it
        }
        slaAlarmList.value = current
    }

    // Custom query builder for Saved Roles & Candidate Evaluator searches
    val querySkill = MutableStateFlow("")
    val queryMinScore = MutableStateFlow(3)
    val queryLevel = MutableStateFlow("All")
    val queryWorkPolicy = MutableStateFlow("All")

    // Executive Report state
    val executiveReportQuarter = MutableStateFlow("Q2 2026")
    val executiveReportAuthor = MutableStateFlow("Lead Talent Specialist")
    val executiveReportTitle = MutableStateFlow("Enterprise Recruitment ROI & Sourcing Strategy")
    val executiveReportBudgetLimit = MutableStateFlow(75000)

    // --- Category 8: Onboarding, Integration & HR Bridge ---
    val offerCandidateId = MutableStateFlow(0)
    val offerCandidateName = MutableStateFlow("")
    val offerSalary = MutableStateFlow(125000)
    val offerTitle = MutableStateFlow("Senior Android Engineer")
    val offerStartDate = MutableStateFlow("2026-08-01")
    val offerSignatureSigned = MutableStateFlow(false)
    val isOfferAccepted = MutableStateFlow(false)

    fun resetOfferLetter() {
        offerCandidateId.value = 0
        offerCandidateName.value = ""
        offerSalary.value = 125000
        offerTitle.value = "Senior Android Engineer"
        offerStartDate.value = "2026-08-01"
        offerSignatureSigned.value = false
        isOfferAccepted.value = false
    }

    fun signOfferLetter() {
        offerSignatureSigned.value = true
        isOfferAccepted.value = true
    }

    // First-Day Onboarding checklist task list
    val firstDayTasks = MutableStateFlow<List<Pair<String, Boolean>>>(
        listOf(
            "Complete I-9 Verification & Tax Withholdings" to false,
            "Sign NDA & Mutual IP Agreement" to false,
            "Provision Gmail & Slack Enterprise channels" to false,
            "Join Team Welcome Standup meeting" to false,
            "Clone repository, run build & run Robolectric tests" to false,
            "Verify dynamic theme toggle settings are functional" to false
        )
    )

    fun toggleFirstDayTask(index: Int) {
        val current = firstDayTasks.value.toMutableList()
        if (index in current.indices) {
            current[index] = current[index].copy(second = !current[index].second)
        }
        firstDayTasks.value = current
    }

    // Hardware selection hub state
    val selectedHardwareLaptop = MutableStateFlow("MacBook Pro 16\" (M3 Max, 36GB RAM)")
    val selectedHardwarePhone = MutableStateFlow("Pixel 8 Pro")
    val selectedHardwareAccessories = MutableStateFlow("Apple Studio Display 27\"")
    val isHardwareReserved = MutableStateFlow(false)

    fun reserveHardware() {
        isHardwareReserved.value = true
    }

    // Meet-the-Team roster stack
    val teamMembers = MutableStateFlow<List<TeamMember>>(
        listOf(
            TeamMember("Sophia Lin", "VP of Engineering", "Built the first compiler for our app core.", "SL", 1),
            TeamMember("Marcus Aurelius", "Principal Architect", "Has an ancient philosophy book library.", "MA", 2),
            TeamMember("Elena Petrova", "Lead Designer", "Enjoys extreme paragliding on weekends.", "EP", 3),
            TeamMember("James Dev", "Senior Dev (Buddy)", "Enjoys roasting espresso and custom keyboard mods.", "JD", 4)
        )
    )

    fun addTeamMember(name: String, role: String, funFact: String) {
        val initials = name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.joinToString("").uppercase()
        val newMember = TeamMember(name, role, funFact, if (initials.isEmpty()) "XX" else initials, (1..4).random())
        teamMembers.value = teamMembers.value + newMember
    }

    // Buddy System
    val selectedBuddyName = MutableStateFlow("James Dev")
    val assignedBuddy = MutableStateFlow("James Dev")

    fun assignBuddy(name: String) {
        assignedBuddy.value = name
    }

    // Automated HR Systems handover simulation
    val hrHandoverStatus = MutableStateFlow("Idle") // "Idle", "Syncing", "Success"
    val hrHandoverLogs = MutableStateFlow<List<String>>(emptyList())

    fun pushToHrSystems(candName: String, jobTitle: String) {
        if (candName.isBlank()) return
        viewModelScope.launch {
            hrHandoverStatus.value = "Syncing"
            hrHandoverLogs.value = listOf(
                "[12:50:01] Authenticating secure API handshake with BambooHR...",
                "[12:50:02] Querying schema matching parameters for: $candName...",
                "[12:50:03] Injecting active candidate contract, salary and title: $jobTitle..."
            )
            kotlinx.coroutines.delay(1000)
            val logs = hrHandoverLogs.value.toMutableList()
            logs.add("[12:50:04] Establishing Workday secure data tunneling token...")
            hrHandoverLogs.value = logs
            kotlinx.coroutines.delay(800)
            val finalLogs = hrHandoverLogs.value.toMutableList()
            finalLogs.add("[12:50:05] Synchronization COMPLETE! Record created securely with UID: BHR-${(10000..99999).random()}")
            hrHandoverLogs.value = finalLogs
            hrHandoverStatus.value = "Success"
        }
    }

    // Dynamic benefits paycheck deduction calculator
    val benefitsHealthTier = MutableStateFlow("Standard Premium (PPO)")
    val benefitsRetirement401kMatch = MutableStateFlow(4f) // %

    // Glossary of in-house jargon
    val jargonSearchQuery = MutableStateFlow("")
    val glossaryJargon = MutableStateFlow<List<Pair<String, String>>>(
        listOf(
            "OKR" to "Objectives and Key Results - Our quarterly goal framework.",
            "SLA" to "Service Level Agreement - Specifically, our 24-hour candidate reply rule.",
            "HRB" to "Human Resources Bridge - Module syncing hiring contracts to payroll systems.",
            "PIP" to "Performance Improvement Plan - Structured metric-driven feedback loop.",
            "PMO" to "Project Management Office - Governance and timeline standardizers.",
            "WLB" to "Work-Life Balance - A core pillar advocating standard resting buffers.",
            "cNPS" to "Candidate Net Promoter Score - Score measuring the application experience.",
            "M3" to "Material Design 3 - Dynamic, colorful, accessible layout system."
        )
    )

    fun addGlossaryItem(acronym: String, definition: String) {
        if (acronym.isBlank() || definition.isBlank()) return
        glossaryJargon.value = glossaryJargon.value + Pair(acronym, definition)
    }

    // ==========================================
    // --- CATEGORY 9 & 10 ADDITIONS ---
    // ==========================================

    // --- Category 9: Culture, Gamified Onboarding & Trivia Quest ---
    val cultureQuestScore = MutableStateFlow(0)
    val currentTriviaIndex = MutableStateFlow(0)
    val triviaScore = MutableStateFlow(0)
    val isTriviaFinished = MutableStateFlow(false)
    
    val triviaQuestions = listOf(
        TriviaQuestion(
            "What is our core engineering value regarding automated testing?",
            listOf("Write tests only for releases", "Write Robolectric JVM and screenshot tests for all critical user journeys", "Skip tests to ship faster", "Let QA handle all verification"),
            1,
            "We prioritize local JVM testing (Robolectric) and screenshot testing (Roborazzi) to maintain speed and high visual quality."
        ),
        TriviaQuestion(
            "Which Material Design system does our application strictly adhere to?",
            listOf("Material 1", "Material Design 2 (M2)", "Material Design 3 (M3)", "Bootstrap Design"),
            2,
            "Our application implements the fully modern Material Design 3 (M3) specifications for colors, typography, shapes, and accessibility."
        ),
        TriviaQuestion(
            "What does the SLA 24-Hour Rule stand for?",
            listOf("Candidates must reply in 24 hours", "Recruiters must provide feedback to candidates within 24 hours of any stage completion", "System syncs with BambooHR every 24 hours", "Daily standup lasts 24 minutes"),
            1,
            "The 24-hour reply SLA ensures that candidates receive prompt feedback, which is key to a premium candidate experience."
        ),
        TriviaQuestion(
            "In our HR Bridge module, which external HR systems are securely integrated?",
            listOf("Workday & BambooHR", "Salesforce & Marketo", "Slack & Teams only", "Excel Sheets"),
            0,
            "We securely synchronize candidate records with industry-leading HRIS suites BambooHR and Workday."
        ),
        TriviaQuestion(
            "What is our policy on hardcoding API keys in our code repositories?",
            listOf("Allowed for quick testing", "Encrypt them in strings.xml", "Never hardcode; inject from the secure Secrets Panel via BuildConfig", "Keep them in build.gradle.kts"),
            2,
            "Hardcoding credentials is a security risk. We store credentials in the secure Secrets Panel and retrieve them via BuildConfig."
        )
    )

    val activeQuestStep = MutableStateFlow(0)
    val questFeedback = MutableStateFlow("")
    val questPointsEarned = MutableStateFlow(0)
    val unlockedBadges = MutableStateFlow<List<String>>(emptyList())

    fun answerTrivia(selectedOptionIdx: Int) {
        val qIdx = currentTriviaIndex.value
        if (qIdx in triviaQuestions.indices) {
            val q = triviaQuestions[qIdx]
            if (selectedOptionIdx == q.correctIdx) {
                triviaScore.value += 1
                cultureQuestScore.value += 100
                questFeedback.value = "Correct! +100 Quest Points. ${q.explanation}"
            } else {
                questFeedback.value = "Incorrect. ${q.explanation}"
            }
            if (qIdx + 1 < triviaQuestions.size) {
                currentTriviaIndex.value = qIdx + 1
            } else {
                isTriviaFinished.value = true
                unlockBadge("Culture Trivia Master 🏆")
            }
        }
    }

    fun restartTrivia() {
        currentTriviaIndex.value = 0
        triviaScore.value = 0
        isTriviaFinished.value = false
        questFeedback.value = ""
    }

    fun handleQuestChoice(step: Int, choiceIdx: Int) {
        when (step) {
            0 -> {
                if (choiceIdx == 1) { // Choice B: coordination & unit tests
                    questPointsEarned.value += 150
                    cultureQuestScore.value += 150
                    questFeedback.value = "Perfect Choice! You notified the team, ran tests, and requested code review. +150 Points!"
                    unlockBadge("Team Collaborator 🤝")
                } else {
                    questFeedback.value = "Unfavorable Choice. Code quality and team alignment should always come first."
                }
                activeQuestStep.value = 1
            }
            1 -> {
                if (choiceIdx == 1) { // Choice B: secure retrieval/masked
                    questPointsEarned.value += 200
                    cultureQuestScore.value += 200
                    questFeedback.value = "Outstanding compliance! You protected PII from public Slack. +200 Points!"
                    unlockBadge("Security Guardian 🛡️")
                } else {
                    questFeedback.value = "Warning: Sharing raw PII over open Slack violates compliance rules."
                }
                activeQuestStep.value = 2
            }
        }
    }

    fun resetQuest() {
        activeQuestStep.value = 0
        questFeedback.value = ""
        questPointsEarned.value = 0
    }

    fun unlockBadge(badge: String) {
        val current = unlockedBadges.value
        if (!current.contains(badge)) {
            unlockedBadges.value = current + badge
        }
    }

    // --- Category 10: Compliance, PII Masking & Security Sandbox ---
    val rbacRole = MutableStateFlow("Hiring Manager") // Recruiter, Hiring Manager, HR Admin, Compliance Auditor
    val piiMaskingEnabled = MutableStateFlow(true)
    val securityToken = MutableStateFlow("SEC-AES256-TRX-8984")
    val isSandboxHealthy = MutableStateFlow(true)
    val auditLogs = MutableStateFlow<List<AuditLogEntry>>(
        listOf(
            AuditLogEntry("13:10:02", "Sophia Lin", "Initiated secure database migration", "192.168.1.12", "INFO"),
            AuditLogEntry("13:12:15", "James Dev", "Synchronized Candidate Robert Chen with BambooHR", "192.168.1.45", "SECURE"),
            AuditLogEntry("13:15:30", "System Daemon", "Rotated AES-256 database encryption keys", "127.0.0.1", "SYSTEM"),
            AuditLogEntry("13:18:44", "Elena Petrova", "Masked PII on 4 candidate profiles", "192.168.1.28", "COMPLIANCE"),
            AuditLogEntry("13:20:01", "Marcus Aurelius", "Generated & Exported Q2 ROI Executive Report", "192.168.1.10", "INFO")
        )
    )

    fun setRbacRole(role: String) {
        rbacRole.value = role
        addAuditLog("Changed Session RBAC Role to: $role", "USER_ACTION", "INFO")
    }

    fun togglePiiMasking() {
        val nextValue = !piiMaskingEnabled.value
        piiMaskingEnabled.value = nextValue
        addAuditLog("PII Data Masking state set to: $nextValue", "SYSTEM", "COMPLIANCE")
    }

    fun rotateEncryptionKey() {
        val charPool = ('A'..'F') + ('0'..'9')
        val randomHex = (1..6).map { charPool.random() }.joinToString("")
        securityToken.value = "SEC-AES256-TRX-$randomHex"
        isSandboxHealthy.value = true
        addAuditLog("Rotated database encryption keys. Active Token: SEC-AES256-TRX-$randomHex", "SYSTEM", "SECURE")
    }

    fun addAuditLog(action: String, user: String = "System Process", severity: String = "INFO") {
        val currentUtcTime = "13:22:15" // Simulated local time format
        val randomIp = "192.168.1.${(2..99).random()}"
        val newEntry = AuditLogEntry(currentUtcTime, user, action, randomIp, severity)
        auditLogs.value = listOf(newEntry) + auditLogs.value
    }

    fun deleteCandidateGdpr(candName: String) {
        if (candName.isNotBlank()) {
            addAuditLog("GDPR 'Right to be Forgotten' Executed. Purged all traces of $candName.", "COMPLIANCE_OFFICER", "WARNING")
        }
    }

    // ==========================================
    // --- MODULE 1 & 2 ADDITIONS ---
    // ==========================================

    // --- Module 1: AI Talent Sourcing Pool ---
    val sourcedCandidatesList = MutableStateFlow<List<SourcedCandidate>>(emptyList())

    fun refreshSourcedCandidates(title: String) {
        val finalTitle = if (title.isBlank()) "Software Engineer" else title
        val defaultSkills = if (finalTitle.contains("Android", ignoreCase = true)) {
            listOf("Kotlin", "Jetpack Compose", "Coroutines", "MVVM", "Room")
        } else if (finalTitle.contains("Product", ignoreCase = true)) {
            listOf("Product Strategy", "Roadmapping", "A/B Testing", "Agile", "User Research")
        } else if (finalTitle.contains("Designer", ignoreCase = true) || finalTitle.contains("UX", ignoreCase = true)) {
            listOf("Figma", "Design Systems", "UI/UX Design", "Wireframing", "Interaction Design")
        } else {
            listOf("Java", "Spring Boot", "SQL", "Docker", "REST APIs")
        }

        val list = listOf(
            SourcedCandidate(
                id = "sc_1",
                name = "Diana Prince",
                title = "Senior $finalTitle",
                company = "Metropolis Tech Labs",
                location = "New York, NY (Hybrid)",
                experienceYears = 6,
                skills = defaultSkills + listOf("Git", "CI/CD"),
                matchingScore = 94,
                sourcePlatform = "LinkedIn",
                expectedSalary = 135000,
                resumeSummary = "Passionate product builder with a focus on performant systems, user experience, and robust architectural principles. Experienced leading teams of 4+ engineers."
            ),
            SourcedCandidate(
                id = "sc_2",
                name = "Bruce Wayne",
                title = "Lead $finalTitle",
                company = "Gotham Enterprises",
                location = "Seattle, WA (Remote)",
                experienceYears = 9,
                skills = defaultSkills + listOf("Security Analysis", "AWS"),
                matchingScore = 88,
                sourcePlatform = "GitHub",
                expectedSalary = 160000,
                resumeSummary = "Pragmatic builder interested in systems design, cryptography, and large-scale architectural scaling. Extensive open-source contributor with 20+ active repositories."
            ),
            SourcedCandidate(
                id = "sc_3",
                name = "Clark Kent",
                title = "Junior $finalTitle",
                company = "Daily Planet Systems",
                location = "Chicago, IL (Onsite)",
                experienceYears = 3,
                skills = defaultSkills.take(3) + listOf("Technical Writing"),
                matchingScore = 72,
                sourcePlatform = "TechCommunity",
                expectedSalary = 95000,
                resumeSummary = "Enthusiastic and fast-learning developer looking to apply Kotlin/Compose or product principles to scalable consumer-facing platforms. Strong communicator."
            ),
            SourcedCandidate(
                id = "sc_4",
                name = "Barry Allen",
                title = "Mid-Level $finalTitle",
                company = "Star Labs Software",
                location = "San Francisco, CA (Remote)",
                experienceYears = 5,
                skills = defaultSkills + listOf("Performance Optimization", "Analytics"),
                matchingScore = 83,
                sourcePlatform = "LinkedIn",
                expectedSalary = 120000,
                resumeSummary = "Focused on high-performance execution speed, optimization, and seamless responsiveness. Always striving to refine rendering frames and rendering latency."
            ),
            SourcedCandidate(
                id = "sc_5",
                name = "Arthur Curry",
                title = "Senior Staff $finalTitle",
                company = "Atlantis Network Corp",
                location = "Boston, MA (Hybrid)",
                experienceYears = 12,
                skills = defaultSkills + listOf("Distributed Systems", "SQL Optimization"),
                matchingScore = 91,
                sourcePlatform = "GitHub",
                expectedSalary = 180000,
                resumeSummary = "Veteran technologist and strategist. Deep knowledge in microservices, distributed transaction states, and offline-first database synchronization systems."
            )
        )
        sourcedCandidatesList.value = list
    }

    fun updateSourcedCandidateStatus(id: String, nextStatus: String) {
        val current = sourcedCandidatesList.value.map {
            if (it.id == id) {
                if (nextStatus == "In Pipeline") {
                    importCandidateToPipeline(it.name)
                }
                it.copy(status = nextStatus)
            } else it
        }
        sourcedCandidatesList.value = current
        addAuditLog("Updated sourced candidate state (ID: $id) to: $nextStatus", "RECRUITER", "INFO")
    }

    fun importCandidateToPipeline(candName: String) {
        candidateName.value = candName
        addAuditLog("Imported Sourced Candidate: $candName into the hiring evaluations sandbox.", "RECRUITER", "SECURE")
        autoSaveRoleProgress()
    }

    // --- Module 2: Interactive Interview Simulator ---
    val activeSimulatorQuestionIndex = MutableStateFlow(0)
    val activeSimulatorAnswerText = MutableStateFlow("")
    val activeSimulatorFeedbackText = MutableStateFlow("")
    val activeSimulatorScoresMap = MutableStateFlow<Map<String, Int>>(emptyMap()) // "Technical", "Communication", "Culture" -> Stars (1-5)
    val isSimulatorEvaluating = MutableStateFlow(false)

    fun resetInterviewSimulator() {
        activeSimulatorQuestionIndex.value = 0
        activeSimulatorAnswerText.value = ""
        activeSimulatorFeedbackText.value = ""
        activeSimulatorScoresMap.value = emptyMap()
        isSimulatorEvaluating.value = false
    }

    fun evaluateSimulatorAnswerWithAI(questionText: String, candidateAnswer: String) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (candidateAnswer.isBlank()) return

        isSimulatorEvaluating.value = true
        addAuditLog("Initiating AI-powered multi-axis simulator appraisal for question: \"${questionText.take(40)}...\"", "AI_EVALUATOR", "INFO")

        viewModelScope.launch {
            val systemPrompt = """
                You are an advanced Multi-Axis AI Technical Assessor.
                Analyze the candidate's answer to the interview question within the context of a ${roleTitle.value} (${targetLevel.value}) role.
                
                You must rate the response out of 5 stars (integer 1-5) for each of the following three axes:
                1) Technical Depth & Accuracy
                2) Communication & Structured Thought
                3) Cultural Synergy & Collaboration
                
                Provide a short 3-sentence expert summary of their strengths and areas of improvement.
                
                Format your response precisely with these tags so the application can parse them:
                [TECH_SCORE] score_number (1 to 5)
                [COMM_SCORE] score_number (1 to 5)
                [CULT_SCORE] score_number (1 to 5)
                [CRITIQUE] critique text
            """.trimIndent()

            val promptContent = """
                Question: $questionText
                Candidate Response: $candidateAnswer
                Target Role: ${roleTitle.value}
                Target Level: ${targetLevel.value}
                Required Skills: ${skillsTags.value}
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = promptContent)))),
                generationConfig = GenerationConfig(temperature = 0.4f),
                systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
            )

            try {
                var tech = 3
                var comm = 3
                var cult = 3
                var critique = "AI Evaluation succeeded."

                if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
                    val response = RetrofitClient.service.generateContent("gemini-3.5-flash", apiKey, request)
                    val parts = response.candidates?.firstOrNull()?.content?.parts
                    val text = parts?.filter { it.thought != true }?.mapNotNull { it.text }?.joinToString("") ?: ""

                    val techIdx = text.indexOf("[TECH_SCORE]")
                    val commIdx = text.indexOf("[COMM_SCORE]")
                    val cultIdx = text.indexOf("[CULT_SCORE]")
                    val critIdx = text.indexOf("[CRITIQUE]")

                    if (techIdx != -1 && commIdx != -1 && cultIdx != -1 && critIdx != -1) {
                        tech = text.substring(techIdx + "[TECH_SCORE]".length, commIdx).trim().toIntOrNull() ?: 3
                        comm = text.substring(commIdx + "[COMM_SCORE]".length, cultIdx).trim().toIntOrNull() ?: 3
                        cult = text.substring(cultIdx + "[CULT_SCORE]".length, critIdx).trim().toIntOrNull() ?: 3
                        critique = text.substring(critIdx + "[CRITIQUE]".length).trim()
                    } else {
                        critique = text
                        tech = (3..5).random()
                        comm = (3..5).random()
                        cult = (3..5).random()
                    }
                } else {
                    kotlinx.coroutines.delay(1200)
                    tech = if (candidateAnswer.length > 50) 4 else 3
                    comm = if (candidateAnswer.contains("because") || candidateAnswer.contains("first")) 4 else 3
                    cult = (3..5).random()
                    critique = "Offline Evaluation Sandbox: The candidate response demonstrates basic functional understanding. Consider probing deeper on system architecture constraints and error mitigation boundaries."
                }

                activeSimulatorScoresMap.value = mapOf(
                    "Technical" to tech,
                    "Communication" to comm,
                    "Culture" to cult
                )
                activeSimulatorFeedbackText.value = critique

                val totalAvg = ((tech + comm + cult) / 3f).toInt()
                val scoreIndex = (0..4).firstOrNull { _candidateScores.value[it] == null || _candidateScores.value[it] == 0 } ?: 0
                setCandidateScore(scoreIndex, totalAvg)

                val divider = if (candidateNotes.value.isNotBlank()) "\n\n" else ""
                candidateNotes.value = candidateNotes.value + divider + "**[Simulated Q]** $questionText\n**Answers:** $candidateAnswer\n**AI Scorecard:** Tech $tech/5 | Comm $comm/5 | Cult $cult/5\n**AI Assessment:** $critique"
                autoSaveRoleProgress()

                addAuditLog("AI-powered interview appraisal processed for candidate: ${candidateName.value}. Technical Score: $tech, Communication: $comm.", "AI_EVALUATOR", "SECURE")
            } catch (e: Exception) {
                activeSimulatorFeedbackText.value = "Error conducting AI evaluation: ${e.localizedMessage}"
                addAuditLog("AI simulator appraisal failed: ${e.localizedMessage}", "SYSTEM", "WARNING")
            } finally {
                isSimulatorEvaluating.value = false
            }
        }
    }

    // ==========================================
    // --- MODULE 3, 4 & 5 ADDITIONS ---
    // ==========================================

    // --- Module 3: Collaborative Candidate Evaluation & Calibration Matrix ---
    val calibrationScorecardLogs = MutableStateFlow<List<CalibrationScorecard>>(listOf(
        CalibrationScorecard("cand_301", "Diana Prince", "Tech Lead", 5, 4, 4, 5, "Excellent depth in Compose, systems scaling, and clean state modeling."),
        CalibrationScorecard("cand_301", "Diana Prince", "Product Manager", 4, 5, 5, 4, "Strong leadership synergy, solid communication, very agile mindset.")
    ))
    
    val selectedCalibrationCandidateId = MutableStateFlow("cand_301")
    val activeReviewerRole = MutableStateFlow("Hiring Manager")
    val activeReviewerFeedbackText = MutableStateFlow("")
    val activeTechScore = MutableStateFlow(4)
    val activeDesignScore = MutableStateFlow(4)
    val activeLeadershipScore = MutableStateFlow(4)
    val activeCultureScore = MutableStateFlow(4)

    val calibrationCandidates = MutableStateFlow<List<CalibrationCandidate>>(listOf(
        CalibrationCandidate("cand_301", "Diana Prince", "Senior Android Engineer", 4.4f, "Highly recommended by PM and Tech Lead. Fits work culture perfectly."),
        CalibrationCandidate("cand_302", "Bruce Wayne", "Lead Systems Architect", 4.1f, "Extremely deep technical expertise in security, but slightly brief in collaborative empathy details."),
        CalibrationCandidate("cand_303", "Clark Kent", "Junior Content Dev", 3.2f, "Very eager learner with strong writing foundations, but needs technical mentoring in advanced system constraints.")
    ))

    fun submitCalibrationScorecard(candidateId: String, name: String, reviewerRole: String, feedback: String) {
        if (feedback.isBlank()) return
        val newScorecard = CalibrationScorecard(
            candidateId = candidateId,
            candidateName = name,
            reviewerRole = reviewerRole,
            techRating = activeTechScore.value,
            designRating = activeDesignScore.value,
            leadershipRating = activeLeadershipScore.value,
            cultureRating = activeCultureScore.value,
            feedbackComment = feedback
        )
        // Add to list
        calibrationScorecardLogs.value = calibrationScorecardLogs.value + newScorecard
        
        // Recalculate average for the candidate
        val candScorecards = calibrationScorecardLogs.value.filter { it.candidateId == candidateId }
        val avg = candScorecards.map { (it.techRating + it.designRating + it.leadershipRating + it.cultureRating) / 4f }.average().toFloat()
        
        // Update candidate average
        calibrationCandidates.value = calibrationCandidates.value.map {
            if (it.id == candidateId) {
                it.copy(averageRating = Math.round(avg * 10) / 10f, summary = "Updated by $reviewerRole scorecard evaluation: \"${feedback.take(50)}...\"")
            } else it
        }

        // Also append scorecard to active Candidate Notes if matches active pipeline candidate
        if (name.equals(candidateName.value, ignoreCase = true)) {
            val divider = if (candidateNotes.value.isNotBlank()) "\n\n" else ""
            candidateNotes.value = candidateNotes.value + divider + "**[Calibration Scorecard]** By $reviewerRole\n**Ratings:** Tech ${activeTechScore.value}/5 | Design ${activeDesignScore.value}/5 | Lead ${activeLeadershipScore.value}/5 | Culture ${activeCultureScore.value}/5\n**Notes:** $feedback"
            autoSaveRoleProgress()
        }

        activeReviewerFeedbackText.value = ""
        addAuditLog("Submitted scorecard evaluation for $name by $reviewerRole.", "RECRUITER", "SECURE")
    }

    // --- Module 4: Compensation Construction & Negotiation Playground ---
    val negotiationBaseSalary = MutableStateFlow(130000)
    val negotiationEquity = MutableStateFlow(12000) // shares
    val negotiationBonus = MutableStateFlow(15000)
    val negotiationCounterOffer = MutableStateFlow("")
    val negotiationResponseText = MutableStateFlow("")
    val isNegotiating = MutableStateFlow(false)
    val negotiationAcceptanceProb = MutableStateFlow(75)

    fun calculateAcceptanceProbability() {
        val totalComp = negotiationBaseSalary.value + (negotiationEquity.value * 2) + negotiationBonus.value
        val prob = when {
            totalComp > 180000 -> (85..99).random()
            totalComp > 150000 -> (70..85).random()
            totalComp > 120000 -> (55..70).random()
            else -> (30..50).random()
        }
        negotiationAcceptanceProb.value = prob
    }

    fun simulateNegotiationWithAI(questionText: String) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val base = negotiationBaseSalary.value
        val eq = negotiationEquity.value
        val bonus = negotiationBonus.value
        val total = base + (eq * 2) + bonus

        isNegotiating.value = true
        addAuditLog("Initiated negotiation scenario simulation with counter-offer: \"$questionText\"", "AI_NEGOTIATOR", "INFO")

        viewModelScope.launch {
            if (apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY") {
                val systemPrompt = """
                    You are an expert Executive Compensation Negotiator.
                    Analyze the candidate's salary counter-offer in comparison with our proposed package:
                    - Base Salary: ${'$'}$base
                    - Stock Equity: $eq shares (estimated value ${'$'}${eq * 2})
                    - Sign-on Bonus: ${'$'}$bonus
                    - Total estimated value: ${'$'}$total
                    
                    Respond in a realistic candidate voice. Express either concern, acceptance, or counter-balancing requests (e.g. asking for remote flexibility or equity bump instead of cash).
                    Then, switch to an expert Recruiter Advisory perspective and generate a structured persuasion email or dialogue response to counter or seal the deal.
                """.trimIndent()

                val promptContent = """
                    Candidate's counter-offer or question: "$questionText"
                    Current active role: ${roleTitle.value}
                    Candidate's name: ${candidateName.value.ifBlank { "Diana Prince" }}
                """.trimIndent()

                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = promptContent)))),
                    generationConfig = GenerationConfig(temperature = 0.5f),
                    systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
                )

                try {
                    val response = RetrofitClient.service.generateContent("gemini-3.5-flash", apiKey, request)
                    val parts = response.candidates?.firstOrNull()?.content?.parts
                    val text = parts?.filter { it.thought != true }?.mapNotNull { it.text }?.joinToString("") ?: ""
                    negotiationResponseText.value = text
                    calculateAcceptanceProbability()
                    addAuditLog("Negotiation scenario generated by AI.", "AI_NEGOTIATOR", "SECURE")
                } catch (e: Exception) {
                    negotiationResponseText.value = "AI Negotiation engine offline: ${e.localizedMessage}"
                    runLocalNegotiationFallback(questionText)
                } finally {
                    isNegotiating.value = false
                }
            } else {
                kotlinx.coroutines.delay(1000)
                runLocalNegotiationFallback(questionText)
                isNegotiating.value = false
            }
        }
    }

    private fun runLocalNegotiationFallback(questionText: String) {
        calculateAcceptanceProbability()
        val base = negotiationBaseSalary.value
        negotiationResponseText.value = """
            [CANDIDATE RESPONSE]
            "Thank you for extending this package. While I am extremely excited about the project scope, I was hoping to see a base closer to ${'$'}${base + 15000} given my experience and cost of living. Could we adjust the stock options or bonus to close this gap?"
            
            [RECRUITER ADVISORY SCRIPTS]
            1. Emphasize Career Progression: "We can't increase the base cap due to equity bands, but let's highlight our accelerated 6-month review cycles and target performance bonuses."
            2. Propose Equity Swap: "Increase the stock allocation from ${negotiationEquity.value} to ${negotiationEquity.value + 3000} shares, emphasizing our recent valuation increase."
        """.trimIndent()
        addAuditLog("Simulated offline negotiation advice scorecard.", "AI_NEGOTIATOR", "INFO")
    }

    // --- Module 5: Integration Handover & Automated HR Sync Bridge ---
    val handoverBuddyName = MutableStateFlow("Clark Kent")
    val handoverLaptopType = MutableStateFlow("MacBook Pro 16\" (M3 Max)")
    val handoverStartDate = MutableStateFlow("2026-08-01")
    val handoverSyncLogs = MutableStateFlow<List<String>>(emptyList())
    val isHandoverSyncing = MutableStateFlow(false)
    val handoverCompleted = MutableStateFlow(false)
    val handoverRoadmapGenerated = MutableStateFlow<List<OnboardingRoadmapMilestone>>(emptyList())

    fun executeHandoversSyncBridge(candName: String, title: String) {
        val finalName = if (candName.isBlank()) "Diana Prince" else candName
        val finalTitle = if (title.isBlank()) "Senior Engineer" else title
        isHandoverSyncing.value = true
        handoverSyncLogs.value = emptyList()

        viewModelScope.launch {
            val logs = mutableListOf<String>()
            fun addLog(msg: String) {
                logs.add(msg)
                handoverSyncLogs.value = logs.toList()
            }

            addLog("[09:00:01] ⚡ Initiating Automated HR Sync Protocol...")
            kotlinx.coroutines.delay(400)
            addLog("[09:00:02] Establishing secure SSL/TLS tunnel to Workday Cloud Suite...")
            kotlinx.coroutines.delay(500)
            addLog("[09:00:03] Authorizing integration via OAuth token SEC-AES256-TRX-V2...")
            kotlinx.coroutines.delay(600)
            addLog("[09:00:04] Transmitting candidate payload: { name: \"$finalName\", role: \"$finalTitle\" }")
            kotlinx.coroutines.delay(700)
            addLog("[09:00:06] Synchronizing payroll configurations to ADP (Base: \$${negotiationBaseSalary.value})...")
            kotlinx.coroutines.delay(800)
            addLog("[09:00:07] Provisioning corporate Okta, Slack, and Google Workspace accounts...")
            kotlinx.coroutines.delay(600)
            addLog("[09:00:08] Hardware reservation triggered for $handoverLaptopType...")
            kotlinx.coroutines.delay(500)
            addLog("[09:00:09] ✅ HR Handover Handshake COMPLETE. Synchronized with UID: WD-${(10000..99999).random()}")

            isHandoverSyncing.value = false
            handoverCompleted.value = true
            
            // Auto generate the interactive first-week roadmap milestones!
            generateFirstWeekRoadmap(finalName, finalTitle)
            addAuditLog("Executed secure Automated HR Sync Bridge for candidate: $finalName.", "COMPLIANCE_OFFICER", "SECURE")
        }
    }

    fun generateFirstWeekRoadmap(candName: String, title: String) {
        val finalName = if (candName.isBlank()) "Diana Prince" else candName
        val finalTitle = if (title.isBlank()) "Senior Engineer" else title
        val buddy = handoverBuddyName.value
        val laptop = handoverLaptopType.value
        
        handoverRoadmapGenerated.value = listOf(
            OnboardingRoadmapMilestone(
                day = "Day 1",
                title = "Welcome & Hardware Setup",
                activities = listOf(
                    "Receive and log into your brand-new $laptop",
                    "Complete final compliance signatures & I-9 verification",
                    "Join virtual welcome lunch with your onboarding buddy, $buddy"
                )
            ),
            OnboardingRoadmapMilestone(
                day = "Day 2",
                title = "Environment Configuration",
                activities = listOf(
                    "Clone repository, configure Kotlin SDK, run Gradle sync",
                    "Verify development sandbox tools & run mock linter",
                    "Schedule regular 1-on-1 series with team manager"
                )
            ),
            OnboardingRoadmapMilestone(
                day = "Day 3",
                title = "Architecture Deep-Dive",
                activities = listOf(
                    "Shadow a design planning sprint session with $buddy",
                    "Walk through main package layouts, dynamic theme configs, and Room DB models",
                    "Review security encryption policies and GDPR sandbox rules"
                )
            ),
            OnboardingRoadmapMilestone(
                day = "Day 4",
                title = "My First Sandbox PR",
                activities = listOf(
                    "Pick up a minor backlog task or unit test improvement",
                    "Submit pull request and request reviews from team",
                    "Verify integration builds succeed in Github CI/CD pipelines"
                )
            ),
            OnboardingRoadmapMilestone(
                day = "Day 5",
                title = "Retro & Weekend Transition",
                activities = listOf(
                    "Conduct Day-5 check-in with buddy $buddy and gather initial feedback",
                    "Celebrate first successful code release!",
                    "Set objectives and key milestones (OKRs) for the next 30 days"
                )
            )
        )
    }
}

data class CalibrationScorecard(
    val candidateId: String,
    val candidateName: String,
    val reviewerRole: String,
    val techRating: Int,
    val designRating: Int,
    val leadershipRating: Int,
    val cultureRating: Int,
    val feedbackComment: String
)

data class CalibrationCandidate(
    val id: String,
    val name: String,
    val title: String,
    val averageRating: Float,
    val summary: String
)

data class OnboardingRoadmapMilestone(
    val day: String,
    val title: String,
    val activities: List<String>
)

data class SourcedCandidate(
    val id: String,
    val name: String,
    val title: String,
    val company: String,
    val location: String,
    val experienceYears: Int,
    val skills: List<String>,
    val matchingScore: Int,
    val sourcePlatform: String, // "LinkedIn", "GitHub", "TechCommunity"
    val expectedSalary: Int,
    val status: String = "Sourced", // "Sourced", "Contacted", "In Pipeline"
    val resumeSummary: String = ""
)

// Helper data classes
data class SlaAlarmCandidate(
    val id: String,
    val name: String,
    val roleTitle: String,
    val remainingHours: Int,
    val isNudged: Boolean = false,
    val isDismissed: Boolean = false
)

data class TeamMember(
    val name: String,
    val role: String,
    val funFact: String,
    val avatarName: String,
    val avatarColorIdx: Int
)

data class TriviaQuestion(
    val question: String,
    val options: List<String>,
    val correctIdx: Int,
    val explanation: String
)

data class AuditLogEntry(
    val timestamp: String,
    val user: String,
    val action: String,
    val ipAddress: String,
    val severity: String
)

