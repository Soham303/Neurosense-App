package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ClinicalQuizData
import com.example.data.model.HistoryItem
import com.example.data.model.RiskComponent
import com.example.data.model.UnifiedRiskScoreResponse
import com.example.ui.theme.BrandPurpleEnd
import com.example.ui.theme.BrandPurpleStart
import com.example.ui.theme.CardWhite
import com.example.ui.theme.HealthyBg
import com.example.ui.theme.HealthyBorder
import com.example.ui.theme.HealthyGreen
import com.example.ui.theme.HealthyText
import com.example.ui.theme.HighRiskBg
import com.example.ui.theme.HighRiskBorder
import com.example.ui.theme.HighRiskRed
import com.example.ui.theme.HighRiskText
import com.example.ui.theme.ModerateBg
import com.example.ui.theme.ModerateBorder
import com.example.ui.theme.ModerateText
import com.example.ui.theme.PrimaryBrandGradient
import com.example.ui.theme.QuizAmberStart
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.theme.Stage0Green
import com.example.ui.theme.Stage1LightGreen
import com.example.ui.theme.Stage2Yellow
import com.example.ui.theme.Stage3Orange
import com.example.ui.theme.Stage4DeepOrange
import com.example.ui.theme.Stage5Red
import java.util.Locale
import kotlin.math.abs

