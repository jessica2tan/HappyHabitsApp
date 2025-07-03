package com.example.happyhabits

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.ai.client.generativeai.GenerativeModel // Example import, check official docs
import kotlinx.coroutines.launch

class AIConvActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var sendButton: Button // Assuming you'll add a send button
    private lateinit var inputEditText: EditText // Assuming an input field
    private lateinit var responseTextView: TextView // Assuming a field to display Gemini's response

    // IMPORTANT: Store your API key securely.
    // Avoid hardcoding it directly in the source code for production apps.
    // Consider using Gradle's buildConfigField, a local.properties file, or a secure backend.
    // For this example, we'll use a placeholder.
    private val GEMINI_API_KEY = "YOUR_GEMINI_API_KEY" // REPLACE WITH YOUR ACTUAL KEY

    private var generativeModel: GenerativeModel? = null // Placeholder for the Gemini model

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_aiconv) // Your XML layout file

        toolbar = findViewById(R.id.toolbar_aiconv)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Habit Insights AI"
        // supportActionBar?.setDisplayHomeAsUpEnabled(true) // If you want a back button

        bottomNavigationView = findViewById(R.id.bottom_navigation_aiconv)
        // TODO: Set selected item if applicable:
        // bottomNavigationView.selectedItemId = R.id.navigation_ai_chat
        setupBottomNavigationBar()

        // --- UI Elements for Chat (Example - Add these to your activity_aiconv.xml) ---
        // sendButton = findViewById(R.id.buttonSendQuery)
        // inputEditText = findViewById(R.id.editTextQuery)
        // responseTextView = findViewById(R.id.textViewAIResponse)

        // Initialize the Gemini Model (basic example)
        try {
            generativeModel = GenerativeModel(
                modelName = "gemini-pro", // Or your desired model
                apiKey = GEMINI_API_KEY
            )
        } catch (e: Exception) {
            Log.e("AIConvActivity", "Error initializing Gemini Model: ${e.message}", e)
            Toast.makeText(this, "Error initializing AI. Check API Key and dependencies.", Toast.LENGTH_LONG).show()
            // Potentially disable AI features if initialization fails
        }


        // --- Example: Send Button Click Listener ---
        // sendButton.setOnClickListener {
        //     val userQuery = inputEditText.text.toString().trim()
        //     if (userQuery.isNotEmpty() && generativeModel != null) {
        //         fetchHabitInsights(userQuery)
        //     } else if (generativeModel == null) {
        //         Toast.makeText(this, "AI Model not initialized.", Toast.LENGTH_SHORT).show()
        //     } else {
        //         Toast.makeText(this, "Please enter a question.", Toast.LENGTH_SHORT).show()
        //     }
        // }
    }

    private fun setupBottomNavigationBar() {
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    startActivity(Intent(this, HomeActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    finish()
                    true
                }
                R.id.navigation_record_data -> {
                    startActivity(Intent(this, AddDataActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    finish()
                    true
                }
                R.id.navigation_add_habit -> {
                    startActivity(Intent(this, AddHabitActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
                    finish()
                    true
                }
                // Assuming you add an ID for AI Conversation in your menu:
                // R.id.navigation_ai_conv -> {
                //    true // Already on this screen
                // }
                else -> false
            }
        }
    }

    private fun fetchHabitInsights(userQuery: String) {
        // This is where you'll construct your prompt and interact with the Gemini API
        lifecycleScope.launch { // Use coroutines for network operations
            try {
                // 1. Fetch data from your SQL tables (you'll need your HabitDbHelper here)
                //    Example: val allHabits = dbHelper.getAllHabits()
                //    Example: val allScores = dbHelper.getAllScores()

                // 2. Format this data into a string or structure that Gemini can understand.
                //    val habitsDataString = allHabits.joinToString("\n") { it.name }
                //    val scoresDataString = allScores.joinToString("\n") { "Habit: ${it.habitName}, Score: ${it.score}, Notes: ${it.explanation}" }

                // 3. Construct the "well-engineered prompt"
                //    This is the core part!
                val prompt = """
                    You are a helpful AI assistant designed to provide insights on user habit data.
                    The user's habits are:
                    $ {/* habitsDataString (or a more structured representation) */}

                    The user's recorded scores and notes are:
                    $ {/* scoresDataString (or a more structured representation) */}

                    Based on this data, please answer the following question or provide insights on:
                    "$userQuery"

                    Provide clear, actionable advice if possible.
                """.trimIndent()

                Log.d("AIConvActivity", "Sending prompt to Gemini: $prompt")
                // responseTextView.text = "Fetching insights..." // Update UI

                // 4. Make the API call
                val response = generativeModel?.generateContent(prompt) // This is a simplified call, refer to SDK docs

                // 5. Process and display the response
                val insightText = response?.text ?: "No response or error."
                Log.d("AIConvActivity", "Gemini Response: $insightText")
                // responseTextView.text = insightText // Update UI

            } catch (e: Exception) {
                Log.e("AIConvActivity", "Error fetching insights from Gemini: ${e.message}", e)
                // responseTextView.text = "Error: Could not get insights." // Update UI
                Toast.makeText(this@AIConvActivity, "Error communicating with AI.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // --- Handling API Key Securely (Important!) ---
    // The method above where GEMINI_API_KEY is a direct string is NOT secure for production.
    //
    // Option 1: BuildConfig (Good for keys you don't mind being in the compiled APK)
    //    a. Add to your build.gradle (Module :app):
    //       android {
    //           ...
    //           defaultConfig {
    //               ...
    //               buildConfigField "String", "GEMINI_API_KEY", "\"YOUR_ACTUAL_API_KEY\""
    //           }
    //       }
    //    b. In your Kotlin code:
    //       private val GEMINI_API_KEY = BuildConfig.GEMINI_API_KEY
    //
    // Option 2: local.properties (Better for keeping keys out of version control)
    //    a. Create/Open local.properties in your project's root directory (add it to .gitignore)
    //       GEMINI_API_KEY="YOUR_ACTUAL_API_KEY"
    //    b. Add to your build.gradle (Module :app):
    //       Properties properties = new Properties()
    //       if (project.rootProject.file('local.properties').exists()) {
    //           properties.load(project.rootProject.file('local.properties').newDataInputStream())
    //       }
    //       android {
    //           ...
    //           defaultConfig {
    //               ...
    //               buildConfigField "String", "GEMINI_API_KEY", "\"${properties.getProperty('GEMINI_API_KEY', '')}\""
    //           }
    //       }
    //    c. In your Kotlin code (same as BuildConfig):
    //       private val GEMINI_API_KEY = BuildConfig.GEMINI_API_KEY
    //
    // Option 3: Backend Proxy (Most Secure for production)
    //    Your app calls your own backend server, and your server securely stores the API key
    //    and makes the call to the Gemini API. This keeps the key completely off the client device.
    //    This is more complex to set up.

    // Remember to implement fetching data from your HabitDbHelper
    // private val dbHelper by lazy { HabitDbHelper(this) } // Example instantiation

    override fun onSupportNavigateUp(): Boolean {
        // Handle the Up button (back arrow) if you enable it in the toolbar
        // finish()
        // return true
        return super.onSupportNavigateUp()
    }
}