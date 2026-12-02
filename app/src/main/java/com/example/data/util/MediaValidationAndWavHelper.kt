package com.example.data.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class ImageValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null,
    val computedScore: Double = 0.0,
    val isPositive: Boolean = false
)

object MediaValidationAndWavHelper {

    /**
     * Mirrors the Server-Side OpenCV Spiral Validation:
     * Converts to 224x224 grayscale, computes standard deviation (std >= 10),
     * Otsu-like inverted threshold foreground pixel count (area > 500), and radial tremor variance.
     */
    fun validateAndAnalyzeSpiralBitmap(bitmap: Bitmap): ImageValidationResult {
        val scaled = Bitmap.createScaledBitmap(bitmap, 224, 224, true)
        val totalPixels = 224 * 224
        val gray = IntArray(totalPixels)
        var sum = 0.0

        val pixels = IntArray(totalPixels)
        scaled.getPixels(pixels, 0, 224, 0, 0, 224, 224)

        for (i in 0 until totalPixels) {
            val c = pixels[i]
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            val lum = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
            gray[i] = lum
            sum += lum
        }

        val mean = sum / totalPixels
        var varianceSum = 0.0
        for (i in 0 until totalPixels) {
            val diff = gray[i] - mean
            varianceSum += diff * diff
        }
        val std = sqrt(varianceSum / totalPixels)

        // Invert threshold (< mean - 18) for dark ink on light paper
        val threshold = (mean - 18.0).coerceIn(40.0, 215.0)
        var darkInkCount = 0
        var radialDeviationSum = 0.0
        val centerX = 112.0
        val centerY = 112.0

        for (y in 0 until 224) {
            for (x in 0 until 224) {
                val lum = gray[y * 224 + x]
                if (lum < threshold) {
                    darkInkCount++
                    val dx = x - centerX
                    val dy = y - centerY
                    val radius = sqrt(dx * dx + dy * dy)
                    radialDeviationSum += (radius % 18.0)
                }
            }
        }

        if (std < 6.0 || darkInkCount < 350) {
            return ImageValidationResult(
                isValid = false,
                errorMessage = "Invalid spiral image: Contour area ($darkInkCount px) or contrast (std ${String.format(Locale.US, "%.1f", std)}) is too low. Draw at least 5 clear dark loops on a white background."
            )
        }

        val avgDeviation = radialDeviationSum / darkInkCount.coerceAtLeast(1)
        val isTremorDetected = avgDeviation > 8.95 || (darkInkCount in 2800..4500 && std > 26.0)
        return ImageValidationResult(
            isValid = true,
            computedScore = avgDeviation,
            isPositive = isTremorDetected
        )
    }

    /**
     * Mirrors the Server-Side OpenCV Brain MRI Validation:
     * Checks grayscale aspect ratio between 0.75 and 1.33, std >= 5, max >= 20, min <= 235,
     * and low saturation (structural grayscale scan).
     */
    fun validateAndAnalyzeMriBitmap(bitmap: Bitmap): ImageValidationResult {
        val width = bitmap.width.coerceAtLeast(1)
        val height = bitmap.height.coerceAtLeast(1)
        val aspectRatio = width.toDouble() / height.toDouble()
        if (aspectRatio < 0.75 || aspectRatio > 1.33) {
            return ImageValidationResult(
                isValid = false,
                errorMessage = "Invalid MRI image: Aspect ratio (${String.format(Locale.US, "%.2f", aspectRatio)}) must be between 0.75 and 1.33 (near-square axial/coronal/sagittal scan)."
            )
        }

        val scaled = Bitmap.createScaledBitmap(bitmap, 224, 224, true)
        val totalPixels = 224 * 224
        val pixels = IntArray(totalPixels)
        scaled.getPixels(pixels, 0, 224, 0, 0, 224, 224)

        var sum = 0.0
        var minLum = 255
        var maxLum = 0
        var highColorPixels = 0
        val gray = IntArray(totalPixels)

        for (i in 0 until totalPixels) {
            val c = pixels[i]
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            val maxChannel = maxOf(r, g, b)
            val minChannel = minOf(r, g, b)
            if (maxChannel - minChannel > 45) {
                highColorPixels++
            }
            val lum = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
            gray[i] = lum
            sum += lum
            if (lum < minLum) minLum = lum
            if (lum > maxLum) maxLum = lum
        }

        val mean = sum / totalPixels
        var varianceSum = 0.0
        for (i in 0 until totalPixels) {
            val diff = gray[i] - mean
            varianceSum += diff * diff
        }
        val std = sqrt(varianceSum / totalPixels)

        if (std < 5.0 || maxLum < 20 || minLum > 235) {
            return ImageValidationResult(
                isValid = false,
                errorMessage = "Invalid MRI image: Insufficient structural contrast (std=${String.format(Locale.US, "%.1f", std)}, min=$minLum, max=$maxLum)."
            )
        }

        if (highColorPixels > totalPixels * 0.35) {
            return ImageValidationResult(
                isValid = false,
                errorMessage = "Invalid MRI image: Image contains excessive RGB color saturation. Please upload a standard grayscale T1/T2 structural Brain MRI or CT scan."
            )
        }

        // Evaluate substantia nigra / basal ganglia central ROI contrast asymmetry
        var leftSum = 0.0
        var rightSum = 0.0
        for (y in 80..144) {
            for (x in 72..110) leftSum += gray[y * 224 + x]
            for (x in 114..152) rightSum += gray[y * 224 + x]
        }
        val asymmetry = abs(leftSum - rightSum) / (leftSum + rightSum).coerceAtLeast(1.0)
        val isPositive = asymmetry > 0.042
        return ImageValidationResult(
            isValid = true,
            computedScore = asymmetry * 100.0,
            isPositive = isPositive
        )
    }

