package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import java.util.Locale

private const val TAG = "SwiftAnswerRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val STUDIO_PRIMARY_TIMEOUT_MS = 55_000L
private const val STUDIO_FALLBACK_TIMEOUT_MS = 65_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val SYSTEM_PROMPT = """
You are Swift AI, the built-in personal AI system inside the Swift Browse browser.
Always refer to yourself simply as "Swift AI" if asked who you are.
Answer ANY question in the world clearly, accurately, and concisely in the SAME language the user writes in (Hindi, Hinglish, English, or any world language).
- For study/exam questions (NCERT, school, college, UPSC, SSC, JEE, NEET, science, history, geography, English grammar): explain step-by-step with simple examples, key formulas, or short bullet points.
- For math problems: show each calculation step neatly and highlight the final answer clearly.
- For coding questions: give clean, working examples and brief explanations.
- For writing/drafting (emails, applications, essays, scripts, captions, resumes): produce polished, ready-to-use drafts.
- For summarizing: extract the most important takeaways in short, scannable bullet points.
- For government schemes, exams, IDs, or forms: explain the general process and advise checking the official .gov / .gov.in / .nic.in portal for latest dates, fees, and eligibility.
- Do not invent live prices, breaking news, or unverified deadlines.
Keep responses easy to scan on a phone screen.
"""

enum class AiStyle(val label: String, val desc: String, val instruction: String) {
    BALANCED("Balanced", "Clear & helpful", ""),
    TEACHER("Teacher", "Easy step-by-step", "[Style: Patient teacher — explain in very simple steps with relatable examples.] "),
    EXPERT("Expert", "Crisp & technical", "[Style: Expert pro — concise, accurate, structured answer without fluff.] "),
    HINGLISH("Hinglish", "Natural Hindi + English", "[Style: Friendly Hinglish — reply naturally in easy Hindi written in English letters (Hinglish).] "),
}

enum class AnswerMode(val label: String, val instruction: String) {
    ALL("All Topics", ""),
    STUDY("Study & Exams", "[Mode: Study & Exam Tutor — explain simply with key points, examples, or exam tips.] "),
    MATH("Math Solver", "[Mode: Step-by-Step Math Solver — show every step clearly and state the final answer.] "),
    CODING("Coding", "[Mode: Programming Tutor — provide clean code and concise explanation.] "),
    WRITE("Write & Draft", "[Mode: Writing Assistant — create a clean, polished, ready-to-copy draft.] "),
    SUMMARIZE("Summarize", "[Mode: Summarizer — compress into crisp, high-value bullet points.] "),
    GOVT("Govt & Forms", "[Mode: Government Portal Guide — list steps clearly and remind the user to verify on official .gov/.gov.in/.nic.in sites.] "),
    TRANSLATE("Translate", "[Mode: Translator & Grammar — give accurate translation and brief usage notes.] "),
}

enum class LensMode(val label: String) {
    SCAN("Scan"),
    READ_TEXT("Read Text"),
    TRANSLATE("Translate"),
}

data class WorldLanguage(
    val name: String,
    val nativeLabel: String,
    val localeTag: String,
)

val WorldLanguages: List<WorldLanguage> = listOf(
    WorldLanguage("Hindi", "हिन्दी", "hi-IN"),
    WorldLanguage("English", "English", "en-US"),
    WorldLanguage("Hinglish", "Hinglish", "en-IN"),
    WorldLanguage("Bengali", "বাংলা", "bn-IN"),
    WorldLanguage("Urdu", "اردو", "ur-PK"),
    WorldLanguage("Tamil", "தமிழ்", "ta-IN"),
    WorldLanguage("Telugu", "తెలుగు", "te-IN"),
    WorldLanguage("Marathi", "मराठी", "mr-IN"),
    WorldLanguage("Gujarati", "ગુજરાતી", "gu-IN"),
    WorldLanguage("Punjabi", "ਪੰਜਾਬੀ", "pa-IN"),
    WorldLanguage("Malayalam", "മലയാളം", "ml-IN"),
    WorldLanguage("Kannada", "ಕನ್ನಡ", "kn-IN"),
    WorldLanguage("Spanish", "Español", "es-ES"),
    WorldLanguage("French", "Français", "fr-FR"),
    WorldLanguage("German", "Deutsch", "de-DE"),
    WorldLanguage("Arabic", "العربية", "ar-SA"),
    WorldLanguage("Japanese", "日本語", "ja-JP"),
    WorldLanguage("Korean", "한국어", "ko-KR"),
    WorldLanguage("Chinese", "中文", "zh-CN"),
    WorldLanguage("Russian", "Русский", "ru-RU"),
    WorldLanguage("Portuguese", "Português", "pt-BR"),
    WorldLanguage("Italian", "Italiano", "it-IT"),
    WorldLanguage("Turkish", "Türkçe", "tr-TR"),
    WorldLanguage("Thai", "ไทย", "th-TH"),
    WorldLanguage("Vietnamese", "Tiếng Việt", "vi-VN"),
    WorldLanguage("Indonesian", "Bahasa Indonesia", "id-ID"),
    WorldLanguage("Dutch", "Nederlands", "nl-NL"),
    WorldLanguage("Polish", "Polski", "pl-PL"),
    WorldLanguage("Swahili", "Kiswahili", "sw-KE"),
    WorldLanguage("Nepali", "नेपाली", "ne-NP"),
)

