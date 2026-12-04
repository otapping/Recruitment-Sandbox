package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Locale

class RecruitmentRepository(private val recruitmentDao: RecruitmentDao) {

    // --- Users ---
    suspend fun getAllUsers(): List<UserEntity> = withContext(Dispatchers.IO) {
        recruitmentDao.getAllUsers()
    }

    suspend fun getUserById(id: Int): UserEntity? = withContext(Dispatchers.IO) {
        recruitmentDao.getUserById(id)
    }

    suspend fun saveUser(username: String, roleTitle: String, avatarName: String, avatarColor: Int): Long = withContext(Dispatchers.IO) {
        val user = UserEntity(
            username = username,
            roleTitle = roleTitle,
            avatarName = avatarName,
            avatarColor = avatarColor
        )
        recruitmentDao.insertUser(user)
    }

    suspend fun saveUserEntity(user: UserEntity): Long = withContext(Dispatchers.IO) {
        recruitmentDao.insertUser(user)
    }

    suspend fun deleteUser(id: Int) = withContext(Dispatchers.IO) {
        recruitmentDao.deleteUserById(id)
    }

    // --- Job Roles ---
    fun getJobRolesForUser(userId: Int): Flow<List<JobRoleEntity>> {
        return recruitmentDao.getJobRolesForUser(userId)
    }

    suspend fun saveJobRole(role: JobRoleEntity): Long = withContext(Dispatchers.IO) {
        recruitmentDao.insertJobRole(role)
    }

    suspend fun deleteJobRole(id: Int) = withContext(Dispatchers.IO) {
        recruitmentDao.deleteJobRoleById(id)
    }

    suspend fun clearAllJobRolesForUser(userId: Int) = withContext(Dispatchers.IO) {
        recruitmentDao.clearAllJobRolesForUser(userId)
    }

    // --- Chat Messages ---
    fun getChatMessagesForUser(userId: Int): Flow<List<ChatMessageEntity>> {
        return recruitmentDao.getChatMessagesForUser(userId)
    }

    suspend fun saveChatMessage(userId: Int, role: String, message: String) = withContext(Dispatchers.IO) {
        recruitmentDao.insertChatMessage(ChatMessageEntity(userId = userId, role = role, message = message))
    }

    suspend fun clearChatHistoryForUser(userId: Int) = withContext(Dispatchers.IO) {
        recruitmentDao.clearChatHistoryForUser(userId)
    }

