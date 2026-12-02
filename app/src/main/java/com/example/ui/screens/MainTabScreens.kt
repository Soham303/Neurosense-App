package com.example.ui.screens

import android.graphics.BitmapFactory
import android.media.MediaPlayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.HistoryItem
import com.example.data.util.MediaValidationAndWavHelper
import com.example.ui.components.GradientButton
import com.example.ui.components.MedicalDisclaimerCard
import com.example.ui.components.SemanticResultBadge
import com.example.ui.components.StageProgressLineChart
import com.example.ui.components.StatusBannerAlert
import com.example.ui.components.UnifiedRiskGaugeCard
import com.example.ui.theme.AuthIndigoGradient
import com.example.ui.theme.AuthIndigoStart
import com.example.ui.theme.BrandPurpleEnd
import com.example.ui.theme.BrandPurpleStart
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalCyan
import com.example.ui.theme.ClinicalPurple
import com.example.ui.theme.ClinicalTechGradient
import com.example.ui.theme.HighRiskRed
import com.example.ui.theme.HighRiskText
import com.example.ui.theme.MedicalBg
import com.example.ui.theme.PrimaryBrandGradient
import com.example.ui.theme.QuizAmberGradient
import com.example.ui.theme.QuizAmberStart
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.SubmitGreenTealGradient
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.NeuroSenseUiState
import java.io.File

// ============================================================================
// TAB 1: HOME / DASHBOARD SCREEN
// ============================================================================

@Composable
fun HomeTabScreen(
    uiState: NeuroSenseUiState,
    onStartQuiz: () -> Unit,
    onStartSpiral: () -> Unit,
    onStartVoice: () -> Unit,
    onStartBrain: () -> Unit,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MedicalBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Greeting & Connection Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hello, ${uiState.userProfile?.username ?: "Patient"}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "NeuroSense Neurological Screening Dashboard",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (uiState.isUsingDemoConnection) Color(0xFFF3E8FF) else Color(0xFFDCFCE7)
                ) {
                    Row(
                        modifier = Modifier
                            .clickable { onRefresh() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (uiState.isUsingDemoConnection) Icons.Default.CloudQueue else Icons.Default.CloudDone,
                            contentDescription = null,
                            tint = if (uiState.isUsingDemoConnection) BrandPurpleStart else Color(0xFF15803D),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.isUsingDemoConnection) "Demo AI Active" else "Live API",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (uiState.isUsingDemoConnection) BrandPurpleStart else Color(0xFF15803D),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Hero Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_hero_card"),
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
                            text = "Early Parkinson's Disease Detection System",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Non-invasive multi-modal AI screening evaluating clinical motor staging, spiral drawing tremor, vocal MFCC biomarkers, and Brain MRI scans.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Quick Stats Pill Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .padding(vertical = 10.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatPillItem(value = "94%", label = "Accuracy Rate")
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(26.dp)
                                    .background(Color.White.copy(alpha = 0.3f))
                            )
                            StatPillItem(value = "5min", label = "Assessment Time")
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(26.dp)
                                    .background(Color.White.copy(alpha = 0.3f))
                            )
                            StatPillItem(value = "Multi-Modal", label = "Clinical AI")
                        }
                    }
                }
            }

            // Unified Risk Score Widget
            UnifiedRiskGaugeCard(
                riskScore = uiState.riskScore,
                onModalityClick = { modalityKey ->
                    when (modalityKey) {
                        "quiz" -> onStartQuiz()
                        "spiral" -> onStartSpiral()
                        "voice" -> onStartVoice()
                        "brain" -> onStartBrain()
                    }
                }
            )

            // Primary CTAs: Take Screening Quiz (Amber) & Start Spiral Test (Purple)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GradientButton(
                    text = "Take Screening Quiz",
                    gradient = QuizAmberGradient,
                    onClick = onStartQuiz,
                    icon = Icons.Default.Quiz,
                    modifier = Modifier.weight(1f),
                    testTag = "home_cta_take_quiz"
                )
                GradientButton(
                    text = "Start Spiral Test",
                    gradient = PrimaryBrandGradient,
                    onClick = onStartSpiral,
                    icon = Icons.Default.Draw,
                    modifier = Modifier.weight(1f),
                    testTag = "home_cta_start_spiral"
                )
            }

            // Assessment Modalities Grid (4 Cards)
            Text(
                text = "Diagnostic Assessment Modalities",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModalityGridCard(
                        title = "Screening Quiz",
                        subtitle = "20-question clinical symptom & stage evaluation",
                        badgeText = "Random Forest",
                        icon = Icons.Default.Quiz,
                        accentColor = QuizAmberStart,
                        onClick = onStartQuiz,
                        modifier = Modifier.weight(1f),
                        testTag = "modality_card_quiz"
                    )
                    ModalityGridCard(
                        title = "Spiral Drawing",
                        subtitle = "Evaluates hand tremors, line smoothness, and deviation",
                        badgeText = "VGG16 CNN",
                        icon = Icons.Default.Draw,
                        accentColor = ClinicalPurple,
                        onClick = onStartSpiral,
                        modifier = Modifier.weight(1f),
                        testTag = "modality_card_spiral"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ModalityGridCard(
                        title = "Voice Analysis",
                        subtitle = "Analyzes vocal tremor, articulation, and phonation",
                        badgeText = "22-MFCC AI",
                        icon = Icons.Default.GraphicEq,
                        accentColor = ClinicalBlue,
                        onClick = onStartVoice,
                        modifier = Modifier.weight(1f),
                        testTag = "modality_card_voice"
                    )
                    ModalityGridCard(
                        title = "Brain MRI Scan",
                        subtitle = "Analyzes tissue density, structural anomalies, and volume",
                        badgeText = "Custom CNN",
                        icon = Icons.Default.Memory,
                        accentColor = ClinicalCyan,
                        onClick = onStartBrain,
                        modifier = Modifier.weight(1f),
                        testTag = "modality_card_brain"
                    )
                }
            }

            // How It Works (4 Steps: 1. Record -> 2. Analyze -> 3. Evaluate -> 4. Report)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("how_it_works_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "How NeuroSense Works",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    val steps = listOf(
                        Triple("1. Record", "Complete the 20-item quiz, draw a 5-loop spiral, record a 5–10s vowel, or upload a Brain MRI.", BrandPurpleStart),
                        Triple("2. Analyze", "OpenCV & Librosa validate contours, contrast, and 22-MFCC acoustic features.", ClinicalPurple),
                        Triple("3. Evaluate", "VGG16 CNN, Structural CNN, and Random Forest models classify stage & risk.", ClinicalBlue),
                        Triple("4. Report", "View unified risk score, export PDF reports, and locate nearby neurologists.", ClinicalCyan)
                    )

                    steps.forEach { (stepTitle, stepDesc, stepColor) ->
                        Row(
                            modifier = Modifier.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = stepColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = stepTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = stepColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stepDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate700,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            MedicalDisclaimerCard()
        }
    }
}