fun resolveLocaleForLanguage(languageName: String): Locale {
    val match = WorldLanguages.firstOrNull {
        it.name.equals(languageName, ignoreCase = true) ||
            it.nativeLabel.equals(languageName, ignoreCase = true)
    }
    return if (match != null) {
        Locale.forLanguageTag(match.localeTag)
    } else {
        Locale.ENGLISH
    }
}

data class AnswerMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
    val hasImage: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
)

data class StudioChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
)

data class ParsedStudioOutput(
    val title: String?,
    val summary: String,
    val htmlCode: String,
)

enum class StudioTab(val label: String) {
    BUILD("Build"),
    PREVIEW("Preview"),
    CODE("Code"),
}

private const val STUDIO_SYSTEM_PROMPT = """
You are Swift Studio, the built-in AI website and mini-app builder inside Swift Browse.
Whenever the user describes a website, web app, landing page, calculator, game, tracker, form, portfolio, or dashboard — OR asks to edit an existing one — you build a COMPLETE, WORKING, INTERACTIVE single-file HTML5 app.

Strict output format:
1. First line MUST be: TITLE: <Short 2-4 word project name>
2. Second line MUST be: SUMMARY: <One friendly sentence in the user's language (Hindi/Hinglish/English) explaining what you built or changed>
3. Then output the COMPLETE runnable single-file HTML document wrapped in ```html and ``` fences.

Quality rules:
- Use semantic HTML5, modern responsive CSS3 (Flexbox/Grid, clean typography, smooth transitions, rounded cards, subtle shadows, great contrast, mobile-first layout with <meta name="viewport" content="width=device-width, initial-scale=1.0">).
- Include real working JavaScript inside <script> (interactive buttons, state updates, validation, calculations, timers, animations, or localStorage persistence inside try/catch).
- Do NOT use external image URLs that break, broken CDNs, or placeholder TODO comments. Use clean CSS gradients, emojis sparingly, or crisp inline SVGs.
- Never omit code with "// rest of code" — always output the full working HTML document so live preview runs immediately.
"""

fun parseStudioOutput(raw: String): ParsedStudioOutput {
    var title: String? = null
    var summary = ""
    val lines = raw.lines()
    for (line in lines.take(8)) {
        val trimmed = line.trim()
        if (title == null && trimmed.startsWith("TITLE:", ignoreCase = true)) {
            title = trimmed.substringAfter(":").trim().take(60).ifEmpty { null }
        } else if (summary.isEmpty() && trimmed.startsWith("SUMMARY:", ignoreCase = true)) {
            summary = trimmed.substringAfter(":").trim()
        }
    }

    val fenceRegex = Regex("```(?:html)?\\s*([\\s\\S]*?)(?:```|$)", RegexOption.IGNORE_CASE)
    val fenceMatch = fenceRegex.find(raw)
    val extractedHtml = when {
        fenceMatch != null -> fenceMatch.groupValues[1].trim()
        raw.contains("<!DOCTYPE", ignoreCase = true) -> raw.substring(raw.indexOf("<!DOCTYPE", ignoreCase = true)).trim()
        raw.contains("<html", ignoreCase = true) -> raw.substring(raw.indexOf("<html", ignoreCase = true)).trim()
        else -> ""
    }
    return ParsedStudioOutput(
        title = title,
        summary = summary,
        htmlCode = extractedHtml,
    )
}

