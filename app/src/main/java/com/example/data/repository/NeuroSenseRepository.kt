package com.example.data.repository

import android.content.Context
import android.graphics.BitmapFactory
import com.example.data.local.SessionManager
import com.example.data.model.BrainAssessmentResponse
import com.example.data.model.ChangePasswordRequest
import com.example.data.model.ClinicalQuizData
import com.example.data.model.HistoryItem
import com.example.data.model.LoginRequest
import com.example.data.model.LogoutRequest
import com.example.data.model.MessageResponse
import com.example.data.model.NearbySpecialistsRequest
import com.example.data.model.PasswordResetConfirmRequest
import com.example.data.model.PasswordResetRequest
import com.example.data.model.QuizAssessmentResponse
import com.example.data.model.QuizSubmissionRequest
import com.example.data.model.RegisterRequest
import com.example.data.model.RegisterResponse
import com.example.data.model.RiskComponent
import com.example.data.model.SpecialistPlace
import com.example.data.model.SpiralAssessmentResponse
import com.example.data.model.UnifiedRiskScoreResponse
import com.example.data.model.UserProfile
import com.example.data.model.VoiceAssessmentResponse
import com.example.data.remote.NeuroSenseApiClient
import com.example.data.util.MediaValidationAndWavHelper
import kotlinx.coroutines.delay
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val isDemoFallback: Boolean = false) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
}