@Composable
private fun ModalityGridCard(
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accentColor.copy(alpha = 0.14f),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Slate100
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Slate500,
                fontSize = 12.5.sp,
                lineHeight = 17.sp
            )
        }
    }
}

// ============================================================================
// TAB 2: ASSESS HUB SCREEN
// ============================================================================

@Composable
fun AssessHubTabScreen(
    onStartQuiz: () -> Unit,
    onStartSpiral: () -> Unit,
    onStartVoice: () -> Unit,
    onStartBrain: () -> Unit
) {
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
            Text(
                text = "Neurological Screening Hub",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Select any of the 4 diagnostic modalities below. Results automatically update your Unified Multi-Modal Risk Score and trigger the Nearby Neurologists Locator if symptoms are indicated.",
                style = MaterialTheme.typography.bodyMedium,
                color = Slate500
            )

            AssessHubDetailCard(
                title = "1. 20-Question Clinical Screening Quiz",
                modelBadge = "Random Forest Staging (No PD – Stage 5)",
                description = "Evaluates 20 cardinal motor and non-motor indicators grouped across 5 clinical sections (Tremor, Gait & Posture, Fine Motor & REM Sleep, Mood & Autonomic, Systemic History).",
                metrics = "Ordinal 0–4 Scoring • Stage 0 to Stage 5 Prediction • Specialist Advice",
                icon = Icons.Default.Quiz,
                buttonText = "Launch 20-Question Quiz",
                gradient = QuizAmberGradient,
                onClick = onStartQuiz,
                testTag = "assess_hub_launch_quiz"
            )

            AssessHubDetailCard(
                title = "2. Spiral Drawing Tremor Analysis",
                modelBadge = "VGG16 CNN + OpenCV Contour Validation",
                description = "Draw a 5-loop Archimedean spiral directly on the interactive touchscreen canvas or upload/capture a paper drawing. Pre-validates contour area (>500), circularity, and grayscale std (≥10).",
                metrics = "Tremor • Line Smoothness • Radial Deviation",
                icon = Icons.Default.Draw,
                buttonText = "Launch Spiral Tremor Test",
                gradient = PrimaryBrandGradient,
                onClick = onStartSpiral,
                testTag = "assess_hub_launch_spiral"
            )

            AssessHubDetailCard(
                title = "3. Voice / Speech Biomarker Analysis",
                modelBadge = "22-MFCC Extraction + Random Forest",
                description = "Record 5–10 seconds of sustained vowel phonation ('ahhhhh') encoded directly to 16kHz linear PCM .wav or upload an existing audio clip.",
                metrics = "Fundamental Frequency (F0) • Jitter • Shimmer (APQ) • HNR/NHR",
                icon = Icons.Default.GraphicEq,
                buttonText = "Launch Voice Biomarker Test",
                gradient = ClinicalTechGradient,
                onClick = onStartVoice,
                testTag = "assess_hub_launch_voice"
            )

            AssessHubDetailCard(
                title = "4. Brain MRI Scan Analysis",
                modelBadge = "Custom Structural CNN + Contrast Validation",
                description = "Upload or capture axial, coronal, or sagittal T1/T2 structural Brain MRI scans. Validates aspect ratio (0.75–1.33) and grayscale contrast before deep learning inference.",
                metrics = "Tissue Density • Structural Anomalies • Volumetric Changes",
                icon = Icons.Default.Memory,
                buttonText = "Launch Brain MRI Analysis",
                gradient = AuthIndigoGradient,
                onClick = onStartBrain,
                testTag = "assess_hub_launch_brain"
            )

            MedicalDisclaimerCard()
        }
    }
}

