package com.example.data.video

import com.example.BuildConfig
import com.example.data.model.AiActionPromptPlan
import com.example.data.model.AiGeneratedVideoRecord
import com.example.data.model.AiVideoCustomization
import com.example.data.model.AiVideoGenerationStage
import com.example.data.model.AiVideoSubjectType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit

data class VeoGenerationProgress(
    val stage: AiVideoGenerationStage,
    val progressFraction: Float,
    val statusMessage: String
)

class VeoVideoGenerationService(
    private val client: OkHttpClient = defaultOkHttpClient(),
    private val baseUrl: String = "https://generativelanguage.googleapis.com/v1beta",
    private val apiKeyProvider: () -> String = { BuildConfig.VEO_API_KEY },
    private val pollIntervalMs: Long = 3_500L,
    private val maxPollAttempts: Int = 72
) {

    suspend fun generateAndDownloadVideo(
        subjectType: AiVideoSubjectType,
        subjectName: String,
        category: String,
        customization: AiVideoCustomization,
        promptPlan: AiActionPromptPlan,
        outputDirectory: File,
        onProgress: (VeoGenerationProgress) -> Unit
    ): Result<AiGeneratedVideoRecord> = withContext(Dispatchers.IO) {
        val apiKey = apiKeyProvider().trim()
        if (!isConfiguredApiKey(apiKey)) {
            return@withContext Result.failure(
                IllegalStateException(
                    "Real AI Video Generation requires VEO_API_KEY in the AI Studio Secrets panel (Gemini API with Veo access). No fake or simulated video was created."
                )
            )
        }

        try {
            if (!outputDirectory.exists()) {
                outputDirectory.mkdirs()
            }

            onProgress(
                VeoGenerationProgress(
                    stage = AiVideoGenerationStage.SUBMITTING_JOB,
                    progressFraction = 0.22f,
                    statusMessage = "Submitting photorealistic human motion job to Google Veo..."
                )
            )

            val (operationName, modelUsed) = submitVeoJob(
                apiKey = apiKey,
                prompt = promptPlan.actionPrompt,
                aspectRatio = promptPlan.aspectRatio,
                durationSeconds = customization.durationSeconds
            )

            onProgress(
                VeoGenerationProgress(
                    stage = AiVideoGenerationStage.RENDERING_VIDEO,
                    progressFraction = 0.35f,
                    statusMessage = "Rendering real human motion with $modelUsed..."
                )
            )

            val remoteVideoUri = pollUntilReady(
                apiKey = apiKey,
                operationName = operationName,
                modelUsed = modelUsed,
                onProgress = onProgress
            )

            onProgress(
                VeoGenerationProgress(
                    stage = AiVideoGenerationStage.DOWNLOADING_MP4,
                    progressFraction = 0.88f,
                    statusMessage = "Downloading generated MP4 for local playback..."
                )
            )

            val videoId = UUID.randomUUID().toString()
            val mp4File = File(outputDirectory, "veo_$videoId.mp4")
            downloadMp4File(
                apiKey = apiKey,
                videoUri = remoteVideoUri,
                destination = mp4File
            )

            val record = AiGeneratedVideoRecord(
                id = videoId,
                title = subjectName,
                subjectType = subjectType.name,
                category = category,
                actionPrompt = promptPlan.actionPrompt,
                techniqueSafetyReview = promptPlan.techniqueSafetyReview,
                subtitlesSteps = promptPlan.subtitlesSteps,
                customizationSummary = customization.summaryLabel(),
                languageLabel = customization.language,
                cameraAngle = customization.cameraAngle,
                durationSeconds = customization.durationSeconds,
                localMp4Path = mp4File.absolutePath,
                remoteVideoUri = remoteVideoUri,
                modelUsed = modelUsed,
                createdAtMs = System.currentTimeMillis()
            )

            onProgress(
                VeoGenerationProgress(
                    stage = AiVideoGenerationStage.COMPLETED,
                    progressFraction = 1.0f,
                    statusMessage = "Real AI human video ready to play!"
                )
            )

            Result.success(record)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun submitVeoJob(
        apiKey: String,
        prompt: String,
        aspectRatio: String,
        durationSeconds: Int
    ): Pair<String, String> {
        val validDuration = durationSeconds.coerceIn(4, 8)
        val payload = JSONObject().apply {
            put(
                "instances",
                JSONArray().put(
                    JSONObject().apply {
                        put("prompt", prompt)
                    }
                )
            )
            put(
                "parameters",
                JSONObject().apply {
                    put("aspectRatio", aspectRatio)
                    put("sampleCount", 1)
                    put("durationSeconds", validDuration)
                }
            )
        }.toString()

        var lastNotFoundMessage = ""
        for (modelName in VEO_MODEL_CANDIDATES) {
            val endpoint = "${baseUrl.trimEnd('/')}/models/$modelName:predictLongRunning"
            val request = Request.Builder()
                .url(endpoint)
                .addHeader("x-goog-api-key", apiKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    val json = JSONObject(rawBody)
                    val opName = json.optString("name", "").trim()
                    if (opName.isBlank()) {
                        throw IOException("Veo job submission returned no operation name.")
                    }
                    return opName to modelName
                }
                if (response.code == 404) {
                    lastNotFoundMessage = parseApiErrorMessage(rawBody, response.code)
                    // Try next candidate Veo model version
                } else {
                    throw IOException(parseApiErrorMessage(rawBody, response.code))
                }
            }
        }
        throw IOException(
            "No supported Veo video generation model endpoint responded ($lastNotFoundMessage). Ensure your VEO_API_KEY project has Veo enabled."
        )
    }

    private suspend fun pollUntilReady(
        apiKey: String,
        operationName: String,
        modelUsed: String,
        onProgress: (VeoGenerationProgress) -> Unit
    ): String {
        val cleanOp = operationName.trimStart('/')
        val opUrl = "${baseUrl.trimEnd('/')}/$cleanOp"

        for (attempt in 1..maxPollAttempts) {
            val fraction = (0.36f + (attempt.toFloat() / maxPollAttempts.toFloat()) * 0.48f).coerceIn(0.36f, 0.84f)
            onProgress(
                VeoGenerationProgress(
                    stage = AiVideoGenerationStage.RENDERING_VIDEO,
                    progressFraction = fraction,
                    statusMessage = "Rendering photorealistic human movement ($modelUsed • check $attempt)..."
                )
            )

            val request = Request.Builder()
                .url(opUrl)
                .addHeader("x-goog-api-key", apiKey)
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException(parseApiErrorMessage(rawBody, response.code))
                }
                val json = JSONObject(rawBody)
                val errorObj = json.optJSONObject("error")
                if (errorObj != null) {
                    val errMsg = errorObj.optString("message", "Veo generation failed.")
                    throw IOException("Veo operation error: $errMsg")
                }

                if (json.optBoolean("done", false)) {
                    val videoUri = extractGeneratedVideoUri(json)
                        ?: throw IOException("Veo finished rendering but returned no downloadable video URI.")
                    return videoUri
                }
            }

            delay(pollIntervalMs)
        }

        throw IOException("Veo video rendering timed out while waiting for completion.")
    }

    private fun downloadMp4File(
        apiKey: String,
        videoUri: String,
        destination: File
    ) {
        val request = Request.Builder()
            .url(videoUri)
            .addHeader("x-goog-api-key", apiKey)
            .get()
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val errBody = response.body?.string().orEmpty()
                throw IOException("Failed to download generated MP4 (${response.code}): ${errBody.take(180)}")
            }
            val body = response.body ?: throw IOException("Empty MP4 download stream.")
            destination.outputStream().use { out ->
                body.byteStream().copyTo(out)
            }
            if (!destination.exists() || destination.length() <= 0L) {
                destination.delete()
                throw IOException("Downloaded MP4 file was empty.")
            }
        }
    }

    companion object {
        val VEO_MODEL_CANDIDATES = listOf(
            "veo-3.1-generate-preview",
            "veo-3.0-generate-001",
            "veo-2.0-generate-001"
        )

        fun isConfiguredApiKey(rawKey: String): Boolean {
            val trimmed = rawKey.trim()
            return trimmed.isNotBlank() &&
                trimmed != "MY_VEO_API_KEY" &&
                !trimmed.startsWith("REPLACE_", ignoreCase = true)
        }

        fun extractGeneratedVideoUri(operationJson: JSONObject): String? {
            val responseObj = operationJson.optJSONObject("response") ?: return null
            // Primary Veo Gemini API schema: response.generateVideoResponse.generatedSamples[0].video.uri
            val genVid = responseObj.optJSONObject("generateVideoResponse")
            val samples = genVid?.optJSONArray("generatedSamples")
            if (samples != null && samples.length() > 0) {
                val first = samples.optJSONObject(0)
                val uri = first?.optJSONObject("video")?.optString("uri", "")?.trim()
                if (!uri.isNullOrBlank()) return uri
            }
            // Alternate schema fallback: response.videos[0].uri
            val videos = responseObj.optJSONArray("videos")
            if (videos != null && videos.length() > 0) {
                val uri = videos.optJSONObject(0)?.optString("uri", "")?.trim()
                if (!uri.isNullOrBlank()) return uri
            }
            return null
        }

        private fun parseApiErrorMessage(rawBody: String, httpCode: Int): String {
            return try {
                val err = JSONObject(rawBody).optJSONObject("error")
                val msg = err?.optString("message", "").orEmpty()
                if (msg.isNotBlank()) "Veo API ($httpCode): $msg" else "Veo API HTTP $httpCode"
            } catch (_: Exception) {
                "Veo API HTTP $httpCode: ${rawBody.take(180)}"
            }
        }

        fun defaultOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }
}
