package com.example.data

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseService {
    private const val TAG = "FirebaseService"
    
    var isAvailable: Boolean = false
        private set

    fun initialize(context: Context) {
        // 1. Try default initialization (requires google-services.json)
        try {
            val app = FirebaseApp.initializeApp(context)
            if (app != null) {
                // Verify instances are accessible
                FirebaseAuth.getInstance()
                FirebaseFirestore.getInstance()
                isAvailable = true
                Log.d(TAG, "Firebase initialized successfully via google-services.json!")
                return
            }
        } catch (e: Exception) {
            Log.d(TAG, "Default Firebase initialization failed: ${e.localizedMessage}. Trying custom configuration...")
        }

        // 2. Try initializing via BuildConfig (from .env via Secrets panel)
        try {
            val apiKey = try { BuildConfig.FIREBASE_API_KEY } catch (e: Throwable) { "" }
            val appId = try { BuildConfig.FIREBASE_APPLICATION_ID } catch (e: Throwable) { "" }
            val projectId = try { BuildConfig.FIREBASE_PROJECT_ID } catch (e: Throwable) { "" }

            if (!apiKey.isNullOrBlank() && !appId.isNullOrBlank() && !projectId.isNullOrBlank() && 
                apiKey != "null" && appId != "null" && projectId != "null" &&
                !apiKey.startsWith("YOUR_") && !appId.startsWith("YOUR_")) {
                
                val options = FirebaseOptions.Builder()
                    .setApiKey(apiKey)
                    .setApplicationId(appId)
                    .setProjectId(projectId)
                    .build()
                
                val app = FirebaseApp.initializeApp(context, options)
                if (app != null) {
                    FirebaseAuth.getInstance()
                    FirebaseFirestore.getInstance()
                    isAvailable = true
                    Log.d(TAG, "Firebase initialized successfully via dynamic .env configuration!")
                    return
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Dynamic Firebase initialization via BuildConfig failed: ${e.localizedMessage}", e)
        }

        // 3. Try initializing via locally saved credentials (entered via UI)
        try {
            val prefs = context.getSharedPreferences("firebase_prefs", Context.MODE_PRIVATE)
            val apiKey = prefs.getString("api_key", null)
            val appId = prefs.getString("app_id", null)
            val projectId = prefs.getString("project_id", null)

            if (!apiKey.isNullOrBlank() && !appId.isNullOrBlank() && !projectId.isNullOrBlank()) {
                val options = FirebaseOptions.Builder()
                    .setApiKey(apiKey)
                    .setApplicationId(appId)
                    .setProjectId(projectId)
                    .build()
                
                val app = FirebaseApp.initializeApp(context, options)
                if (app != null) {
                    FirebaseAuth.getInstance()
                    FirebaseFirestore.getInstance()
                    isAvailable = true
                    Log.d(TAG, "Firebase initialized successfully via saved custom UI credentials!")
                    return
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Dynamic Firebase initialization via UI Prefs failed: ${e.localizedMessage}", e)
        }

        isAvailable = false
        Log.w(TAG, "All Firebase initialization paths failed. Falling back to Local Sandbox Mode.")
    }

    // Allow re-initializing dynamically from the UI
    fun reinitializeWithCredentials(context: Context, apiKey: String, appId: String, projectId: String): Boolean {
        try {
            // First clear any existing app if possible
            try {
                FirebaseApp.getInstance()?.delete()
            } catch (e: Exception) {}

            val options = FirebaseOptions.Builder()
                .setApiKey(apiKey)
                .setApplicationId(appId)
                .setProjectId(projectId)
                .build()

            val app = FirebaseApp.initializeApp(context, options)
            if (app != null) {
                // Verify
                FirebaseAuth.getInstance()
                FirebaseFirestore.getInstance()
                
                // Save to shared preferences
                context.getSharedPreferences("firebase_prefs", Context.MODE_PRIVATE).edit()
                    .putString("api_key", apiKey)
                    .putString("app_id", appId)
                    .putString("project_id", projectId)
                    .apply()

                isAvailable = true
                Log.d(TAG, "Firebase dynamically configured and saved via UI successfully!")
                return true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to reinitialize Firebase dynamically: ${e.localizedMessage}", e)
        }
        return false
    }

    fun clearSavedCredentials(context: Context) {
        context.getSharedPreferences("firebase_prefs", Context.MODE_PRIVATE).edit().clear().apply()
        try {
            FirebaseApp.getInstance()?.delete()
        } catch (e: Exception) {}
        isAvailable = false
    }

    val auth: FirebaseAuth?
        get() = if (isAvailable) FirebaseAuth.getInstance() else null

    val firestore: FirebaseFirestore?
        get() = if (isAvailable) FirebaseFirestore.getInstance() else null
}

