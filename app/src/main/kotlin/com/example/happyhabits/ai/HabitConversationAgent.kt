package com.example.happyhabits.ai

import android.content.Context
import android.util.Log
import com.example.happyhabits.BuildConfig // For API Key
import com.example.happyhabits.database.HabitContract
import com.example.happyhabits.database.HabitDbHelper
import com.example.happyhabits.model.Habit // Assuming you have a Habit model
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.Content
import com.google.ai.client.generativeai.type.GenerateContentResponse
import com.google.ai.client.generativeai.type.asTextOrNull
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

// Data class to represent a single message in the conversation history
data class ConversationMessage(
    val role: String, // "user" or "model"
    val text: String
)

// Result data class for conversation responses
data class ConversationResult(
    val success: Boolean,
    val response: String? = null,
    val error: String? = null
)

class HabitConversationAgent(private val context: Context) {

    private val dbHelper by lazy { HabitDbHelper(context) }

    // Initialize the GenerativeModel with chat capabilities
    private val generativeModel by lazy {
        try {
            GenerativeModel(
                modelName = "gemini-1.5-flash-latest", // Or your preferred chat-optimized model
                apiKey = BuildConfig.GEMINI_API_KEY,
                generationConfig = generationConfig {
                    // Optional: Configure temperature, topK, topP, maxOutputTokens for chat
                    // temperature = 0.7f // Lower temperature for more factual/focused responses
                    // maxOutputTokens = 1024
                }
            )
        } catch (e: Exception) {
            Log.e("HabitConvAgent", "Error initializing GenerativeModel: ${e.message}", e)
            null
        }
    }

    // --- Core suspend function for getting a chat response ---
    suspend fun getConversationalResponse(
        userQuery: String,
        conversationHistory: List<ConversationMessage> = emptyList()
    ): ConversationResult {
        if (generativeModel == null) {
            return ConversationResult(success = false, error = "Generative model not initialized.")
        }

        val habitsSummary = fetchGeneralHabitsSummary()
        val systemPromptText = constructSystemPrompt(habitsSummary)

        val fullHistory = mutableListOf<Content>()

        // Option 1: Prepend system prompt to the first user message IF no history
        // This is often how system instructions are handled if a dedicated "system" role isn't supported
        // directly in the `Content` list for `generateContent`.

        if (conversationHistory.isEmpty()) {
            // If there's no history, the system prompt and the first user query become the first "user" turn.
            fullHistory.add(content("user") { // Start with "user" role
                text("$systemPromptText\n\nOkay, here is my first question:\n$userQuery")
            })
        } else {
            // If there is history, add the system prompt as the very first message with "user" role,
            // then model, then user, etc.
            // However, a more common pattern if "system" role is not supported is to
            // assume the model has been "primed" by an initial instructional user message.
            // For ongoing conversations, we might not need to resend the full system prompt
            // every time, or we can send a condensed version.

            // Let's try sending the system prompt once implicitly through the history structure.
            // The Gemini models are generally good at picking up instructions from the initial turns.

            // Add previous conversation history (mapping roles correctly)
            // The first message in the history could effectively be our "system setup"
            // if we ensure it.

            // Corrected History Building:
            // The model expects a sequence like: user, model, user, model...
            // If we are to provide a "system" like instruction, it should be the first "user" message
            // or the model should be a chat model that has a specific system_instruction parameter.
            // Since gemini-1.5-flash doesn't have a separate system_instruction in generateContent,
            // we'll format it as part of the conversation flow.

            // Add our "system prompt" as the first content from the "user"
            // This is a common workaround when a dedicated "system" role isn't available.
            fullHistory.add(content("user") { // This will act as our initial instruction set
                text(systemPromptText + "\n\nHere is our conversation so far, followed by my latest message.")
            })
            // Then an empty model response to set up the turn structure if needed, or straight to history.
            // For simplicity, let's just add the history.
            // The model should be able to differentiate the instructional part.

            conversationHistory.forEach { message ->
                fullHistory.add(content(message.role) { // role should be "user" or "model"
                    text(message.text)
                })
            }
            // Add the current user query
            fullHistory.add(content("user") {
                text(userQuery)
            })
        }


        Log.d("HabitConvAgent", "Sending to Gemini with history: ${fullHistory.joinToString("\n") { it.parts.joinToString { p -> p.asTextOrNull() ?: "" } }}")

        return try {
            val response: GenerateContentResponse = withContext(Dispatchers.IO) {
                generativeModel?.generateContent(*fullHistory.toTypedArray())!!
            }

            val aiResponseText = response.text
            if (aiResponseText != null) {
                Log.d("HabitConvAgent", "Gemini Response: $aiResponseText")
                ConversationResult(success = true, response = aiResponseText)
            } else {
                val blockReason = response.promptFeedback?.blockReason
                val safetyRatings = response.promptFeedback?.safetyRatings
                Log.e(
                    "HabitConvAgent",
                    "Received null or empty response from Gemini. Block Reason: $blockReason, Safety Ratings: $safetyRatings"
                )
                var errorMsg = "Received no text response from AI."
                if (blockReason != null) {
                    errorMsg += " Reason: $blockReason."
                }
                if (response.candidates.isEmpty() && response.promptFeedback == null) {
                    errorMsg += " The response contained no candidates and no feedback."
                }
                ConversationResult(success = false, error = errorMsg)
            }
        } catch (e: Exception) {
            Log.e("HabitConvAgent", "Error generating content with Gemini: ${e.message}", e)
            ConversationResult(success = false, error = "Failed to get response from AI: ${e.localizedMessage}")
        }
    }

