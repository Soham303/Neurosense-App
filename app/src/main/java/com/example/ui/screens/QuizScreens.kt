package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ClinicalQuizData
import com.example.data.model.SpecialistPlace
import com.example.data.util.MediaValidationAndWavHelper
import com.example.ui.components.GradientButton
import com.example.ui.components.MedicalDisclaimerCard
import com.example.ui.components.NearbySpecialistsMapSection
import com.example.ui.components.SemanticResultBadge
import com.example.ui.components.StatusBannerAlert
import com.example.ui.theme.BrandPurpleEnd
import com.example.ui.theme.BrandPurpleStart
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.HealthyBg
import com.example.ui.theme.HealthyText
import com.example.ui.theme.MedicalBg
import com.example.ui.theme.PrimaryBrandGradient
import com.example.ui.theme.QuizAmberGradient
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.StarryCelebrationGradient
import com.example.ui.theme.SubmitGreenTealGradient
import com.example.ui.viewmodel.NeuroSenseUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizWizardScreen(
    uiState: NeuroSenseUiState,
    onAnswerSelected: (String, Int) -> Unit,
    onNextSection: () -> Unit,
    onPreviousSection: () -> Unit,
    onPrefillPreset: (Boolean) -> Unit,
    onClearMessages: () -> Unit
) {
    BackHandler { onPreviousSection() }

    val currentSection = uiState.quizSection
    val sectionQuestions = ClinicalQuizData.questions.filter { it.section == currentSection }
    val sectionTitle = sectionQuestions.firstOrNull()?.sectionTitle ?: "Clinical Screening"
    val answeredCount = uiState.quizAnswers.size
    val progressFraction = (answeredCount / 20f).coerceIn(0.05f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp)) {
            // Top Header & Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPreviousSection,
                        modifier = Modifier.testTag("quiz_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous",
                            tint = Slate900
                        )
                    }
                    Column {
                        Text(
                            text = "20-Question Clinical Screening Quiz",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Section $currentSection of 5 • $sectionTitle",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandPurpleStart,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFF3E8FF)
                ) {
                    Text(
                        text = "$answeredCount / 20",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrandPurpleStart,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = BrandPurpleStart,
                trackColor = Slate200
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Sample Fill Bar for convenient testing
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { onPrefillPreset(true) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quiz_prefill_healthy_btn")
                ) {
                    Text("Prefill Healthy Sample", fontSize = 12.sp)
                }
                FilledTonalButton(
                    onClick = { onPrefillPreset(false) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quiz_prefill_stage1_btn")
                ) {
                    Text("Prefill Stage 1 Sample", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            StatusBannerAlert(
                errorMessage = uiState.errorMessage,
                successMessage = uiState.successBannerMessage,
                onDismiss = onClearMessages
            )

            // 4 Questions for Current Section
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                sectionQuestions.forEach { q ->
                    val selectedScore = uiState.quizAnswers[q.key]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_question_card_${q.key}"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selectedScore != null) BrandPurpleEnd.copy(alpha = 0.4f) else Slate200
                        )
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (selectedScore != null) BrandPurpleStart else Slate100,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${q.number}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selectedScore != null) Color.White else Slate700,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = q.text,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Slate900,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ClinicalQuizData.ordinalChoices.forEach { (scoreVal, label) ->
                                    val isSelected = selectedScore == scoreVal
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onAnswerSelected(q.key, scoreVal) }
                                            .testTag("quiz_option_${q.key}_$scoreVal"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) BrandPurpleStart else Slate100,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) BrandPurpleStart else Slate200
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "$label ($scoreVal)",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (isSelected) Color.White else Slate700,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Wizard Navigation Row (Previous & Next / Submit Assessment)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onPreviousSection,
                    modifier = Modifier
                        .weight(0.42f)
                        .height(52.dp)
                        .testTag("quiz_previous_btn"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, Slate500)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = Slate700,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (currentSection == 1) "Cancel" else "Previous",
                        color = Slate700,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (currentSection < 5) {
                    GradientButton(
                        text = "Next Section (${currentSection + 1}/5)",
                        gradient = PrimaryBrandGradient,
                        onClick = onNextSection,
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        modifier = Modifier.weight(0.58f),
                        testTag = "quiz_next_btn"
                    )
                } else {
                    GradientButton(
                        text = if (uiState.isLoading) "Analyzing Stage..." else "Submit Assessment",
                        gradient = SubmitGreenTealGradient,
                        onClick = onNextSection,
                        isLoading = uiState.isLoading,
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(0.58f),
                        testTag = "quiz_submit_btn"
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            MedicalDisclaimerCard()
        }
    }
}

@Composable
fun QuizResultScreen(
    uiState: NeuroSenseUiState,
    onAllDoneClick: () -> Unit,
    onRetakeQuiz: () -> Unit,
    onLocationUpdated: (Double, Double, String) -> Unit,
    onSelectSpecialist: (SpecialistPlace) -> Unit,
    onNavigateBack: () -> Unit
) {
    BackHandler { onNavigateBack() }

    val context = LocalContext.current
    val result = uiState.latestQuizResult
    val predictedStage = result?.predicted_stage ?: "Stage 1"
    val mainMessage = result?.main_message ?: "Preliminary Indication: Early Stage Symptoms for Parkinson's Detected."
    val stageDesc = result?.stage_description
        ?: "Early detection is crucial. Consulting a neurologist promptly can help in confirming diagnosis and discussing early management strategies."
    val doctorType = result?.doctor_type ?: "Neurologist (Specialist)"
    val consolation = result?.consolation_message ?: "Remember, you're not alone on this journey."
    val nextSteps = result?.next_steps_advice ?: listOf(
        "Schedule an appointment with a neurologist as soon as possible for a definitive diagnosis.",
        "Prepare a detailed list of your symptoms, their onset, and any family history for your doctor.",
        "Discuss potential early interventions, lifestyle adjustments, and therapeutic options.",
        "Do not self-diagnose or alter any medication based on this assessment."
    )
    val isPositive = ClinicalQuizData.isPositiveIndication(predictedStage)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 640.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner with main_message
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_result_hero_card"),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryBrandGradient)
                        .padding(22.dp)
                ) {
                    Column {
                        Text(
                            text = "20-Question Clinical Screening Report",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = mainMessage,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Prominent Medical Disclaimer Card
            MedicalDisclaimerCard()

            // Preliminary Indication & Potential Stage Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_stage_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Preliminary Indication & Potential Stage",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        SemanticResultBadge(resultText = predictedStage)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stageDesc,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Slate700
                    )
                }
            }

            // Next Steps Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_next_steps_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = null,
                            tint = BrandPurpleStart,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Recommended Specialist: $doctorType",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandPurpleStart,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    nextSteps.forEach { tip ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandPurpleStart,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = tip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate700
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://www.parkinson.org/understanding-parkinsons/diagnosis")
                            )
                            context.startActivity(intent)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("learn_more_parkinsons_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, ClinicalBlue)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            tint = ClinicalBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Learn More About Parkinson's Diagnosis",
                            color = ClinicalBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Automatic Specialist Locator Map when predicted_stage is positive (Stage 1..5)
            if (isPositive) {
                NearbySpecialistsMapSection(
                    userLat = uiState.userLat,
                    userLon = uiState.userLon,
                    locationLabel = uiState.locationLabel,
                    specialists = uiState.nearbySpecialists,
                    selectedSpecialist = uiState.selectedSpecialist,
                    isLoading = uiState.isLoadingSpecialists,
                    onLocationUpdated = onLocationUpdated,
                    onSelectSpecialist = onSelectSpecialist
                )
            }

            // A Gentle Reminder (Consolation Card)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_consolation_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF2F8)),
                border = BorderStroke(1.dp, Color(0xFFFBCFE8))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = Color(0xFFDB2777),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "A Gentle Reminder",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF9D174D),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = consolation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF831843)
                        )
                    }
                }
            }

            // Actions: Share PDF Report & All Done!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        MediaValidationAndWavHelper.exportAndShareClinicalPdfReport(
                            context = context,
                            modalityTitle = "20-Question Clinical Screening Quiz",
                            resultBadge = predictedStage,
                            patientName = uiState.userProfile?.username ?: "Patient",
                            timestamp = result?.created_at ?: "2026-12-02",
                            clinicalSummary = "$mainMessage $stageDesc",
                            metricsLines = listOf(
                                "Staging Model: Random Forest 20-Item UPDRS Symptom Classifier",
                                "Predicted Stage: $predictedStage",
                                "Recommended Specialist: $doctorType"
                            ),
                            recommendations = nextSteps
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("quiz_export_pdf_btn"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, BrandPurpleStart)
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = BrandPurpleStart,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Export PDF",
                        color = BrandPurpleStart,
                        fontWeight = FontWeight.Bold
                    )
                }

                GradientButton(
                    text = "All Done!",
                    gradient = SubmitGreenTealGradient,
                    onClick = onAllDoneClick,
                    icon = Icons.Default.CheckCircle,
                    modifier = Modifier.weight(1f),
                    testTag = "quiz_all_done_btn"
                )
            }
        }
    }
}

