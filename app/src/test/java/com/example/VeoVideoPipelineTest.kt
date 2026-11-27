package com.example

import com.example.data.ai.FitSphereAiRepository
import com.example.data.model.AiGeneratedVideoRecord
import com.example.data.model.AiVideoCatalogPresets
import com.example.data.model.AiVideoCustomization
import com.example.data.model.AiVideoGenerationStage
import com.example.data.model.AiVideoSubjectType
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.video.VeoVideoGenerationService
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class VeoVideoPipelineTest {

    @Test
    fun `action prompt planner covers all 11 workout exercises and 9 cooking presets with photorealistic continuous motion`() {
        val expectedExercises = listOf(
            "Push-ups", "Squats", "Pull-ups", "Bicep curls", "Bench press",
            "Deadlifts", "Lunges", "Planks", "Yoga", "Jumping jacks", "Treadmill running"
        )
        assertEquals(11, AiVideoCatalogPresets.workoutPresets.size)
        expectedExercises.forEach { name ->
            val plan = FitSphereAiRepository.buildDeterministicActionPromptPlan(
                subjectType = AiVideoSubjectType.WORKOUT,
                subjectName = name,
                customDetails = "",
                customization = AiVideoCustomization(
                    gender = "Male",
                    bodyType = "Athletic Muscular",
                    environment = "Modern Dark Gym",
                    cameraAngle = "Side View",
                    durationSeconds = 6,
                    language = "English"
                )
            )
            assertTrue("Prompt must request photorealistic live-action for $name", plan.actionPrompt.contains("Photorealistic", ignoreCase = true))
            assertTrue("Prompt must forbid static posing for $name", plan.actionPrompt.contains("no static posing", ignoreCase = true))
            assertTrue("Safety review must not be blank for $name", plan.techniqueSafetyReview.isNotBlank())
            assertEquals(4, plan.subtitlesSteps.size)
        }

        assertEquals(9, AiVideoCatalogPresets.cookingPresets.size)
        AiVideoCatalogPresets.cookingPresets.forEach { cooking ->
            val plan = FitSphereAiRepository.buildDeterministicActionPromptPlan(
                subjectType = AiVideoSubjectType.COOKING,
                subjectName = cooking.title,
                customDetails = "",
                customization = AiVideoCustomization(
                    gender = "Female",
                    environment = "Warm Culinary Kitchen",
                    cameraAngle = "Close-Up",
                    language = "Hindi (हिन्दी)"
                )
            )
            assertTrue("Prompt must specify kitchen setting", plan.actionPrompt.contains("Warm Culinary Kitchen"))
            assertTrue("Hindi subtitles expected", plan.subtitlesSteps.first().contains("तैयारी"))
        }
    }

    @Test
    fun `veo service rejects missing or placeholder api key without fabricating video`() = runTest {
        val tempDir = Files.createTempDirectory("veo_missing_key").toFile()
        val service = VeoVideoGenerationService(
            apiKeyProvider = { "MY_VEO_API_KEY" }
        )
        val plan = FitSphereAiRepository.buildDeterministicActionPromptPlan(
            AiVideoSubjectType.WORKOUT,
            "Push-ups",
            "",
            AiVideoCustomization()
        )

        val result = service.generateAndDownloadVideo(
            subjectType = AiVideoSubjectType.WORKOUT,
            subjectName = "Push-ups",
            category = "Chest & Core",
            customization = AiVideoCustomization(),
            promptPlan = plan,
            outputDirectory = tempDir,
            onProgress = {}
        )

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("VEO_API_KEY") == true)
        assertTrue(tempDir.listFiles().isNullOrEmpty())
        tempDir.deleteRecursively()
    }

    @Test
    fun `veo service executes predictLongRunning, handles 404 model fallback, polls operation, and downloads real mp4 bytes`() = runTest {
        val fakeMp4Bytes = byteArrayOf(0x00, 0x00, 0x00, 0x18, 0x66, 0x74, 0x79, 0x70, 0x6D, 0x70, 0x34, 0x32)
        var pollCount = 0
        var saw404Fallback = false

        val interceptor = Interceptor { chain ->
            val req = chain.request()
            val url = req.url.toString()
            assertEquals("test-veo-secret-key", req.header("x-goog-api-key"))

            when {
                url.contains("veo-3.1-generate-preview:predictLongRunning") -> {
                    saw404Fallback = true
                    Response.Builder()
                        .request(req)
                        .protocol(Protocol.HTTP_1_1)
                        .code(404)
                        .message("Not Found")
                        .body("""{"error":{"message":"Model veo-3.1-generate-preview not available"}}""".toResponseBody("application/json".toMediaType()))
                        .build()
                }
                url.contains("veo-3.0-generate-001:predictLongRunning") -> {
                    Response.Builder()
                        .request(req)
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body("""{"name":"operations/veo-op-123"}""".toResponseBody("application/json".toMediaType()))
                        .build()
                }
                url.endsWith("/operations/veo-op-123") -> {
                    pollCount++
                    val json = if (pollCount < 2) {
                        """{"name":"operations/veo-op-123","done":false}"""
                    } else {
                        """
                        {
                          "name": "operations/veo-op-123",
                          "done": true,
                          "response": {
                            "generateVideoResponse": {
                              "generatedSamples": [
                                { "video": { "uri": "https://generativelanguage.googleapis.com/v1beta/files/vid123:download?alt=media" } }
                              ]
                            }
                          }
                        }
                        """.trimIndent()
                    }
                    Response.Builder()
                        .request(req)
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(json.toResponseBody("application/json".toMediaType()))
                        .build()
                }
                url.contains("/files/vid123:download") -> {
                    Response.Builder()
                        .request(req)
                        .protocol(Protocol.HTTP_1_1)
                        .code(200)
                        .message("OK")
                        .body(fakeMp4Bytes.toResponseBody("video/mp4".toMediaType()))
                        .build()
                }
                else -> error("Unexpected URL in test: $url")
            }
        }

        val testClient = OkHttpClient.Builder().addInterceptor(interceptor).build()
        val tempDir = Files.createTempDirectory("veo_success").toFile()
        val service = VeoVideoGenerationService(
            client = testClient,
            baseUrl = "https://generativelanguage.googleapis.com/v1beta",
            apiKeyProvider = { "test-veo-secret-key" },
            pollIntervalMs = 5L,
            maxPollAttempts = 5
        )
        val observedStages = mutableListOf<AiVideoGenerationStage>()
        val plan = FitSphereAiRepository.buildDeterministicActionPromptPlan(
            AiVideoSubjectType.COOKING,
            "Make & Blend Banana Peanut Protein Shake",
            "Use blender cleanly",
            AiVideoCustomization(environment = "Warm Culinary Kitchen")
        )

        val result = service.generateAndDownloadVideo(
            subjectType = AiVideoSubjectType.COOKING,
            subjectName = "Make & Blend Banana Peanut Protein Shake",
            category = "Protein Shakes",
            customization = AiVideoCustomization(environment = "Warm Culinary Kitchen"),
            promptPlan = plan,
            outputDirectory = tempDir,
            onProgress = { observedStages.add(it.stage) }
        )

        assertTrue("Expected success, got ${result.exceptionOrNull()}", result.isSuccess)
        assertTrue(saw404Fallback)
        assertEquals(2, pollCount)
        assertTrue(observedStages.contains(AiVideoGenerationStage.SUBMITTING_JOB))
        assertTrue(observedStages.contains(AiVideoGenerationStage.RENDERING_VIDEO))
        assertTrue(observedStages.contains(AiVideoGenerationStage.DOWNLOADING_MP4))
        assertTrue(observedStages.contains(AiVideoGenerationStage.COMPLETED))

        val record = result.getOrThrow()
        assertEquals("veo-3.0-generate-001", record.modelUsed)
        val savedMp4 = File(record.localMp4Path)
        assertTrue(savedMp4.exists())
        assertEquals(fakeMp4Bytes.size.toLong(), savedMp4.length())
        tempDir.deleteRecursively()
    }

    @Test
    fun `generated ai video json codec roundtrips record metadata cleanly`() {
        val record = AiGeneratedVideoRecord(
            id = "ai_rec_test_1",
            title = "Squats",
            subjectType = AiVideoSubjectType.WORKOUT.name,
            category = "Legs & Glutes",
            actionPrompt = "Photorealistic squats...",
            techniqueSafetyReview = "Knees aligned cleanly.",
            subtitlesSteps = listOf("Step 1", "Step 2"),
            customizationSummary = "Female • Lean & Toned",
            languageLabel = "English",
            cameraAngle = "Side View",
            durationSeconds = 6,
            localMp4Path = "/tmp/test_ai_clip.mp4",
            remoteVideoUri = "https://example.com/video.mp4",
            modelUsed = "veo-3.0-generate-001",
            createdAtMs = 1700000000000L
        )

        val encoded = ThemePreferencesRepository.encodeAiVideoRecords(listOf(record))
        val decoded = ThemePreferencesRepository.decodeAiVideoRecords(encoded)
        assertEquals(1, decoded.size)
        assertEquals("ai_rec_test_1", decoded.first().id)
        assertEquals("Squats", decoded.first().title)
        assertEquals(listOf("Step 1", "Step 2"), decoded.first().subtitlesSteps)
    }

    @Test
    fun `extractGeneratedVideoUri supports primary and fallback response JSON schemas`() {
        val primary = JSONObject(
            """{"done":true,"response":{"generateVideoResponse":{"generatedSamples":[{"video":{"uri":"https://cdn.example.com/a.mp4"}}]}}}"""
        )
        assertEquals("https://cdn.example.com/a.mp4", VeoVideoGenerationService.extractGeneratedVideoUri(primary))

        val fallback = JSONObject(
            """{"done":true,"response":{"videos":[{"uri":"https://cdn.example.com/b.mp4"}]}}"""
        )
        assertEquals("https://cdn.example.com/b.mp4", VeoVideoGenerationService.extractGeneratedVideoUri(fallback))
    }
}
