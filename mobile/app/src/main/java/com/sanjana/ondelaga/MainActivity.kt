package com.sanjana.ondelaga

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Base64
import androidx.core.content.FileProvider
import java.io.File
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanjana.ondelaga.ui.theme.OndelagaTheme

import androidx.lifecycle.lifecycleScope
import com.sanjana.ondelaga.data.AppDatabase
import com.sanjana.ondelaga.data.DiagnosisRecord
import kotlinx.coroutines.launch
import java.util.Locale


// ============================================================
// RESPONSE MODELS
// ============================================================

data class PredictionResponse(
    val success: Boolean,
    val plant: String?,
    val prediction: String?,
    val confidence: Double?,
    val leaf_confidence: Double?,
    val binary_confidence: Double?,
    val diagnosis_confidence: Double?,

    val affected_percentage: Double?,
    val severity: String?,
    val severity_action: String?,
    val severity_method: String?,
    val severity_note: String?,

    val display_name: String?,
    val category: String?,
    val diagnosis: String?,
    val cause: String?,
    val symptoms: String?,
    val immediate_action: String?,
    val organic_management: String?,
    val treatment_guidance: String?,
    val precaution: String?,
    val suggested_nutrient: String?,
    val suggested_fertilizer: String?,
    val prevention: String?,
    val basic_care: String?,
    val follow_up: String?,
    val action_plan: List<String>?,

    val localized: LocalizedPayload?,

    val recommendation_source: String?,
    val message: String?,

    val gradcam_available: Boolean?,
    val gradcam_image_format: String?,
    val gradcam_image_base64: String?
)

data class LocalizedPayload(
    val labels: UiLabelsPayload?,
    val en: LocalizedRecommendation?,
    val kn: LocalizedRecommendation?
)

data class UiLabelsPayload(
    val en: UiLabels?,
    val kn: UiLabels?
)

data class UiLabels(
    val diagnosis: String?,
    val severity: String?,
    val affected_area: String?,
    val confidence: String?,
    val cause: String?,
    val symptoms: String?,
    val immediate_action: String?,
    val organic_management: String?,
    val treatment_guidance: String?,
    val prevention: String?,
    val basic_care: String?,
    val follow_up: String?,
    val action_plan: String?,
    val listen: String?,
    val view_solution: String?,
    val save_result: String?
)

data class LocalizedRecommendation(
    val display_name: String?,
    val category: String?,
    val severity: String?,
    val affected_percentage: Double?,
    val cause: String?,
    val symptoms: String?,
    val immediate_action: String?,
    val organic_management: String?,
    val treatment_guidance: String?,
    val prevention: String?,
    val basic_care: String?,
    val follow_up: String?,
    val action_plan: List<String>?
)


// ============================================================
// API
// ============================================================