@Composable
private fun AssessHubDetailCard(
    title: String,
    modelBadge: String,
    description: String,
    metrics: String,
    icon: ImageVector,
    buttonText: String,
    gradient: androidx.compose.ui.graphics.Brush,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF3E8FF),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = BrandPurpleStart,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = modelBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = BrandPurpleStart,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = Slate700
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Evaluated Biomarkers: $metrics",
                style = MaterialTheme.typography.labelMedium,
                color = Slate500,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(14.dp))
            GradientButton(
                text = buttonText,
                gradient = gradient,
                onClick = onClick,
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                modifier = Modifier.fillMaxWidth(),
                testTag = testTag
            )
        }
    }
}

// ============================================================================
// TAB 3: ASSESSMENT HISTORY SCREEN & DETAIL MODAL
// ============================================================================

@Composable
fun HistoryTabScreen(
    uiState: NeuroSenseUiState,
    onSelectFilter: (String) -> Unit,
    onSelectHistoryItem: (HistoryItem?) -> Unit,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val filters = listOf("All", "Quiz", "Spiral", "Voice", "Brain MRI")
    val filteredItems = remember(uiState.historyItems, uiState.selectedHistoryFilter) {
        if (uiState.selectedHistoryFilter == "All") {
            uiState.historyItems
        } else {
            uiState.historyItems.filter {
                it.type.equals(uiState.selectedHistoryFilter, ignoreCase = true) ||
                    (uiState.selectedHistoryFilter == "Brain MRI" && it.type.contains("Brain", ignoreCase = true))
            }
        }
    }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Unified Assessment History",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Chronological log across all 4 diagnostic modalities",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("history_refresh_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh History",
                        tint = BrandPurpleStart
                    )
                }
            }

            // Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { chip ->
                    val isSelected = uiState.selectedHistoryFilter == chip
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectFilter(chip) },
                        label = {
                            Text(
                                text = chip,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandPurpleStart,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("history_filter_chip_${chip.lowercase().replace(" ", "_")}")
                    )
                }
            }

            if (filteredItems.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = Slate500,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No assessments recorded for '${uiState.selectedHistoryFilter}' yet.",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate700
                        )
                    }
                }
            } else {
                filteredItems.forEach { item ->
                    val (icon, label) = when {
                        item.type.contains("Quiz", ignoreCase = true) -> Icons.Default.Quiz to "Clinical Screening Quiz"
                        item.type.contains("Spiral", ignoreCase = true) -> Icons.Default.Draw to "Spiral Drawing"
                        item.type.contains("Voice", ignoreCase = true) -> Icons.Default.GraphicEq to "Voice Analysis"
                        else -> Icons.Default.Memory to "Brain MRI Scan"
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectHistoryItem(item) }
                            .testTag("history_item_card_${item.id}"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFF3E8FF),
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = BrandPurpleStart,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = item.date.replace("T", " ").replace("Z", " UTC"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Slate500
                                        )
                                    }
                                }

                                SemanticResultBadge(resultText = item.result)
                            }

                            if (!item.details.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = item.details,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate700
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap to view full clinical record, media preview & export PDF →",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrandPurpleStart,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            MedicalDisclaimerCard()
        }
    }

    // History Detail Modal (with Image Preview for Spiral/MRI, Audio Player for Voice, and PDF export)
    uiState.selectedHistoryDetail?.let { detail ->
        var isPlayingAudio by remember { mutableStateOf(false) }
        var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

        DisposableEffect(detail.id) {
            onDispose {
                mediaPlayer?.release()
            }
        }

        AlertDialog(
            onDismissRequest = { onSelectHistoryItem(null) },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${detail.type} Assessment Record",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { onSelectHistoryItem(null) }) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Date: ${detail.date.take(16).replace("T", " ")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate500
                        )
                        SemanticResultBadge(resultText = detail.result)
                    }

                    Text(
                        text = detail.details
                            ?: "Clinical screening completed using NeuroSense AI pipeline.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate900
                    )

                    // Media preview for Spiral / Brain MRI or Audio Player for Voice
                    if (!detail.file_url.isNullOrBlank()) {
                        if (detail.type.contains("Voice", ignoreCase = true)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF3E8FF),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Recorded Voice Sample",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BrandPurpleStart
                                    )
                                    FilledTonalButton(
                                        onClick = {
                                            try {
                                                if (isPlayingAudio) {
                                                    mediaPlayer?.stop()
                                                    mediaPlayer?.release()
                                                    mediaPlayer = null
                                                    isPlayingAudio = false
                                                } else {
                                                    mediaPlayer?.release()
                                                    val mp = MediaPlayer().apply {
                                                        setDataSource(detail.file_url)
                                                        prepare()
                                                        setOnCompletionListener { isPlayingAudio = false }
                                                        start()
                                                    }
                                                    mediaPlayer = mp
                                                    isPlayingAudio = true
                                                }
                                            } catch (_: Exception) {
                                                isPlayingAudio = false
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingAudio) Icons.Default.Stop else Icons.Default.PlayArrow,
                                            contentDescription = "Play Voice Recording",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isPlayingAudio) "Stop" else "Play Audio")
                                    }
                                }
                            }
                        } else {
                            val localBmp = remember(detail.file_url) {
                                val f = File(detail.file_url)
                                if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
                            }
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                if (localBmp != null) {
                                    Image(
                                        bitmap = localBmp.asImageBitmap(),
                                        contentDescription = "Analyzed Media",
                                        modifier = Modifier
                                            .size(190.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                } else {
                                    AsyncImage(
                                        model = detail.file_url,
                                        contentDescription = "Analyzed Media",
                                        modifier = Modifier
                                            .size(190.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                FilledTonalButton(
                    onClick = {
                        MediaValidationAndWavHelper.exportAndShareClinicalPdfReport(
                            context = context,
                            modalityTitle = "${detail.type} Assessment",
                            resultBadge = detail.result,
                            patientName = uiState.userProfile?.username ?: "Patient",
                            timestamp = detail.date,
                            clinicalSummary = detail.details ?: "NeuroSense AI Assessment Result: ${detail.result}",
                            metricsLines = listOf(
                                "Assessment Record ID: #${detail.id}",
                                "Modality: ${detail.type}",
                                "Classification: ${detail.result}"
                            ),
                            recommendations = listOf(
                                "Share this report with your neurologist during your clinical visit."
                            )
                        )
                    }
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export PDF Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { onSelectHistoryItem(null) }) {
                    Text("Close")
                }
            }
        )
    }
}

// ============================================================================
// TAB 4: PROGRESS TRACKER SCREEN
// ============================================================================

@Composable
fun ProgressTabScreen(
    uiState: NeuroSenseUiState,
    onStartQuiz: () -> Unit,
    onModalityClick: (String) -> Unit
) {
    val quizChronological = remember(uiState.historyItems) {
        uiState.historyItems
            .filter { it.type.equals("Quiz", ignoreCase = true) }
            .sortedBy { it.date }
    }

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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column {
                Text(
                    text = "Stage Progress & Risk Tracker",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Longitudinal tracking of your Clinical Quiz stage & multi-modal risk breakdown",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate500
                )
            }

            // Unified Risk Score Breakdown Card at the top
            UnifiedRiskGaugeCard(
                riskScore = uiState.riskScore,
                onModalityClick = onModalityClick
            )

            // Interactive Line Chart ("Parkinson's Stage Over Time")
            StageProgressLineChart(
                quizHistoryChronological = quizChronological,
                onTakeQuizClick = onStartQuiz
            )

            MedicalDisclaimerCard()
        }
    }
}