@Composable
fun MedicalDisclaimerCard(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("medical_disclaimer_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
        border = BorderStroke(1.dp, Color(0xFFFDE68A))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.HealthAndSafety,
                contentDescription = "Medical Disclaimer",
                tint = Color(0xFFB45309),
                modifier = Modifier
                    .size(22.dp)
                    .padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Important Medical Disclaimer",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF92400E),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(id = R.string.medical_disclaimer),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF78350F),
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun GradientButton(
    text: String,
    gradient: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    testTag: String = "gradient_button"
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Slate200
        ),
        contentPadding = PaddingValues(),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(52.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = if (enabled) gradient else Brush.linearGradient(listOf(Slate200, Slate200)),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (enabled) Color.White else Slate500,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun StatusBannerAlert(
    errorMessage: String?,
    successMessage: String?,
    onDismiss: () -> Unit
) {
    if (!errorMessage.isNullOrBlank()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .clickable { onDismiss() }
                .testTag("error_banner"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = HighRiskBg),
            border = BorderStroke(1.dp, HighRiskBorder)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = "Error",
                    tint = HighRiskText,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HighRiskText,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (!successMessage.isNullOrBlank()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .clickable { onDismiss() }
                .testTag("success_banner"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = HealthyBg),
            border = BorderStroke(1.dp, HealthyBorder)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Success",
                    tint = HealthyText,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = successMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = HealthyText,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun SemanticResultBadge(
    resultText: String,
    modifier: Modifier = Modifier
) {
    val lower = resultText.lowercase()
    val (bg, textCol, borderCol, icon) = when {
        lower.contains("healthy") || lower.contains("normal") || lower.contains("no parkinson") || lower.contains("no pd") -> {
            Quadruple(HealthyBg, HealthyText, HealthyBorder, Icons.Default.CheckCircle)
        }
        lower.contains("stage 1") || lower.contains("moderate") -> {
            Quadruple(ModerateBg, ModerateText, ModerateBorder, Icons.Default.WarningAmber)
        }
        else -> {
            Quadruple(HighRiskBg, HighRiskText, HighRiskBorder, Icons.Default.ErrorOutline)
        }
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, borderCol)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textCol,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = resultText,
                style = MaterialTheme.typography.labelLarge,
                color = textCol,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnifiedRiskGaugeCard(
    riskScore: UnifiedRiskScoreResponse?,
    onModalityClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val percentage = (riskScore?.risk_percentage ?: 0.0).toFloat().coerceIn(0f, 100f)
    val animatedPercent by animateFloatAsState(
        targetValue = percentage,
        animationSpec = tween(durationMillis = 900),
        label = "risk_gauge_anim"
    )

    val gaugeColor = when {
        percentage < 25f -> HealthyGreen
        percentage < 60f -> QuizAmberStart
        else -> HighRiskRed
    }
    val riskLabel = when {
        percentage < 25f -> "Low Preliminary Risk"
        percentage < 60f -> "Moderate Preliminary Risk"
        else -> "Elevated Preliminary Risk"
    }

    val components = riskScore?.components ?: emptyMap()
    val modalities = listOf(
        "quiz" to "Quiz",
        "spiral" to "Spiral",
        "voice" to "Voice",
        "brain" to "Brain MRI"
    )
    val missingModalities = modalities.filter { (key, _) ->
        components[key]?.available != true
    }.map { it.second }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("unified_risk_score_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Unified Multi-Modal Risk Score",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = riskScore?.message ?: "Composite weighting across completed screening modalities.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500,
                        fontSize = 13.sp
                    )
                }
                SemanticResultBadge(resultText = riskLabel)
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Radial / Circular Percentage Gauge
                Box(
                    modifier = Modifier.size(124.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(112.dp)) {
                        val strokeWidth = 13.dp.toPx()
                        drawArc(
                            color = Slate100,
                            startAngle = 135f,
                            sweepAngle = 270f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = gaugeColor,
                            startAngle = 135f,
                            sweepAngle = 270f * (animatedPercent / 100f),
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${String.format(Locale.US, "%.0f", animatedPercent)}%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Slate900,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Composite",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate500
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // 4 Mini-Chips showing individual modality availability & score
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    modalities.forEach { (key, label) ->
                        val comp: RiskComponent? = components[key]
                        val isAvailable = comp?.available == true
                        val scoreVal = comp?.score ?: 0
                        val chipBg = when {
                            !isAvailable -> Slate100
                            scoreVal == 0 -> HealthyBg
                            scoreVal <= 40 -> ModerateBg
                            else -> HighRiskBg
                        }
                        val chipTextCol = when {
                            !isAvailable -> Slate500
                            scoreVal == 0 -> HealthyText
                            scoreVal <= 40 -> ModerateText
                            else -> HighRiskText
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onModalityClick(key) }
                                .testTag("risk_chip_$key"),
                            shape = RoundedCornerShape(12.dp),
                            color = chipBg,
                            border = BorderStroke(
                                1.dp,
                                if (isAvailable) chipTextCol.copy(alpha = 0.35f) else Slate200
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Slate700,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isAvailable) "$scoreVal% Risk" else "Not Tested",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = chipTextCol,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            if (missingModalities.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF3E8FF)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = BrandPurpleStart,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Complete ${missingModalities.joinToString(", ")} for a full 4-modality neurological risk composite.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrandPurpleStart,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StageProgressLineChart(
    quizHistoryChronological: List<HistoryItem>,
    onTakeQuizClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stageLabels = listOf(
        0 to ("No Parkinson / Healthy" to Stage0Green),
        1 to ("Stage 1" to Stage1LightGreen),
        2 to ("Stage 2" to Stage2Yellow),
        3 to ("Stage 3" to Stage3Orange),
        4 to ("Stage 4" to Stage4DeepOrange),
        5 to ("Stage 5" to Stage5Red)
    )

    var selectedPointIndex by remember(quizHistoryChronological.size) {
        mutableIntStateOf((quizHistoryChronological.size - 1).coerceAtLeast(0))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("stage_progress_chart_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Parkinson's Stage Over Time",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Chronological progression derived from your 20-Question Clinical Screening Quizzes (Tap a point for details).",
                style = MaterialTheme.typography.bodyMedium,
                color = Slate500,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (quizHistoryChronological.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No quiz assessment data available yet. Take a quiz to see your progress here!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Slate700,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    GradientButton(
                        text = "Take Screening Quiz",
                        gradient = PrimaryBrandGradient,
                        onClick = onTakeQuizClick,
                        testTag = "empty_chart_take_quiz_btn"
                    )
                }
            } else {
                // Selected Point Tooltip Banner
                val activeItem = quizHistoryChronological.getOrNull(selectedPointIndex) ?: quizHistoryChronological.last()
                val activeStageNum = ClinicalQuizData.stageToNumber(activeItem.result)
                val activeStageColor = stageLabels.firstOrNull { it.first == activeStageNum }?.second?.second ?: BrandPurpleEnd

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Slate100,
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Assessment Date: ${activeItem.date.take(10)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Slate500
                            )
                            Text(
                                text = "Predicted Stage: ${activeItem.result}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(activeStageColor)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Chart Canvas with Y-axis labels
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Y-Axis (Stage 5 down to 0)
                    Column(
                        modifier = Modifier
                            .height(185.dp)
                            .padding(end = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        for (s in 5 downTo 0) {
                            Text(
                                text = if (s == 0) "0 (Healthy)" else "Stage $s",
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 10.5.sp,
                                color = Slate500
                            )
                        }
                    }

                    // Line Chart Area
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(185.dp)
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(quizHistoryChronological) {
                                    detectTapGestures { tapOffset ->
                                        val count = quizHistoryChronological.size
                                        if (count == 1) {
                                            selectedPointIndex = 0
                                        } else {
                                            val padX = 20.dp.toPx()
                                            val usableW = (size.width - padX * 2).coerceAtLeast(1f)
                                            val stepX = usableW / (count - 1)
                                            var closestIdx = 0
                                            var minDist = Float.MAX_VALUE
                                            for (i in 0 until count) {
                                                val px = padX + i * stepX
                                                val d = abs(tapOffset.x - px)
                                                if (d < minDist) {
                                                    minDist = d
                                                    closestIdx = i
                                                }
                                            }
                                            selectedPointIndex = closestIdx
                                        }
                                    }
                                }
                        ) {
                            val padX = 20.dp.toPx()
                            val padY = 12.dp.toPx()
                            val usableW = (size.width - padX * 2).coerceAtLeast(1f)
                            val usableH = (size.height - padY * 2).coerceAtLeast(1f)

                            // Horizontal stage grid lines (0..5)
                            for (stage in 0..5) {
                                val ratio = (5 - stage) / 5f
                                val y = padY + ratio * usableH
                                drawLine(
                                    color = Slate200,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }

                            val points = quizHistoryChronological.mapIndexed { idx, item ->
                                val stageNum = ClinicalQuizData.stageToNumber(item.result).coerceIn(0, 5)
                                val x = if (quizHistoryChronological.size == 1) {
                                    size.width / 2f
                                } else {
                                    padX + idx * (usableW / (quizHistoryChronological.size - 1))
                                }
                                val y = padY + ((5 - stageNum) / 5f) * usableH
                                Offset(x, y) to stageNum
                            }

                            if (points.size >= 2) {
                                val linePath = Path()
                                val areaPath = Path()
                                val firstPt = points.first().first
                                linePath.moveTo(firstPt.x, firstPt.y)
                                areaPath.moveTo(firstPt.x, padY + usableH)
                                areaPath.lineTo(firstPt.x, firstPt.y)

                                for (i in 0 until points.size - 1) {
                                    val p0 = points[i].first
                                    val p1 = points[i + 1].first
                                    val ctrlX = (p0.x + p1.x) / 2f
                                    linePath.cubicTo(ctrlX, p0.y, ctrlX, p1.y, p1.x, p1.y)
                                    areaPath.cubicTo(ctrlX, p0.y, ctrlX, p1.y, p1.x, p1.y)
                                }
                                val lastPt = points.last().first
                                areaPath.lineTo(lastPt.x, padY + usableH)
                                areaPath.close()

                                drawPath(
                                    path = areaPath,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            BrandPurpleEnd.copy(alpha = 0.28f),
                                            BrandPurpleEnd.copy(alpha = 0.02f)
                                        )
                                    )
                                )
                                drawPath(
                                    path = linePath,
                                    color = BrandPurpleEnd,
                                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }

                            // Draw Stage Data Points
                            points.forEachIndexed { idx, (pt, stageNum) ->
                                val dotColor = when (stageNum) {
                                    0 -> Stage0Green
                                    1 -> Stage1LightGreen
                                    2 -> Stage2Yellow
                                    3 -> Stage3Orange
                                    4 -> Stage4DeepOrange
                                    else -> Stage5Red
                                }
                                val isSelected = idx == selectedPointIndex
                                drawCircle(
                                    color = Color.White,
                                    radius = if (isSelected) 9.dp.toPx() else 7.dp.toPx(),
                                    center = pt
                                )
                                drawCircle(
                                    color = dotColor,
                                    radius = if (isSelected) 7.dp.toPx() else 5.dp.toPx(),
                                    center = pt
                                )
                            }
                        }
                    }
                }

                // X-axis dates
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 64.dp, top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    quizHistoryChronological.forEach { item ->
                        Text(
                            text = item.date.take(10).takeLast(5),
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 10.5.sp,
                            color = Slate500
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Stage Color Legend
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    stageLabels.forEach { (_, pair) ->
                        val (label, col) = pair
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(col)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 11.sp,
                                color = Slate700
                            )
                        }
                    }
                }
            }
        }
    }
}
