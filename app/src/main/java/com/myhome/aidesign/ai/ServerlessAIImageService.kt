package com.myhome.aidesign.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import com.myhome.aidesign.config.AppConfig
import com.myhome.aidesign.models.AiGenerationRequest
import com.myhome.aidesign.models.AiGenerationResult
import com.myhome.aidesign.models.AiMode
import com.myhome.aidesign.models.LimitReason
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

class ServerlessAIImageService(private val context: Context) : AIImageService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    override suspend fun generateRoomDesign(request: AiGenerationRequest) =
        executeImageToImage(request.copy(mode = AiMode.ROOM_DESIGN))

    override suspend fun generateHomeDesign(request: AiGenerationRequest) =
        executeImageToImage(request.copy(mode = AiMode.HOME_DESIGN))

    override suspend fun generateFlooringDesign(request: AiGenerationRequest) =
        executeImageToImage(request.copy(mode = AiMode.FLOORING_DESIGN))

    override suspend fun generateWallDesign(request: AiGenerationRequest) =
        executeImageToImage(request.copy(mode = AiMode.WALL_DESIGN))

    private suspend fun executeImageToImage(request: AiGenerationRequest): AiGenerationResult =
        withContext(Dispatchers.IO) {
            if (!AppConfig.isAiEndpointConfigured()) {
                return@withContext AiGenerationResult.NotConfigured(
                    title = "AI Gateway Not Configured",
                    message = "No serverless AI endpoint is configured yet. Set AI_API_BASE_URL in gradle.properties."
                )
            }

            try {
                val imageBytes = loadAndCompressImage(request.sourceImageUri)
                    ?: return@withContext AiGenerationResult.Error("Unable to read the selected photo. Please try another image.")

                val prompt = buildStructuredPrompt(request)
                val multipartBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("mode", request.mode.id)
                    .addFormDataPart("primaryOption", request.primaryOption)
                    .addFormDataPart("style", request.style)
                    .addFormDataPart("colorPreference", request.colorPreference)
                    .addFormDataPart("prompt", prompt)
                    .addFormDataPart(
                        "image",
                        "source.jpg",
                        imageBytes.toRequestBody("image/jpeg".toMediaType())
                    )
                    .build()

                val endpoint = AppConfig.aiApiBaseUrl.trimEnd('/') + "/generate"
                val httpRequest = Request.Builder()
                    .url(endpoint)
                    .post(multipartBody)
                    .build()

                client.newCall(httpRequest).execute().use { response ->
                    val contentType = response.header("Content-Type").orEmpty()
                    if (!response.isSuccessful) {
                        val errBody = response.body?.string().orEmpty()
                        val jsonErr = runCatching { JSONObject(errBody) }.getOrNull()
                        val codeStr = jsonErr?.optString("code").orEmpty()
                        val msg = jsonErr?.optString("error")?.takeIf { it.isNotBlank() }
                            ?: errBody.ifBlank { "AI service returned HTTP ${response.code}." }

                        val lower = (codeStr + " " + msg).lowercase()
                        val isQuotaExhausted = response.code == 429 ||
                            codeStr == "DAILY_QUOTA_EXHAUSTED" ||
                            lower.contains("quota") ||
                            lower.contains("neuron") ||
                            lower.contains("rate limit") ||
                            lower.contains("limit exceeded") ||
                            lower.contains("exhausted") ||
                            lower.contains("too many requests")

                        if (isQuotaExhausted) {
                            return@withContext AiGenerationResult.DailyLimitReached(LimitReason.GLOBAL_QUOTA_EXHAUSTED)
                        }
                        return@withContext AiGenerationResult.Error(msg)
                    }

                    val body = response.body
                        ?: return@withContext AiGenerationResult.Error("Empty response from AI gateway.")

                    val resultBytes: ByteArray = if (contentType.contains("application/json", ignoreCase = true)) {
                        val json = JSONObject(body.string())
                        val base64Str = json.optString("imageBase64", "")
                        if (base64Str.isBlank()) {
                            return@withContext AiGenerationResult.Error("AI gateway response did not contain imageBase64.")
                        }
                        Base64.decode(base64Str.substringAfter("base64,"), Base64.DEFAULT)
                    } else {
                        body.bytes()
                    }

                    val outDir = File(context.cacheDir, "ai_results").apply { mkdirs() }
                    val outFile = File(outDir, "ai_design_${System.currentTimeMillis()}.jpg")
                    FileOutputStream(outFile).use { it.write(resultBytes) }

                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        outFile
                    )
                    AiGenerationResult.Success(uri)
                }
            } catch (_: SocketTimeoutException) {
                AiGenerationResult.Error("The AI server took too long to respond. Please try again.")
            } catch (e: IOException) {
                AiGenerationResult.Error("Network error: ${e.localizedMessage ?: "Check your internet connection."}")
            } catch (e: Exception) {
                AiGenerationResult.Error("Unexpected error: ${e.localizedMessage ?: "Generation failed."}")
            }
        }

    private fun buildStructuredPrompt(req: AiGenerationRequest): String {
        val basePreservation =
            "Keep the exact room layout, walls, windows, doors, and camera perspective from the reference image."
        val instruction = when (req.mode) {
            AiMode.ROOM_DESIGN ->
                "Photorealistic interior redesign of this ${req.primaryOption} in ${req.style} style with a ${req.colorPreference} color palette, upgraded luxury furniture, lighting, and decor. $basePreservation"
            AiMode.HOME_DESIGN ->
                "Photorealistic architectural redesign of this house in ${req.style} style with ${req.colorPreference} tones while preserving building structure and camera angle."
            AiMode.FLOORING_DESIGN ->
                "Replace only the floor in the reference photo with realistic ${req.primaryOption} flooring in ${req.style} style and ${req.colorPreference} tones. Keep walls and furniture the same."
            AiMode.WALL_DESIGN ->
                "Redesign only the walls in the reference photo using ${req.primaryOption} in ${req.style} finish and ${req.colorPreference} tones. Keep furniture and layout the same."
        }
        return if (req.customPrompt.isNotBlank()) {
            "$instruction ${req.customPrompt.trim()}"
        } else {
            instruction
        }
    }

    private fun loadAndCompressImage(uri: Uri): ByteArray? {
        val rawStream = context.contentResolver.openInputStream(uri) ?: return null
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        rawStream.use { BitmapFactory.decodeStream(it, null, boundsOptions) }

        val maxDim = 480
        var sampleSize = 1
        while (boundsOptions.outWidth / sampleSize > maxDim * 2 || boundsOptions.outHeight / sampleSize > maxDim * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOptions)
        } ?: return null

        val w = decoded.width
        val h = decoded.height
        val finalBitmap = if (w > maxDim || h > maxDim) {
            val scale = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
            val nw = (w * scale).toInt().coerceAtLeast(1)
            val nh = (h * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, nw, nh, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val out = ByteArrayOutputStream()
        finalBitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
        finalBitmap.recycle()
        return out.toByteArray()
    }
}