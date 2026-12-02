package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

class AiOrganizerRepository {
    companion object {
        private const val TAG = "AiOrganizerRepo"
        private const val MODEL_NAME = "gemini-3.8-flash"
        private const val TIMEOUT_MS = 60_000L
    }

    private val organizeSchema = Schema.obj(
        properties = mapOf(
            "categories" to Schema.array(
                items = Schema.string(
                    description = "Concise 1 to 2 word category label such as News, Sports, Kids, Cinema, Music, Documentary, Entertainment, General"
                ),
                description = "Category string for each input title in exact 1:1 order"
            )
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = organizeSchema
            }
        )
    }

    suspend fun organizeNames(
        names: List<String>,
        languageName: String
    ): Result<Map<String, String>> {
        if (names.isEmpty()) return Result.success(emptyMap())
        val capped = names.distinct().take(400)

        val prompt = buildString {
            appendLine("Classify each TV channel, movie, or series title into one clean, concise category (1-2 words) written in $languageName.")
            appendLine("Reuse a small consistent set of 6 to 12 category names (e.g., News, Sports, Kids, Movies, Series, Music, Documentary, Culture, General, translated naturally into $languageName).")
            appendLine("Return a JSON object with a single \"categories\" array whose length equals ${capped.size} in the exact same order.")
            appendLine("Titles:")
            capped.forEachIndexed { idx, title ->
                appendLine("$idx: ${title.replace('\n', ' ').take(100)}")
            }
        }

        return try {
            val response = withTimeout(TIMEOUT_MS) {
                model.generateContent(prompt)
            }
            val jsonText = response.text?.takeIf { it.isNotBlank() }
                ?: return Result.failure(IllegalStateException("AI returned an empty response."))

            val json = JSONObject(jsonText)
            val categoriesArray = json.getJSONArray("categories")
            val mapping = LinkedHashMap<String, String>(capped.size)
            for (i in capped.indices) {
                val category = if (i < categoriesArray.length()) {
                    categoriesArray.optString(i).trim().ifBlank { "Other" }
                } else {
                    "Other"
                }
                mapping[capped[i]] = category
            }
            Result.success(mapping)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Smart Organize timed out after ${TIMEOUT_MS}ms", e)
            Result.failure(IllegalStateException("Smart Organize timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Smart Organize failed", e)
            Result.failure(IllegalStateException(e.localizedMessage ?: "Smart Organize failed."))
        }
    }
}