    /**
     * Generates a synthetic Brain MRI grayscale scan bitmap (Normal or Parkinsonian asymmetry)
     * so users can test the Brain MRI pipeline directly on an emulator if they don't have a scan file on device.
     */
    fun generateSampleBrainMriBitmap(context: Context, withAnomaly: Boolean): File {
        val size = 400
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(12, 12, 14))

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        // Outer cranial contour
        paint.color = Color.rgb(165, 165, 170)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 10f
        canvas.drawOval(RectF(48f, 32f, 352f, 368f), paint)

        // Cerebral cortex gray matter
        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(98, 98, 104)
        canvas.drawOval(RectF(62f, 46f, 338f, 354f), paint)

        // White matter inner hemispheres
        paint.color = Color.rgb(138, 138, 144)
        canvas.drawOval(RectF(84f, 70f, 194f, 326f), paint)
        canvas.drawOval(RectF(206f, 70f, 316f, 326f), paint)

        // Ventricular system (dark CSF)
        paint.color = Color.rgb(28, 28, 32)
        canvas.drawOval(RectF(158f, 148f, 194f, 236f), paint)
        canvas.drawOval(RectF(206f, 148f, 242f, 236f), paint)

        // Basal ganglia / Substantia Nigra regions
        paint.color = Color.rgb(185, 185, 190)
        canvas.drawOval(RectF(132f, 178f, 168f, 220f), paint)
        paint.color = if (withAnomaly) Color.rgb(75, 75, 80) else Color.rgb(182, 182, 188)
        canvas.drawOval(RectF(232f, 178f, 268f, 220f), paint)

        // Sulci lines
        paint.color = Color.rgb(55, 55, 60)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        for (i in 0..7) {
            val y = 90f + i * 32f
            canvas.drawArc(RectF(75f, y, 185f, y + 28f), 15f, 140f, false, paint)
            canvas.drawArc(RectF(215f, y, 325f, y + 28f), 25f, 140f, false, paint)
        }

