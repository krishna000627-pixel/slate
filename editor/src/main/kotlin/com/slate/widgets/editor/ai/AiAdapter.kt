package com.slate.widgets.editor.ai

/** Pluggable AI adapter interface for Describe (AI Studio). */
sealed class AiProvider {
    object Gemini : AiProvider()
    object OpenRouter : AiProvider()
    data class OpenAICompatible(val baseUrl: String, val apiKey: String) : AiProvider()
    data class Ollama(val baseUrl: String) : AiProvider()
}

/** Result from an AI generate/patch call. */
data class AiResult(
    val success: Boolean,
    val widgetHtml: String? = null,
    val widgetCss: String? = null,
    val widgetJs: String? = null,
    val inputsJson: String? = null,
    val manifestJson: String? = null,
    val error: String? = null
)

/** Interface for AI-backed widget generation / patching. */
interface AiAdapter {
    suspend fun generate(spec: String, userPrompt: String): AiResult
    suspend fun patch(currentHtml: String, currentCss: String, currentJs: String, userPrompt: String): AiResult
}