    // --- Blocking wrapper for Java compatibility (e.g., calling from ViewModel) ---
    fun getConversationalResponseBlocking(
        userQuery: String,
        conversationHistory: List<ConversationMessage> = emptyList()
    ): ConversationResult {
        // Use with caution, especially if called directly from the main UI thread in Java.
        // Prefer calling this from a background thread or a ViewModel that manages coroutines.
        return runBlocking {
            getConversationalResponse(userQuery, conversationHistory)
        }
    }


    // --- Helper function to construct the initial system prompt ---
    private fun constructSystemPrompt(habitsSummary: String?): String {
        return """
        You are a helpful and encouraging Habit Assistant for the HappyHabits app.
        Your goal is to provide insightful and supportive responses to user questions about their habits,
        well-being, and how to use the app effectively.

        You have access to a general summary of the user's current habits.
        Habits Summary:
        ${habitsSummary ?: "No specific habit data available at the moment, but you can still answer general questions."}

        Guidelines for responding:
        1. Be positive, empathetic, and encouraging.
        2. If the user asks about specific habit data you don't have, politely state that and offer general advice or ask clarifying questions.
        3. If the user's query is vague, ask for more details to provide a better response.
        4. You can provide general advice on habit formation, motivation, overcoming challenges, and benefits of specific habits.
        5. Keep responses concise and easy to understand.
        6. If a question is outside the scope of habit tracking or well-being, politely decline to answer or redirect.
        7. Do not make up data or scores. Refer to the provided summary or state if data is unavailable.
        8. Feel free to use emojis to make the conversation more engaging. 😊
        """.trimIndent()
    }

    // --- Helper function to fetch a general summary of habits from the database ---
    // You can expand this to be more sophisticated, fetching more details or specific habits.
    @Suppress("Range")
    private fun fetchGeneralHabitsSummary(): String? {
        val habits = mutableListOf<Habit>() // Assuming Habit is your data class for habits
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null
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
                null, null, null, null, HabitContract.HabitEntry.COLUMN_NAME_NAME + " ASC"
            )

            cursor?.use {
                val idIndex = it.getColumnIndex(HabitContract.HabitEntry._ID)
                val nameIndex = it.getColumnIndex(HabitContract.HabitEntry.COLUMN_NAME_NAME)
                val descriptionIndex = it.getColumnIndex(HabitContract.HabitEntry.COLUMN_NAME_DESCRIPTION)
                // Add other columns if needed for the summary

                while (it.moveToNext()) {
                    val name = if (nameIndex != -1) it.getString(nameIndex) else "Unnamed Habit"
                    val description = if (descriptionIndex != -1) it.getString(descriptionIndex) else ""
                    // For a brief summary, we might just list names or names + descriptions
                    habitSummaryLines.add("- $name: ${description.take(50)}${if (description.length > 50) "..." else ""}")
                }
            }
        } catch (e: Exception) {
            Log.e("HabitConvAgent", "Error fetching habits summary from DB: ${e.message}", e)
            return "Could not retrieve habit details due to an error."
        } finally {
            cursor?.close()
        }

        return if (habitSummaryLines.isNotEmpty()) {
            "Currently tracking habits like:\n" + habitSummaryLines.joinToString("\n")
        } else {
            "No habits are currently being tracked. You can add new habits in the app!"
        }
    }
}