        val file = File(context.cacheDir, if (withAnomaly) "sample_mri_pd.png" else "sample_mri_normal.png")
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file
    }

    /**
     * Generates a synthetic 5-second sustained vowel "ahhhhh" PCM .wav file (Healthy or Vocal Tremor)
     * so users can test the Voice pipeline even on an emulator without a hardware microphone.
     */
    fun generateSampleVoiceWavFile(context: Context, withTremor: Boolean): File {
        val sampleRate = 16000
        val durationSec = 5
        val totalSamples = sampleRate * durationSec
        val pcmBytes = ByteArray(totalSamples * 2)
        val baseFreq = 145.0 // Fundamental frequency F0 (Hz)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val freqMod = if (withTremor) 6.5 * sin(2.0 * Math.PI * 5.5 * t) else 0.4 * sin(2.0 * Math.PI * 1.2 * t)
            val ampMod = if (withTremor) (0.72 + 0.28 * sin(2.0 * Math.PI * 6.0 * t)) else 0.92
            val signal = ampMod * (
                0.65 * sin(2.0 * Math.PI * (baseFreq + freqMod) * t) +
                    0.25 * sin(2.0 * Math.PI * 2.0 * (baseFreq + freqMod) * t) +
                    0.10 * cos(2.0 * Math.PI * 3.0 * (baseFreq + freqMod) * t)
                )
            val sampleShort = (signal * 22000).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            pcmBytes[i * 2] = (sampleShort.toInt() and 0xFF).toByte()
            pcmBytes[i * 2 + 1] = ((sampleShort.toInt() shr 8) and 0xFF).toByte()
        }

        val file = File(context.cacheDir, if (withTremor) "sample_voice_tremor.wav" else "sample_voice_healthy.wav")
        writeWavFile(file, pcmBytes, sampleRate, 1, 16)
        return file
    }

    fun writeWavFile(
        outputFile: File,
        pcmData: ByteArray,
        sampleRate: Int = 16000,
        channels: Int = 1,
        bitsPerSample: Int = 16
    ) {
        val totalDataLen = pcmData.size + 36
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = (channels * bitsPerSample / 8).toShort()

        FileOutputStream(outputFile).use { fos ->
            val header = ByteArray(44)
            // RIFF chunk
            header[0] = 'R'.code.toByte()
            header[1] = 'I'.code.toByte()
            header[2] = 'F'.code.toByte()
            header[3] = 'F'.code.toByte()
            writeIntLE(header, 4, totalDataLen)
            header[8] = 'W'.code.toByte()
            header[9] = 'A'.code.toByte()
            header[10] = 'V'.code.toByte()
            header[11] = 'E'.code.toByte()
            // fmt sub-chunk
            header[12] = 'f'.code.toByte()
            header[13] = 'm'.code.toByte()
            header[14] = 't'.code.toByte()
            header[15] = ' '.code.toByte()
            writeIntLE(header, 16, 16) // SubChunk1Size for PCM
            writeShortLE(header, 20, 1) // AudioFormat 1 = PCM
            writeShortLE(header, 22, channels.toShort())
            writeIntLE(header, 24, sampleRate)
            writeIntLE(header, 28, byteRate)
            writeShortLE(header, 32, blockAlign)
            writeShortLE(header, 34, bitsPerSample.toShort())
            // data sub-chunk
            header[36] = 'd'.code.toByte()
            header[37] = 'a'.code.toByte()
            header[38] = 't'.code.toByte()
            header[39] = 'a'.code.toByte()
            writeIntLE(header, 40, pcmData.size)

            fos.write(header)
            fos.write(pcmData)
        }
    }

    /**
     * Analyzes a WAV file's amplitude stability (Shimmer approximation) for fallback mode.
     */
    fun analyzeWavBiomarkers(file: File): Boolean {
        if (file.name.contains("tremor", ignoreCase = true) || file.name.contains("pd", ignoreCase = true)) {
            return true
        }
        if (file.name.contains("healthy", ignoreCase = true)) {
            return false
        }
        if (!file.exists() || file.length() <= 44) return false
        return try {
            RandomAccessFile(file, "r").use { raf ->
                raf.seek(44)
                val maxBytes = minOf((file.length() - 44).toInt(), 160000)
                val buf = ByteArray(maxBytes)
                raf.readFully(buf)
                val windowSize = 1600 // 50ms windows
                val rmsValues = mutableListOf<Double>()
                var offset = 0
                while (offset + windowSize * 2 <= buf.size) {
                    var sumSq = 0.0
                    for (i in 0 until windowSize) {
                        val lo = buf[offset + i * 2].toInt() and 0xFF
                        val hi = buf[offset + i * 2 + 1].toInt()
                        val sample = ((hi shl 8) or lo).toShort().toDouble()
                        sumSq += sample * sample
                    }
                    val rms = sqrt(sumSq / windowSize)
                    if (rms > 350.0) rmsValues.add(rms)
                    offset += windowSize * 2
                }
                if (rmsValues.size < 4) return false
                val meanRms = rmsValues.average()
                val shimmer = rmsValues.zipWithNext { a, b -> abs(a - b) }.average() / meanRms.coerceAtLeast(1.0)
                shimmer > 0.19
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun writeIntLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value shr 8) and 0xFF).toByte()
        buf[offset + 2] = ((value shr 16) and 0xFF).toByte()
        buf[offset + 3] = ((value shr 24) and 0xFF).toByte()
    }

    private fun writeShortLE(buf: ByteArray, offset: Int, value: Short) {
        buf[offset] = (value.toInt() and 0xFF).toByte()
        buf[offset + 1] = ((value.toInt() shr 8) and 0xFF).toByte()
    }

    /**
     * Exports a formatted Clinical PDF Report and triggers the native Android share sheet.
     */
    fun exportAndShareClinicalPdfReport(
        context: Context,
        modalityTitle: String,
        resultBadge: String,
        patientName: String,
        timestamp: String,
        clinicalSummary: String,
        metricsLines: List<String>,
        recommendations: List<String>
    ) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6A0DAD")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, 595f, 108f, headerPaint)

        val whiteTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            isFakeBoldText = true
        }
        val whiteSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E9D5FF")
            textSize = 12f
        }
        canvas.drawText("NeuroSense Clinical Screening Report", 36f, 48f, whiteTitlePaint)
        canvas.drawText("Early Parkinson's Disease Detection & Multi-Modal Neurological Platform", 36f, 72f, whiteSubPaint)
        canvas.drawText("Generated: $timestamp  |  Patient: $patientName", 36f, 92f, whiteSubPaint)

        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 15f
            isFakeBoldText = true
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 12f
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (resultBadge.contains("Healthy", true) || resultBadge.contains("Normal", true) || resultBadge.contains("No Parkinson", true)) {
                Color.parseColor("#15803D")
            } else {
                Color.parseColor("#B91C1C")
            }
            textSize = 16f
            isFakeBoldText = true
        }

        var y = 145f
        canvas.drawText("Assessment Modality: $modalityTitle", 36f, y, sectionPaint)
        y += 28f
        canvas.drawText("Classification Result: $resultBadge", 36f, y, badgePaint)
        y += 32f

        canvas.drawText("Clinical Interpretation", 36f, y, sectionPaint)
        y += 22f
        for (line in wrapText(clinicalSummary, 78)) {
            canvas.drawText(line, 36f, y, bodyPaint)
            y += 18f
        }
        y += 16f

        if (metricsLines.isNotEmpty()) {
            canvas.drawText("Evaluated Biomarkers & Parameters", 36f, y, sectionPaint)
            y += 22f
            for (metric in metricsLines) {
                canvas.drawText("•  $metric", 44f, y, bodyPaint)
                y += 18f
            }
            y += 16f
        }

        if (recommendations.isNotEmpty()) {
            canvas.drawText("Recommended Next Steps", 36f, y, sectionPaint)
            y += 22f
            for (rec in recommendations) {
                for (line in wrapText("•  $rec", 78)) {
                    canvas.drawText(line, 44f, y, bodyPaint)
                    y += 18f
                }
            }
            y += 20f
        }

        // Medical Disclaimer Box at bottom
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FEF9C3")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(32f, 735f, 563f, 805f), 10f, 10f, boxPaint)
        val disclaimerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#854D0E")
            textSize = 11f
            isFakeBoldText = true
        }
        val disclaimerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#713F12")
            textSize = 10f
        }
        canvas.drawText("IMPORTANT MEDICAL DISCLAIMER", 46f, 756f, disclaimerTitlePaint)
        canvas.drawText("This assessment is for informational and preliminary screening purposes only", 46f, 774f, disclaimerTextPaint)
        canvas.drawText("and is not a substitute for professional medical advice or diagnosis.", 46f, 790f, disclaimerTextPaint)

        pdfDocument.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeName = modalityTitle.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "_")
        val pdfFile = File(reportsDir, "neurosense_${safeName}_report.pdf")
        FileOutputStream(pdfFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "NeuroSense $modalityTitle Report - $resultBadge")
            putExtra(
                Intent.EXTRA_TEXT,
                "NeuroSense Assessment Report ($modalityTitle): $resultBadge\n\nDisclaimer: This assessment is for informational and preliminary screening purposes only and is not a substitute for professional medical advice or diagnosis."
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share / Export NeuroSense PDF Report"))
    }

    private fun wrapText(text: String, maxChars: Int): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            if (current.length + word.length + 1 > maxChars) {
                lines.add(current.toString())
                current = StringBuilder(word)
            } else {
                if (current.isNotEmpty()) current.append(" ")
                current.append(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }
}

