package com.sirdeku.mikasa.braincore

/**
 * Contract for on-device inference. v1 ships with [UnavailableLocalInferenceEngine]
 * because no model runtime is bundled yet; the app must say so rather than fake answers.
 */
interface LocalInferenceEngine {
    val isModelLoaded: Boolean
    val modelName: String
    suspend fun load(path: String): Boolean
    suspend fun unload()
    suspend fun generate(prompt: String, maxTokens: Int = 256): String
}

class UnavailableLocalInferenceEngine : LocalInferenceEngine {
    override val isModelLoaded: Boolean = false
    override val modelName: String = "none"

    override suspend fun load(path: String): Boolean = false

    override suspend fun unload() = Unit

    override suspend fun generate(prompt: String, maxTokens: Int): String =
        throw IllegalStateException("No local model is installed on this device")
}