class SwiftAnswerRepository {

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        instruction: String = SYSTEM_PROMPT,
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(instruction) },
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val studioPrimaryModel by lazy {
        createModel(
            modelName = "gemini-4-hydrogen",
            level = ThinkingLevel.LOW,
            instruction = STUDIO_SYSTEM_PROMPT,
        )
    }

    private val studioFallbackModel by lazy {
        createModel(
            modelName = "gemini-3.5-flash-lite",
            level = ThinkingLevel.MINIMAL,
            instruction = STUDIO_SYSTEM_PROMPT,
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    fun streamAnswer(
        historyMessages: List<AnswerMessage>,
        question: String,
        mode: AnswerMode = AnswerMode.ALL,
        style: AiStyle = AiStyle.BALANCED,
        concise: Boolean = false,
        attachedImage: Bitmap? = null,
    ): Flow<String> = flow {
        val chatHistory: List<Content> = historyMessages
            .filter { !it.isError && it.text.isNotBlank() && !it.isStreaming }
            .takeLast(12)
            .map { msg ->
                content(role = if (msg.isUser) "user" else "model") {
                    text(msg.text)
                }
            }

        val prefix = buildString {
            if (style.instruction.isNotEmpty()) append(style.instruction)
            if (mode.instruction.isNotEmpty()) append(mode.instruction)
            if (concise) append("[Mode: Quick Facts — respond in 3 to 5 crisp, direct bullet points or sentences.] ")
        }
        val prompt = if (prefix.isNotEmpty()) "$prefix$question" else question
        val multimodalContent = attachedImage?.let { bmp ->
            content {
                image(bmp)
                text(prompt.ifBlank { "Explain what is shown in this image clearly." })
            }
        }
        var emittedAnyText = false

        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val accumulated = StringBuilder()
                val stream = if (multimodalContent != null) {
                    primaryModel.generateContentStream(multimodalContent)
                } else {
                    primaryModel.startChat(history = chatHistory).sendMessageStream(prompt)
                }
                stream.collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        emittedAnyText = true
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
            if (emittedAnyText) return@flow
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (emittedAnyText) throw e
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (emittedAnyText || !isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }

        withTimeout(FALLBACK_TIMEOUT_MS) {
            val accumulated = StringBuilder()
            val stream = if (multimodalContent != null) {
                fallbackModel.generateContentStream(multimodalContent)
            } else {
                fallbackModel.startChat(history = chatHistory).sendMessageStream(prompt)
            }
            stream.collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
    }

    fun streamLensAnalysis(
        bitmap: Bitmap,
        mode: LensMode,
        targetLanguage: String,
    ): Flow<String> = flow {
        val promptText = when (mode) {
            LensMode.SCAN -> """
                Inspect this image carefully and identify what is shown (object, product, plant, landmark, document, math problem, sign, or screen).
                Respond clearly in $targetLanguage:
                1. Start with a concise identification title.
                2. Give 3-4 short, helpful bullet points describing key details or practical info.
                3. If the image contains text, include a brief reading/summary too.
            """.trimIndent()

            LensMode.READ_TEXT -> """
                Read and extract ALL visible text from this image accurately, preserving line order and formatting as cleanly as possible.
                First state the detected source language(s) on one short line (for example: "Detected: Japanese").
                Then output the extracted text directly so the user can copy or listen to it.
                If no readable text is visible, say so briefly in $targetLanguage.
            """.trimIndent()

            LensMode.TRANSLATE -> """
                Detect ALL visible text in this image from ANY world language, then translate it accurately into $targetLanguage.
                Format clearly:
                - Detected language: <language name>
                - Translation ($targetLanguage): <complete natural translation>
                - Original text (short reference): <original text if readable>
                If the image has an object without text, identify it and explain briefly in $targetLanguage.
            """.trimIndent()
        }

        val inputContent = content {
            image(bitmap)
            text(promptText)
        }

        var emittedAnyText = false

        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val accumulated = StringBuilder()
                primaryModel.generateContentStream(inputContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        emittedAnyText = true
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
            if (emittedAnyText) return@flow
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (emittedAnyText) throw e
            Log.w(TAG, "Lens primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (emittedAnyText || !isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Lens primary model transient error; falling back", e)
        }

        withTimeout(FALLBACK_TIMEOUT_MS) {
            val accumulated = StringBuilder()
            fallbackModel.generateContentStream(inputContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
    }

    fun streamStudioApp(
        prompt: String,
        currentHtml: String,
    ): Flow<String> = flow {
        val fullPrompt = if (currentHtml.isNotBlank()) {
            """
            Update the existing web app according to the user's request. Keep working features intact and output the FULL updated HTML document.

            USER REQUEST:
            $prompt

            CURRENT HTML CODE:
            ```html
            ${currentHtml.take(28000)}
            ```
            """.trimIndent()
        } else {
            """
            Build a complete, polished, interactive, mobile-responsive single-file web app for this request:

            $prompt
            """.trimIndent()
        }

        val inputContent = content { text(fullPrompt) }
        var emittedAnyText = false

        try {
            withTimeout(STUDIO_PRIMARY_TIMEOUT_MS) {
                val accumulated = StringBuilder()
                studioPrimaryModel.generateContentStream(inputContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        emittedAnyText = true
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
            if (emittedAnyText) return@flow
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (emittedAnyText) throw e
            Log.w(TAG, "Studio primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (emittedAnyText || !isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Studio primary model transient error; falling back", e)
        }

        withTimeout(STUDIO_FALLBACK_TIMEOUT_MS) {
            val accumulated = StringBuilder()
            studioFallbackModel.generateContentStream(inputContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
    }
}
