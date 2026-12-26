package com.sanjana.ondelaga

import android.graphics.Bitmap
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

data class OfflineSeverityResult(
    val affectedPercentage: Double,
    val severity: String,
    val severityAction: String,
    val severityMethod: String,
    val severityNote: String
)

object OfflineSeverityEstimator {

    // ============================================================
    // MAIN SEVERITY FUNCTION
    // ============================================================

    fun estimate(
        originalBitmap: Bitmap,
        condition: String
    ): OfflineSeverityResult {

        // --------------------------------------------------------
        // NORMAL LEAF
        // Same behaviour as Python severity.py
        // --------------------------------------------------------

        if (condition == "Normal Leaf (NL)") {

            return OfflineSeverityResult(
                affectedPercentage = 0.0,
                severity = "Normal",
                severityAction =
                    "No target abnormality was detected by the condition model.",
                severityMethod =
                    "Condition-aware visual pixel analysis",
                severityNote =
                    "Severity is a project-level visual estimate and not " +
                            "a laboratory measurement."
            )
        }


        // --------------------------------------------------------
        // RESIZE IMAGE
        // Maximum side = 384 pixels
        // --------------------------------------------------------

        val bitmap =
            resizeForSeverity(
                originalBitmap
            )

        val width =
            bitmap.width

        val height =
            bitmap.height

        val totalPixels =
            width * height


        // --------------------------------------------------------
        // READ PIXELS
        // --------------------------------------------------------

        val pixels =
            IntArray(
                totalPixels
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


        // ========================================================
        // PASS 1
        //
        // Build the PRIMARY leaf mask and determine its coverage.
        //
        // Python:
        //
        // coloured_leaf =
        //     (s > 0.10) & (v > 0.08)
        //
        // vegetation_like =
        //     (greenness > -45) & (v > 0.10)
        //
        // mask = coloured_leaf & vegetation_like
        // ========================================================

        var primaryLeafPixels =
            0

        for (pixel in pixels) {

            val rgb =
                getRgb(
                    pixel
                )

            val r =
                rgb[0]

            val g =
                rgb[1]

            val b =
                rgb[2]


            val hsv =
                rgbToHsv(
                    r,
                    g,
                    b
                )

            val s =
                hsv[1]

            val v =
                hsv[2]


            val greenness =
                g -
                        (
                                (r + b) /
                                        2.0
                                )


            val colouredLeaf =
                s > 0.10 &&
                        v > 0.08


            val vegetationLike =
                greenness > -45.0 &&
                        v > 0.10


            val primaryLeafMask =
                colouredLeaf &&
                        vegetationLike


            if (primaryLeafMask) {

                primaryLeafPixels++
            }
        }


        // --------------------------------------------------------
        // Calculate PRIMARY mask coverage
        //
        // Python:
        // coverage = float(mask.mean())
        // --------------------------------------------------------

        val coverage =
            if (totalPixels == 0) {

                0.0

            } else {

                primaryLeafPixels.toDouble() /
                        totalPixels.toDouble()
            }


        // --------------------------------------------------------
        // Python fallback:
        //
        // if coverage < 0.08:
        //     mask = (s > 0.07) & (v > 0.08)
        // --------------------------------------------------------

        val useFallbackLeafMask =
            coverage < 0.08


        // ========================================================
        // PASS 2
        //
        // Build final leaf mask + condition abnormal mask.
        // ========================================================

        var leafPixels =
            0

        var affectedPixels =
            0


        for (pixel in pixels) {

            val rgb =
                getRgb(
                    pixel
                )

            val r =
                rgb[0]

            val g =
                rgb[1]

            val b =
                rgb[2]


            val hsv =
                rgbToHsv(
                    r,
                    g,
                    b
                )

            val h =
                hsv[0]

            val s =
                hsv[1]

            val v =
                hsv[2]


            // ----------------------------------------------------
            // FINAL LEAF MASK
            // ----------------------------------------------------

            val leafMask =
                if (useFallbackLeafMask) {

                    // Python fallback:
                    //
                    // (s > 0.07) & (v > 0.08)

                    s > 0.07 &&
                            v > 0.08

                } else {

                    val greenness =
                        g -
                                (
                                        (r + b) /
                                                2.0
                                        )


                    val colouredLeaf =
                        s > 0.10 &&
                                v > 0.08


                    val vegetationLike =
                        greenness > -45.0 &&
                                v > 0.10


                    colouredLeaf &&
                            vegetationLike
                }


            if (!leafMask) {

                continue
            }


            leafPixels++


            // ====================================================
            // CONDITION-AWARE ABNORMAL PIXEL RULES
            // ====================================================


            // ----------------------------------------------------
            // YELLOW
            // ----------------------------------------------------

            val yellow =
                h >= 30.0 &&
                        h <= 85.0 &&
                        s > 0.18 &&
                        v > 0.25


            // ----------------------------------------------------
            // PALE
            // ----------------------------------------------------

            val pale =
                s < 0.38 &&
                        v > 0.48


            // ----------------------------------------------------
            // BROWN
            // ----------------------------------------------------

            val brown =
                (
                        (
                                h >= 5.0 &&
                                        h <= 35.0
                                ) ||
                                (
                                        r > g * 1.10 &&
                                                g > b * 1.05
                                        )
                        ) &&
                        s > 0.18 &&
                        v > 0.12


            // ----------------------------------------------------
            // REDDISH
            // ----------------------------------------------------

            val reddish =
                (
                        h <= 20.0 ||
                                h >= 335.0
                        ) &&
                        s > 0.25 &&
                        v > 0.15


            // ----------------------------------------------------
            // PURPLE
            // ----------------------------------------------------

            val purple =
                h >= 275.0 &&
                        h <= 335.0 &&
                        s > 0.18


            // ----------------------------------------------------
            // VERY DARK
            // ----------------------------------------------------

            val veryDark =
                v < 0.22


            // ----------------------------------------------------
            // DULL GREEN
            // ----------------------------------------------------

            val dullGreen =
                h >= 70.0 &&
                        h <= 165.0 &&
                        s < 0.45 &&
                        v < 0.62


            // ====================================================
            // CONDITION-SPECIFIC ABNORMAL MASK
            //
            // Same mapping as severity.py
            // ====================================================

            val abnormal =
                when (condition) {

                    "Normal Leaf (NL)" -> {

                        false
                    }


                    "Nitrogen Deficiency (ND)" -> {

                        yellow ||
                                pale
                    }


                    "Phosphorus deficiency (PHD)" -> {

                        purple ||
                                veryDark ||
                                dullGreen
                    }


                    "Potassium Deficiency (PD)" -> {

                        yellow ||
                                brown
                    }


                    "Red mite disease (RM)" -> {

                        reddish ||
                                brown ||
                                pale
                    }


                    "Water Deficiency (WD)" -> {

                        brown ||
                                veryDark
                    }


                    "Low light intensity (LI)" -> {

                        pale ||
                                dullGreen ||
                                yellow
                    }


                    "Worm Creep Decease (WCD)" -> {

                        brown ||
                                veryDark ||
                                reddish
                    }


                    // Python fallback for any future class:
                    //
                    // yellow | brown | reddish |
                    // purple | pale

                    else -> {

                        yellow ||
                                brown ||
                                reddish ||
                                purple ||
                                pale
                    }
                }


            // Python:
            //
            // affected_mask =
            //     leaf_mask & abnormal_mask

            if (abnormal) {

                affectedPixels++
            }
        }


        // ========================================================
        // AFFECTED PERCENTAGE
        // ========================================================

        var percentage =
            if (leafPixels == 0) {

                0.0

            } else {

                (
                        affectedPixels.toDouble() /
                                leafPixels.toDouble()
                        ) * 100.0
            }


        // Python:
        // np.clip(percentage, 0.0, 100.0)

        percentage =
            percentage.coerceIn(
                0.0,
                100.0
            )


        // Python:
        // round(percentage, 2)

        percentage =
            roundToTwoDecimals(
                percentage
            )


        // ========================================================
        // SEVERITY LABEL
        //
        // <= 10  Mild
        // <= 30  Moderate
        // > 30   Severe
        // ========================================================

        val severity =
            severityLabel(
                percentage
            )


        // ========================================================
        // SEVERITY ACTION
        // ========================================================

        val severityAction =
            severityAction(
                severity
            )


        // ========================================================
        // CLEAN TEMPORARY BITMAP
        // ========================================================

        if (bitmap !== originalBitmap) {

            bitmap.recycle()
        }


        // ========================================================
        // FINAL RESULT
        // ========================================================

        return OfflineSeverityResult(

            affectedPercentage =
                percentage,

            severity =
                severity,

            severityAction =
                severityAction,

            severityMethod =
                "Condition-aware visual pixel analysis",

            severityNote =
                "This percentage is a visual estimate based on image colour " +
                        "and symptom coverage. The Mild/Moderate/Severe thresholds " +
                        "are project-defined and should be validated with " +
                        "expert-labelled severity data before clinical or " +
                        "agricultural decision use."
        )
    }


    // ============================================================
    // SEVERITY LABEL
    // ============================================================

    private fun severityLabel(
        percentage: Double
    ): String {

        return when {

            percentage <= 10.0 -> {

                "Mild"
            }


            percentage <= 30.0 -> {

                "Moderate"
            }


            else -> {

                "Severe"
            }
        }
    }


    // ============================================================
    // SEVERITY ACTION
    // ============================================================

    private fun severityAction(
        severity: String
    ): String {

        return when (severity) {

            "Mild" -> {

                "Early-stage visual symptoms detected. " +
                        "Apply the condition-specific basic care recommendation " +
                        "and monitor the plant."
            }


            "Moderate" -> {

                "A noticeable portion of the leaf appears affected. " +
                        "Follow the condition-specific management plan closely " +
                        "and re-scan the plant during follow-up."
            }


            else -> {

                "A large visible portion of the leaf appears affected. " +
                        "Follow the condition-specific management guidance and " +
                        "consider consultation with a qualified agricultural " +
                        "expert if symptoms continue or worsen."
            }
        }
    }


    // ============================================================
    // RESIZE IMAGE
    // ============================================================

    private fun resizeForSeverity(
        original: Bitmap
    ): Bitmap {

        val width =
            original.width

        val height =
            original.height


        val maxSide =
            max(
                width,
                height
            )


        if (maxSide <= 384) {

            return original
        }


        val scale =
            384.0 /
                    maxSide.toDouble()


        val newWidth =
            max(
                1,
                (width * scale).toInt()
            )


        val newHeight =
            max(
                1,
                (height * scale).toInt()
            )


        return Bitmap.createScaledBitmap(
            original,
            newWidth,
            newHeight,
            true
        )
    }


    // ============================================================
    // EXTRACT RGB
    // ============================================================

    private fun getRgb(
        pixel: Int
    ): DoubleArray {

        val r =
            (
                    (pixel shr 16) and
                            0xFF
                    ).toDouble()


        val g =
            (
                    (pixel shr 8) and
                            0xFF
                    ).toDouble()


        val b =
            (
                    pixel and
                            0xFF
                    ).toDouble()


        return doubleArrayOf(
            r,
            g,
            b
        )
    }


    // ============================================================
    // RGB → HSV
    //
    // H = 0..360
    // S = 0..1
    // V = 0..1
    // ============================================================

    private fun rgbToHsv(
        red: Double,
        green: Double,
        blue: Double
    ): DoubleArray {

        val r =
            red /
                    255.0

        val g =
            green /
                    255.0

        val b =
            blue /
                    255.0


        val maxValue =
            max(
                r,
                max(
                    g,
                    b
                )
            )


        val minValue =
            min(
                r,
                min(
                    g,
                    b
                )
            )


        val delta =
            maxValue -
                    minValue


        var hue =
            0.0


        if (delta > 1e-6) {

            hue =
                when {

                    maxValue == r -> {

                        60.0 *
                                (
                                        (
                                                (g - b) /
                                                        delta
                                                ) % 6.0
                                        )
                    }


                    maxValue == g -> {

                        60.0 *
                                (
                                        (
                                                (b - r) /
                                                        delta
                                                ) +
                                                2.0
                                        )
                    }


                    else -> {

                        60.0 *
                                (
                                        (
                                                (r - g) /
                                                        delta
                                                ) +
                                                4.0
                                        )
                    }
                }
        }


        if (hue < 0.0) {

            hue += 360.0
        }


        val saturation =
            if (maxValue > 1e-6) {

                delta /
                        maxValue

            } else {

                0.0
            }


        val value =
            maxValue


        return doubleArrayOf(
            hue,
            saturation,
            value
        )
    }


    // ============================================================
    // ROUND TO TWO DECIMAL PLACES
    // ============================================================

    private fun roundToTwoDecimals(
        value: Double
    ): Double {

        return round(
            value * 100.0
        ) / 100.0
    }
}