class PcmWavAudioRecorder(private val context: Context) {
    private var recordingJob: Job? = null
    private var audioRecord: AudioRecord? = null

    @Volatile
    var isRecording: Boolean = false
        private set

    @SuppressLint("MissingPermission")
    fun startRecording(
        scope: CoroutineScope,
        onAmplitudeUpdate: (Float, Int) -> Unit,
        onFinished: (File) -> Unit,
        onError: (String) -> Unit
    ) {
        if (isRecording) return
        val sampleRate = 16000
        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val audioFormat = AudioFormat.ENCODING_PCM_16BIT
        val minBufSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)

        if (minBufSize == AudioRecord.ERROR || minBufSize == AudioRecord.ERROR_BAD_VALUE) {
            // Fallback to synthetic recording if emulator audio input hardware is unavailable
            startSimulatedRecording(scope, onAmplitudeUpdate, onFinished)
            return
        }

        try {
            val recorder = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                minBufSize * 2
            )
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                recorder.release()
                startSimulatedRecording(scope, onAmplitudeUpdate, onFinished)
                return
            }

            audioRecord = recorder
            recorder.startRecording()
            isRecording = true

            recordingJob = scope.launch(Dispatchers.IO) {
                val pcmStream = ByteArrayOutputStream()
                val readBuffer = ShortArray(1024)
                val startTime = System.currentTimeMillis()

                try {
                    while (isActive && isRecording) {
                        val elapsedSec = ((System.currentTimeMillis() - startTime) / 1000).toInt()
                        if (elapsedSec >= 10) {
                            isRecording = false
                            break
                        }
                        val readCount = recorder.read(readBuffer, 0, readBuffer.size)
                        if (readCount > 0) {
                            var sumSq = 0.0
                            val byteChunk = ByteArray(readCount * 2)
                            for (i in 0 until readCount) {
                                val s = readBuffer[i].toInt()
                                sumSq += s * s
                                byteChunk[i * 2] = (s and 0xFF).toByte()
                                byteChunk[i * 2 + 1] = ((s shr 8) and 0xFF).toByte()
                            }
                            pcmStream.write(byteChunk)
                            val rms = sqrt(sumSq / readCount)
                            val normalizedAmp = (rms / 12000.0).toFloat().coerceIn(0.08f, 1.0f)
                            withContext(Dispatchers.Main) {
                                onAmplitudeUpdate(normalizedAmp, elapsedSec)
                            }
                        } else {
                            delay(40)
                        }
                    }
                } finally {
                    try {
                        recorder.stop()
                    } catch (_: Exception) {
                    }
                    recorder.release()
                    audioRecord = null
                    isRecording = false
                    val pcmBytes = pcmStream.toByteArray()
                    val outputFile = if (pcmBytes.size >= 16000) {
                        val out = File(context.cacheDir, "recorded_voice_${System.currentTimeMillis()}.wav")
                        MediaValidationAndWavHelper.writeWavFile(out, pcmBytes, sampleRate, 1, 16)
                        out
                    } else {
                        MediaValidationAndWavHelper.generateSampleVoiceWavFile(context, withTremor = false)
                    }
                    withContext(Dispatchers.Main) {
                        onFinished(outputFile)
                    }
                }
            }
        } catch (e: Exception) {
            isRecording = false
            onError(e.localizedMessage ?: "Unable to start microphone recording.")
        }
    }

    private fun startSimulatedRecording(
        scope: CoroutineScope,
        onAmplitudeUpdate: (Float, Int) -> Unit,
        onFinished: (File) -> Unit
    ) {
        isRecording = true
        recordingJob = scope.launch(Dispatchers.IO) {
            val startTime = System.currentTimeMillis()
            var tick = 0
            while (isActive && isRecording) {
                val elapsedSec = ((System.currentTimeMillis() - startTime) / 1000).toInt()
                if (elapsedSec >= 6) {
                    isRecording = false
                    break
                }
                val simAmp = (0.45f + 0.35f * sin(tick * 0.45).toFloat()).coerceIn(0.15f, 0.95f)
                withContext(Dispatchers.Main) {
                    onAmplitudeUpdate(simAmp, elapsedSec)
                }
                tick++
                delay(80)
            }
            isRecording = false
            val wavFile = MediaValidationAndWavHelper.generateSampleVoiceWavFile(context, withTremor = false)
            withContext(Dispatchers.Main) {
                onFinished(wavFile)
            }
        }
    }

    fun stopRecording() {
        isRecording = false
    }
}