@Composable
fun ThankYouScreen(
    onGoBackHome: () -> Unit
) {
    BackHandler { onGoBackHome() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(StarryCelebrationGradient)
            .testTag("thank_you_screen")
    ) {
        // Starry / Particle celebratory background canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val starPositions = listOf(
                Offset(0.12f, 0.15f) to 3.dp.toPx(),
                Offset(0.85f, 0.12f) to 4.dp.toPx(),
                Offset(0.24f, 0.32f) to 2.5.dp.toPx(),
                Offset(0.76f, 0.28f) to 3.5.dp.toPx(),
                Offset(0.15f, 0.65f) to 3.dp.toPx(),
                Offset(0.88f, 0.58f) to 4.dp.toPx(),
                Offset(0.45f, 0.18f) to 2.dp.toPx(),
                Offset(0.62f, 0.82f) to 3.5.dp.toPx(),
                Offset(0.30f, 0.85f) to 2.5.dp.toPx()
            )
            starPositions.forEach { (rel, radius) ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.45f),
                    radius = radius,
                    center = Offset(size.width * rel.x, size.height * rel.y)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B3A).copy(alpha = 0.92f)),
                border = BorderStroke(1.dp, Color(0xFF8A2BE2).copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF22C55E).copy(alpha = 0.2f),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFF4ADE80),
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Thank You!",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your submission has been received successfully.",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFD8B4FE),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "About NeuroSense",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "NeuroSense combines clinical staging questionnaires, spiral tremor computer vision, vocal biomarker analysis, and structural MRI deep learning to empower early neurological awareness and timely specialist care.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "NeuroSense Clinical Support & Contact",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF67E8F9)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "support@neurosense.org • www.parkinson.org",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    GradientButton(
                        text = "Go Back Home",
                        gradient = PrimaryBrandGradient,
                        onClick = onGoBackHome,
                        icon = Icons.Default.Home,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "thank_you_home_btn"
                    )
                }
            }
        }
    }
}
