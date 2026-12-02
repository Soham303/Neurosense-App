package com.example.data.model

data class RegisterRequest(
    val username: String,
    val password: String,
    val email: String
)

data class UserProfile(
    val id: Int,
    val username: String,
    val email: String
)

data class RegisterResponse(
    val user: UserProfile?,
    val message: String?
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class TokenPairResponse(
    val refresh: String,
    val access: String
)

data class TokenRefreshRequest(
    val refresh: String
)

data class TokenRefreshResponse(
    val access: String
)

data class LogoutRequest(
    val refresh: String
)

data class ChangePasswordRequest(
    val old_password: String,
    val new_password: String,
    val confirm_password: String
)

data class MessageResponse(
    val message: String?,
    val uid: String? = null,
    val token: String? = null
)

data class PasswordResetRequest(
    val email: String
)

data class PasswordResetConfirmRequest(
    val uid: String,
    val token: String,
    val new_password: String
)

data class QuizSubmissionRequest(
    val q1: Int, val q2: Int, val q3: Int, val q4: Int,
    val q5: Int, val q6: Int, val q7: Int, val q8: Int,
    val q9: Int, val q10: Int, val q11: Int, val q12: Int,
    val q13: Int, val q14: Int, val q15: Int, val q16: Int,
    val q17: Int, val q18: Int, val q19: Int, val q20: Int
)

data class QuizAssessmentResponse(
    val id: Int,
    val user: Int = 1,
    val q1: Int = 0, val q2: Int = 0, val q3: Int = 0, val q4: Int = 0,
    val q5: Int = 0, val q6: Int = 0, val q7: Int = 0, val q8: Int = 0,
    val q9: Int = 0, val q10: Int = 0, val q11: Int = 0, val q12: Int = 0,
    val q13: Int = 0, val q14: Int = 0, val q15: Int = 0, val q16: Int = 0,
    val q17: Int = 0, val q18: Int = 0, val q19: Int = 0, val q20: Int = 0,
    val predicted_stage: String,
    val main_message: String,
    val stage_description: String,
    val doctor_type: String,
    val consolation_message: String,
    val created_at: String,
    val next_steps_advice: List<String>
)

data class SpiralAssessmentResponse(
    val id: Int,
    val user: Int = 1,
    val result: String,
    val uploaded_image: String?,
    val created_at: String
)

data class VoiceAssessmentResponse(
    val id: Int,
    val user: Int = 1,
    val result: String,
    val uploaded_audio: String?,
    val created_at: String
)

data class BrainAssessmentResponse(
    val id: Int,
    val user: Int = 1,
    val result: String,
    val image: String?,
    val created_at: String
)

data class HistoryItem(
    val id: Int,
    val type: String, // "Quiz", "Spiral", "Voice", "Brain MRI"
    val date: String,
    val result: String,
    val details: String?,
    val file_url: String?
)

data class RiskComponent(
    val score: Int,
    val available: Boolean
)

data class RiskComponentsMap(
    val quiz: RiskComponent = RiskComponent(0, false),
    val spiral: RiskComponent = RiskComponent(0, false),
    val voice: RiskComponent = RiskComponent(0, false),
    val brain: RiskComponent = RiskComponent(0, false)
)

data class UnifiedRiskScoreResponse(
    val risk_percentage: Double,
    val message: String,
    val components: Map<String, RiskComponent>?
)

data class NearbySpecialistsRequest(
    val lat: Double,
    val lon: Double
)

data class SpecialistPlace(
    val name: String,
    val lat: Double,
    val lon: Double,
    val distance_km: Double,
    val type: String, // "Neurologist", "Hospital", "Clinic"
    val address: String
)

data class ClinicalQuizQuestion(
    val key: String,
    val number: Int,
    val section: Int,
    val sectionTitle: String,
    val text: String
)

object ClinicalQuizData {
    val ordinalChoices = listOf(
        0 to "Never",
        1 to "Rarely",
        2 to "Sometimes",
        3 to "Often",
        4 to "Always"
    )

    val questions: List<ClinicalQuizQuestion> = listOf(
        // Section 1 (Questions 1-4)
        ClinicalQuizQuestion("q1", 1, 1, "Motor & Cardinal Tremor Symptoms", "Do you experience tremors in hands, arms, legs, jaw, or head?"),
        ClinicalQuizQuestion("q2", 2, 1, "Motor & Cardinal Tremor Symptoms", "Have you noticed slowness in daily movements like walking or eating?"),
        ClinicalQuizQuestion("q3", 3, 1, "Motor & Cardinal Tremor Symptoms", "Do you experience stiffness or rigidity in limbs or trunk?"),
        ClinicalQuizQuestion("q4", 4, 1, "Motor & Cardinal Tremor Symptoms", "Do you have trouble with balance or tend to fall?"),
        // Section 2 (Questions 5-8)
        ClinicalQuizQuestion("q5", 5, 2, "Gait, Posture & Facial Expression", "Has your walking changed (e.g., shuffling, slow start)?"),
        ClinicalQuizQuestion("q6", 6, 2, "Gait, Posture & Facial Expression", "Do you lean forward or stoop while walking?"),
        ClinicalQuizQuestion("q7", 7, 2, "Gait, Posture & Facial Expression", "Has your face become less expressive or more blank?"),
        ClinicalQuizQuestion("q8", 8, 2, "Gait, Posture & Facial Expression", "Do your arms swing less while walking?"),
        // Section 3 (Questions 9-12)
        ClinicalQuizQuestion("q9", 9, 3, "Fine Motor, Sensory & REM Sleep", "Has your handwriting become smaller or harder to read?"),
        ClinicalQuizQuestion("q10", 10, 3, "Fine Motor, Sensory & REM Sleep", "Do you struggle with fine finger tasks like buttoning clothes?"),
        ClinicalQuizQuestion("q11", 11, 3, "Fine Motor, Sensory & REM Sleep", "Do you have trouble smelling things (loss of smell)?"),
        ClinicalQuizQuestion("q12", 12, 3, "Fine Motor, Sensory & REM Sleep", "Do you act out dreams (e.g., punch, kick, talk)?"),
        // Section 4 (Questions 13-16)
        ClinicalQuizQuestion("q13", 13, 4, "Cognitive, Mood & Autonomic Function", "Do you feel sleepy during the day despite full sleep?"),
        ClinicalQuizQuestion("q14", 14, 4, "Cognitive, Mood & Autonomic Function", "Do you feel anxious, depressed, or disinterested?"),
        ClinicalQuizQuestion("q15", 15, 4, "Cognitive, Mood & Autonomic Function", "Do you forget things or struggle to make decisions?"),
        ClinicalQuizQuestion("q16", 16, 4, "Cognitive, Mood & Autonomic Function", "Do you feel dizzy or faint when you stand up?"),
        // Section 5 (Questions 17-20)
        ClinicalQuizQuestion("q17", 17, 5, "Systemic Symptoms & Clinical History", "Do you feel constipated frequently?"),
        ClinicalQuizQuestion("q18", 18, 5, "Systemic Symptoms & Clinical History", "Have others noticed changes in behavior or thinking?"),
        ClinicalQuizQuestion("q19", 19, 5, "Systemic Symptoms & Clinical History", "Are there any symptoms that bother you which haven’t been asked?"),
        ClinicalQuizQuestion("q20", 20, 5, "Systemic Symptoms & Clinical History", "Have you been diagnosed with Parkinson's disease by a medical professional?")
    )

    fun isPositiveIndication(resultText: String): Boolean {
        val lower = resultText.lowercase().trim()
        if (lower.contains("no parkinson") || lower.contains("no pd") || lower.contains("healthy") || lower == "normal") {
            return false
        }
        return lower.contains("parkinson") ||
            lower.contains("detected") ||
            lower.contains("stage 1") ||
            lower.contains("stage 2") ||
            lower.contains("stage 3") ||
            lower.contains("stage 4") ||
            lower.contains("stage 5")
    }

    fun stageToNumber(stageText: String): Int {
        val lower = stageText.lowercase()
        return when {
            lower.contains("stage 5") -> 5
            lower.contains("stage 4") -> 4
            lower.contains("stage 3") -> 3
            lower.contains("stage 2") -> 2
            lower.contains("stage 1") -> 1
            else -> 0
        }
    }
}
