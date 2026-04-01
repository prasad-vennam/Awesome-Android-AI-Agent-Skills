package com.example.todo.data.remote


import android.util.Log
import com.example.todo.domain.model.TaskPriority
import com.example.todo.domain.service.AIService
import com.example.todo.domain.service.ParsedTask
import com.google.firebase.vertexai.GenerativeModel
import com.google.firebase.vertexai.type.FirebaseVertexAIException
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Suppress("TooGenericExceptionCaught", "SwallowedException")
class GeminiAIService @Inject constructor(
    private val generativeModel: GenerativeModel,
    private val gson: Gson
) : AIService {

    private val tag = "GeminiAIService"
    
    companion object {
        private const val SUBTASK_LIMIT = 5
        private const val DEFAULT_PRIORITY_STRING = "NONE"
    }

    override suspend fun parseTask(input: String): ParsedTask? = withContext(Dispatchers.IO) {
        val prompt = """
            Parse the following task into a structured JSON. 
            Current time (ms): ${System.currentTimeMillis()}
            
            Input: "$input"
            
            Expected JSON structure:
            {
              "title": "Task title",
              "description": "Context",
              "dueDate": Long (ms) or null,
              "priority": "HIGH", "MEDIUM", "LOW", or "NONE",
              "tags": ["tag1", "tag2"]
            }
            
            Return ONLY the raw JSON object.
        """.trimIndent()

        try {
            val response = generativeModel.generateContent(prompt)
            val json = extractJson(response.text) ?: return@withContext null
            Log.d(tag, "Parsed JSON: ${json}")
            
            // 1. Use a separate internal class for the actual parsing to handle nulls safely
            val internalParsed = gson.fromJson(json, InternalParsedTask::class.java)
            
            // 2. Validate mandatory fields (we need at least a title)
            val title = internalParsed.title ?: return@withContext null
            
            // 3. Map to the domain-visible non-nullable ParsedTask
            ParsedTask(
                title = title,
                description = internalParsed.description ?: "",
                dueDate = internalParsed.dueDate,
                priority = internalParsed.priority ?: TaskPriority.NONE,
                tags = internalParsed.tags ?: emptyList()
            )
        } catch (e: Exception) {
            Log.e(tag, "Error parsing task: ${e.message}", e)
            null
        }
    }

    /**
     * Internal class used for safe Gson deserialization to handle nullable fields from AI output.
     */
    private data class InternalParsedTask(
        val title: String? = null,
        val description: String? = null,
        val dueDate: Long? = null,
        val priority: TaskPriority? = null,
        val tags: List<String>? = emptyList()
    )

    override suspend fun suggestSubtasks(title: String): List<String> = withContext(Dispatchers.IO) {
        val prompt = """
            List 5 actionable subtasks for: "$title".
            Return one subtask per line. No bullets, no numbers.
        """.trimIndent()

        try {
            val response = generativeModel.generateContent(prompt)
            response.text?.lines()
                ?.map { it.trim().removePrefix("- ").removePrefix("* ") }
                ?.filter { it.isNotBlank() && it.length > 2 }
                ?.take(SUBTASK_LIMIT) ?: emptyList()
        } catch (e: FirebaseVertexAIException) {
            Log.e(tag, "AI generation failed for subtasks: ${e.message}", e)
            emptyList()
        } catch (e: Exception) {
            Log.e(tag, "Unexpected error suggesting subtasks: ${e.message}", e)
            emptyList()
        }
    }

    override suspend fun suggestTags(title: String, description: String): List<String> = withContext(Dispatchers.IO) {
        val prompt = """
            Suggest 3 tags for: "$title" - "$description".
            Return ONLY the tags separated by commas.
        """.trimIndent()

        try {
            val response = generativeModel.generateContent(prompt)
            response.text?.split(",")
                ?.map { it.trim().filter { c -> c.isLetterOrDigit() || c == '-' } }
                ?.filter { it.isNotBlank() } ?: emptyList()
        } catch (e: Exception) {
            Log.e(tag, "Error suggesting tags: ${e.message}", e)
            emptyList()
        }
    }

    override suspend fun suggestPriority(
        title: String,
        description: String
    ): TaskPriority? = withContext(Dispatchers.IO) {
        val prompt = """
            Choose priority (HIGH, MEDIUM, LOW, NONE) for: "$title".
            Return ONLY the single word choice.
        """.trimIndent()

        try {
            val response = generativeModel.generateContent(prompt)
            val result = response.text?.trim()?.uppercase()?.filter { it.isLetter() } ?: DEFAULT_PRIORITY_STRING
            safeTaskPriority(result)
        } catch (e: Exception) {
            Log.w(tag, "Failed to suggest priority, defaulting to NONE: ${e.message}")
            TaskPriority.NONE
        }
    }

    private fun extractJson(text: String?): String? {
        if (text == null) return null
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        return if (start != -1 && end != -1 && end > start) {
            text.substring(start, end + 1)
        } else null
    }

    private fun safeTaskPriority(value: String): TaskPriority {
        return try {
            TaskPriority.valueOf(value)
        } catch (e: IllegalArgumentException) {
            Log.v(tag, "Invalid priority value '$value', attempting fuzzy match")
            when {
                value.contains("HIGH") -> TaskPriority.HIGH
                value.contains("MEDIUM") -> TaskPriority.MEDIUM
                value.contains("LOW") -> TaskPriority.LOW
                else -> TaskPriority.NONE
            }
        } catch (e: Exception) {
            Log.e(tag, "Error parsing priority: ${e.message}", e)
            TaskPriority.NONE
        }
    }
}
