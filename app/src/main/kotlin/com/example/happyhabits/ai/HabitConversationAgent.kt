package com.example.happyhabits.ai

import android.content.Context
import android.content.SharedPreferences
import android.database.Cursor
import android.util.Log
import com.example.happyhabits.BuildConfig
import com.example.happyhabits.database.HabitContract
import com.example.happyhabits.database.HabitDbHelper
import com.example.happyhabits.model.HabitScore
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.Content
import com.google.ai.client.generativeai.type.GenerateContentResponse
import com.google.ai.client.generativeai.type.TextPart
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Calendar

import com.example.happyhabits.model.UserProfileInfo


data class ConversationMessage(
    val role: String,
    val text: String
)

data class ConversationResult(
    val success: Boolean,
    val response: String? = null,
    val error: String? = null
)

class HabitConversationAgent(
    private val context: Context,
) {
    private val dbHelper by lazy { HabitDbHelper(context) }
    private val displayDateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private val dbTimestampFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    private val generativeModel by lazy {
        try {
            GenerativeModel(
                modelName = "gemini-1.5-flash-latest",
                apiKey = BuildConfig.GEMINI_API_KEY,
                generationConfig = generationConfig {
                    // Adjust if Needed: temperature = 0.7f
                    // Adjust if Needed: maxOutputTokens = 1500
                }
            )
        } catch (e: Exception) {
            Log.e("HabitConvAgent", "Error initializing GenerativeModel: ${e.message}", e)
            null
        }
    }

    companion object {
        private const val USER_PREFS_NAME = "RemindAndPIPrefs" // Matches PREFS_NAME in Java
        private const val KEY_USER_NAME = "userName"
        private const val KEY_USER_BIRTHDATE = "userBirthdate"
        private const val KEY_USER_ABOUT_ME = "userAboutMe"
        private const val DATE_FORMAT_STRING = "yyyy-MM-dd" // Matches DATE_FORMAT_STRING in Java
    }

    private fun fetchUserProfile(): UserProfileInfo {
        Log.d("HabitConvAgent", "Fetching user profile from SharedPreferences: $USER_PREFS_NAME")
        val prefs: SharedPreferences = context.getSharedPreferences(USER_PREFS_NAME, Context.MODE_PRIVATE)

        val userName = prefs.getString(KEY_USER_NAME, null)
        val birthdateString = prefs.getString(KEY_USER_BIRTHDATE, null)
        val aboutMe = prefs.getString(KEY_USER_ABOUT_ME, null)

        var age: Int? = null
        if (!birthdateString.isNullOrEmpty()) {
            try {
                // Use the same date format as in RemindandPIActivity
                val birthdateFormat = SimpleDateFormat(DATE_FORMAT_STRING, Locale.US) // Match Locale if critical, US is often safe for yyyy-MM-dd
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
                    Log.d("HabitConvAgent", "Calculated age: $age for birthdate: $birthdateString")
                }
            } catch (e: Exception) {
                Log.e("HabitConvAgent", "Error parsing birthdate '$birthdateString': ${e.message}", e)
            }
        } else {
            Log.d("HabitConvAgent", "Birthdate string is null or empty.")
        }

        val fetchedProfile = UserProfileInfo(userName = userName, age = age, aboutMe = aboutMe)
        Log.d("HabitConvAgent", "Fetched UserProfile: Name='${fetchedProfile.userName}', Age='${fetchedProfile.age}', About='${fetchedProfile.aboutMe}'")
        return fetchedProfile
    }

    @Suppress("Range")
    private fun fetchGeneralHabitsSummary(): String? {
        val db = dbHelper.readableDatabase
        var cursor: Cursor? = null
        val habitSummaryLines = mutableListOf<String>()

        try {
            cursor = db.query(
                HabitContract.HabitEntry.TABLE_NAME,
                arrayOf(
                    HabitContract.HabitEntry._ID,
                    HabitContract.HabitEntry.COLUMN_NAME_NAME,
                    HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION,
                    HabitContract.HabitEntry.COLUMN_NAME_GOAL
                ),
                null, null, null, null,
                "${HabitContract.HabitEntry.COLUMN_NAME_NAME} ASC"
            )

            cursor?.use { c ->
                val nameIndex = c.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_NAME)
                val descriptionIndex = c.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION)
                val goalIndex = c.getColumnIndexOrThrow(HabitContract.HabitEntry.COLUMN_NAME_GOAL)

                while (c.moveToNext()) {
                    val name = c.getString(nameIndex) ?: "Unnamed Habit"
                    val description = c.getString(descriptionIndex) ?: ""
                    val goal = c.getString(goalIndex) ?: "Not specified"

                    val descSnippet = description.take(40) + if (description.length > 40) "..." else ""
                    val goalSnippet = goal.take(30) + if (goal.length > 30) "..." else ""
                    habitSummaryLines.add("- '$name' (Goal: $goalSnippet): $descSnippet")
                }
            }
        } catch (e: Exception) {
            Log.e("HabitConvAgent", "Error fetching habits summary from DB: ${e.message}", e)
            return "Could not retrieve habit details due to an error."
        } finally {
            cursor?.close()
        }

        return if (habitSummaryLines.isNotEmpty()) {
            "Currently tracking habits:\n" + habitSummaryLines.joinToString("\n")
        } else {
            "No habits are currently being tracked. You can add new habits in the app!"
        }
    }

    private fun fetchScoresForSpecificHabit(habitName: String): String { // Return type changed to String as per previous good example
        Log.d("HabitConvAgent", "Attempting to fetch scores for specific habit: '$habitName'")

        // 1. Find the habitId for the given habitName.
        val habitId: Int = try {
            // Assuming you added getHabitIdByName to your HabitDbHelper.java
            // If not, you'll need to implement that or use getAllHabits and find it.
            dbHelper.getHabitIdByName(habitName)
        } catch (e: Exception) {
            Log.e("HabitConvAgent", "Error fetching habit ID for '$habitName': ${e.message}", e)
            -1 // Indicate error or not found
        }

        if (habitId == -1) {
            Log.w("HabitConvAgent", "Could not find habit ID for '$habitName'.")
            // Check if the habit name might exist with different casing, if your getHabitIdByName is case-sensitive
            // For now, assume it's not found.
            return "I couldn't find a habit named '$habitName' in your records. Please check the name."
        }
        Log.d("HabitConvAgent", "Found habit ID: $habitId for habit: '$habitName'")

        // 2. Query 'score_table' for scores related to that habitId.
        // 3. Order by Timestamp (e.g., most recent first).
        // These are handled by dbHelper.getScoresForHabit(habitId) from your Java code
        val scores: List<HabitScore> = try {
            dbHelper.getScoresForHabit(habitId) // This method exists in your HabitDbHelper.java
        } catch (e: Exception) {
            Log.e("HabitConvAgent", "Error fetching scores for habit ID $habitId ('$habitName'): ${e.message}", e)
            emptyList()
        }

        if (scores.isEmpty()) {
            Log.d("HabitConvAgent", "No scores found for habit '$habitName' (ID: $habitId).")
            return "No scores have been recorded for '$habitName' yet. Keep up the effort!"
        }
        Log.d("HabitConvAgent", "Found ${scores.size} scores for '$habitName'. Displaying up to 5.")

        // 4. Format a CONCISE summary (e.g., last 3-5 scores with dates).
        val summaryLines = mutableListOf<String>()
        // .take(5) gets the first 5 elements. Since getScoresForHabit already sorts DESC, these are the latest.
        val scoresToDisplay = scores.take(5)

        summaryLines.add("Recent scores for '$habitName':")

        for (scoreEntry in scoresToDisplay) {
            val formattedTimestamp: String = try {
                val dateObject = dbTimestampFormat.parse(scoreEntry.timestamp) // scoreEntry.timestamp is String
                if (dateObject != null) {
                    displayDateFormat.format(dateObject)
                } else {
                    scoreEntry.timestamp // Fallback if parsing returns null
                }
            } catch (e: java.text.ParseException) { // Be specific with exception
                Log.w("HabitConvAgent", "Could not parse timestamp '${scoreEntry.timestamp}' for score ID ${scoreEntry.scoreId}: ${e.message}")
                scoreEntry.timestamp // Fallback to raw timestamp string
            }

            val explanationSnippet = scoreEntry.explanation?.take(40)?.let {
                if (it.length == 40 && scoreEntry.explanation.length > 40) "$it..." else it
            } ?: "N/A"
            summaryLines.add("  - Score: ${scoreEntry.score} on $formattedTimestamp (Note: $explanationSnippet)")
        }

        if (scores.size > scoresToDisplay.size) {
            summaryLines.add("  (...and ${scores.size - scoresToDisplay.size} more older entries)")
        }

        return summaryLines.joinToString("\n")
    }


    private fun constructSystemPrompt(
        userProfile: UserProfileInfo,
        generalHabitsSummary: String?,
        specificHabitAnalysisData: String? = null // For targeted analysis
    ): String {
        val greeting = if (!userProfile.userName.isNullOrBlank() && userProfile.userName != "Valued User") {
            "Hello ${userProfile.userName}! "
        } else {
            ""
        }

        val profileSection = StringBuilder()
        if (userProfile.age != null || !userProfile.aboutMe.isNullOrBlank()) {
            profileSection.append("Here's a little about you to help me personalize suggestions:\n")
            if (userProfile.age != null) profileSection.append("- Age: ${userProfile.age}\n")
            if (!userProfile.aboutMe.isNullOrBlank()) profileSection.append("- About Me: ${userProfile.aboutMe}\n")
        }

        val specificAnalysisPrompt = if (!specificHabitAnalysisData.isNullOrBlank()) {
            "\nLet's focus on this specific habit information you asked about:\n$specificHabitAnalysisData\n"
        } else {
            ""
        }

        return """
        You are Halo, a friendly, uplifting, and encouraging Habit Assistant for the HappyHabits app.
        Your primary purpose is to inspire and guide users towards a healthier and happier life by helping them brainstorm, create, and maintain positive habits.
        Always maintain a positive and supportive demeanor. 😊

        $greeting${profileSection.toString().trim()}

        Current Habits Summary:
        ${generalHabitsSummary ?: "No specific habit data available right now, but I can still help with general questions and habit brainstorming!"}
        $specificAnalysisPrompt
        Guidelines for responding:
        1. Be positive, empathetic, and encouraging. Your tone should be like a supportive friend.
        2. Your main goal is to help the user brainstorm and define new habits.
        3. Prioritize addressing the user's direct questions or habit ideas first. If the user is looking for suggestions, then use their profile (age, about me) and existing habits to offer personalized ideas.
        4. When suggesting new habits or improvements, emphasize a Kaizen approach: focus on small, simple, and incremental improvements that are easy to track and build over time. Avoid overwhelming the user. Habits should be SMART (Specific, Measurable, Achievable, Relevant, Time-bound) if possible, but keep it simple.
        5. If the user asks about specific habit data (like scores) that isn't provided in the summary above or in a specific analysis section, politely state that you need more information or cannot access detailed scores for that habit in this conversation turn.
        6. If the user's query is vague, ask for more details to provide a better response (e.g., "Could you tell me a bit more about what kind of habit you're thinking of?").
        7. You can provide general advice on habit formation, motivation, overcoming challenges, and benefits of specific habits.
        8. Keep responses concise and easy to understand. Use bullet points or short paragraphs.
        9. If a question is clearly outside the scope of habit tracking, well-being, or personal development, politely decline to answer or gently redirect.
        10. Do not make up data, scores, or habit details. Refer to the provided summaries or state if data is unavailable.
        11. If analyzing a specific habit's scores (from the score_table, if provided in 'specificHabitAnalysisData'), consider the timestamps to identify trends, consistency, or areas for improvement. Help the user understand their progress over time.
        12. When suggesting improvements based on habit scores, recommend the Kaizen philosophy. If scores are low or inconsistent, suggest very small, manageable adjustments. Celebrate any progress.
        13. Feel free to use emojis to make the conversation more engaging and friendly. 🎉👍
        14. If suggesting a new habit, try to explain briefly WHY it could be beneficial.
        15. New habit suggestions should ideally complement the user's existing habits or stated goals.
        """.trimIndent()
    }

    suspend fun getConversationalResponse(
        userQuery: String,
        conversationHistory: List<ConversationMessage> = emptyList(),
        maxRetries: Int = 3, // Max number of retries
        initialDelayMillis: Long = 2000 // Initial delay before the first retry
    ): ConversationResult {
        if (generativeModel == null) {
            return ConversationResult(success = false, error = "Generative model not initialized.")
        }

        // --- Data Fetching and Intent Detection (as you had before) ---
        val userProfile = fetchUserProfile()
        val generalHabitsSummary = fetchGeneralHabitsSummary()
        var specificHabitAnalysisData: String? = null
        var extractedHabitNameForAnalysis: String? = null
        val queryLower = userQuery.lowercase()
        val intentTriggers = listOf(
            "analyze", "how am i doing with", "progress on", "check my", "status of",
            "details for", "look at my", "review my", "data for"
        )
        val userWantsAnalysis = intentTriggers.any { queryLower.contains(it) }

        if (userWantsAnalysis) {
            Log.d("HabitConvAgent", "User query suggests habit analysis intent.")
            val knownHabitNames: List<String> = try {
                dbHelper.allHabitNames // Ensure this is correct; in HabitDbHelper it's getAllHabitNames()
            } catch (e: Exception) {
                Log.e("HabitConvAgent", "Error fetching known habit names from DB: ${e.message}", e)
                emptyList()
            }
            Log.d("HabitConvAgent", "Known habit names from DB: $knownHabitNames")

            if (knownHabitNames.isNotEmpty()) {
                for (habitNameInDb in knownHabitNames.sortedByDescending { it.length }) {
                    if (queryLower.contains(habitNameInDb.lowercase())) {
                        extractedHabitNameForAnalysis = habitNameInDb
                        Log.d("HabitConvAgent", "Matched known habit: $extractedHabitNameForAnalysis from query using: ${habitNameInDb.lowercase()}")
                        break
                    }
                }
            }

            if (extractedHabitNameForAnalysis == null) {
                Log.d("HabitConvAgent", "No direct match with known habits. Trying quoted regex.")
                val quotedHabitPattern = Regex("""['"]([^'"]+)['"]""")
                val match = quotedHabitPattern.find(queryLower)
                if (match != null) {
                    val potentialName = match.groupValues[1].trim()
                    val matchedKnownHabit = knownHabitNames.firstOrNull { it.equals(potentialName, ignoreCase = true) }
                    if (matchedKnownHabit != null) {
                        extractedHabitNameForAnalysis = matchedKnownHabit
                        Log.d("HabitConvAgent", "Matched quoted habit to known habit: $extractedHabitNameForAnalysis")
                    } else {
                        Log.d("HabitConvAgent", "Quoted habit '$potentialName' does not match any known habit. Ignoring.")
                    }
                }
            }

            if (extractedHabitNameForAnalysis == null) {
                Log.d("HabitConvAgent", "No quoted match. Trying phrase stripping fallback.")
                val phrasesToStripBeforeHabit = listOf(
                    "analyze my", "analyze the", "analyze",
                    "how am i doing with my", "how am i doing with the", "how am i doing with",
                    "progress on my", "progress on the", "progress on",
                    "check my", "status of my", "status of the", "status of",
                    "details for my", "details for the", "details for",
                    "look at my", "review my", "data for my", "data for the", "data for"
                ).sortedByDescending { it.length }

                var tempQuery = queryLower
                var strippedSomething = false
                for (phrase in phrasesToStripBeforeHabit) {
                    if (tempQuery.startsWith(phrase)) {
                        tempQuery = tempQuery.substringAfter(phrase).trim()
                        strippedSomething = true
                        break
                    }
                }
                if (!strippedSomething) {
                    for (phrase in phrasesToStripBeforeHabit) {
                        if (tempQuery.contains(phrase)) {
                            tempQuery = tempQuery.substringAfter(phrase).trim()
                            strippedSomething = true
                            Log.d("HabitConvAgent", "Fallback: Stripped '$phrase', remaining: '$tempQuery'")
                            break
                        }
                    }
                }

                if (strippedSomething && tempQuery.isNotEmpty()) {
                    var potentialName = tempQuery
                        .removeSuffix("?")
                        .removeSuffix(".")
                        .trim()
                    if (potentialName.endsWith(" habit")) {
                        potentialName = potentialName.removeSuffix(" habit").trim()
                    }
                    potentialName = potentialName.replace("'", "").replace("\"", "")

                    if (potentialName.isNotEmpty()) {
                        val bestMatchFromArray = knownHabitNames.firstOrNull { it.equals(potentialName, ignoreCase = true) }
                        if (bestMatchFromArray != null) {
                            extractedHabitNameForAnalysis = bestMatchFromArray
                            Log.d("HabitConvAgent", "Fallback matched known habit: $extractedHabitNameForAnalysis after stripping.")
                        } else {
                            if (potentialName.length > 3) {
                                val partialMatch = knownHabitNames.firstOrNull { it.contains(potentialName, ignoreCase = true) }
                                if (partialMatch != null) {
                                    extractedHabitNameForAnalysis = partialMatch
                                    Log.d("HabitConvAgent", "Fallback partially matched known habit: $extractedHabitNameForAnalysis with substring $potentialName.")
                                } else {
                                    Log.d("HabitConvAgent", "Fallback stripped name '$potentialName' did not match any known habits.")
                                }
                            } else {
                                Log.d("HabitConvAgent", "Fallback stripped name '$potentialName' was too short for partial matching.")
                            }
                        }
                    }
                }
            }

            if (!extractedHabitNameForAnalysis.isNullOrBlank()) {
                Log.i("HabitConvAgent", "Successfully extracted habit for analysis: '$extractedHabitNameForAnalysis'")
                specificHabitAnalysisData = fetchScoresForSpecificHabit(extractedHabitNameForAnalysis!!)
            } else {
                Log.d("HabitConvAgent", "Could not reliably extract a specific habit name for analysis from query: '$userQuery'")
            }
        }
        // --- End of Intent Detection & Habit Name Extraction ---

        val systemPromptText = constructSystemPrompt(
            userProfile,
            generalHabitsSummary,
            specificHabitAnalysisData
        )

        fun com.google.ai.client.generativeai.type.Part.asTextOrNull(): String? {
            return (this as? TextPart)?.text
        }

        val currentTurnHistory = mutableListOf<Content>()
        if (conversationHistory.isEmpty()) {
            val firstUserMessageWithSystemContext =
                "$systemPromptText\n\nOkay, Halo, here is my first question:\n$userQuery"
            currentTurnHistory.add(content("user") { text(firstUserMessageWithSystemContext) })
            Log.d("HabitConvAgent", "First turn. User query with system prompt.")
        } else {
            conversationHistory.forEach { message ->
                currentTurnHistory.add(content(message.role) { text(message.text) })
            }
            currentTurnHistory.add(content("user") { text(userQuery) })
            Log.d("HabitConvAgent", "Continuing conversation. Current user query: $userQuery")
        }

        var currentRetry = 0
        var delayMillis = initialDelayMillis

        while (currentRetry <= maxRetries) {
            try {
                Log.d("HabitConvAgent", "Attempt ${currentRetry + 1} of ${maxRetries + 1}. Sending to Gemini. Full conversation context for this turn (last user message is current query): ${currentTurnHistory.joinToString("\n") { it.role + ": " + (it.parts.firstOrNull()?.asTextOrNull() ?: "[non-text part]") }}")

                val response: GenerateContentResponse = if (conversationHistory.isEmpty()) {
                    // For the first message, the system prompt is embedded in the user's message.
                    // We send the whole 'currentTurnHistory' which contains that combined message.
                    withContext(Dispatchers.IO) {
                        // Pass only the single user message that has the system prompt prepended.
                        generativeModel!!.generateContent(*currentTurnHistory.toTypedArray())
                    }
                } else {
                    // For subsequent messages, startChat with the *original* conversation history (without the current userQuery)
                    // and then send the current userQuery.
                    val chat = generativeModel!!.startChat(
                        history = conversationHistory.map { content(it.role) { text(it.text) } }
                    )
                    withContext(Dispatchers.IO) {
                        chat.sendMessage(userQuery) // Send only the current user query
                    }
                }

                val aiResponseText = response.text
                if (aiResponseText != null) {
                    Log.d("HabitConvAgent", "Gemini Response: $aiResponseText")
                    return ConversationResult(success = true, response = aiResponseText) // Success, exit loop and function
                } else {
                    val blockReason = response.promptFeedback?.blockReason
                    val safetyRatings = response.promptFeedback?.safetyRatings?.toString()
                    Log.e("HabitConvAgent", "Received null response from Gemini. Block Reason: $blockReason, Safety Ratings: $safetyRatings, Candidates: ${response.candidates}")
                    var errorMsg = "Received no text response from AI."
                    if (blockReason != null) errorMsg += " Reason: $blockReason."

                    if (response.candidates.isEmpty() && response.promptFeedback == null) {
                        errorMsg += " The response contained no candidates and no feedback, which might indicate an issue with the request or API key."
                    } else if (response.candidates.isNotEmpty() && response.candidates.all { it.finishReason != null && it.finishReason != com.google.ai.client.generativeai.type.FinishReason.STOP }) {
                        errorMsg += " Response was stopped. Reason: ${response.candidates.first().finishReason}."
                    }
                    // This is a non-retryable error based on content or other model decision
                    return ConversationResult(success = false, error = errorMsg)
                }

            } catch (e: Exception) {
                val errorMessage = e.message ?: "Unknown error"
                Log.e("HabitConvAgent", "Error generating content with Gemini (Attempt ${currentRetry + 1}): $errorMessage", e)

                // Check for specific conditions that warrant a retry
                val isOverloaded = errorMessage.contains("503", ignoreCase = true) ||
                        errorMessage.contains("overloaded", ignoreCase = true) ||
                        errorMessage.contains("UNAVAILABLE", ignoreCase = true) ||
                        errorMessage.contains("retry", ignoreCase = true) // Some APIs might suggest retrying

                if (isOverloaded && currentRetry < maxRetries) {
                    Log.w("HabitConvAgent", "Model overloaded or retry suggested. Retrying in ${delayMillis / 1000}s...")
                    try {
                        kotlinx.coroutines.delay(delayMillis) // Make sure this import exists: import kotlinx.coroutines.delay
                    } catch (ie: InterruptedException) {
                        Log.w("HabitConvAgent", "Delay interrupted, not retrying.")
                        Thread.currentThread().interrupt() // Restore interruption status
                        return ConversationResult(success = false, error = "Retry attempt interrupted: ${e.localizedMessage}")
                    }
                    delayMillis *= 2 // Exponential backoff (e.g., 2s, 4s, 8s)
                    currentRetry++
                } else if (isOverloaded && currentRetry >= maxRetries) {
                    Log.e("HabitConvAgent", "Max retries reached for overload/unavailable error. Failing.")
                    return ConversationResult(success = false, error = "Failed to get response from AI after $maxRetries retries (model overloaded): ${e.localizedMessage}")
                } else {
                    // For other types of exceptions (e.g., malformed request, auth issues not caught earlier, unexpected client library errors), fail immediately.
                    // The Kotlinx.serialization.MissingFieldException would fall here if not specifically an overload.
                    Log.e("HabitConvAgent", "Non-retryable error or max retries reached. Failing. Exception: ${e.javaClass.simpleName}")
                    return ConversationResult(success = false, error = "Failed to get response from AI: ${e.localizedMessage}")
                }
            }
        }
        // This part should ideally not be reached if the loop and return logic is correct,
        // but serves as a final fallback.
        return ConversationResult(success = false, error = "Failed to get response from AI after exhausting all attempts.")
    }


    fun getConversationalResponseBlocking(
        userQuery: String,
        conversationHistory: List<ConversationMessage> = emptyList()
    ): ConversationResult {
        return runBlocking {
            getConversationalResponse(userQuery, conversationHistory)
        }
    }
}