// ============================================================
// MAIN ACTIVITY
// ============================================================

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private var selectedBitmap by mutableStateOf<Bitmap?>(null)
    private var selectedImageUri by mutableStateOf<Uri?>(null)
    private var pendingCameraUri: Uri? = null

    private var isAnalyzing by mutableStateOf(false)
    private var predictionResult by mutableStateOf<PredictionResponse?>(null)
    private var errorMessage by mutableStateOf<String?>(null)

    private var selectedLanguage by mutableStateOf("en")
    private var ttsReady by mutableStateOf(false)

    private var saveMessage by mutableStateOf<String?>(null)

    private var showHistory by mutableStateOf(false)
    private var historyRecords by mutableStateOf<List<DiagnosisRecord>>(emptyList())

    // Holds the plant ID when the user starts a follow-up / re-scan.
    private var activeTrackingId by mutableStateOf<String?>(null)
    private var tts: TextToSpeech? = null
    private var offlineEngine: OfflineInferenceEngine? = null

    private val galleryLauncher =
        registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->

            selectedImageUri = uri

            if (uri != null) {
                try {
                    val inputStream =
                        contentResolver.openInputStream(uri)

                    selectedBitmap =
                        BitmapFactory.decodeStream(inputStream)

                    inputStream?.close()

                    predictionResult = null
                    errorMessage = null
                    saveMessage = null
                    isAnalyzing = false

                } catch (e: Exception) {
                    selectedBitmap = null
                    errorMessage =
                        "Unable to read the selected image."
                }
            }
        }


    // ========================================================
    // CAMERA
    // ========================================================

    private val cameraLauncher =
        registerForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { success ->

            val uri =
                pendingCameraUri

            if (
                success &&
                uri != null
            ) {

                selectedImageUri =
                    uri

                try {

                    contentResolver
                        .openInputStream(uri)
                        ?.use { inputStream ->

                            selectedBitmap =
                                BitmapFactory.decodeStream(
                                    inputStream
                                )
                        }

                    predictionResult = null
                    errorMessage = null
                    saveMessage = null
                    isAnalyzing = false

                } catch (e: Exception) {

                    selectedBitmap = null

                    errorMessage =
                        "Unable to read the captured image."
                }

            } else {

                pendingCameraUri =
                    null
            }
        }


    private fun createCameraImageUri(): Uri {

        val imagesDirectory =
            File(
                cacheDir,
                "images"
            )

        if (!imagesDirectory.exists()) {
            imagesDirectory.mkdirs()
        }

        val imageFile =
            File.createTempFile(
                "ondelaga_${System.currentTimeMillis()}_",
                ".jpg",
                imagesDirectory
            )

        return FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            imageFile
        )
    }


    private fun openCamera() {

        try {

            val uri =
                createCameraImageUri()

            pendingCameraUri =
                uri

            cameraLauncher.launch(
                uri
            )

        } catch (e: Exception) {

            errorMessage =
                "Could not open camera: ${e.message}"
        }
    }


    // ========================================================
    // OKHTTP
    // ========================================================



    // ========================================================
    // RETROFIT
    //
    // Keep 127.0.0.1 while using your present emulator setup.
    // We will change deployment networking later for a real phone.
    // ========================================================





    // ========================================================
    // ON CREATE
    // ========================================================

    override fun onCreate(savedInstanceState: Bundle?) {

        setTheme(R.style.Theme_Ondelaga)

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        tts = TextToSpeech(this, this)

        offlineEngine =
            OfflineInferenceEngine(
                applicationContext
            )

        lifecycleScope.launch {

            try {

                withContext(Dispatchers.IO) {
                    offlineEngine?.initialize()
                }

                Log.d(
                    "OFFLINE_TEST",
                    "Offline ONNX models initialized successfully"
                )

            } catch (e: Exception) {

                Log.e(
                    "OFFLINE_TEST",
                    "Offline model initialization failed",
                    e
                )
            }
        }

        setContent {

            OndelagaTheme {

                if (showHistory) {

                    HistoryScreen(
                        history = historyRecords,
                        selectedLanguage = selectedLanguage,
                        onBack = {
                            showHistory = false
                        },
                        onClearHistory = {
                            clearHistory()
                        },
                        onTrackProgress = { record ->
                            startTracking(record)
                        }
                    )

                } else {

                    OndelagaApp(

                        onSelectImage = {
                            galleryLauncher.launch("image/*")
                        },

                        onTakePhoto = {
                            openCamera()
                        },

                        onDiagnose = {
                            diagnoseImage()
                        },

                        onBack = {
                            resetScreen()
                        },

                        onLanguageChange = { language ->
                            selectedLanguage = language
                        },

                        onListen = {
                            speakCurrentResult()
                        },

                        onSaveResult = {
                            saveCurrentResult()
                        },

                        onOpenHistory = {
                            loadHistory()
                            showHistory = true
                        },

                        selectedBitmap = selectedBitmap,
                        isAnalyzing = isAnalyzing,
                        predictionResult = predictionResult,
                        errorMessage = errorMessage,
                        saveMessage = saveMessage,
                        selectedLanguage = selectedLanguage,
                        ttsReady = ttsReady
                    )
                }
            }
        }
    }


    // ========================================================
    // TTS
    // ========================================================

    override fun onInit(status: Int) {

        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
        } else {
            ttsReady = false
        }
    }

    private fun speakCurrentResult() {

        val result = predictionResult ?: return
        if (!ttsReady) return

        val isKannada =
            selectedLanguage == "kn"

        val selected =
            if (isKannada) {
                result.localized?.kn
            } else {
                result.localized?.en
            }

        if (selected == null) return

        val locale =
            if (isKannada) {
                Locale("kn", "IN")
            } else {
                Locale.US
            }

        val availability =
            tts?.isLanguageAvailable(locale)
                ?: TextToSpeech.LANG_NOT_SUPPORTED

        if (
            availability == TextToSpeech.LANG_MISSING_DATA ||
            availability == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            errorMessage =
                if (isKannada) {
                    "Kannada voice is not installed on this device. Text output is still available."
                } else {
                    "English voice is not available on this device."
                }
            return
        }

        tts?.language = locale

        val labels =
            if (isKannada) {
                result.localized?.labels?.kn
            } else {
                result.localized?.labels?.en
            }

        val actionText =
            selected.action_plan
                ?.take(3)
                ?.joinToString(". ")
                ?: ""

        val speech =
            buildString {
                append("${labels?.diagnosis ?: "Diagnosis"}. ")
                append("${selected.display_name ?: result.prediction ?: ""}. ")

                append("${labels?.severity ?: "Severity"}. ")
                append("${selected.severity ?: result.severity ?: ""}. ")

                append("${labels?.affected_area ?: "Affected Area"}. ")
                append("${selected.affected_percentage ?: result.affected_percentage ?: 0.0} percent. ")

                if (!selected.immediate_action.isNullOrBlank()) {
                    append("${labels?.immediate_action ?: "Immediate Action"}. ")
                    append("${selected.immediate_action}. ")
                }

                if (!actionText.isBlank()) {
                    append("${labels?.action_plan ?: "Recommended Action Plan"}. ")
                    append(actionText)
                }
            }

        tts?.speak(
            speech,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "ondelaga_result"
        )
    }

    override fun onDestroy() {

        tts?.stop()
        tts?.shutdown()

        offlineEngine?.close()

        super.onDestroy()
    }


    // ========================================================
    // RESET / BACK
    // ========================================================

    private fun resetScreen() {

        selectedBitmap = null
        selectedImageUri = null
        predictionResult = null
        errorMessage = null
        saveMessage = null
        isAnalyzing = false
        activeTrackingId = null

        tts?.stop()
    }


    // ========================================================
    // START FOLLOW-UP / TRACK PROGRESS
    // ========================================================

    private fun startTracking(
        record: DiagnosisRecord
    ) {

        lifecycleScope.launch {

            try {

                val dao =
                    AppDatabase
                        .getDatabase(applicationContext)
                        .diagnosisDao()

                var trackingId =
                    record.trackingId

                // Older records created before tracking support have
                // an empty trackingId. Give them a safe Plant-XXX ID.
                if (trackingId.isBlank()) {

                    trackingId =
                        generateNextTrackingId()

                    dao.updateTrackingId(
                        record.id,
                        trackingId
                    )
                }

                activeTrackingId =
                    trackingId

                // Return to scanner in follow-up mode.
                selectedBitmap = null
                selectedImageUri = null
                predictionResult = null
                errorMessage = null
                saveMessage = null
                isAnalyzing = false
                showHistory = false

                loadHistory()

            } catch (e: Exception) {

                errorMessage =
                    if (selectedLanguage == "kn") {
                        "ಪ್ರಗತಿ ಟ್ರ್ಯಾಕಿಂಗ್ ಪ್ರಾರಂಭಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ."
                    } else {
                        "Could not start progress tracking."
                    }
            }
        }
    }


    private suspend fun generateNextTrackingId(): String {

        val records =
            AppDatabase
                .getDatabase(applicationContext)
                .diagnosisDao()
                .getAllHistory()

        val highestNumber =
            records
                .mapNotNull { item ->

                    Regex("""Plant-(\d+)""")
                        .matchEntire(
                            item.trackingId
                        )
                        ?.groupValues
                        ?.getOrNull(1)
                        ?.toIntOrNull()
                }
                .maxOrNull()
                ?: 0

        return String.format(
            Locale.US,
            "Plant-%03d",
            highestNumber + 1
        )
    }


    // ========================================================
    // CLEAR HISTORY FROM ROOM
    // ========================================================

    private fun clearHistory() {

        lifecycleScope.launch {

            try {

                AppDatabase
                    .getDatabase(applicationContext)
                    .diagnosisDao()
                    .clearHistory()

                historyRecords =
                    emptyList()

            } catch (e: Exception) {

                errorMessage =
                    if (selectedLanguage == "kn") {
                        "ಇತಿಹಾಸ ತೆರವುಗೊಳಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ."
                    } else {
                        "Could not clear History."
                    }
            }
        }
    }


    // ========================================================
    // LOAD HISTORY FROM ROOM
    // ========================================================

    private fun loadHistory() {

        lifecycleScope.launch {

            try {

                historyRecords =
                    AppDatabase
                        .getDatabase(applicationContext)
                        .diagnosisDao()
                        .getAllHistory()

            } catch (e: Exception) {

                errorMessage =
                    if (selectedLanguage == "kn") {
                        "ಇತಿಹಾಸವನ್ನು ತೆರೆಯಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ."
                    } else {
                        "Could not load History."
                    }
            }
        }
    }


    // ========================================================
    // SAVE RESULT TO ROOM
    // ========================================================

    private fun saveCurrentResult() {

        val result = predictionResult

        if (
            result == null ||
            result.plant != "Ondelaga"
        ) {
            saveMessage =
                "Only successful Ondelaga diagnosis results can be saved."
            return
        }

        val condition =
            result.display_name
                ?: result.prediction
                ?: "Unknown condition"

        val severity =
            result.severity
                ?: "Unknown"

        val affected =
            result.affected_percentage
                ?: 0.0

        val confidence =
            result.diagnosis_confidence
                ?: 0.0

        lifecycleScope.launch {

            try {

                // If this is a follow-up scan, reuse its Plant-XXX ID.
                // Otherwise create a new tracked plant automatically.
                val trackingId =
                    activeTrackingId
                        ?: generateNextTrackingId()

                val record =
                    DiagnosisRecord(
                        condition = condition,
                        severity = severity,
                        affectedPercentage = affected,
                        diagnosisConfidence = confidence,
                        trackingId = trackingId
                    )

                AppDatabase
                    .getDatabase(applicationContext)
                    .diagnosisDao()
                    .insertDiagnosis(record)

                // Keep the same ID active so another immediate follow-up
                // can still belong to this plant.
                activeTrackingId =
                    trackingId

                saveMessage =
                    if (selectedLanguage == "kn") {
                        "$trackingId ಫಲಿತಾಂಶವನ್ನು ಇತಿಹಾಸದಲ್ಲಿ ಉಳಿಸಲಾಗಿದೆ ✅"
                    } else {
                        "$trackingId result saved to History ✅"
                    }

                loadHistory()

            } catch (e: Exception) {

                saveMessage =
                    if (selectedLanguage == "kn") {
                        "ಫಲಿತಾಂಶ ಉಳಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ."
                    } else {
                        "Could not save the result."
                    }
            }
        }
    }


    // ========================================================
    // DIAGNOSIS
    // ========================================================
    private fun bitmapToBase64(
        bitmap: Bitmap
    ): String {

        val outputStream =
            java.io.ByteArrayOutputStream()

        bitmap.compress(
            Bitmap.CompressFormat.JPEG,
            90,
            outputStream
        )

        val bytes =
            outputStream.toByteArray()

        outputStream.close()

        return Base64.encodeToString(
            bytes,
            Base64.NO_WRAP
        )
    }

    private fun buildOfflinePredictionResponse(
        bitmap: Bitmap,
        result: OfflinePipelineResult
    ): PredictionResponse {

        fun rounded(value: Float): Double {
            return kotlin.math.round(value.toDouble() * 100.0) / 100.0
        }

        val leafConfidence =
            rounded(result.stage1.confidence)

        // ========================================================
        // STAGE 1: NOT A LEAF
        // ========================================================

        if (result.stage1.predictedClass == "Not_Leaf") {

            return PredictionResponse(
                success = true,
                plant = "Not a Leaf",
                prediction = "Not a Leaf",
                confidence = leafConfidence,
                leaf_confidence = leafConfidence,
                binary_confidence = null,
                diagnosis_confidence = null,

                affected_percentage = null,
                severity = null,
                severity_action = null,
                severity_method = null,
                severity_note = null,

                display_name = null,
                category = null,
                diagnosis = "Not available",
                cause = null,
                symptoms =
                    "The uploaded image is not identified as a leaf.",
                immediate_action = null,
                organic_management = null,
                treatment_guidance = null,
                precaution =
                    "Please upload a clear image containing a leaf.",
                suggested_nutrient = "Not applicable",
                suggested_fertilizer = "Not applicable",
                prevention = null,
                basic_care = "Not applicable",
                follow_up = null,
                action_plan = null,

                localized = null,

                recommendation_source = "Offline AI",
                message =
                    "The uploaded image is not identified as a leaf.",

                gradcam_available = false,
                gradcam_image_format = null,
                gradcam_image_base64 = null
            )
        }

        // ========================================================
        // STAGE 2
        // ========================================================

        val stage2 =
            result.stage2
                ?: throw IllegalStateException(
                    "Stage 2 result is missing."
                )

        val binaryConfidence =
            rounded(stage2.confidence)

        // ========================================================
        // STAGE 2: LEAF BUT NOT ONDELAGA
        // ========================================================

        if (stage2.predictedClass == "Not Ondelaga") {

            return PredictionResponse(
                success = true,
                plant = "Not Ondelaga",
                prediction = "Not Ondelaga",
                confidence = binaryConfidence,
                leaf_confidence = leafConfidence,
                binary_confidence = binaryConfidence,
                diagnosis_confidence = null,

                affected_percentage = null,
                severity = null,
                severity_action = null,
                severity_method = null,
                severity_note = null,

                display_name = null,
                category = null,
                diagnosis = "Not available",
                cause = null,
                symptoms =
                    "The uploaded image is identified as a leaf, " +
                            "but it is not identified as Ondelaga.",
                immediate_action = null,
                organic_management = null,
                treatment_guidance = null,
                precaution =
                    "Please upload a clear image of an Ondelaga leaf " +
                            "for Ondelaga health diagnosis.",
                suggested_nutrient = "Not applicable",
                suggested_fertilizer = "Not applicable",
                prevention = null,
                basic_care = "Not applicable",
                follow_up = null,
                action_plan = null,

                localized = null,

                recommendation_source = "Offline AI",
                message =
                    "A leaf was detected, but it is not identified " +
                            "as an Ondelaga plant.",

                gradcam_available = false,
                gradcam_image_format = null,
                gradcam_image_base64 = null
            )
        }

        // ========================================================
        // STAGE 3: ONDELAGA HEALTH DIAGNOSIS
        // ========================================================

        val stage3 =
            result.stage3
                ?: throw IllegalStateException(
                    "Stage 3 result is missing."
                )

        val diagnosisConfidence =
            rounded(stage3.confidence)

        val condition =
            stage3.predictedClass

        // ========================================================
        // OFFLINE SEVERITY
        // ========================================================

        val severityResult =
            OfflineSeverityEstimator.estimate(
                bitmap,
                condition
            )

        // ========================================================
        // OFFLINE RECOMMENDATIONS
        // ========================================================

        val recommendation =
            OfflineRecommendationEngine
                .getRecommendation(condition)
                ?: throw IllegalStateException(
                    "Recommendation not found for: $condition"
                )

        val localizedOutput =
            OfflineRecommendationEngine
                .buildLocalizedOutput(
                    condition,
                    severityResult
                )
                ?: throw IllegalStateException(
                    "Localized recommendation not found for: $condition"
                )

        val uiLabels =
            OfflineRecommendationEngine.getUiLabels()

        // ========================================================
        // ENGLISH LOCALIZED OUTPUT
        // ========================================================

        val englishLocalized =
            LocalizedRecommendation(
                display_name =
                    localizedOutput.en.displayName,
                category =
                    localizedOutput.en.category,
                severity =
                    localizedOutput.en.severity,
                affected_percentage =
                    localizedOutput.en.affectedPercentage,
                cause =
                    localizedOutput.en.cause,
                symptoms =
                    localizedOutput.en.symptoms,
                immediate_action =
                    localizedOutput.en.immediateAction,
                organic_management =
                    localizedOutput.en.organicManagement,
                treatment_guidance =
                    localizedOutput.en.treatmentGuidance,
                prevention =
                    localizedOutput.en.prevention,
                basic_care =
                    localizedOutput.en.basicCare,
                follow_up =
                    localizedOutput.en.followUp,
                action_plan =
                    localizedOutput.en.actionPlan
            )

        // ========================================================
        // KANNADA LOCALIZED OUTPUT
        // ========================================================

        val kannadaLocalized =
            LocalizedRecommendation(
                display_name =
                    localizedOutput.kn.displayName,
                category =
                    localizedOutput.kn.category,
                severity =
                    localizedOutput.kn.severity,
                affected_percentage =
                    localizedOutput.kn.affectedPercentage,
                cause =
                    localizedOutput.kn.cause,
                symptoms =
                    localizedOutput.kn.symptoms,
                immediate_action =
                    localizedOutput.kn.immediateAction,
                organic_management =
                    localizedOutput.kn.organicManagement,
                treatment_guidance =
                    localizedOutput.kn.treatmentGuidance,
                prevention =
                    localizedOutput.kn.prevention,
                basic_care =
                    localizedOutput.kn.basicCare,
                follow_up =
                    localizedOutput.kn.followUp,
                action_plan =
                    localizedOutput.kn.actionPlan
            )

        // ========================================================
        // FINAL OFFLINE RESPONSE
        // ========================================================

        return PredictionResponse(
            success = true,
            plant = "Ondelaga",
            prediction = condition,
            confidence = diagnosisConfidence,
            leaf_confidence = leafConfidence,
            binary_confidence = binaryConfidence,
            diagnosis_confidence = diagnosisConfidence,

            affected_percentage =
                severityResult.affectedPercentage,
            severity =
                severityResult.severity,
            severity_action =
                severityResult.severityAction,
            severity_method =
                severityResult.severityMethod,
            severity_note =
                severityResult.severityNote,

            display_name =
                recommendation.displayName,
            category =
                recommendation.category,
            diagnosis =
                recommendation.diagnosis,
            cause =
                recommendation.cause,
            symptoms =
                recommendation.symptoms,
            immediate_action =
                recommendation.immediateAction,
            organic_management =
                recommendation.organicManagement,
            treatment_guidance =
                recommendation.treatmentGuidance,
            precaution =
                recommendation.precaution,
            suggested_nutrient =
                recommendation.suggestedNutrient,
            suggested_fertilizer =
                recommendation.suggestedFertilizer,
            prevention =
                recommendation.prevention,
            basic_care =
                recommendation.basicCare,
            follow_up =
                recommendation.followUp,
            action_plan =
                recommendation.actionPlan,

            localized =
                LocalizedPayload(
                    labels = uiLabels,
                    en = englishLocalized,
                    kn = kannadaLocalized
                ),

            recommendation_source =
                "Offline local recommendation engine",

            message =
                "Offline diagnosis completed successfully.",

            // Grad-CAM is NOT being faked.
            // We will handle offline explainability separately.
            // Real offline analytical Grad-CAM generated on-device.
            gradcam_available =
                result.gradCam != null,

            gradcam_image_format =
                if (result.gradCam != null) {
                    "jpeg"
                } else {
                    null
                },

            gradcam_image_base64 =
                result.gradCam?.overlayBitmap?.let { overlay ->
                    bitmapToBase64(overlay)
                }
        )
    }

    private fun diagnoseImage() {

        val bitmap = selectedBitmap

        if (bitmap == null) {
            errorMessage =
                if (selectedLanguage == "kn") {
                    "ದಯವಿಟ್ಟು ಮೊದಲು ಒಂದು ಚಿತ್ರವನ್ನು ಆಯ್ಕೆಮಾಡಿ."
                } else {
                    "Please select an image first."
                }
            return
        }

        isAnalyzing = true
        predictionResult = null
        errorMessage = null
        saveMessage = null

        lifecycleScope.launch {

            try {

                val offlineResponse =
                    withContext(Dispatchers.Default) {

                        val pipelineResult =
                            offlineEngine?.predict(bitmap)
                                ?: throw IllegalStateException(
                                    "Offline AI engine is not initialized."
                                )

                        buildOfflinePredictionResponse(
                            bitmap = bitmap,
                            result = pipelineResult
                        )
                    }

                predictionResult =
                    offlineResponse

                Log.d(
                    "OFFLINE_APP",
                    "Offline diagnosis completed: " +
                            "${offlineResponse.plant} | " +
                            "${offlineResponse.prediction}"
                )

            } catch (e: Exception) {

                Log.e(
                    "OFFLINE_APP",
                    "Offline diagnosis failed",
                    e
                )

                errorMessage =
                    if (selectedLanguage == "kn") {
                        "ಆಫ್‌ಲೈನ್ ವಿಶ್ಲೇಷಣೆ ವಿಫಲವಾಗಿದೆ: ${e.message ?: "Unknown error"}"
                    } else {
                        "Offline analysis failed: ${e.message ?: "Unknown error"}"
                    }

            } finally {

                isAnalyzing = false
            }
        }
    }
}

