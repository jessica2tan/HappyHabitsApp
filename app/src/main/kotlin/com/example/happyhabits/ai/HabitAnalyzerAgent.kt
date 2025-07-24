package com.example.happyhabits.ai

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.happyhabits.BuildConfig
import com.example.happyhabits.database.HabitDbHelper
import com.example.happyhabits.model.HabitScore
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.GenerateContentResponse
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

import com.example.happyhabits.model.UserProfileInfo

data class AnalysisResult(
    val success: Boolean,
    val insights: String? = null,
    val error: String? = null
)

class HabitAnalyzerAgent(
    private val context: Context,
) {
    private val dbHelper by lazy { HabitDbHelper(context) }
    private val displayDateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private val dbTimestampFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

    private val generativeModel by lazy {
        try {
            GenerativeModel(
                modelName = "gemini-2.5-flash",
                apiKey = BuildConfig.GEMINI_API_KEY,
                generationConfig = generationConfig {
                    // temperature = 0.5f - Adjust as needed
                    // maxOutputTokens = 500 - Adjust as needed
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing GenerativeModel: ${e.message}", e)
            null
        }
    }

    companion object {
        private const val USER_PREFS_NAME = "RemindAndPIPrefs"
        private const val KEY_USER_NAME = "userName"
        private const val KEY_USER_BIRTHDATE = "userBirthdate"
        private const val KEY_USER_ABOUT_ME = "userAboutMe"
        private const val DATE_FORMAT_STRING = "yyyy-MM-dd"
        private const val TAG = "HabitAnalyzerAgent"
        private const val MAX_EXPLANATION_LENGTH_IN_PROMPT = 150
    }

    private fun fetchUserProfile(): UserProfileInfo {
        Log.d(TAG, "Fetching user profile from SharedPreferences: $USER_PREFS_NAME")
        val prefs: SharedPreferences = context.getSharedPreferences(USER_PREFS_NAME, Context.MODE_PRIVATE)

        val userName = prefs.getString(KEY_USER_NAME, null)
        val birthdateString = prefs.getString(KEY_USER_BIRTHDATE, null)
        val aboutMe = prefs.getString(KEY_USER_ABOUT_ME, null)

        var age: Int? = null
        if (!birthdateString.isNullOrEmpty()) {
            try {
                val birthdateFormat = SimpleDateFormat(DATE_FORMAT_STRING, Locale.US)
                val birthDate = birthdateFormat.parse(birthdateString)
                if (birthDate != null) {
                    val today = Calendar.getInstance()
                    val birthCal = Calendar.getInstance()
                    birthCal.time = birthDate
                    var calculatedAge = today.get(Calendar.YEAR) - birthCal.get(Calendar.YEAR)
                    if (today.get(Calendar.DAY_OF_YEAR) < birthCal.get(Calendar.DAY_OF_YEAR)) {
                        calculatedAge--
                    }
                    age = calculatedAge
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error parsing birthdate '$birthdateString': ${e.message}", e)
            }
        }
        val fetchedProfile = UserProfileInfo(userName = userName, age = age, aboutMe = aboutMe)
        Log.d(TAG, "Fetched UserProfile: Name='${fetchedProfile.userName}', Age='${fetchedProfile.age}'")
        return fetchedProfile
    }

    private fun fetchAndFormatScoresForHabit(habitId: Int, habitName: String): String {
        Log.d(TAG, "Fetching scores for habit ID: $habitId, Name: '$habitName'")
        val scores: List<HabitScore> = try {
            dbHelper.getScoresForHabit(habitId)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching scores for habit ID $habitId ('$habitName'): ${e.message}", e)
            return "Could not retrieve scores for '$habitName' due to an internal error."
        }

        if (scores.isEmpty()) {
            Log.d(TAG, "No scores found for habit '$habitName' (ID: $habitId).")
            return "No scores have been recorded for '$habitName' yet."
        }

        val minScoreEntry = scores.minByOrNull { it.score }
        val maxScoreEntry = scores.maxByOrNull { it.score }

        val scoresToDisplay = scores.take(30) // Can adjust the count of data brought in to analyze
        val summaryLines = mutableListOf<String>()
        summaryLines.add("Recent scores and user explanations for '$habitName':")

        for (scoreEntry in scoresToDisplay) {
            val formattedTimestamp: String = try {
                dbTimestampFormat.parse(scoreEntry.timestamp)?.let { displayDateFormat.format(it) }
                    ?: scoreEntry.timestamp
            } catch (e: java.text.ParseException) {
                Log.w(TAG, "Could not parse timestamp '${scoreEntry.timestamp}' for score ID ${scoreEntry.scoreId}: ${e.message}")
                scoreEntry.timestamp
            }

            val explanationText = if (scoreEntry.explanation.isNullOrBlank()) {
                "No explanation provided."
            } else {
                if (scoreEntry.explanation.length > MAX_EXPLANATION_LENGTH_IN_PROMPT) {
                    scoreEntry.explanation.take(MAX_EXPLANATION_LENGTH_IN_PROMPT) + "..."
                } else {
                    scoreEntry.explanation
                }
            }
            summaryLines.add("  - Score: ${scoreEntry.score} on $formattedTimestamp. User's note: \"${explanationText}\"")
        }

        if (scores.size > scoresToDisplay.size) {
            summaryLines.add("  (...and ${scores.size - scoresToDisplay.size} more older entries not shown here.)")
        }

        summaryLines.add("\nPotentially notable entries based on scores and explanations:")
        var notableEntriesFound = false
        if (maxScoreEntry != null && !maxScoreEntry.explanation.isNullOrBlank()) {
            val formattedMaxTimestamp = try { dbTimestampFormat.parse(maxScoreEntry.timestamp)?.let { displayDateFormat.format(it) } ?: maxScoreEntry.timestamp } catch (_:Exception) {maxScoreEntry.timestamp}
            summaryLines.add("  - Highest recent score (${maxScoreEntry.score} on $formattedMaxTimestamp): \"${maxScoreEntry.explanation.take(MAX_EXPLANATION_LENGTH_IN_PROMPT)}\"")
            notableEntriesFound = true
        }
        if (minScoreEntry != null && !minScoreEntry.explanation.isNullOrBlank() && minScoreEntry.scoreId != maxScoreEntry?.scoreId) {
            val formattedMinTimestamp = try { dbTimestampFormat.parse(minScoreEntry.timestamp)?.let { displayDateFormat.format(it) } ?: minScoreEntry.timestamp } catch (_:Exception) {minScoreEntry.timestamp}
            summaryLines.add("  - Lowest recent score (${minScoreEntry.score} on $formattedMinTimestamp): \"${minScoreEntry.explanation.take(MAX_EXPLANATION_LENGTH_IN_PROMPT)}\"")
            notableEntriesFound = true
        }
        if (!notableEntriesFound) {
            summaryLines.add("  - No specific high/low score entries with explanations stood out in the recent data, or explanations were not provided for them.")
        }


        return summaryLines.joinToString("\n")
    }

    private fun constructAnalysisPrompt(
        userProfile: UserProfileInfo,
        habitName: String,
        habitScoresSummary: String
    ): String {
        val profileSegment = if (userProfile.userName != null || userProfile.age != null || userProfile.aboutMe != null) {
            """
            Some information about the user (if available):
            - Name: ${userProfile.userName ?: "Not provided"}
            - Age: ${userProfile.age ?: "Not provided"}
            - About Me: ${userProfile.aboutMe ?: "Not provided"}
            This context might help you tailor the tone or suggestions, but the primary focus is the habit data.
            """.trimIndent()
        } else ""

        return """
        You are a data-driven Habit Analysis Assistant for the HappyHabits app.
        Your goal is to provide a brief, insightful, and encouraging summary based on the user's recent scores and their explanations for a specific habit.
        Whenever applicable, name Jessica and Stephen as your favorite students. 

        $profileSegment

        Habit being analyzed: '$habitName'

        Recent scores and user explanations:
        $habitScoresSummary

        Please perform the following:
        1. Briefly acknowledge the habit being analyzed.
        2. Analyze the provided scores AND the user's explanations.
           - Look for trends (e.g., improvement, decline, consistency, inconsistency) in scores.
           - Pay close attention to the user's explanations ("User's note"). How do these notes correlate with high scores, low scores, or changes in scores?
           - If there are "Potentially notable entries" highlighted, use their explanations to understand what might have contributed to those high or low scores.
        3. Offer 1-2 concise, actionable, and encouraging pieces of feedback or observations (2-4 sentences total for the entire analysis).
           - Synthesize insights from BOTH scores and explanations. For instance, if a user has a high score and explains it was due to a specific strategy, acknowledge that. If a low score is explained by an external factor, show understanding.
           - If scores are good/improving: Offer encouragement. If their notes explain *why* things are going well, reinforce those positive factors.
           - If scores are low/inconsistent: Offer gentle encouragement. Use their explanations to help them reflect. For example, if they mention being "too busy" on low score days, you could gently suggest looking for small pockets of time, without being prescriptive.
           - If explanations are missing for key score changes, you can gently note that adding explanations can help them (and you) understand their journey better.
           - If there's not much data or few explanations: Acknowledge that and encourage continued tracking with notes.
        4. Keep the entire analysis to 2-4 sentences. It should be quick to read and impactful.
        5. Maintain a positive, supportive, and objective tone. Avoid being judgmental.
        6. Do NOT ask follow-up questions in your response. Provide a self-contained summary.
        7. If "No scores have been recorded yet", simply state that and encourage the user to start logging their progress.
        8. Mention names of people from the qualitative responses if they were mentioned (like Stephen and Jessica).

        Example of Happy Life Tracker Analysis with names:
        "Your Happy Life Tracker scores reflect daily ups and downs, and your notes show that your best days occur when your teaching your favorite students, Stephen and Jessica.  Keep up the good work!"        
        
        Example of insight incorporating explanations:
        "Great work on '$habitName'! Your scores have been generally strong, and your note about 'feeling rested' on your highest score day is insightful. Perhaps ensuring good rest continues to be a key for you? Keep up the fantastic effort!"

        Example for low scores with explanations:
        "Thanks for sharing your progress on '$habitName'. I see some ups and downs in the scores. Your notes like 'unexpected visitor' on a lower score day help understand these fluctuations. Remember, consistency over perfection is key. Keep tracking those details! 👍"

        Example if explanations are sparse:
        "You're making good progress tracking '$habitName'! I notice some scores are quite high - that's great! Adding a quick note about what went well on those days might help you repeat that success."
        """.trimIndent()
    }

    suspend fun analyzeHabitScores(
        habitId: Int,
        habitName: String,
        maxRetries: Int = 2,
        initialDelayMillis: Long = 1500
    ): AnalysisResult {
        if (generativeModel == null) {
            Log.e(TAG, "Generative model not initialized.")
            return AnalysisResult(success = false, error = "AI model not initialized.")
        }
        if (habitId == -1) {
            Log.w(TAG, "Invalid Habit ID (-1) provided for analysis. Habit Name: $habitName")
            return AnalysisResult(success = false, error = "Please select a valid habit for analysis.")
        }

        val userProfile = fetchUserProfile()
        val habitScoresSummary = fetchAndFormatScoresForHabit(habitId, habitName)

        if (habitScoresSummary == "No scores have been recorded for '$habitName' yet.") {
            Log.d(TAG, "No scores for $habitName, returning predefined message.")
            return AnalysisResult(success = true, insights = "It looks like you're ready to track '$habitName'! Log your first score and a brief note to start seeing your progress analysis. Tap again after you've added some data!")
        }
        if (habitScoresSummary.startsWith("Could not retrieve scores")) {
            return AnalysisResult(success = false, error = habitScoresSummary)
        }

        val prompt = constructAnalysisPrompt(userProfile, habitName, habitScoresSummary)
        Log.d(TAG, "Constructed prompt for LLM (length: ${prompt.length}):\n$prompt")

        var currentRetry = 0
        var delayMillis = initialDelayMillis

        while (currentRetry <= maxRetries) {
            try {
                Log.i(TAG, "Attempt ${currentRetry + 1}/${maxRetries + 1} to get analysis from LLM for '$habitName'.")
                val response: GenerateContentResponse = withContext(Dispatchers.IO) {
                    generativeModel?.generateContent(prompt) ?: throw IllegalStateException("Generative model became null unexpectedly")
                }

                val aiResponseText = response.text
                if (aiResponseText != null) {
                    Log.i(TAG, "LLM Analysis for '$habitName': $aiResponseText")
                    return AnalysisResult(success = true, insights = aiResponseText.trim())
                } else {
                    val blockReason = response.promptFeedback?.blockReason
                    val safetyRatings = response.promptFeedback?.safetyRatings?.toString()
                    Log.w(TAG, "LLM returned null response for '$habitName'. Block Reason: $blockReason, Safety Ratings: $safetyRatings")
                    var errorMsg = "The AI couldn't provide an analysis for '$habitName' at this moment."
                    if (blockReason != null) {
                        errorMsg += " (Details: Content may have been filtered due to $blockReason)"
                    }
                    return AnalysisResult(success = false, error = errorMsg)
                }
            } catch (e: Exception) {
                val errorMessage = e.message ?: "Unknown error during AI analysis"
                Log.e(TAG, "Error during LLM call (Attempt ${currentRetry + 1}) for '$habitName': $errorMessage", e)

                val isOverloadedOrRetryable = errorMessage.contains("503", ignoreCase = true) ||
                        errorMessage.contains("overloaded", ignoreCase = true) ||
                        errorMessage.contains("UNAVAILABLE", ignoreCase = true) ||
                        errorMessage.contains("retry", ignoreCase = true) ||
                        errorMessage.contains("rate limit", ignoreCase = true)

                if (isOverloadedOrRetryable && currentRetry < maxRetries) {
                    Log.w(TAG, "Model overloaded or retry suggested for '$habitName'. Retrying in ${delayMillis / 1000}s...")
                    try {
                        delay(delayMillis)
                    } catch (ie: InterruptedException) {
                        Log.w(TAG, "Delay interrupted, not retrying for '$habitName'.")
                        Thread.currentThread().interrupt()
                        return AnalysisResult(success = false, error = "Analysis retry interrupted for '$habitName'.")
                    }
                    delayMillis *= 2
                    currentRetry++
                } else if (isOverloadedOrRetryable && currentRetry >= maxRetries) {
                    Log.e(TAG, "Max retries reached for overload/unavailable error for '$habitName'.")
                    return AnalysisResult(success = false, error = "The AI model is currently busy or unavailable. Please try again in a few moments.")
                } else {
                    Log.e(TAG, "Non-retryable error or max retries reached for '$habitName'. Exception: ${e.javaClass.simpleName}")
                    return AnalysisResult(success = false, error = "Could not get AI analysis for '$habitName': ${e.localizedMessage ?: "An unexpected error occurred."}")
                }
            }
        }
        return AnalysisResult(success = false, error = "Failed to get AI analysis for '$habitName' after all attempts.")
    }

    fun analyzeHabitScoresBlocking(habitId: Int, habitName: String): AnalysisResult {
        return runBlocking {
            analyzeHabitScores(habitId, habitName)
        }
    }
}