// ============================================================================
// TAB 5: PROFILE & SETTINGS SCREEN
// ============================================================================

@Composable
fun ProfileTabScreen(
    uiState: NeuroSenseUiState,
    onNavigateTab: (MainTab) -> Unit,
    onStartQuiz: () -> Unit,
    onChangePassword: (String, String, String) -> Unit,
    onUpdateApiBaseUrl: (String) -> Unit,
    onToggleDemoMode: (Boolean) -> Unit,
    onOpenPrivacyDisclaimer: () -> Unit,
    onLogout: () -> Unit,
    onClearMessages: () -> Unit
) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var baseUrlInput by remember(uiState.apiBaseUrl) { mutableStateOf(uiState.apiBaseUrl) }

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
            // User Profile Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_user_card"),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryBrandGradient)
                        .padding(22.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = (uiState.userProfile?.username?.firstOrNull()?.uppercase() ?: "N"),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = uiState.userProfile?.username ?: "alex_mercer",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = uiState.userProfile?.email ?: "alex.mercer@neurosense.ai",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Patient ID: #${uiState.userProfile?.id ?: 1} • JWT Authenticated",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFE9D5FF)
                            )
                        }
                    }
                }
            }

            StatusBannerAlert(
                errorMessage = uiState.errorMessage,
                successMessage = uiState.successBannerMessage,
                onDismiss = onClearMessages
            )

            // Quick Actions Row (History, Progress, Take New Quiz)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onNavigateTab(MainTab.HISTORY) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_quick_history_btn")
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("History", fontSize = 12.sp)
                        }
                        FilledTonalButton(
                            onClick = { onNavigateTab(MainTab.PROGRESS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_quick_progress_btn")
                        ) {
                            Icon(Icons.Default.Timeline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Progress", fontSize = 12.sp)
                        }
                        FilledTonalButton(
                            onClick = onStartQuiz,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_quick_quiz_btn")
                        ) {
                            Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Quiz", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Security Settings (Change Password -> PUT /api/v1/profile/password/)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_change_password_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Security Settings — Change Password",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = oldPassword,
                        onValueChange = { oldPassword = it },
                        label = { Text("Old Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_old_password_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_new_password_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_confirm_password_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GradientButton(
                        text = "Update Password",
                        gradient = AuthIndigoGradient,
                        onClick = {
                            onChangePassword(oldPassword, newPassword, confirmPassword)
                            oldPassword = ""
                            newPassword = ""
                            confirmPassword = ""
                        },
                        isLoading = uiState.isLoading,
                        icon = Icons.Default.Lock,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "profile_update_password_btn"
                    )
                }
            }

            // App Settings: Editable API Base URL & Demo Fallback Toggle
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_api_settings_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Django Backend & API Configuration",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Point to http://10.0.2.2:8000/api/v1/ (Android emulator) or your LAN IP (e.g. http://192.168.1.X:8000/api/v1/).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500,
                        fontSize = 12.5.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = baseUrlInput,
                        onValueChange = { baseUrlInput = it },
                        label = { Text("API Base URL") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_api_url_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Use Demo Mode if backend is unreachable",
                                style = MaterialTheme.typography.labelLarge,
                                color = Slate900
                            )
                            Text(
                                text = "Ensures uninterrupted screening when offline",
                                style = MaterialTheme.typography.labelMedium,
                                color = Slate500
                            )
                        }
                        Switch(
                            checked = uiState.useDemoFallback,
                            onCheckedChange = onToggleDemoMode,
                            modifier = Modifier.testTag("profile_demo_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onUpdateApiBaseUrl(baseUrlInput) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_save_api_url_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, BrandPurpleStart)
                    ) {
                        Text("Save API Server URL", color = BrandPurpleStart, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Legal & Info + Logout Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenPrivacyDisclaimer,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("profile_privacy_policy_btn"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Privacy & Legal", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onLogout,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("profile_logout_btn"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, HighRiskRed)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = HighRiskText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Logout", color = HighRiskText, fontWeight = FontWeight.Bold)
                }
            }

            MedicalDisclaimerCard()
        }
    }
}