// ============================================================
// GRAD-CAM BASE64 DECODER
// ============================================================

    fun decodeBase64ToBitmap(base64String: String): Bitmap? {

        return try {

            val cleanBase64 =
                if (base64String.contains(",")) {
                    base64String.substringAfter(",")
                } else {
                    base64String
                }

            val decodedBytes =
                Base64.decode(
                    cleanBase64,
                    Base64.DEFAULT
                )

            BitmapFactory.decodeByteArray(
                decodedBytes,
                0,
                decodedBytes.size
            )

        } catch (e: Exception) {
            null
        }
    }


// ============================================================
// MAIN UI
// ============================================================

    @Composable
    fun OndelagaApp(
        onSelectImage: () -> Unit,
        onTakePhoto: () -> Unit,
        onDiagnose: () -> Unit,
        onBack: () -> Unit,
        onLanguageChange: (String) -> Unit,
        onListen: () -> Unit,
        onSaveResult: () -> Unit,
        onOpenHistory: () -> Unit,
        selectedBitmap: Bitmap?,
        isAnalyzing: Boolean,
        predictionResult: PredictionResponse?,
        errorMessage: String?,
        saveMessage: String?,
        selectedLanguage: String,
        ttsReady: Boolean
    ) {

        var showSolution by remember(
            predictionResult?.prediction
        ) {
            mutableStateOf(false)
        }

        Scaffold { innerPadding ->

            Column(

                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(
                            rememberScrollState()
                        )
                        .padding(
                            horizontal = 20.dp,
                            vertical = 16.dp
                        ),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.Top
            ) {


                // =================================================
                // TOP BAR
                // =================================================

                Card(
                    modifier =
                        Modifier.fillMaxWidth(),
                    shape =
                        RoundedCornerShape(22.dp),
                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.primaryContainer
                        )
                ) {

                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        if (selectedBitmap != null) {

                            OutlinedButton(
                                onClick = {
                                    onBack()
                                },
                                shape =
                                    RoundedCornerShape(12.dp)
                            ) {

                                Text(
                                    text = "←",
                                    fontWeight =
                                        FontWeight.Bold
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.width(12.dp)
                            )
                        }

                        Text(
                            text = "🌿",
                            fontSize = 34.sp
                        )

                        Spacer(
                            modifier =
                                Modifier.width(12.dp)
                        )

                        Column(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            Text(
                                text =
                                    "Ondelaga Care",
                                style =
                                    MaterialTheme.typography.headlineSmall,
                                fontWeight =
                                    FontWeight.Bold
                            )

                            Text(
                                text =
                                    if (selectedLanguage == "kn") {
                                        "AI ಸಸ್ಯ ಆರೋಗ್ಯ ಸಹಾಯಕ"
                                    } else {
                                        "AI Plant Health Assistant"
                                    },
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                fontWeight =
                                    FontWeight.SemiBold
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(2.dp)
                            )

                            Text(
                                text =
                                    if (selectedLanguage == "kn") {
                                        "ರೋಗನಿರ್ಣಯ • ತೀವ್ರತೆ • ಪರಿಹಾರ • ಪ್ರಗತಿ"
                                    } else {
                                        "Diagnosis • Severity • Solution • Progress"
                                    },
                                style =
                                    MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }


                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )


                // =================================================
                // LANGUAGE TOGGLE
                // =================================================

                LanguageToggle(
                    selectedLanguage =
                        selectedLanguage,
                    onLanguageChange =
                        onLanguageChange
                )

                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )

                OutlinedButton(
                    onClick = {
                        onOpenHistory()
                    },
                    modifier =
                        Modifier.fillMaxWidth(),
                    shape =
                        RoundedCornerShape(14.dp)
                ) {

                    Text(
                        text =
                            if (selectedLanguage == "kn") {
                                "🕘  ಇತಿಹಾಸ ನೋಡಿ"
                            } else {
                                "🕘  View History"
                            },
                        fontWeight =
                            FontWeight.SemiBold
                    )
                }


                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )


                // =================================================
                // WELCOME
                // =================================================

                if (selectedBitmap == null) {

                    Card(
                        modifier =
                            Modifier.fillMaxWidth(),
                        shape =
                            RoundedCornerShape(28.dp),
                        elevation =
                            CardDefaults.cardElevation(
                                defaultElevation = 4.dp
                            ),
                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.surfaceVariant
                            )
                    ) {

                        Column(
                            modifier =
                                Modifier.padding(24.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Surface(
                                shape =
                                    RoundedCornerShape(28.dp),
                                color =
                                    MaterialTheme.colorScheme.primaryContainer
                            ) {

                                Text(
                                    text = "🌱",
                                    fontSize = 52.sp,
                                    modifier =
                                        Modifier.padding(18.dp)
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(16.dp)
                            )

                            Text(
                                text =
                                    if (selectedLanguage == "kn") {
                                        "ನಿಮ್ಮ ಒಂದೆಲಗ ಎಲೆಯನ್ನು ಸ್ಕ್ಯಾನ್ ಮಾಡಿ"
                                    } else {
                                        "Scan Your Ondelaga Leaf"
                                    },
                                style =
                                    MaterialTheme.typography.headlineSmall,
                                fontWeight =
                                    FontWeight.Bold,
                                textAlign =
                                    TextAlign.Center
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(
                                text =
                                    if (selectedLanguage == "kn") {
                                        "ಎಲೆಯ ಆರೋಗ್ಯ ಸ್ಥಿತಿ, ಪೋಷಕಾಂಶ ಕೊರತೆ ಅಥವಾ ಹಾನಿಯನ್ನು ಗುರುತಿಸಿ ಮತ್ತು ಉಪಯುಕ್ತ ಆರೈಕೆ ಮಾರ್ಗದರ್ಶನ ಪಡೆಯಿರಿ."
                                    } else {
                                        "Identify leaf health conditions, nutrient deficiencies or visible damage and receive useful care guidance."
                                    },
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                textAlign =
                                    TextAlign.Center
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(20.dp)
                            )

                            Button(
                                onClick = {
                                    onTakePhoto()
                                },
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(56.dp),
                                shape =
                                    RoundedCornerShape(18.dp)
                            ) {

                                Text(
                                    text =
                                        if (selectedLanguage == "kn") {
                                            "📷  ಕ್ಯಾಮೆರಾದಿಂದ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ"
                                        } else {
                                            "📷  Scan with Camera"
                                        },
                                    fontSize = 16.sp,
                                    fontWeight =
                                        FontWeight.Bold
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(10.dp)
                            )

                            OutlinedButton(
                                onClick = {
                                    onSelectImage()
                                },
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(54.dp),
                                shape =
                                    RoundedCornerShape(18.dp)
                            ) {

                                Text(
                                    text =
                                        if (selectedLanguage == "kn") {
                                            "🖼  ಗ್ಯಾಲರಿಯಿಂದ ಆಯ್ಕೆಮಾಡಿ"
                                        } else {
                                            "🖼  Choose from Gallery"
                                        },
                                    fontSize = 16.sp,
                                    fontWeight =
                                        FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier =
                            Modifier.height(18.dp)
                    )

                    Text(
                        text =
                            if (selectedLanguage == "kn") {
                                "ಆಪ್ ವೈಶಿಷ್ಟ್ಯಗಳು"
                            } else {
                                "What this app provides"
                            },
                        modifier =
                            Modifier.fillMaxWidth(),
                        style =
                            MaterialTheme.typography.titleMedium,
                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        FeaturePill(
                            modifier =
                                Modifier.weight(1f),
                            icon = "🧠",
                            title =
                                if (selectedLanguage == "kn") {
                                    "AI ರೋಗನಿರ್ಣಯ"
                                } else {
                                    "AI Diagnosis"
                                }
                        )

                        FeaturePill(
                            modifier =
                                Modifier.weight(1f),
                            icon = "📊",
                            title =
                                if (selectedLanguage == "kn") {
                                    "ತೀವ್ರತೆ"
                                } else {
                                    "Severity"
                                }
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.height(10.dp)
                    )

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        FeaturePill(
                            modifier =
                                Modifier.weight(1f),
                            icon = "🔥",
                            title =
                                if (selectedLanguage == "kn") {
                                    "ಆಫ್‌ಲೈನ್ AI"
                                } else {
                                    "Offline AI"
                                }
                        )

                        FeaturePill(
                            modifier =
                                Modifier.weight(1f),
                            icon = "🌱",
                            title =
                                if (selectedLanguage == "kn") {
                                    "ಪ್ರಗತಿ ಟ್ರ್ಯಾಕ್"
                                } else {
                                    "Progress"
                                }
                        )
                    }

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    Card(
                        modifier =
                            Modifier.fillMaxWidth(),
                        shape =
                            RoundedCornerShape(18.dp),
                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.secondaryContainer
                            )
                    ) {

                        Text(
                            text =
                                if (selectedLanguage == "kn") {
                                    "🔒 ರೋಗನಿರ್ಣಯ ಇತಿಹಾಸ ಮತ್ತು ಪ್ರಗತಿ ದಾಖಲೆಗಳು ನಿಮ್ಮ ಸಾಧನದಲ್ಲೇ ಉಳಿಯುತ್ತವೆ."
                                } else {
                                    "🔒 Diagnosis history and progress records are stored locally on your device."
                                },
                            modifier =
                                Modifier.padding(16.dp),
                            style =
                                MaterialTheme.typography.bodyMedium,
                            textAlign =
                                TextAlign.Center
                        )
                    }


                } else {


                    // =================================================
                    // IMAGE CARD
                    // =================================================

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(24.dp),

                        elevation =
                            CardDefaults.cardElevation(
                                defaultElevation = 4.dp
                            )
                    ) {

                        Column(
                            modifier =
                                Modifier.padding(14.dp)
                        ) {

                            Image(

                                bitmap =
                                    selectedBitmap.asImageBitmap(),

                                contentDescription =
                                    "Selected Ondelaga leaf",

                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(280.dp)
                                        .clip(
                                            RoundedCornerShape(18.dp)
                                        ),

                                contentScale =
                                    ContentScale.Crop
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(12.dp)
                            )

                            Text(
                                text =
                                    if (selectedLanguage == "kn") {
                                        "ಆಯ್ಕೆ ಮಾಡಿದ ಎಲೆಯ ಚಿತ್ರ"
                                    } else {
                                        "Selected leaf image"
                                    },
                                style =
                                    MaterialTheme.typography.bodyMedium,
                                fontWeight =
                                    FontWeight.SemiBold
                            )
                        }
                    }


                    Spacer(
                        modifier =
                            Modifier.height(20.dp)
                    )


                    // =================================================
                    // ANALYZING
                    // =================================================

                    if (isAnalyzing) {

                        Card(
                            modifier =
                                Modifier.fillMaxWidth(),
                            shape =
                                RoundedCornerShape(24.dp),
                            colors =
                                CardDefaults.cardColors(
                                    containerColor =
                                        MaterialTheme.colorScheme.primaryContainer
                                )
                        ) {

                            Column(
                                modifier =
                                    Modifier.padding(24.dp),
                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {

                                Surface(
                                    shape =
                                        RoundedCornerShape(50.dp),
                                    color =
                                        MaterialTheme.colorScheme.surface
                                ) {

                                    CircularProgressIndicator(
                                        modifier =
                                            Modifier
                                                .padding(16.dp)
                                                .size(50.dp)
                                    )
                                }

                                Spacer(
                                    modifier =
                                        Modifier.height(18.dp)
                                )

                                Text(
                                    text =
                                        if (selectedLanguage == "kn") {
                                            "ಎಲೆಯನ್ನು ಸ್ಕ್ಯಾನ್ ಮಾಡಲಾಗುತ್ತಿದೆ..."
                                        } else {
                                            "Scanning Your Leaf..."
                                        },
                                    style =
                                        MaterialTheme.typography.headlineSmall,
                                    fontWeight =
                                        FontWeight.Bold
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(6.dp)
                                )

                                Text(
                                    text =
                                        if (selectedLanguage == "kn") {
                                            "AI ಹಂತಗಳು ಚಿತ್ರವನ್ನು ಪರಿಶೀಲಿಸುತ್ತಿವೆ. ಕೆಲ ಕ್ಷಣ ನಿರೀಕ್ಷಿಸಿ."
                                        } else {
                                            "The AI pipeline is examining the image. This may take a few moments."
                                        },
                                    style =
                                        MaterialTheme.typography.bodyMedium,
                                    textAlign =
                                        TextAlign.Center
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(20.dp)
                                )

                                ProcessingStep(
                                    icon = "🍃",
                                    text =
                                        if (selectedLanguage == "kn") {
                                            "ಎಲೆ / ಎಲೆ ಅಲ್ಲ ಪರಿಶೀಲನೆ"
                                        } else {
                                            "Checking leaf image"
                                        }
                                )

                                ProcessingStep(
                                    icon = "🌿",
                                    text =
                                        if (selectedLanguage == "kn") {
                                            "ಒಂದೆಲಗ ಗುರುತಿಸುವಿಕೆ"
                                        } else {
                                            "Identifying Ondelaga"
                                        }
                                )

                                ProcessingStep(
                                    icon = "🧠",
                                    text =
                                        if (selectedLanguage == "kn") {
                                            "ಆರೋಗ್ಯ ಸ್ಥಿತಿ ವಿಶ್ಲೇಷಣೆ"
                                        } else {
                                            "Analyzing health condition"
                                        }
                                )

                                ProcessingStep(
                                    icon = "📊",
                                    text =
                                        if (selectedLanguage == "kn") {
                                            "ತೀವ್ರತೆ ಮತ್ತು ಆರೈಕೆ ಮಾರ್ಗದರ್ಶನ ಸಿದ್ಧಪಡಿಸಲಾಗುತ್ತಿದೆ"
                                        } else {
                                            "Preparing severity & care guidance"
                                        }
                                )
                            }
                        }


                    } else if (predictionResult != null) {


                        // =================================================
                        // NOT A LEAF
                        // =================================================

                        if (
                            predictionResult.plant ==
                            "Not a Leaf"
                        ) {

                            ResultStatusCard(
                                title =
                                    if (selectedLanguage == "kn") {
                                        "ಇದು ಎಲೆ ಅಲ್ಲ"
                                    } else {
                                        "Not a Leaf"
                                    },
                                subtitle =
                                    predictionResult.message
                                        ?: if (selectedLanguage == "kn") {
                                            "ಅಪ್‌ಲೋಡ್ ಮಾಡಿದ ಚಿತ್ರವನ್ನು ಎಲೆ ಎಂದು ಗುರುತಿಸಲಾಗಿಲ್ಲ."
                                        } else {
                                            "The uploaded image is not identified as a leaf."
                                        },
                                confidence =
                                    predictionResult.leaf_confidence
                            )


                        } else if (
                            predictionResult.plant ==
                            "Not Ondelaga"
                        ) {

                            ResultStatusCard(
                                title =
                                    if (selectedLanguage == "kn") {
                                        "ಇದು ಒಂದೆಲಗ ಅಲ್ಲ"
                                    } else {
                                        "Not Ondelaga"
                                    },
                                subtitle =
                                    predictionResult.message
                                        ?: if (selectedLanguage == "kn") {
                                            "ಅಪ್‌ಲೋಡ್ ಮಾಡಿದ ಎಲೆಯನ್ನು ಒಂದೆಲಗ ಎಂದು ಗುರುತಿಸಲಾಗಿಲ್ಲ."
                                        } else {
                                            "The uploaded image is not identified as Ondelaga."
                                        },
                                confidence =
                                    predictionResult.binary_confidence
                            )


                        } else {


                            val localized =
                                if (selectedLanguage == "kn") {
                                    predictionResult.localized?.kn
                                } else {
                                    predictionResult.localized?.en
                                }

                            val labels =
                                if (selectedLanguage == "kn") {
                                    predictionResult.localized?.labels?.kn
                                } else {
                                    predictionResult.localized?.labels?.en
                                }

                            val conditionName =
                                localized?.display_name
                                    ?: predictionResult.display_name
                                    ?: predictionResult.prediction
                                    ?: "Unknown"

                            val severityText =
                                localized?.severity
                                    ?: predictionResult.severity
                                    ?: "-"

                            val affected =
                                localized?.affected_percentage
                                    ?: predictionResult.affected_percentage
                                    ?: 0.0


                            // =================================================
                            // ONDELAGA CONFIRMED
                            // =================================================

                            ResultStatusCard(
                                title =
                                    if (selectedLanguage == "kn") {
                                        "🌿 ಒಂದೆಲಗ ಗುರುತಿಸಲಾಗಿದೆ"
                                    } else {
                                        "🌿 Ondelaga detected"
                                    },
                                subtitle =
                                    if (selectedLanguage == "kn") {
                                        "ಈ ಚಿತ್ರವನ್ನು ಒಂದೆಲಗ ಎಲೆ ಎಂದು ಗುರುತಿಸಲಾಗಿದೆ."
                                    } else {
                                        "The image has been identified as an Ondelaga plant."
                                    },
                                confidence =
                                    predictionResult.binary_confidence
                            )


                            Spacer(
                                modifier =
                                    Modifier.height(18.dp)
                            )


                            // =================================================
                            // DIAGNOSIS + SEVERITY CARD
                            // =================================================

                            Text(
                                text =
                                    if (selectedLanguage == "kn") {
                                        "AI ಆರೋಗ್ಯ ವರದಿ"
                                    } else {
                                        "AI Health Report"
                                    },
                                modifier =
                                    Modifier.fillMaxWidth(),
                                style =
                                    MaterialTheme.typography.titleLarge,
                                fontWeight =
                                    FontWeight.Bold
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(10.dp)
                            )

                            Card(

                                modifier =
                                    Modifier.fillMaxWidth(),

                                shape =
                                    RoundedCornerShape(24.dp),

                                colors =
                                    CardDefaults.cardColors(
                                        containerColor =
                                            MaterialTheme.colorScheme.secondaryContainer
                                    )
                            ) {

                                Column(
                                    modifier =
                                        Modifier.padding(22.dp)
                                ) {

                                    Text(
                                        text =
                                            labels?.diagnosis
                                                ?: if (selectedLanguage == "kn") {
                                                    "ರೋಗನಿರ್ಣಯ"
                                                } else {
                                                    "Diagnosis"
                                                },
                                        style =
                                            MaterialTheme.typography.titleMedium,
                                        fontWeight =
                                            FontWeight.SemiBold
                                    )

                                    Spacer(
                                        modifier =
                                            Modifier.height(6.dp)
                                    )

                                    Text(
                                        text =
                                            conditionName,
                                        style =
                                            MaterialTheme.typography.headlineSmall,
                                        fontWeight =
                                            FontWeight.Bold
                                    )

                                    if (!localized?.category.isNullOrBlank()) {

                                        Spacer(
                                            modifier =
                                                Modifier.height(4.dp)
                                        )

                                        Text(
                                            text =
                                                localized?.category ?: "",
                                            style =
                                                MaterialTheme.typography.bodyMedium
                                        )
                                    }

                                    Spacer(
                                        modifier =
                                            Modifier.height(18.dp)
                                    )

                                    Row(
                                        modifier =
                                            Modifier.fillMaxWidth(),
                                        horizontalArrangement =
                                            Arrangement.SpaceBetween
                                    ) {

                                        Column {

                                            Text(
                                                text =
                                                    labels?.severity
                                                        ?: "Severity",
                                                style =
                                                    MaterialTheme.typography.bodySmall
                                            )

                                            Text(
                                                text =
                                                    severityText.uppercase(),
                                                style =
                                                    MaterialTheme.typography.titleLarge,
                                                fontWeight =
                                                    FontWeight.Bold
                                            )
                                        }

                                        Column(
                                            horizontalAlignment =
                                                Alignment.End
                                        ) {

                                            Text(
                                                text =
                                                    labels?.affected_area
                                                        ?: "Affected Area",
                                                style =
                                                    MaterialTheme.typography.bodySmall
                                            )

                                            Text(
                                                text =
                                                    "${formatPercent(affected)}%",
                                                style =
                                                    MaterialTheme.typography.titleLarge,
                                                fontWeight =
                                                    FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(
                                        modifier =
                                            Modifier.height(12.dp)
                                    )

                                    LinearProgressIndicator(
                                        progress = {
                                            (affected / 100.0)
                                                .coerceIn(0.0, 1.0)
                                                .toFloat()
                                        },
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                                .clip(
                                                    RoundedCornerShape(50.dp)
                                                )
                                    )

                                    if (
                                        predictionResult.diagnosis_confidence != null
                                    ) {

                                        Spacer(
                                            modifier =
                                                Modifier.height(14.dp)
                                        )

                                        Text(
                                            text =
                                                "${labels?.confidence ?: "Confidence"}: ${
                                                    formatPercent(
                                                        predictionResult.diagnosis_confidence
                                                    )
                                                }%",
                                            fontWeight =
                                                FontWeight.SemiBold
                                        )
                                    }
                                }
                            }


                            Spacer(
                                modifier =
                                    Modifier.height(16.dp)
                            )


                            // =================================================
                            // GRAD-CAM
                            // =================================================

                            if (
                                predictionResult.gradcam_available == true &&
                                !predictionResult.gradcam_image_base64.isNullOrBlank()
                            ) {

                                val gradcamBitmap =
                                    decodeBase64ToBitmap(
                                        predictionResult.gradcam_image_base64
                                    )

                                if (gradcamBitmap != null) {

                                    Card(

                                        modifier =
                                            Modifier.fillMaxWidth(),

                                        shape =
                                            RoundedCornerShape(20.dp),

                                        colors =
                                            CardDefaults.cardColors(
                                                containerColor =
                                                    MaterialTheme.colorScheme.surfaceVariant
                                            )
                                    ) {

                                        Column(
                                            modifier =
                                                Modifier.padding(18.dp)
                                        ) {

                                            Text(
                                                text =
                                                    if (selectedLanguage == "kn") {
                                                        "🔥 AI ವಿವರಣೆ (Grad-CAM)"
                                                    } else {
                                                        "🔥 Explainability (Grad-CAM)"
                                                    },
                                                style =
                                                    MaterialTheme.typography.titleLarge,
                                                fontWeight =
                                                    FontWeight.Bold
                                            )

                                            Spacer(
                                                modifier =
                                                    Modifier.height(8.dp)
                                            )

                                            Text(
                                                text =
                                                    if (selectedLanguage == "kn") {
                                                        "ಹೈಲೈಟ್ ಆದ ಭಾಗಗಳು AI ರೋಗನಿರ್ಣಯಕ್ಕೆ ಯಾವ ಎಲೆಯ ಪ್ರದೇಶಗಳು ಹೆಚ್ಚು ಪ್ರಭಾವ ಬೀರಿವೆ ಎಂಬುದನ್ನು ತೋರಿಸುತ್ತವೆ."
                                                    } else {
                                                        "Highlighted regions show which parts of the leaf influenced the AI diagnosis."
                                                    },
                                                style =
                                                    MaterialTheme.typography.bodyMedium
                                            )

                                            Spacer(
                                                modifier =
                                                    Modifier.height(14.dp)
                                            )

                                            Image(
                                                bitmap =
                                                    gradcamBitmap.asImageBitmap(),
                                                contentDescription =
                                                    "Grad-CAM heatmap",
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .height(280.dp)
                                                        .clip(
                                                            RoundedCornerShape(16.dp)
                                                        ),
                                                contentScale =
                                                    ContentScale.Fit
                                            )
                                        }
                                    }

                                    Spacer(
                                        modifier =
                                            Modifier.height(16.dp)
                                    )
                                }
                            }


                            // =================================================
                            // ACTION BUTTONS
                            // =================================================

                            Button(

                                onClick = {
                                    showSolution =
                                        !showSolution
                                },

                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(54.dp),

                                shape =
                                    RoundedCornerShape(16.dp)
                            ) {

                                Text(
                                    text =
                                        if (showSolution) {
                                            if (selectedLanguage == "kn") {
                                                "ಪರಿಹಾರ ಮುಚ್ಚಿ"
                                            } else {
                                                "Hide Solution"
                                            }
                                        } else {
                                            labels?.view_solution
                                                ?: if (selectedLanguage == "kn") {
                                                    "ಪರಿಹಾರ ನೋಡಿ"
                                                } else {
                                                    "View Solution"
                                                }
                                        },
                                    fontWeight =
                                        FontWeight.Bold
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(10.dp)
                            )

                            OutlinedButton(

                                onClick = {
                                    onListen()
                                },

                                enabled =
                                    ttsReady,

                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),

                                shape =
                                    RoundedCornerShape(16.dp)
                            ) {

                                Text(
                                    text =
                                        "🔊  ${
                                            labels?.listen
                                                ?: if (selectedLanguage == "kn") {
                                                    "ಆಲಿಸಿ"
                                                } else {
                                                    "Listen"
                                                }
                                        }",
                                    fontWeight =
                                        FontWeight.SemiBold
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.height(10.dp)
                            )

                            OutlinedButton(

                                onClick = {
                                    onSaveResult()
                                },

                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),

                                shape =
                                    RoundedCornerShape(16.dp)
                            ) {

                                Text(
                                    text =
                                        "💾  ${
                                            labels?.save_result
                                                ?: if (selectedLanguage == "kn") {
                                                    "ಫಲಿತಾಂಶ ಉಳಿಸಿ"
                                                } else {
                                                    "Save Result"
                                                }
                                        }",
                                    fontWeight =
                                        FontWeight.SemiBold
                                )
                            }

                            if (!saveMessage.isNullOrBlank()) {

                                Spacer(
                                    modifier =
                                        Modifier.height(10.dp)
                                )

                                Text(
                                    text = saveMessage,
                                    style =
                                        MaterialTheme.typography.bodyMedium,
                                    fontWeight =
                                        FontWeight.SemiBold,
                                    textAlign =
                                        TextAlign.Center,
                                    modifier =
                                        Modifier.fillMaxWidth()
                                )
                            }


                            // =================================================
                            // SOLUTION DETAILS
                            // =================================================

                            AnimatedVisibility(
                                visible =
                                    showSolution
                            ) {

                                Column {

                                    Spacer(
                                        modifier =
                                            Modifier.height(8.dp)
                                    )

                                    DetailCard(
                                        title =
                                            "🧠 ${labels?.cause ?: "Cause"}",
                                        text =
                                            localized?.cause
                                                ?: predictionResult.cause
                                    )

                                    DetailCard(
                                        title =
                                            "🌱 ${labels?.symptoms ?: "Symptoms"}",
                                        text =
                                            localized?.symptoms
                                                ?: predictionResult.symptoms
                                    )

                                    DetailCard(
                                        title =
                                            "✅ ${labels?.immediate_action ?: "Immediate Action"}",
                                        text =
                                            localized?.immediate_action
                                                ?: predictionResult.immediate_action
                                    )

                                    DetailCard(
                                        title =
                                            "🌿 ${labels?.organic_management ?: "Organic Management"}",
                                        text =
                                            localized?.organic_management
                                                ?: predictionResult.organic_management
                                    )

                                    DetailCard(
                                        title =
                                            "🧪 ${labels?.treatment_guidance ?: "Treatment Guidance"}",
                                        text =
                                            localized?.treatment_guidance
                                                ?: predictionResult.treatment_guidance
                                    )

                                    // Existing English nutrient/fertilizer fields
                                    // are intentionally preserved.
                                    DetailCard(
                                        title =
                                            if (selectedLanguage == "kn") {
                                                "🧪 ಸೂಚಿಸಿದ ಪೋಷಕಾಂಶ"
                                            } else {
                                                "🧪 Suggested Nutrient"
                                            },
                                        text =
                                            predictionResult.suggested_nutrient
                                    )

                                    DetailCard(
                                        title =
                                            if (selectedLanguage == "kn") {
                                                "🌾 ರಸಗೊಬ್ಬರ ಮಾರ್ಗದರ್ಶನ"
                                            } else {
                                                "🌾 Fertilizer Guidance"
                                            },
                                        text =
                                            predictionResult.suggested_fertilizer
                                    )

                                    DetailCard(
                                        title =
                                            "🛡 ${labels?.prevention ?: "Prevention"}",
                                        text =
                                            localized?.prevention
                                                ?: predictionResult.prevention
                                    )

                                    DetailCard(
                                        title =
                                            "💧 ${labels?.basic_care ?: "Basic Care"}",
                                        text =
                                            localized?.basic_care
                                                ?: predictionResult.basic_care
                                    )

                                    DetailCard(
                                        title =
                                            "📅 ${labels?.follow_up ?: "Follow-up"}",
                                        text =
                                            localized?.follow_up
                                                ?: predictionResult.follow_up
                                    )

                                    ActionPlanCard(
                                        title =
                                            "📋 ${labels?.action_plan ?: "Recommended Action Plan"}",
                                        steps =
                                            localized?.action_plan
                                                ?: predictionResult.action_plan
                                                ?: emptyList()
                                    )

                                    if (
                                        !predictionResult.severity_note.isNullOrBlank()
                                    ) {

                                        DetailCard(
                                            title =
                                                if (selectedLanguage == "kn") {
                                                    "ℹ️ ತೀವ್ರತೆ ಕುರಿತು ಸೂಚನೆ"
                                                } else {
                                                    "ℹ️ Severity Note"
                                                },
                                            text =
                                                predictionResult.severity_note
                                        )
                                    }
                                }
                            }


                            if (
                                predictionResult.recommendation_source != null
                            ) {

                                Spacer(
                                    modifier =
                                        Modifier.height(12.dp)
                                )

                                Text(
                                    text =
                                        if (selectedLanguage == "kn") {
                                            "ಶಿಫಾರಸು ಮೂಲ: ಸ್ಥಳೀಯ ಆಫ್‌ಲೈನ್ ಜ್ಞಾನಕೋಶ"
                                        } else {
                                            "Recommendation source: ${predictionResult.recommendation_source}"
                                        },
                                    style =
                                        MaterialTheme.typography.bodySmall
                                )
                            }
                        }


                        Spacer(
                            modifier =
                                Modifier.height(22.dp)
                        )


                        Button(

                            onClick = {
                                onTakePhoto()
                            },

                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),

                            shape =
                                RoundedCornerShape(16.dp)
                        ) {

                            Text(
                                text =
                                    if (selectedLanguage == "kn") {
                                        "📷  ಹೊಸ ಫೋಟೋ ತೆಗೆದು ವಿಶ್ಲೇಷಿಸಿ"
                                    } else {
                                        "📷  Take New Photo"
                                    },
                                fontSize =
                                    16.sp,
                                fontWeight =
                                    FontWeight.Bold
                            )
                        }

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        OutlinedButton(

                            onClick = {
                                onSelectImage()
                            },

                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),

                            shape =
                                RoundedCornerShape(16.dp)
                        ) {

                            Text(
                                text =
                                    if (selectedLanguage == "kn") {
                                        "🖼  ಗ್ಯಾಲರಿಯಿಂದ ಆಯ್ಕೆಮಾಡಿ"
                                    } else {
                                        "🖼  Choose from Gallery"
                                    },
                                fontWeight =
                                    FontWeight.SemiBold
                            )
                        }


                    } else {


                        // =================================================
                        // READY FOR ANALYSIS
                        // =================================================

                        Card(

                            modifier =
                                Modifier.fillMaxWidth(),

                            shape =
                                RoundedCornerShape(20.dp)
                        ) {

                            Column(

                                modifier =
                                    Modifier.padding(20.dp),

                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {

                                Text(
                                    text =
                                        if (selectedLanguage == "kn") {
                                            "ಚಿತ್ರ ವಿಶ್ಲೇಷಣೆಗೆ ಸಿದ್ಧವಾಗಿದೆ"
                                        } else {
                                            "Image ready for analysis"
                                        },
                                    style =
                                        MaterialTheme.typography.titleLarge,
                                    fontWeight =
                                        FontWeight.Bold
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(6.dp)
                                )

                                Text(
                                    text =
                                        if (selectedLanguage == "kn") {
                                            "ರೋಗನಿರ್ಣಯ ಪ್ರಾರಂಭಿಸಲು ಕೆಳಗಿನ ಬಟನ್ ಒತ್ತಿ."
                                        } else {
                                            "Tap the button below to start the diagnosis."
                                        },
                                    style =
                                        MaterialTheme.typography.bodyMedium
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(18.dp)
                                )

                                Button(

                                    onClick = {
                                        onDiagnose()
                                    },

                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .height(54.dp),

                                    shape =
                                        RoundedCornerShape(16.dp)
                                ) {

                                    Text(
                                        text =
                                            if (selectedLanguage == "kn") {
                                                "🔬  ಎಲೆಯ ರೋಗನಿರ್ಣಯ"
                                            } else {
                                                "🔬  Diagnose Leaf"
                                            },
                                        fontSize =
                                            16.sp,
                                        fontWeight =
                                            FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        OutlinedButton(

                            onClick = {
                                onSelectImage()
                            },

                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),

                            shape =
                                RoundedCornerShape(16.dp)
                        ) {

                            Text(
                                text =
                                    if (selectedLanguage == "kn") {
                                        "ಬೇರೆ ಚಿತ್ರ ಆಯ್ಕೆಮಾಡಿ"
                                    } else {
                                        "Choose Different Image"
                                    },
                                fontWeight =
                                    FontWeight.SemiBold
                            )
                        }
                    }
                }


                // =================================================
                // ERROR
                // =================================================

                if (errorMessage != null) {

                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(16.dp),

                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.errorContainer
                            )
                    ) {

                        Column(
                            modifier =
                                Modifier.padding(16.dp)
                        ) {

                            Text(
                                text =
                                    if (selectedLanguage == "kn") {
                                        "ಏನೋ ತಪ್ಪಾಗಿದೆ"
                                    } else {
                                        "Something went wrong"
                                    },
                                fontWeight =
                                    FontWeight.Bold
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(6.dp)
                            )

                            Text(
                                text =
                                    errorMessage
                            )
                        }
                    }
                }


                Spacer(
                    modifier =
                        Modifier.height(28.dp)
                )

                HorizontalDivider()

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                Text(
                    text =
                        if (selectedLanguage == "kn") {
                            "ಒಂದೆಲಗ ಸಸ್ಯ ಆರೋಗ್ಯ • ಆಫ್‌ಲೈನ್ AI ರೋಗನಿರ್ಣಯ"
                        } else {
                            "Ondelaga Plant Health • Offline AI Diagnosis"
                        },
                    style =
                        MaterialTheme.typography.bodySmall,
                    textAlign =
                        TextAlign.Center
                )

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )
            }
        }
    }


// ============================================================
// LANGUAGE TOGGLE
// ============================================================

    @Composable
    fun LanguageToggle(
        selectedLanguage: String,
        onLanguageChange: (String) -> Unit
    ) {

        Card(
            modifier =
                Modifier.fillMaxWidth(),
            shape =
                RoundedCornerShape(16.dp)
        ) {

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                if (selectedLanguage == "en") {

                    Button(
                        onClick = {
                            onLanguageChange("en")
                        },
                        modifier =
                            Modifier.weight(1f)
                    ) {
                        Text("English")
                    }

                    OutlinedButton(
                        onClick = {
                            onLanguageChange("kn")
                        },
                        modifier =
                            Modifier.weight(1f)
                    ) {
                        Text("ಕನ್ನಡ")
                    }

                } else {

                    OutlinedButton(
                        onClick = {
                            onLanguageChange("en")
                        },
                        modifier =
                            Modifier.weight(1f)
                    ) {
                        Text("English")
                    }

                    Button(
                        onClick = {
                            onLanguageChange("kn")
                        },
                        modifier =
                            Modifier.weight(1f)
                    ) {
                        Text("ಕನ್ನಡ")
                    }
                }
            }
        }
    }


// ============================================================
// RESULT STATUS CARD
// ============================================================

    @Composable
    fun ResultStatusCard(
        title: String,
        subtitle: String,
        confidence: Double?
    ) {

        Card(

            modifier =
                Modifier.fillMaxWidth(),

            shape =
                RoundedCornerShape(20.dp),

            colors =
                CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer
                )
        ) {

            Column(
                modifier =
                    Modifier.padding(20.dp)
            ) {

                Text(
                    text =
                        title,
                    style =
                        MaterialTheme.typography.headlineSmall,
                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Text(
                    text =
                        subtitle,
                    style =
                        MaterialTheme.typography.bodyMedium
                )

                if (confidence != null) {

                    Spacer(
                        modifier =
                            Modifier.height(14.dp)
                    )

                    Text(
                        text =
                            "Confidence: ${formatPercent(confidence)}%",
                        fontWeight =
                            FontWeight.Bold
                    )
                }
            }
        }
    }


// ============================================================
// DETAIL CARD
// ============================================================

    @Composable
    fun DetailCard(
        title: String,
        text: String?
    ) {

        if (text.isNullOrBlank()) {
            return
        }

        Spacer(
            modifier =
                Modifier.height(12.dp)
        )

        Card(

            modifier =
                Modifier.fillMaxWidth(),

            shape =
                RoundedCornerShape(18.dp),

            colors =
                CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surfaceVariant
                )
        ) {

            Column(
                modifier =
                    Modifier.padding(18.dp)
            ) {

                Text(
                    text =
                        title,
                    style =
                        MaterialTheme.typography.titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Text(
                    text =
                        text,
                    style =
                        MaterialTheme.typography.bodyMedium,
                    lineHeight =
                        21.sp
                )
            }
        }
    }


// ============================================================
// ACTION PLAN CARD
// ============================================================

    @Composable
    fun ActionPlanCard(
        title: String,
        steps: List<String>
    ) {

        if (steps.isEmpty()) {
            return
        }

        Spacer(
            modifier =
                Modifier.height(12.dp)
        )

        Card(

            modifier =
                Modifier.fillMaxWidth(),

            shape =
                RoundedCornerShape(18.dp),

            colors =
                CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer
                )
        ) {

            Column(
                modifier =
                    Modifier.padding(18.dp)
            ) {

                Text(
                    text =
                        title,
                    style =
                        MaterialTheme.typography.titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )

                steps.forEachIndexed { index, step ->

                    Text(
                        text =
                            "${index + 1}. $step",
                        style =
                            MaterialTheme.typography.bodyMedium,
                        lineHeight =
                            22.sp
                    )

                    if (index != steps.lastIndex) {
                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )
                    }
                }
            }
        }
    }


