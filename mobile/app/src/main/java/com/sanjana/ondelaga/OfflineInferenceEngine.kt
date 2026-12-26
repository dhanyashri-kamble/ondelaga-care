package com.sanjana.ondelaga

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream
import java.nio.FloatBuffer
import kotlin.math.exp
import java.nio.ByteBuffer
import java.nio.ByteOrder
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint




// ============================================================
// RESULT OBJECTS
// ============================================================

data class OfflineStageResult(
    val predictedIndex: Int,
    val predictedClass: String,
    val confidence: Float,
    val probabilities: FloatArray
)


data class OfflinePipelineResult(
    val stage1: OfflineStageResult,
    val stage2: OfflineStageResult? = null,
    val stage3: OfflineStageResult? = null,
    val gradCam: OfflineGradCamVisualResult? = null
)
data class OfflineGradCamResult(
    val targetIndex: Int,
    val heatmap: FloatArray,
    val width: Int = 7,
    val height: Int = 7
)
data class OfflineGradCamVisualResult(
    val gradCam: OfflineGradCamResult,
    val overlayBitmap: Bitmap
)


// ============================================================
// OFFLINE INFERENCE ENGINE
// ============================================================

class OfflineInferenceEngine(
    private val context: Context
) {

    companion object {

        // ----------------------------------------------------
        // ONNX MODEL FILES
        // ----------------------------------------------------

        private const val MODEL1 =
            "stage1_leaf_notleaf.onnx"

        private const val MODEL1_DATA =
            "stage1_leaf_notleaf.onnx.data"

        private const val MODEL2 =
            "stage2_ondelaga_not_ondelaga.onnx"

        private const val MODEL2_DATA =
            "stage2_ondelaga_not_ondelaga.onnx.data"

        private const val MODEL3 =
            "stage3_diagnosis_8class.onnx"

        private const val MODEL3_DATA =
            "stage3_diagnosis_8class.onnx.data"

        private const val MODEL3_GRADCAM =
            "stage3_diagnosis_8class_features_test.onnx"


        // ----------------------------------------------------
        // STAGE 1 CLASSES
        //
        // 0 = Leaf
        // 1 = Not_Leaf
        // ----------------------------------------------------

        private val STAGE1_CLASSES = arrayOf(
            "Leaf",
            "Not_Leaf"
        )


        // ----------------------------------------------------
        // STAGE 2 CLASSES
        //
        // 0 = Not Ondelaga
        // 1 = Ondelaga
        // ----------------------------------------------------

        private val STAGE2_CLASSES = arrayOf(
            "Not Ondelaga",
            "Ondelaga"
        )


        // ----------------------------------------------------
        // STAGE 3 CLASSES
        //
        // IMPORTANT:
        // Keep this order exactly the same as training/backend.
        // ----------------------------------------------------

        private val STAGE3_CLASSES = arrayOf(
            "Low light intensity (LI)",
            "Nitrogen Deficiency (ND)",
            "Normal Leaf (NL)",
            "Phosphorus deficiency (PHD)",
            "Potassium Deficiency (PD)",
            "Red mite disease (RM)",
            "Water Deficiency (WD)",
            "Worm Creep Decease (WCD)"
        )
    }


    // ========================================================
    // ONNX RUNTIME
    // ========================================================

    private val environment: OrtEnvironment =
        OrtEnvironment.getEnvironment()


    private var stage1Session: OrtSession? = null

    private var stage2Session: OrtSession? = null

    private var stage3Session: OrtSession? = null

    private var stage3GradCamSession: OrtSession? = null

    private var gradCamW1: FloatArray? = null

    private var gradCamB1: FloatArray? = null

    private var gradCamW2: FloatArray? = null


    // ========================================================
    // INITIALIZE ALL THREE MODELS
    // ========================================================

    fun initialize() {

        // Create private internal folder on the phone.
        //
        // We copy the ONNX + ONNX.DATA files here because
        // external ONNX weight files must remain beside their
        // corresponding ONNX model.

        val modelDirectory = File(
            context.filesDir,
            "onnx_models"
        )


        if (!modelDirectory.exists()) {

            modelDirectory.mkdirs()
        }


        // ----------------------------------------------------
        // STAGE 1
        // ----------------------------------------------------

        val model1File = copyAssetIfNeeded(
            MODEL1,
            modelDirectory
        )


        copyAssetIfNeeded(
            MODEL1_DATA,
            modelDirectory
        )


        // ----------------------------------------------------
        // STAGE 2
        // ----------------------------------------------------

        val model2File = copyAssetIfNeeded(
            MODEL2,
            modelDirectory
        )


        copyAssetIfNeeded(
            MODEL2_DATA,
            modelDirectory
        )


        // ----------------------------------------------------
        // STAGE 3
        // ----------------------------------------------------

        val model3File = copyAssetIfNeeded(
            MODEL3,
            modelDirectory
        )


        copyAssetIfNeeded(
            MODEL3_DATA,
            modelDirectory
        )

        // ----------------------------------------------------
// STAGE 3 GRAD-CAM MODEL
// ----------------------------------------------------

        val model3GradCamFile =
            runCatching {
                copyAssetIfNeeded(
                    MODEL3_GRADCAM,
                    modelDirectory
                )
            }.getOrNull()


        // ----------------------------------------------------
        // CREATE ONNX SESSIONS
        // ----------------------------------------------------

        val options1 =
            OrtSession.SessionOptions()


        val options2 =
            OrtSession.SessionOptions()


        val options3 =
            OrtSession.SessionOptions()

        val optionsGradCam =
            OrtSession.SessionOptions()


        stage1Session =
            environment.createSession(
                model1File.absolutePath,
                options1
            )


        stage2Session =
            environment.createSession(
                model2File.absolutePath,
                options2
            )


        stage3Session =
            environment.createSession(
                model3File.absolutePath,
                options3
            )
        stage3GradCamSession =
            model3GradCamFile?.let { gradCamFile ->
                runCatching {
                    environment.createSession(
                        gradCamFile.absolutePath,
                        optionsGradCam
                    )
                }.getOrNull()
            }
        // ----------------------------------------------------
// LOAD GRAD-CAM CLASSIFIER PARAMETERS
// ----------------------------------------------------

        gradCamW1 =
            runCatching {
                loadFloat32Asset(
                    "gradcam_w1.bin",
                    1280 * 960
                )
            }.getOrNull()

        gradCamB1 =
            runCatching {
                loadFloat32Asset(
                    "gradcam_b1.bin",
                    1280
                )
            }.getOrNull()

        gradCamW2 =
            runCatching {
                loadFloat32Asset(
                    "gradcam_w2.bin",
                    8 * 1280
                )
            }.getOrNull()
    }


    // ========================================================
    // COPY ASSET TO PHONE INTERNAL STORAGE
    // ========================================================

    private fun copyAssetIfNeeded(
        assetName: String,
        directory: File
    ): File {

        val destination = File(
            directory,
            assetName
        )


        // If already copied, don't copy again.

        if (
            destination.exists() &&
            destination.length() > 0
        ) {

            return destination
        }


        context.assets.open(
            assetName
        ).use { input ->

            FileOutputStream(
                destination
            ).use { output ->

                input.copyTo(
                    output
                )
            }
        }


        return destination
    }
    // ========================================================
// LOAD FLOAT32 BINARY ASSET
// ========================================================

    private fun loadFloat32Asset(
        assetName: String,
        expectedFloatCount: Int
    ): FloatArray {

        val bytes =
            context.assets.open(assetName).use { input ->
                input.readBytes()
            }

        val expectedByteCount =
            expectedFloatCount * 4

        if (bytes.size != expectedByteCount) {
            throw IllegalStateException(
                "$assetName has invalid size. " +
                        "Expected $expectedByteCount bytes, " +
                        "found ${bytes.size} bytes."
            )
        }

        val buffer =
            ByteBuffer.wrap(bytes)
                .order(ByteOrder.LITTLE_ENDIAN)

        val values =
            FloatArray(expectedFloatCount)

        for (i in 0 until expectedFloatCount) {
            values[i] =
                buffer.float
        }

        return values
    }


    // ========================================================
    // COMPLETE OFFLINE 3-STAGE PIPELINE
    // ========================================================

    fun predict(
        bitmap: Bitmap
    ): OfflinePipelineResult {

        ensureInitialized()


        // ----------------------------------------------------
        // PREPROCESS IMAGE ONCE
        // ----------------------------------------------------

        val input =
            preprocessBitmap(
                bitmap
            )


        // ====================================================
        // STAGE 1
        //
        // Leaf / Not Leaf
        // ====================================================

        val stage1 =
            runModel(
                session = stage1Session!!,
                input = input,
                classes = STAGE1_CLASSES
            )


        // Stage 1:
        // index 1 = Not_Leaf
        //
        // Stop pipeline here if image is not a leaf.

        if (
            stage1.predictedIndex == 1
        ) {

            return OfflinePipelineResult(
                stage1 = stage1
            )
        }


        // ====================================================
        // STAGE 2
        //
        // Not Ondelaga / Ondelaga
        // ====================================================

        val stage2 =
            runModel(
                session = stage2Session!!,
                input = input,
                classes = STAGE2_CLASSES
            )


        // Stage 2:
        // index 0 = Not Ondelaga
        //
        // Stop pipeline here if it isn't Ondelaga.

        if (
            stage2.predictedIndex == 0
        ) {

            return OfflinePipelineResult(
                stage1 = stage1,
                stage2 = stage2
            )
        }


        // ====================================================
        // STAGE 3
        //
        // 8-class Ondelaga condition diagnosis
        // ====================================================

        val stage3 =
            runModel(
                session = stage3Session!!,
                input = input,
                classes = STAGE3_CLASSES
            )
        val gradCam =
            runCatching {
                generateOfflineGradCam(
                    bitmap = bitmap,
                    targetIndex = stage3.predictedIndex
                )
            }.getOrNull()


        return OfflinePipelineResult(
            stage1 = stage1,
            stage2 = stage2,
            stage3 = stage3,
            gradCam = gradCam
        )
    }


    // ========================================================
    // RUN ONE ONNX MODEL
    // ========================================================

    private fun runModel(
        session: OrtSession,
        input: FloatArray,
        classes: Array<String>
    ): OfflineStageResult {

        // PyTorch/ONNX input:
        //
        // N = 1
        // C = 3
        // H = 224
        // W = 224

        val shape =
            longArrayOf(
                1,
                3,
                224,
                224
            )


        val tensor =
            OnnxTensor.createTensor(
                environment,
                FloatBuffer.wrap(
                    input
                ),
                shape
            )


        tensor.use {

            // Find ONNX input name automatically.

            val inputName =
                session.inputNames
                    .iterator()
                    .next()


            val inputs =
                mapOf(
                    inputName to tensor
                )


            session.run(
                inputs
            ).use { result ->


                @Suppress("UNCHECKED_CAST")
                val output =
                    result[0].value
                            as Array<FloatArray>


                // First batch item

                val logits =
                    output[0]


                // Convert logits -> probabilities

                val probabilities =
                    softmax(
                        logits
                    )


                // Find highest probability.

                var bestIndex = 0


                var bestProbability =
                    probabilities[0]


                for (
                i in 1 until
                        probabilities.size
                ) {

                    if (
                        probabilities[i] >
                        bestProbability
                    ) {

                        bestProbability =
                            probabilities[i]


                        bestIndex =
                            i
                    }
                }


                return OfflineStageResult(
                    predictedIndex =
                        bestIndex,

                    predictedClass =
                        classes[bestIndex],

                    confidence =
                        bestProbability * 100f,

                    probabilities =
                        probabilities
                )
            }
        }
    }
    // ========================================================

    // ========================================================
// HARDSWISH DERIVATIVE FOR ANALYTICAL GRAD-CAM
// ========================================================

    private fun hardSwishDerivative(
        x: Float
    ): Float {

        return when {
            x <= -3f -> 0f
            x >= 3f -> 1f
            else -> (x / 3f) + 0.5f
        }
    }
    // ========================================================
// ANALYTICAL GRAD-CAM CALCULATION
// ========================================================

    private fun calculateAnalyticalGradCam(
        features: Array<Array<Array<FloatArray>>>,
        targetIndex: Int
    ): OfflineGradCamResult {

        val w1 =
            gradCamW1
                ?: throw IllegalStateException(
                    "Grad-CAM W1 parameters are not loaded."
                )

        val b1 =
            gradCamB1
                ?: throw IllegalStateException(
                    "Grad-CAM b1 parameters are not loaded."
                )

        val w2 =
            gradCamW2
                ?: throw IllegalStateException(
                    "Grad-CAM W2 parameters are not loaded."
                )

        val featureMap =
            features[0]

        val channels = 960
        val height = 7
        val width = 7
        val spatialSize = height * width

        // ----------------------------------------------------
        // GLOBAL AVERAGE POOLING
        //
        // [960, 7, 7] -> [960]
        // ----------------------------------------------------

        val pooled =
            FloatArray(channels)

        for (c in 0 until channels) {

            var sum = 0f

            for (y in 0 until height) {
                for (x in 0 until width) {
                    sum +=
                        featureMap[c][y][x]
                }
            }

            pooled[c] =
                sum / spatialSize.toFloat()
        }

        // ----------------------------------------------------
        // FIRST CLASSIFIER LINEAR LAYER
        //
        // 960 -> 1280
        // ----------------------------------------------------

        val hiddenPreActivation =
            FloatArray(1280)

        for (k in 0 until 1280) {

            var value =
                b1[k]

            val rowOffset =
                k * channels

            for (c in 0 until channels) {
                value +=
                    w1[rowOffset + c] *
                            pooled[c]
            }

            hiddenPreActivation[k] =
                value
        }

        // ----------------------------------------------------
        // GRAD-CAM CHANNEL WEIGHTS
        // ----------------------------------------------------

        val alpha =
            FloatArray(channels)

        val targetRowOffset =
            targetIndex * 1280

        for (c in 0 until channels) {

            var gradientSum = 0f

            for (k in 0 until 1280) {

                val derivative =
                    hardSwishDerivative(
                        hiddenPreActivation[k]
                    )

                gradientSum +=
                    w2[targetRowOffset + k] *
                            derivative *
                            w1[(k * channels) + c]
            }

            alpha[c] =
                gradientSum /
                        spatialSize.toFloat()
        }

        // ----------------------------------------------------
        // WEIGHTED FEATURE MAP + ReLU
        // ----------------------------------------------------

        val heatmap =
            FloatArray(spatialSize)

        for (y in 0 until height) {

            for (x in 0 until width) {

                var value = 0f

                for (c in 0 until channels) {
                    value +=
                        alpha[c] *
                                featureMap[c][y][x]
                }

                val position =
                    (y * width) + x

                heatmap[position] =
                    if (value > 0f) {
                        value
                    } else {
                        0f
                    }
            }
        }

        // ----------------------------------------------------
        // NORMALIZE HEATMAP TO 0..1
        // ----------------------------------------------------

        val minValue =
            heatmap.minOrNull()
                ?: 0f

        val maxValue =
            heatmap.maxOrNull()
                ?: 0f

        if (maxValue > minValue) {

            val range =
                maxValue - minValue

            for (i in heatmap.indices) {
                heatmap[i] =
                    (heatmap[i] - minValue) /
                            range
            }

        } else {

            for (i in heatmap.indices) {
                heatmap[i] = 0f
            }
        }

        return OfflineGradCamResult(
            targetIndex = targetIndex,
            heatmap = heatmap,
            width = width,
            height = height
        )
    }
    // ========================================================
// CREATE VISUAL GRAD-CAM OVERLAY
// ========================================================

    private fun createGradCamOverlay(
        original: Bitmap,
        gradCam: OfflineGradCamResult
    ): Bitmap {

        // ----------------------------------------------------
        // CREATE 7 x 7 HEATMAP BITMAP
        // ----------------------------------------------------

        val heatmapBitmap =
            Bitmap.createBitmap(
                gradCam.width,
                gradCam.height,
                Bitmap.Config.ARGB_8888
            )

        for (y in 0 until gradCam.height) {

            for (x in 0 until gradCam.width) {

                val value =
                    gradCam.heatmap[
                        (y * gradCam.width) + x
                    ].coerceIn(0f, 1f)

                // Blue -> Green -> Yellow -> Red style heatmap.

                val red =
                    (255f * value)
                        .toInt()
                        .coerceIn(0, 255)

                val green =
                    (
                            255f *
                                    (1f - kotlin.math.abs(
                                        (2f * value) - 1f
                                    ))
                            )
                        .toInt()
                        .coerceIn(0, 255)

                val blue =
                    (255f * (1f - value))
                        .toInt()
                        .coerceIn(0, 255)

                heatmapBitmap.setPixel(
                    x,
                    y,
                    Color.rgb(
                        red,
                        green,
                        blue
                    )
                )
            }
        }

        // ----------------------------------------------------
        // SCALE 7 x 7 HEATMAP TO ORIGINAL IMAGE SIZE
        // ----------------------------------------------------

        val scaledHeatmap =
            Bitmap.createScaledBitmap(
                heatmapBitmap,
                original.width,
                original.height,
                true
            )

        // ----------------------------------------------------
        // COPY ORIGINAL IMAGE
        // ----------------------------------------------------

        val overlay =
            original.copy(
                Bitmap.Config.ARGB_8888,
                true
            )

        // ----------------------------------------------------
        // DRAW HEATMAP WITH TRANSPARENCY
        // ----------------------------------------------------

        val canvas =
            Canvas(overlay)

        val paint =
            Paint().apply {
                alpha = 110
                isAntiAlias = true
                isFilterBitmap = true
            }

        canvas.drawBitmap(
            scaledHeatmap,
            0f,
            0f,
            paint
        )

        // Temporary bitmaps no longer needed.

        heatmapBitmap.recycle()

        if (scaledHeatmap !== heatmapBitmap) {
            scaledHeatmap.recycle()
        }

        return overlay
    }
    // ========================================================
// GENERATE OFFLINE GRAD-CAM RESULT
// ========================================================

    private fun generateOfflineGradCam(
        bitmap: Bitmap,
        targetIndex: Int
    ): OfflineGradCamVisualResult {

        val session =
            stage3GradCamSession
                ?: throw IllegalStateException(
                    "Grad-CAM session is not initialized."
                )

        val input =
            preprocessBitmap(bitmap)

        val shape =
            longArrayOf(
                1,
                3,
                224,
                224
            )

        val tensor =
            OnnxTensor.createTensor(
                environment,
                FloatBuffer.wrap(input),
                shape
            )

        tensor.use {

            val inputName =
                session.inputNames
                    .iterator()
                    .next()

            val inputs =
                mapOf(
                    inputName to tensor
                )

            session.run(inputs).use { result ->

                @Suppress("UNCHECKED_CAST")
                val features =
                    result[1].value
                            as Array<Array<Array<FloatArray>>>

                val gradCam =
                    calculateAnalyticalGradCam(
                        features = features,
                        targetIndex = targetIndex
                    )

                val overlay =
                    createGradCamOverlay(
                        original = bitmap,
                        gradCam = gradCam
                    )

                return OfflineGradCamVisualResult(
                    gradCam = gradCam,
                    overlayBitmap = overlay
                )
            }
        }
    }

    // ========================================================
    // IMAGE PREPROCESSING
    //
    // Matches Python backend:
    //
    // Resize 224 x 224
    // RGB
    // float [0,1]
    // ImageNet normalization
    // NCHW layout
    // ========================================================

    private fun preprocessBitmap(
        original: Bitmap
    ): FloatArray {

        // Resize to model input dimensions.

        val bitmap =
            Bitmap.createScaledBitmap(
                original,
                224,
                224,
                true
            )


        val width =
            bitmap.width


        val height =
            bitmap.height


        val pixels =
            IntArray(
                width * height
            )


        bitmap.getPixels(
            pixels,
            0,
            width,
            0,
            0,
            width,
            height
        )


        // NCHW:
        //
        // R channel first
        // G channel second
        // B channel third

        val input =
            FloatArray(
                3 * 224 * 224
            )


        // ImageNet normalization values

        val mean =
            floatArrayOf(
                0.485f,
                0.456f,
                0.406f
            )


        val std =
            floatArrayOf(
                0.229f,
                0.224f,
                0.225f
            )


        val channelSize =
            224 * 224


        for (
        i in pixels.indices
        ) {

            val pixel =
                pixels[i]


            // ------------------------------------------------
            // RGB 0..255 -> 0..1
            // ------------------------------------------------

            val red =
                (
                        (pixel shr 16) and 0xFF
                        ) / 255f


            val green =
                (
                        (pixel shr 8) and 0xFF
                        ) / 255f


            val blue =
                (
                        pixel and 0xFF
                        ) / 255f


            // ------------------------------------------------
            // ImageNet normalization
            //
            // (value - mean) / std
            // ------------------------------------------------

            input[i] =
                (
                        red -
                                mean[0]
                        ) /
                        std[0]


            input[
                channelSize + i
            ] =
                (
                        green -
                                mean[1]
                        ) /
                        std[1]


            input[
                (2 * channelSize) + i
            ] =
                (
                        blue -
                                mean[2]
                        ) /
                        std[2]
        }


        // Only recycle if Android created a different bitmap.

        if (
            bitmap !== original
        ) {

            bitmap.recycle()
        }


        return input
    }


    // ========================================================
    // SOFTMAX
    // ========================================================

    private fun softmax(
        logits: FloatArray
    ): FloatArray {

        // Subtract maximum value for numerical stability.

        val maxLogit =
            logits.maxOrNull()
                ?: 0f


        val exponentials =
            DoubleArray(
                logits.size
            )


        var sum =
            0.0


        for (
        i in logits.indices
        ) {

            val value =
                exp(
                    (
                            logits[i] -
                                    maxLogit
                            ).toDouble()
                )


            exponentials[i] =
                value


            sum +=
                value
        }


        return FloatArray(
            logits.size
        ) { index ->

            (
                    exponentials[index] /
                            sum
                    ).toFloat()
        }
    }


    // ========================================================
    // INITIALIZATION SAFETY CHECK
    // ========================================================

    private fun ensureInitialized() {

        if (
            stage1Session == null ||
            stage2Session == null ||
            stage3Session == null
        ) {

            throw IllegalStateException(
                "OfflineInferenceEngine is not initialized. " +
                        "Call initialize() before predict()."
            )
        }
    }


    // ========================================================
    // RELEASE ONNX RESOURCES
    // ========================================================

    fun close() {

        stage1Session?.close()

        stage2Session?.close()

        stage3Session?.close()

        stage3GradCamSession?.close()


        stage1Session = null

        stage2Session = null

        stage3Session = null

        stage3GradCamSession = null

        gradCamW1 = null

        gradCamB1 = null

        gradCamW2 = null
    }
}