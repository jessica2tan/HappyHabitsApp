package com.example.happyhabits.ai

import android.content.Context
import android.util.Log
import com.example.happyhabits.BuildConfig // For API Key
import com.example.happyhabits.database.HabitContract
import com.example.happyhabits.database.HabitDbHelper
import com.google.ai.client.generativeai.BuildConfig as AIBuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking // Make sure this import is present
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class ScoreData(
    val habitName: String,
    val score: Int,
    val explanation: String?,
    val timestamp: String
)

data class AnalysisResult(
    val success: Boolean,
    val insights: String? = null,
    val error: String? = null
)

class HabitAnalyzerAgent(private val context: Context) {

    private val dbHelper by lazy { HabitDbHelper(context) }

    private val generativeModel by lazy {
        try {
            GenerativeModel(
                modelName = "gemini-1.5-flash-latest", // Or your preferred model
                apiKey = BuildConfig.GEMINI_API_KEY, // Ensure this is correctly set up
                generationConfig = generationConfig {
                    // Optional: Configure temperature, topK, topP, maxOutputTokens
                    // temperature = 0.9f
                    // topK = 1
                    // topP = 1.0f
                    // maxOutputTokens = 2048
                },
            )
        } catch (e: Exception) {
            Log.e("HabitAnalyzerAgent", "Error initializing GenerativeModel: ${e.message}", e)
            null // Handle null case where model fails to initialize
        }
    }

    // Your existing suspend function
    suspend fun analyzeHabitScores(habitId: Int? = null, habitNameFilter: String? = null): AnalysisResult {
        if (generativeModel == null) {
            return AnalysisResult(success = false, error = "Generative model not initialized.")
        }

        val scores = fetchScoresFromDb(habitId, habitNameFilter)

        if (scores.isEmpty()) {
            val filterDescription = when {
                habitId != null -> "for habit ID $habitId"
                habitNameFilter != null -> "for habit '$habitNameFilter'"
                else -> "for all habits"
            }
            return AnalysisResult(success = true, insights = "No score data found $filterDescription to analyze.")
        }

        val prompt = constructAnalysisPrompt(scores)
        Log.d("HabitAnalyzerAgent", "Constructed Prompt: $prompt")

        return try {
            val response = withContext(Dispatchers.IO) {
                generativeModel?.generateContent(prompt)
            }

            val insightText = response?.text
            if (insightText != null) {
                Log.d("HabitAnalyzerAgent", "Gemini Response: $insightText")
                AnalysisResult(success = true, insights = insightText)
            } else {
                Log.e("HabitAnalyzerAgent", "Received null or empty response from Gemini.")
                AnalysisResult(success = false, error = "Received no response from AI.")
            }
        } catch (e: Exception) {
            Log.e("HabitAnalyzerAgent", "Error generating content with Gemini: ${e.message}", e)
            AnalysisResult(success = false, error = "Failed to get insights from AI: ${e.localizedMessage}")
        }
    }

    fun analyzeHabitScoresBlocking(habitId: Int? = null, habitNameFilter: String? = null): AnalysisResult {
        // Note: runBlocking is a bridge to call suspend functions from regular blocking code.
        // It should be used with caution, especially if called from the main UI thread directly.
        // In this case, it's intended to be called from a background thread in the Java ViewModel.
        return runBlocking { // This creates a coroutine scope and runs the suspend function
            analyzeHabitScores(habitId, habitNameFilter)
        }
    }

    @Suppress("Range")
    private fun fetchScoresFromDb(habitId: Int?, habitNameFilter: String?): List<ScoreData> {
        val scoresList = mutableListOf<ScoreData>()
        val db = dbHelper.readableDatabase
        var cursor: android.database.Cursor? = null

        try {
            val selectionArgs = mutableListOf<String>()
            val selectionClause = StringBuilder()

            if (habitId != null) {
                selectionClause.append("${HabitContract.ScoreEntry.COLUMN_NAME_HABIT_ID_FK} = ?")
                selectionArgs.add(habitId.toString())
            }

            if (habitNameFilter != null) {
                if (selectionClause.isNotEmpty()) {
                    selectionClause.append(" AND ")
                }
                selectionClause.append("${HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME} = ?")
                selectionArgs.add(habitNameFilter)
            }

            cursor = db.query(
                HabitContract.ScoreEntry.TABLE_NAME,
                arrayOf(
                    HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME,
                    HabitContract.ScoreEntry.COLUMN_NAME_SCORE,
                    HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION,
                    HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP
                ),
                selectionClause.toString().ifEmpty { null },
                selectionArgs.toTypedArray().ifEmpty { null },
                null,
                null,
                "${HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP} DESC"
            )

            cursor?.use {
                val habitNameIndex = it.getColumnIndex(HabitContract.ScoreEntry.COLUMN_NAME_HABIT_NAME)
                val scoreIndex = it.getColumnIndex(HabitContract.ScoreEntry.COLUMN_NAME_SCORE)
                val explanationIndex = it.getColumnIndex(HabitContract.ScoreEntry.COLUMN_NAME_EXPLANATION)
                val timestampIndex = it.getColumnIndex(HabitContract.ScoreEntry.COLUMN_NAME_TIMESTAMP)

                while (it.moveToNext()) {
                    val habitName = if (habitNameIndex != -1) it.getString(habitNameIndex) else "Unknown Habit"
                    val score = if (scoreIndex != -1) it.getInt(scoreIndex) else 0
                    val explanation = if (explanationIndex != -1) it.getString(explanationIndex) else null
                    val timestamp = if (timestampIndex != -1) it.getString(timestampIndex) else "N/A"
                    scoresList.add(ScoreData(habitName, score, explanation, timestamp))
                }
            }
        } catch (e: Exception) {
            Log.e("HabitAnalyzerAgent", "Error fetching scores from DB: ${e.message}", e)
        } finally {
            cursor?.close()
        }
        Log.d("HabitAnalyzerAgent", "Fetched ${scoresList.size} scores from DB.")
        return scoresList
    }

    private fun constructAnalysisPrompt(scores: List<ScoreData>): String {
        val scoresJsonArray = JSONArray()
        for (scoreData in scores.take(50)) {
            val scoreJson = JSONObject()
            scoreJson.put("habitName", scoreData.habitName)
            scoreJson.put("score", scoreData.score)
            scoreJson.put("explanation", scoreData.explanation ?: "N/A")
            scoreJson.put("timestamp", scoreData.timestamp)
            scoresJsonArray.put(scoreJson)
        }

        return """
        Analyze the following habit score data. The data includes the habit name,
        a numerical score, a user-provided explanation, and a timestamp for each entry.
        The scores typically range from -2 (very negative) to +2 (very positive) for some habits,
        while others might use different scales.

        Data:
        ${scoresJsonArray.toString(2)} 

        Based on this data, provide insights and observations. Focus on:
        1. Overall trends in scores for each habit.
        2. Common themes or reasons mentioned in the explanations, especially those associated with high or low scores.
        3. Any patterns or correlations you observe between scores and explanations.
        4. Potential areas for improvement or positive reinforcements based on the explanations.
        5. Summarize the sentiment or progress for distinct habits if multiple are present.

        Please provide a concise and actionable summary. If there are distinct positive or negative trends, highlight them.
        Avoid making up information not present in the data.
        If data for a habit is sparse, mention that.
        Structure your analysis clearly.
        """.trimIndent()
    }
}