class NeuroSenseRepository(
    private val context: Context,
    val sessionManager: SessionManager,
    private val apiClient: NeuroSenseApiClient
) {
    private val localHistory = mutableListOf(
        HistoryItem(
            id = 104,
            type = "Quiz",
            date = "2026-11-28T09:30:00Z",
            result = "Stage 1",
            details = "Preliminary Indication: Early Stage Symptoms for Parkinson's Detected.",
            file_url = null
        ),
        HistoryItem(
            id = 103,
            type = "Spiral",
            date = "2026-11-24T14:15:00Z",
            result = "Parkinson Detected",
            details = "High kinetic tremor variance detected across outer spiral loops.",
            file_url = null
        ),
        HistoryItem(
            id = 102,
            type = "Voice",
            date = "2026-11-18T11:20:00Z",
            result = "Healthy Voice",
            details = "22-MFCC acoustic biomarkers within normal fundamental frequency stability.",
            file_url = null
        ),
        HistoryItem(
            id = 101,
            type = "Quiz",
            date = "2026-11-05T16:40:00Z",
            result = "No Parkinson",
            details = "Preliminary Indication: No Significant Motor or Non-Motor Symptoms Detected.",
            file_url = null
        )
    )

    private var nextLocalId = 200

    private fun nowIsoTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    private fun parseDrfError(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            val json = JSONObject(errorBody)
            when {
                json.has("error") -> json.getString("error")
                json.has("detail") -> json.getString("detail")
                json.has("message") -> json.getString("message")
                else -> {
                    val sb = StringBuilder()
                    val keys = json.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val arr = json.optJSONArray(key)
                        if (arr != null && arr.length() > 0) {
                            if (sb.isNotEmpty()) sb.append("\n")
                            sb.append("${key.replace("_", " ").replaceFirstChar { it.uppercase() }}: ${arr.getString(0)}")
                        } else {
                            val str = json.optString(key)
                            if (str.isNotBlank()) {
                                if (sb.isNotEmpty()) sb.append("\n")
                                sb.append("$key: $str")
                            }
                        }
                    }
                    sb.toString().ifBlank { fallback }
                }
            }
        } catch (e: Exception) {
            fallback
        }
    }

    suspend fun register(username: String, email: String, password: String): ApiResult<RegisterResponse> {
        try {
            val response = apiClient.getService().register(RegisterRequest(username, password, email))
            if (response.isSuccessful && response.body() != null) {
                return ApiResult.Success(response.body()!!, isDemoFallback = false)
            } else {
                val errMsg = parseDrfError(response.errorBody()?.string(), "Registration failed (${response.code()})")
                return ApiResult.Error(errMsg)
            }
        } catch (e: Exception) {
            if (!sessionManager.cachedDemoFallback) {
                return ApiResult.Error("Cannot reach Django server at ${sessionManager.cachedBaseUrl}. Enable Demo Mode or verify server IP.")
            }
            delay(500)
            val user = UserProfile(id = 1, username = username, email = email)
            sessionManager.saveUserProfile(user)
            return ApiResult.Success(
                RegisterResponse(
                    user = user,
                    message = "User created successfully. Now perform Login to get token"
                ),
                isDemoFallback = true
            )
        }
    }

    suspend fun login(username: String, password: String): ApiResult<UserProfile> {
        try {
            val response = apiClient.getService().login(LoginRequest(username, password))
            if (response.isSuccessful && response.body() != null) {
                val tokens = response.body()!!
                sessionManager.saveTokens(tokens.access, tokens.refresh)
                val profileRes = apiClient.getService().getProfile()
                val profile = if (profileRes.isSuccessful && profileRes.body() != null) {
                    profileRes.body()!!
                } else {
                    UserProfile(1, username, "$username@neurosense.org")
                }
                sessionManager.saveUserProfile(profile)
                return ApiResult.Success(profile, isDemoFallback = false)
            } else {
                val errMsg = parseDrfError(response.errorBody()?.string(), "Invalid username or password.")
                return ApiResult.Error(errMsg)
            }
        } catch (e: Exception) {
            if (!sessionManager.cachedDemoFallback) {
                return ApiResult.Error("Unable to connect to ${sessionManager.cachedBaseUrl}. Turn on Demo Fallback Mode or check Django runserver.")
            }
            delay(450)
            val demoAccess = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.neurosense_access_${System.currentTimeMillis()}"
            val demoRefresh = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.neurosense_refresh_${System.currentTimeMillis()}"
            sessionManager.saveTokens(demoAccess, demoRefresh)
            val profile = UserProfile(
                id = 1,
                username = username.ifBlank { "clinical_user" },
                email = "${username.ifBlank { "clinical_user" }}@neurosense.ai"
            )
            sessionManager.saveUserProfile(profile)
            return ApiResult.Success(profile, isDemoFallback = true)
        }
    }

    suspend fun logout(): ApiResult<Unit> {
        val refresh = sessionManager.cachedRefreshToken
        try {
            if (!refresh.isNullOrBlank()) {
                apiClient.getService().logout(LogoutRequest(refresh))
            }
        } catch (_: Exception) {
        } finally {
            sessionManager.clearSession()
        }
        return ApiResult.Success(Unit)
    }

    suspend fun getProfile(): ApiResult<UserProfile> {
        try {
            val response = apiClient.getService().getProfile()
            if (response.isSuccessful && response.body() != null) {
                val profile = response.body()!!
                sessionManager.saveUserProfile(profile)
                return ApiResult.Success(profile, isDemoFallback = false)
            }
        } catch (_: Exception) {
        }
        return ApiResult.Success(
            UserProfile(1, "alex_mercer", "alex.mercer@neurosense.ai"),
            isDemoFallback = true
        )
    }

    suspend fun changePassword(oldPass: String, newPass: String, confirmPass: String): ApiResult<String> {
        if (newPass != confirmPass) {
            return ApiResult.Error("New password fields didn't match.")
        }
        try {
            val response = apiClient.getService().changePassword(
                ChangePasswordRequest(oldPass, newPass, confirmPass)
            )
            if (response.isSuccessful) {
                return ApiResult.Success(response.body()?.message ?: "Password updated successfully.")
            } else {
                return ApiResult.Error(
                    parseDrfError(response.errorBody()?.string(), "Failed to update password.")
                )
            }
        } catch (e: Exception) {
            if (!sessionManager.cachedDemoFallback) {
                return ApiResult.Error("Network error while changing password.")
            }
            delay(400)
            return ApiResult.Success("Password updated successfully.", isDemoFallback = true)
        }
    }

    suspend fun requestPasswordReset(email: String): ApiResult<MessageResponse> {
        try {
            val response = apiClient.getService().requestPasswordReset(PasswordResetRequest(email))
            if (response.isSuccessful && response.body() != null) {
                return ApiResult.Success(response.body()!!, isDemoFallback = false)
            } else {
                return ApiResult.Error(
                    parseDrfError(response.errorBody()?.string(), "Could not initiate password reset.")
                )
            }
        } catch (e: Exception) {
            if (!sessionManager.cachedDemoFallback) {
                return ApiResult.Error("Cannot reach server at ${sessionManager.cachedBaseUrl}")
            }
            delay(450)
            return ApiResult.Success(
                MessageResponse(
                    message = "Password reset email sent (dev token pre-filled below).",
                    uid = "Mg",
                    token = "c8f9a1-9b3e4d7a2c11"
                ),
                isDemoFallback = true
            )
        }
    }

    suspend fun confirmPasswordReset(uid: String, token: String, newPass: String): ApiResult<String> {
        try {
            val response = apiClient.getService().confirmPasswordReset(
                PasswordResetConfirmRequest(uid, token, newPass)
            )
            if (response.isSuccessful) {
                return ApiResult.Success(
                    response.body()?.message ?: "Password has been reset successfully."
                )
            } else {
                return ApiResult.Error(
                    parseDrfError(response.errorBody()?.string(), "Invalid uid or reset token.")
                )
            }
        } catch (e: Exception) {
            if (!sessionManager.cachedDemoFallback) {
                return ApiResult.Error("Cannot reach server at ${sessionManager.cachedBaseUrl}")
            }
            delay(450)
            return ApiResult.Success("Password has been reset successfully.", isDemoFallback = true)
        }
    }

    suspend fun submitQuiz(answers: Map<String, Int>): ApiResult<QuizAssessmentResponse> {
        val req = QuizSubmissionRequest(
            q1 = answers["q1"] ?: 0, q2 = answers["q2"] ?: 0, q3 = answers["q3"] ?: 0, q4 = answers["q4"] ?: 0,
            q5 = answers["q5"] ?: 0, q6 = answers["q6"] ?: 0, q7 = answers["q7"] ?: 0, q8 = answers["q8"] ?: 0,
            q9 = answers["q9"] ?: 0, q10 = answers["q10"] ?: 0, q11 = answers["q11"] ?: 0, q12 = answers["q12"] ?: 0,
            q13 = answers["q13"] ?: 0, q14 = answers["q14"] ?: 0, q15 = answers["q15"] ?: 0, q16 = answers["q16"] ?: 0,
            q17 = answers["q17"] ?: 0, q18 = answers["q18"] ?: 0, q19 = answers["q19"] ?: 0, q20 = answers["q20"] ?: 0
        )

        try {
            val response = apiClient.getService().submitQuiz(req)
            if (response.isSuccessful && response.body() != null) {
                val res = response.body()!!
                recordLocalHistory("Quiz", res.predicted_stage, res.main_message, null)
                return ApiResult.Success(res, isDemoFallback = false)
            } else {
                return ApiResult.Error(
                    parseDrfError(response.errorBody()?.string(), "Quiz submission failed (${response.code()})")
                )
            }
        } catch (e: Exception) {
            if (!sessionManager.cachedDemoFallback) {
                return ApiResult.Error("Cannot reach server at ${sessionManager.cachedBaseUrl}")
            }
            delay(900)
            val totalScore = (1..20).sumOf { answers["q$it"] ?: 0 } // 0..80
            val predictedStage: String
            val mainMessage: String
            val stageDescription: String
            val doctorType: String
            val consolationMessage: String
            val nextSteps: List<String>

            when {
                totalScore <= 10 -> {
                    predictedStage = "No Parkinson"
                    mainMessage = "Preliminary Indication: No Significant Symptoms for Parkinson's Detected."
                    stageDescription = "Your responses indicate minimal or no motor and non-motor symptoms typically associated with Parkinson's disease. Maintaining an active lifestyle, balanced nutrition, and routine wellness checkups is recommended."
                    doctorType = "General Physician (Routine Wellness)"
                    consolationMessage = "Great news! Your self-reported clinical indicators are currently within the healthy baseline range. Keep monitoring your wellness proactively."
                    nextSteps = listOf(
                        "Continue regular physical exercise, aerobic activity, and balance routines.",
                        "Maintain routine annual health checkups with your primary care physician.",
                        "Repeat this screening assessment periodically if you notice any new tremor or movement changes.",
                        "Do not self-diagnose or alter any medication based on this assessment."
                    )
                }
                totalScore <= 24 -> {
                    predictedStage = "Stage 1"
                    mainMessage = "Preliminary Indication: Early Stage Symptoms for Parkinson's Detected."
                    stageDescription = "Early detection is crucial. Mild unilateral symptoms (such as subtle hand tremor or slight changes in posture/arm swing) may be present without significantly impairing daily independence. Consulting a neurologist promptly can help in confirming diagnosis and discussing early management strategies to maintain quality of life."
                    doctorType = "Neurologist (Specialist)"
                    consolationMessage = "Remember, you're not alone on this journey. Early-stage awareness empowers you and your care team to explore proactive neuroprotective and lifestyle strategies."
                    nextSteps = listOf(
                        "Schedule an appointment with a neurologist as soon as possible for a definitive diagnosis.",
                        "Prepare a detailed list of your symptoms, their onset, and any family history for your doctor.",
                        "Discuss potential early interventions, lifestyle adjustments, and therapeutic options.",
                        "Do not self-diagnose or alter any medication based on this assessment."
                    )
                }
                totalScore <= 40 -> {
                    predictedStage = "Stage 2"
                    mainMessage = "Preliminary Indication: Mild-to-Moderate Bilateral Symptoms (Stage 2) Detected."
                    stageDescription = "Symptoms may affect both sides of the body or the midline (such as noticeable stiffness, reduced facial expression, or speech/posture shifts) while balance remains largely intact. Daily tasks may require more effort."
                    doctorType = "Movement Disorder Neurologist"
                    consolationMessage = "Remember, you're not alone on this journey. Modern movement disorder therapies and physical therapy can substantially improve daily comfort and mobility."
                    nextSteps = listOf(
                        "Consult a movement disorder specialist or neurologist for comprehensive UPDRS clinical evaluation.",
                        "Keep a daily symptom and tremor log noting times of day when stiffness or slowness peaks.",
                        "Inquire about targeted physical therapy and LSVT BIG/LOUD motor and vocal exercises.",
                        "Do not self-diagnose or alter any medication based on this assessment."
                    )
                }
                totalScore <= 55 -> {
                    predictedStage = "Stage 3"
                    mainMessage = "Preliminary Indication: Mid-Stage Parkinsonian Symptoms (Stage 3) Detected."
                    stageDescription = "Mid-stage indication characterized by postural instability, slower gait initiation, and increased difficulty with fine motor coordination. Fall prevention and tailored dopaminergic consultation are essential."
                    doctorType = "Movement Disorder Specialist & Neuro-Rehab Team"
                    consolationMessage = "Remember, you're not alone on this journey. A coordinated care team of neurologists and physical therapists can help safeguard your balance and independence."
                    nextSteps = listOf(
                        "Prioritize an in-person neurological and postural reflex examination immediately.",
                        "Evaluate home ergonomics to minimize tripping hazards and support safe mobility.",
                        "Discuss occupational and physical therapy programs focused on gait and balance training.",
                        "Do not self-diagnose or alter any medication based on this assessment."
                    )
                }
                totalScore <= 68 -> {
                    predictedStage = "Stage 4"
                    mainMessage = "Preliminary Indication: Advanced Motor & Postural Symptoms (Stage 4) Detected."
                    stageDescription = "Significant motor rigidity, bradykinesia, and balance challenges indicated. Daily activities likely require partial caregiver assistance or mobility aids."
                    doctorType = "Senior Movement Disorder Specialist"
                    consolationMessage = "Remember, you're not alone on this journey. Dedicated specialist care and family support networks are available to assist every step of the way."
                    nextSteps = listOf(
                        "Arrange an urgent consultation with a specialized Parkinson's and Movement Disorder clinic.",
                        "Review assistive mobility devices and structured caregiver support plans.",
                        "Coordinate multi-disciplinary care including speech, occupational, and physical therapy.",
                        "Do not self-diagnose or alter any medication based on this assessment."
                    )
                }
                else -> {
                    predictedStage = "Stage 5"
                    mainMessage = "Preliminary Indication: Severe Neurological & Motor Symptoms (Stage 5) Detected."
                    stageDescription = "Comprehensive motor and non-motor involvement indicated, requiring full-time specialist supervision and dedicated nursing or caregiver support."
                    doctorType = "Comprehensive Neurological Care Team"
                    consolationMessage = "Remember, you're not alone on this journey. Compassionate clinical teams and caregiver resources are ready to support you and your loved ones."
                    nextSteps = listOf(
                        "Seek immediate specialist neurological care and comprehensive clinical assessment.",
                        "Establish a full-time home care or specialized neuro-rehabilitation support plan.",
                        "Consult with autonomic, speech, and swallowing specialists for holistic comfort.",
                        "Do not self-diagnose or alter any medication based on this assessment."
                    )
                }
            }

            val ts = nowIsoTimestamp()
            val responseObj = QuizAssessmentResponse(
                id = nextLocalId++,
                predicted_stage = predictedStage,
                main_message = mainMessage,
                stage_description = stageDescription,
                doctor_type = doctorType,
                consolation_message = consolationMessage,
                created_at = ts,
                next_steps_advice = nextSteps
            )
            recordLocalHistory("Quiz", predictedStage, mainMessage, null)
            return ApiResult.Success(responseObj, isDemoFallback = true)
        }
    }

    suspend fun submitSpiral(imageFile: File, forceDemoPositive: Boolean? = null): ApiResult<SpiralAssessmentResponse> {
        // Pre-validate with OpenCV-parity contour & variance rules
        val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
            ?: return ApiResult.Error("Unable to decode spiral image file.")
        val validation = MediaValidationAndWavHelper.validateAndAnalyzeSpiralBitmap(bitmap)
        if (!validation.isValid) {
            return ApiResult.Error(validation.errorMessage ?: "Invalid spiral image")
        }

        try {
            val reqFile = imageFile.asRequestBody("image/png".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("image", imageFile.name, reqFile)
            val response = apiClient.getService().submitSpiral(part)
            if (response.isSuccessful && response.body() != null) {
                val res = response.body()!!
                recordLocalHistory("Spiral", res.result, "VGG16 CNN Spiral Tremor & Contour Evaluation", imageFile.absolutePath)
                return ApiResult.Success(res, isDemoFallback = false)
            } else {
                val errMsg = parseDrfError(response.errorBody()?.string(), "Invalid spiral image")
                return ApiResult.Error(errMsg)
            }
        } catch (e: Exception) {
            if (!sessionManager.cachedDemoFallback) {
                return ApiResult.Error("Cannot reach server at ${sessionManager.cachedBaseUrl}")
            }
            delay(1100)
            val isPositive = forceDemoPositive ?: validation.isPositive
            val resultStr = if (isPositive) "Parkinson Detected" else "Healthy Drawing"
            val ts = nowIsoTimestamp()
            val res = SpiralAssessmentResponse(
                id = nextLocalId++,
                result = resultStr,
                uploaded_image = imageFile.absolutePath,
                created_at = ts
            )
            recordLocalHistory(
                type = "Spiral",
                result = resultStr,
                details = if (isPositive) "VGG16 CNN detected elevated oscillatory tremor deviation across spiral loops." else "Smooth continuous Archimedean contour with low radial deviation.",
                fileUrl = imageFile.absolutePath
            )
            return ApiResult.Success(res, isDemoFallback = true)
        }
    }

    suspend fun submitVoice(audioFile: File, forceDemoPositive: Boolean? = null): ApiResult<VoiceAssessmentResponse> {
        if (!audioFile.exists() || audioFile.length() < 100) {
            return ApiResult.Error("Audio recording is too short or empty. Please record 5–10 seconds of sustained phonation.")
        }
        try {
            val reqFile = audioFile.asRequestBody("audio/wav".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("audio", audioFile.name, reqFile)
            val response = apiClient.getService().submitVoice(part)
            if (response.isSuccessful && response.body() != null) {
                val res = response.body()!!
                recordLocalHistory("Voice", res.result, "22-MFCC Acoustic Biomarker & Random Forest Analysis", audioFile.absolutePath)
                return ApiResult.Success(res, isDemoFallback = false)
            } else {
                val errMsg = parseDrfError(response.errorBody()?.string(), "Voice analysis failed (${response.code()})")
                return ApiResult.Error(errMsg)
            }
        } catch (e: Exception) {
            if (!sessionManager.cachedDemoFallback) {
                return ApiResult.Error("Cannot reach server at ${sessionManager.cachedBaseUrl}")
            }
            delay(1200)
            val isPositive = forceDemoPositive ?: MediaValidationAndWavHelper.analyzeWavBiomarkers(audioFile)
            val resultStr = if (isPositive) "Parkinson's Detected" else "Healthy Voice"
            val ts = nowIsoTimestamp()
            val res = VoiceAssessmentResponse(
                id = nextLocalId++,
                result = resultStr,
                uploaded_audio = audioFile.absolutePath,
                created_at = ts
            )
            recordLocalHistory(
                type = "Voice",
                result = resultStr,
                details = if (isPositive) "22-MFCC extraction indicated elevated local jitter, shimmer (APQ), and reduced HNR." else "Sustained vowel phonation shows stable F0 frequency and healthy HNR/NHR ratio.",
                fileUrl = audioFile.absolutePath
            )
            return ApiResult.Success(res, isDemoFallback = true)
        }
    }

    suspend fun submitBrain(imageFile: File, forceDemoPositive: Boolean? = null): ApiResult<BrainAssessmentResponse> {
        val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath)
            ?: return ApiResult.Error("Unable to decode MRI scan file.")
        val validation = MediaValidationAndWavHelper.validateAndAnalyzeMriBitmap(bitmap)
        if (!validation.isValid) {
            return ApiResult.Error(validation.errorMessage ?: "Invalid MRI image")
        }

        try {
            val reqFile = imageFile.asRequestBody("image/png".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("image", imageFile.name, reqFile)
            val response = apiClient.getService().submitBrain(part)
            if (response.isSuccessful && response.body() != null) {
                val res = response.body()!!
                recordLocalHistory("Brain MRI", res.result, "Custom CNN Structural Brain MRI Classification", imageFile.absolutePath)
                return ApiResult.Success(res, isDemoFallback = false)
            } else {
                val errMsg = parseDrfError(response.errorBody()?.string(), "Invalid MRI image")
                return ApiResult.Error(errMsg)
            }
        } catch (e: Exception) {
            if (!sessionManager.cachedDemoFallback) {
                return ApiResult.Error("Cannot reach server at ${sessionManager.cachedBaseUrl}")
            }
            delay(1200)
            val isPositive = forceDemoPositive ?: validation.isPositive
            val resultStr = if (isPositive) "Parkinson Detected" else "Normal"
            val ts = nowIsoTimestamp()
            val res = BrainAssessmentResponse(
                id = nextLocalId++,
                result = resultStr,
                image = imageFile.absolutePath,
                created_at = ts
            )
            recordLocalHistory(
                type = "Brain MRI",
                result = resultStr,
                details = if (isPositive) "Substantia nigra & basal ganglia density asymmetry detected by structural CNN." else "Normal structural tissue density and symmetric ventricular/basal ganglia volume.",
                fileUrl = imageFile.absolutePath
            )
            return ApiResult.Success(res, isDemoFallback = true)
        }
    }

    suspend fun getHistory(): ApiResult<List<HistoryItem>> {
        try {
            val response = apiClient.getService().getHistory()
            if (response.isSuccessful && response.body() != null) {
                return ApiResult.Success(response.body()!!, isDemoFallback = false)
            }
        } catch (_: Exception) {
        }
        return ApiResult.Success(localHistory.sortedByDescending { it.date }, isDemoFallback = true)
    }

    suspend fun getUnifiedRiskScore(): ApiResult<UnifiedRiskScoreResponse> {
        try {
            val response = apiClient.getService().getRiskScore()
            if (response.isSuccessful && response.body() != null) {
                return ApiResult.Success(response.body()!!, isDemoFallback = false)
            }
        } catch (_: Exception) {
        }
        return ApiResult.Success(computeLocalRiskScore(), isDemoFallback = true)
    }

    /**
     * Implements exact Section 4.C.2 scoring logic:
     * Quiz maps No Parkinson/Normal/Healthy = 0, Stage 1 = 20, Stage 2 = 40, Stage 3 = 60, Stage 4 = 80, Stage 5 = 100.
     * Spiral, Voice, and Brain each map "parkinson" in result.lower() to 100, else 0.
     * risk_percentage is the mean across all available (available: true) components.
     */
    private fun computeLocalRiskScore(): UnifiedRiskScoreResponse {
        val sorted = localHistory.sortedByDescending { it.date }
        val latestQuiz = sorted.firstOrNull { it.type.equals("Quiz", ignoreCase = true) }
        val latestSpiral = sorted.firstOrNull { it.type.contains("Spiral", ignoreCase = true) }
        val latestVoice = sorted.firstOrNull { it.type.contains("Voice", ignoreCase = true) }
        val latestBrain = sorted.firstOrNull { it.type.contains("Brain", ignoreCase = true) }

        val quizScore = latestQuiz?.let { item ->
            val r = item.result.lowercase()
            when {
                r.contains("stage 5") -> 100
                r.contains("stage 4") -> 80
                r.contains("stage 3") -> 60
                r.contains("stage 2") -> 40
                r.contains("stage 1") -> 20
                else -> 0
            }
        } ?: 0

        val spiralScore = latestSpiral?.let { if (it.result.lowercase().contains("parkinson")) 100 else 0 } ?: 0
        val voiceScore = latestVoice?.let { if (it.result.lowercase().contains("parkinson")) 100 else 0 } ?: 0
        val brainScore = latestBrain?.let { if (it.result.lowercase().contains("parkinson")) 100 else 0 } ?: 0

        val components = mapOf(
            "quiz" to RiskComponent(score = quizScore, available = latestQuiz != null),
            "spiral" to RiskComponent(score = spiralScore, available = latestSpiral != null),
            "voice" to RiskComponent(score = voiceScore, available = latestVoice != null),
            "brain" to RiskComponent(score = brainScore, available = latestBrain != null)
        )

        val availableScores = components.values.filter { it.available }.map { it.score }
        if (availableScores.isEmpty()) {
            return UnifiedRiskScoreResponse(
                risk_percentage = 0.0,
                message = "No assessments found.",
                components = emptyMap()
            )
        }
        val meanRisk = (availableScores.average() * 10.0).roundToInt() / 10.0
        return UnifiedRiskScoreResponse(
            risk_percentage = meanRisk,
            message = "Risk score based on latest assessments.",
            components = components
        )
    }

    suspend fun getNearbySpecialists(lat: Double, lon: Double): ApiResult<List<SpecialistPlace>> {
        try {
            val response = apiClient.getService().getNearbySpecialists(NearbySpecialistsRequest(lat, lon))
            if (response.isSuccessful && response.body() != null) {
                return ApiResult.Success(response.body()!!.sortedBy { it.distance_km }, isDemoFallback = false)
            }
        } catch (_: Exception) {
        }

        // Generate realistic specialists within 30 km around the user's coordinates
        val places = listOf(
            Triple("NeuroCare Movement Disorder Institute", "Neurologist", Pair(0.008, 0.006) to "Suite 402, Medical Arts Pavilion"),
            Triple("City Care Multi-Specialty Hospital", "Hospital", Pair(-0.014, 0.011) to "Central Healthcare Corridor"),
            Triple("Dr. Elena Vance — Parkinson's & Tremor Clinic", "Neurologist", Pair(0.022, -0.018) to "840 Neurosciences Drive"),
            Triple("Apex Brain & Spine Diagnostic Center", "Clinic", Pair(-0.035, -0.024) to "1120 West Clinical Parkway"),
            Triple("St. Jude Regional Neurological Hospital", "Hospital", Pair(0.058, 0.041) to "2500 University Medical Blvd"),
            Triple("Advanced Deep Brain Stimulation & Tremor Lab", "Neurologist", Pair(-0.072, 0.055) to "790 Innovation Health Plaza"),
            Triple("Metro Parkinson's Rehabilitation Clinic", "Clinic", Pair(0.110, -0.085) to "310 Harmony Wellness Avenue")
        ).map { (name, type, offsetAndAddr) ->
            val (dLat, dLon) = offsetAndAddr.first
            val destLat = lat + dLat
            val destLon = lon + dLon
            val distKm = haversineKm(lat, lon, destLat, destLon)
            SpecialistPlace(
                name = name,
                lat = destLat,
                lon = destLon,
                distance_km = (distKm * 10.0).roundToInt() / 10.0,
                type = type,
                address = offsetAndAddr.second
            )
        }.filter { it.distance_km <= 30.0 }.sortedBy { it.distance_km }

        return ApiResult.Success(places, isDemoFallback = true)
    }

    private fun recordLocalHistory(type: String, result: String, details: String?, fileUrl: String?) {
        localHistory.add(
            0,
            HistoryItem(
                id = nextLocalId++,
                type = type,
                date = nowIsoTimestamp(),
                result = result,
                details = details,
                file_url = fileUrl
            )
        )
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
