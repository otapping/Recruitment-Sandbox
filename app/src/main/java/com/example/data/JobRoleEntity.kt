package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "job_roles")
data class JobRoleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int = 0, // Scope history by User
    val title: String,
    val rawNotes: String,
    val jobDescription: String,
    val interviewGuide: String,
    val onboardingPlan: String = "",
    val tone: String = "Professional",
    val guideLength: Int = 10,
    val culture: String = "Standard",
    val workPolicy: String = "Hybrid",
    val targetLevel: String = "Senior",
    val salaryMin: Int = 100000,
    val salaryMax: Int = 150000,
    val isBookmarked: Boolean = false,
    val skillsTags: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val onboardingCompletedTasks: String = "",
    val candidateName: String = "",
    val candidateNotes: String = "",
    val candidateScores: String = "",
    val customInMailTemplate: String = "",
    val customEmailInviteTemplate: String = ""
)