// ============================================================
// PREMIUM UI HELPERS
// ============================================================

    @Composable
    fun FeaturePill(
        modifier: Modifier = Modifier,
        icon: String,
        title: String
    ) {

        Card(
            modifier = modifier,
            shape =
                RoundedCornerShape(18.dp),
            colors =
                CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surfaceVariant
                )
        ) {

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 12.dp,
                            vertical = 16.dp
                        ),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text = icon,
                    fontSize = 24.sp
                )

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )

                Text(
                    text = title,
                    style =
                        MaterialTheme.typography.bodyMedium,
                    fontWeight =
                        FontWeight.SemiBold,
                    textAlign =
                        TextAlign.Center
                )
            }
        }
    }


    @Composable
    fun ProcessingStep(
        icon: String,
        text: String
    ) {

        Card(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            shape =
                RoundedCornerShape(14.dp),
            colors =
                CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface.copy(
                            alpha = 0.65f
                        )
                )
        ) {

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 14.dp,
                            vertical = 12.dp
                        ),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = icon,
                    fontSize = 20.sp
                )

                Spacer(
                    modifier =
                        Modifier.width(10.dp)
                )

                Text(
                    text = text,
                    style =
                        MaterialTheme.typography.bodyMedium,
                    fontWeight =
                        FontWeight.SemiBold
                )
            }
        }
    }


// ============================================================
// FORMAT HELPER
// ============================================================

    fun formatPercent(value: Double?): String {

        if (value == null) {
            return "-"
        }

        return String.format(
            Locale.US,
            "%.2f",
            value
        )
    }