    /**
     * Generates a Job Description, custom-length Interview Guide, and Onboarding Plan using the gemini-3.1-pro-preview model
     * with High Thinking level as required, fully integrated with premium recruitment parameters.
     */
    suspend fun generateRoleAssets(
        userId: Int,
        roleTitle: String,
        rawNotes: String,
        tone: String,
        guideLength: Int,
        culture: String,
        workPolicy: String,
        targetLevel: String,
        salaryMin: Int,
        salaryMax: Int,
        skillsTags: String
    ): Triple<String, String, String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext Triple(
                "Error: Gemini API key is not configured. Please enter your API key securely into the Secrets panel in AI Studio.",
                "Error: Gemini API key is not configured.",
                "Error: Gemini API key is not configured."
            )
        }

        val systemPrompt = """
            You are an expert Executive Recruiter, Talent Acquisition Consultant, and HR Strategist.
            Your goal is to take a job title and raw, informal notes about a desired role, and transform them into three distinct, premium, professional assets matching the configured parameters:
            
            1) A polished, correctly formatted Job Description (JD) tailored specifically for LinkedIn.
            - It MUST match the requested Tone: $tone.
            - It MUST incorporate the Company Culture vibe: $culture.
            - It MUST respect the Work Policy: $workPolicy.
            - It MUST target the requested Level of seniority: $targetLevel.
            - It should mention the estimated Salary Bracket: $$salaryMin - $$salaryMax (or equivalent standard value).
            - Highlight any extracted core skills: $skillsTags.
            - Include clear markdown headings, a compelling summary/intro, key responsibilities, and qualifications (separating hard technical/functional skills and soft skills).
            
            2) A comprehensive Interview Guide containing exactly $guideLength behavioral questions specifically targeting the soft and hard skills mentioned in that new JD.
            - For each question, provide a short description of what a successful candidate's answer should demonstrate, and provide an evaluation scoring rubric (Poor, Good, Excellent response criteria).
            
            3) A custom 30-60-90 Day Onboarding Plan for this specific role, guiding the candidate's transition into the company with practical goals and KPIs.
            
            IMPORTANT: You MUST separate these three outputs in your response using the exact divider tags [START_JD], [START_GUIDE], and [START_ONBOARDING] so that the app can parse them. 
            Do not output anything else outside of these tags.
            
            Format your output EXACTLY as follows:
            
            [START_JD]
            # Job Description: [Job Title]
            (Your detailed LinkedIn-optimized Job Description goes here in beautiful markdown)
            
            [START_GUIDE]
            # Interview Guide: [Job Title]
            (Your $guideLength tailored behavioral questions, rubrics, and response criteria go here in beautiful markdown)
            
            [START_ONBOARDING]
            # 30-60-90 Day Onboarding Plan: [Job Title]
            (Your detailed roadmap for the first 90 days goes here in beautiful markdown)
        """.trimIndent()

        val prompt = """
            Job Title: $roleTitle
            Target Level: $targetLevel
            Tone: $tone
            Work Policy: $workPolicy
            Salary Range: $$salaryMin - $$salaryMax
            Company Culture: $culture
            Interview Questions Requested: $guideLength
            Skills Tags: $skillsTags
            
            Raw Role Notes:
            $rawNotes
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(
                temperature = 0.7f,
                thinkingConfig = ThinkingConfig(thinkingLevel = "HIGH") // REQUIRED for High Thinking Mode
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        try {
            // Using gemini-3.1-pro-preview for complex reasoning task as specified
            val response = RetrofitClient.service.generateContent("gemini-3.1-pro-preview", apiKey, request)
            val parts = response.candidates?.firstOrNull()?.content?.parts
            val fullText = parts?.filter { it.thought != true }?.mapNotNull { it.text }?.joinToString("") ?: ""
            
            parseAssetsTriple(fullText, roleTitle)
        } catch (e: Exception) {
            android.util.Log.e("RecruitmentRepository", "Primary generation with gemini-3.1-pro-preview failed (429 or other issue), attempting fallback to gemini-3.5-flash: ${e.localizedMessage}", e)
            try {
                // gemini-3.5-flash does not support thinkingConfig, construct fresh request without it
                val fallbackRequest = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                    generationConfig = GenerationConfig(
                        temperature = 0.7f
                    ),
                    systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
                )
                val fallbackResponse = RetrofitClient.service.generateContent("gemini-3.5-flash", apiKey, fallbackRequest)
                val parts = fallbackResponse.candidates?.firstOrNull()?.content?.parts
                val fullText = parts?.filter { it.thought != true }?.mapNotNull { it.text }?.joinToString("") ?: ""
                
                parseAssetsTriple(fullText, roleTitle)
            } catch (fallbackEx: Exception) {
                android.util.Log.e("RecruitmentRepository", "Fallback generation with gemini-3.5-flash also failed: ${fallbackEx.localizedMessage}", fallbackEx)
                Triple(
                    "Error generating job description: ${fallbackEx.localizedMessage ?: "Unknown error"}. Please check your API key, connection, or quota.",
                    "Error generating interview guide: Please make sure your Gemini API key is valid and has sufficient quota.",
                    "Error generating onboarding plan: Please try again in a few moments."
                )
            }
        }
    }

    /**
     * Multi-turn chat message generation using gemini-3.5-flash for general recruiting assistant.
     * Supports Candidate Interview Simulation mode!
     */
    suspend fun getChatResponse(
        userMessage: String,
        messageHistory: List<ChatMessageEntity>,
        isSimulationMode: Boolean,
        activeRoleDetails: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Error: Gemini API key is not configured. Please configure it in the Secrets panel."
        }

        val systemPrompt = if (isSimulationMode) {
            """
                You are currently in CANDIDATE SIMULATION MODE.
                You are a highly qualified candidate applying for the job role defined below:
                $activeRoleDetails
                
                The user is the Hiring Manager or Recruiter conducting your interview.
                Your job is to stay in character completely as the candidate! Answer their behavioral, technical, or exploratory questions naturally, realistically, and with professional posture.
                Include slight human touches (e.g., occasional pauses, realistic project examples, and asking clarifying questions if appropriate).
                Do not break character, and do not explain that you are an AI. Give realistic responses based on the candidate profile.
            """.trimIndent()
        } else {
            """
                You are "Recruiter Companion", a seasoned Talent Acquisition Consultant and Recruiting Coach.
                Your job is to assist the user (a hiring manager or recruiter) in brainstorming, refining role descriptions, identifying critical hard/soft skills, structuring interview panels, writing outreach emails, or practicing role simulations.
                
                Keep your answers helpful, highly professional, structured, and action-oriented. Feel free to use lists and formatting to make information easy to digest.
                Be conversational and warm.
            """.trimIndent()
        }

        // Build contents history
        val contents = mutableListOf<Content>()
        
        // Add previous history
        messageHistory.forEach { msg ->
            val roleName = if (msg.role == "user") "user" else "model"
            contents.add(Content(role = roleName, parts = listOf(Part(text = msg.message))))
        }
        
        // Add the current user message
        contents.add(Content(role = "user", parts = listOf(Part(text = userMessage))))

        val request = GenerateContentRequest(
            contents = contents,
            generationConfig = GenerationConfig(
                temperature = if (isSimulationMode) 0.8f else 0.7f
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        try {
            // Using gemini-3.5-flash for general chat as requested
            val response = RetrofitClient.service.generateContent("gemini-3.5-flash", apiKey, request)
            val parts = response.candidates?.firstOrNull()?.content?.parts
            val responseText = parts?.filter { it.thought != true }?.mapNotNull { it.text }?.joinToString("") ?: ""
            responseText.ifBlank { "I am sorry, I couldn't process that response." }
        } catch (e: Exception) {
            "Error: ${e.localizedMessage ?: "Failed to reach the Recruiting assistant."}"
        }
    }

    private fun parseAssetsTriple(text: String, title: String): Triple<String, String, String> {
        var jd = ""
        var guide = ""
        var onboard = ""

        try {
            val jdStartIndex = text.indexOf("[START_JD]")
            val guideStartIndex = text.indexOf("[START_GUIDE]")
            val onboardStartIndex = text.indexOf("[START_ONBOARDING]")

            val indices = listOf(
                Triple("[START_JD]", jdStartIndex, 0),
                Triple("[START_GUIDE]", guideStartIndex, 1),
                Triple("[START_ONBOARDING]", onboardStartIndex, 2)
            ).filter { it.second != -1 }.sortedBy { it.second }

            if (indices.size == 3) {
                for (i in 0 until 3) {
                    val current = indices[i]
                    val start = current.second + current.first.length
                    val end = if (i < 2) indices[i + 1].second else text.length
                    val content = text.substring(start, end).trim()
                    
                    when (current.third) {
                        0 -> jd = content
                        1 -> guide = content
                        2 -> onboard = content
                    }
                }
            } else {
                // Fallback splitting if parsing gets confused
                val jdIndex = text.indexOf("[START_JD]")
                val guideIndex = text.indexOf("[START_GUIDE]")
                val onboardIndex = text.indexOf("[START_ONBOARDING]")

                jd = if (jdIndex != -1) {
                    val end = if (guideIndex != -1) guideIndex else if (onboardIndex != -1) onboardIndex else text.length
                    text.substring(jdIndex + "[START_JD]".length, end).trim()
                } else {
                    "Failed to parse Job Description. Here is the raw response:\n\n$text"
                }

                guide = if (guideIndex != -1) {
                    val end = if (onboardIndex != -1) onboardIndex else text.length
                    text.substring(guideIndex + "[START_GUIDE]".length, end).trim()
                } else {
                    "Failed to parse Interview Guide. Here is the raw response:\n\n$text"
                }

                onboard = if (onboardIndex != -1) {
                    text.substring(onboardIndex + "[START_ONBOARDING]".length).trim()
                } else {
                    "### Onboarding Milestones\n* **Day 1-30**: Integrate with team, complete initial setups, shadow existing processes.\n* **Day 31-60**: Own small sub-modules, participate in core standups, establish mentorship.\n* **Day 61-90**: Full independent ownership of sprint tasks, initiate architectural suggestions."
                }
            }
        } catch (e: Exception) {
            jd = "Error parsing outputs: ${e.message}"
            guide = "Raw text was:\n\n$text"
            onboard = "Default Onboarding Roadmap"
        }

        return Triple(jd, guide, onboard)
    }

    /**
     * Compares a candidate's resume/CV against the current Job Description using gemini-3.5-flash
     * to perform high-speed matching and alignment scoring.
     */
    suspend fun analyzeResumeWithGemini(
        resumeText: String,
        activeJd: String
    ): Triple<String, String, String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext Triple(
                "Extracted Candidate Name",
                "Error: Gemini API key is not configured. Please enter your API key securely into the Secrets panel in AI Studio.",
                "0"
            )
        }

        val systemPrompt = """
            You are an expert technical interviewer and recruitment AI agent.
            Your task is to analyze the candidate's resume/CV provided below and compare it against the active Job Description (JD).
            
            Evaluate candidate's qualifications, tech stack alignment, experience gaps, and overall suitability.
            
            Provide the following three structured outputs:
            1) Extracted Candidate Full Name (keep it short, 1-3 words).
            2) A professional alignment analysis report in markdown including:
               - **Aesthetic Match Score Summary**
               - **Key Strengths** (bullet points of why they align)
               - **Experience Gaps & Red Flags** (bullet points of what's missing)
               - **Suggested Custom Behavioral/Technical Interview Questions** (3 tailored questions based on their resume vs the active JD)
            3) An integer compatibility score from 0 to 100.
            
            IMPORTANT: You MUST format your response using the exact markers:
            [START_NAME]
            candidate name
            [START_REPORT]
            markdown report
            [START_SCORE]
            integer score
            Do not output anything else outside of these tags.
        """.trimIndent()

        val prompt = """
            --- ACTIVE JOB DESCRIPTION ---
            $activeJd
            
            --- CANDIDATE RESUME ---
            $resumeText
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(temperature = 0.5f),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        try {
            val response = RetrofitClient.service.generateContent("gemini-3.5-flash", apiKey, request)
            val parts = response.candidates?.firstOrNull()?.content?.parts
            val responseText = parts?.filter { it.thought != true }?.mapNotNull { it.text }?.joinToString("") ?: ""
            
            var name = "Extracted Candidate"
            var report = "Analysis failed to parse."
            var score = "70"

            val nameStart = responseText.indexOf("[START_NAME]")
            val reportStart = responseText.indexOf("[START_REPORT]")
            val scoreStart = responseText.indexOf("[START_SCORE]")

            if (nameStart != -1 && reportStart != -1) {
                name = responseText.substring(nameStart + "[START_NAME]".length, reportStart).trim()
            }
            if (reportStart != -1 && scoreStart != -1) {
                report = responseText.substring(reportStart + "[START_REPORT]".length, scoreStart).trim()
            }
            if (scoreStart != -1) {
                score = responseText.substring(scoreStart + "[START_SCORE]".length).trim()
            }

            Triple(name, report, score)
        } catch (e: Exception) {
            android.util.Log.e("RecruitmentRepository", "Resume analysis failed: ${e.localizedMessage}", e)
            Triple(
                "Error Candidate",
                "Failed to analyze resume: ${e.localizedMessage}",
                "0"
            )
        }
    }
}
