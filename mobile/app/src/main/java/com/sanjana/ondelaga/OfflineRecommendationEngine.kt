package com.sanjana.ondelaga

// ============================================================
// OFFLINE RECOMMENDATION DATA
// ============================================================

data class OfflineRecommendation(
    val displayName: String,
    val category: String,
    val diagnosis: String,
    val cause: String,
    val symptoms: String,
    val immediateAction: String,
    val organicManagement: String,
    val treatmentGuidance: String,
    val precaution: String,
    val suggestedNutrient: String,
    val suggestedFertilizer: String,
    val prevention: String,
    val basicCare: String,
    val followUp: String,
    val actionPlan: List<String>
)

data class OfflineLocalizedRecommendation(
    val displayName: String,
    val category: String,
    val severity: String,
    val affectedPercentage: Double,
    val cause: String,
    val symptoms: String,
    val immediateAction: String,
    val organicManagement: String,
    val treatmentGuidance: String,
    val prevention: String,
    val basicCare: String,
    val followUp: String,
    val actionPlan: List<String>
)

data class OfflineLocalizedOutput(
    val en: OfflineLocalizedRecommendation,
    val kn: OfflineLocalizedRecommendation
)

object OfflineRecommendationEngine {

    // ============================================================
    // ENGLISH RECOMMENDATIONS
    // ============================================================

    private val recommendations =
        mapOf(

            // ====================================================
            // 1. LOW LIGHT INTENSITY
            // ====================================================

            "Low light intensity (LI)" to
                    OfflineRecommendation(

                        displayName =
                            "Low Light Intensity",

                        category =
                            "Environmental Stress",

                        diagnosis =
                            "Low light intensity",

                        cause =
                            "The plant may be receiving insufficient useful light " +
                                    "for healthy growth, often because of prolonged shading " +
                                    "or an unsuitable growing location.",

                        symptoms =
                            "Leaves may appear pale or yellow and plant growth may " +
                                    "become weak when the plant receives insufficient light.",

                        immediateAction =
                            "Check whether the plant is heavily shaded. Gradually move " +
                                    "or manage the plant so it receives more suitable filtered " +
                                    "or indirect light without suddenly exposing stressed leaves " +
                                    "to extreme conditions.",

                        organicManagement =
                            "Improve the growing environment first. Keep the root zone " +
                                    "healthy using well-decomposed organic matter where suitable " +
                                    "and maintain balanced routine plant care.",

                        treatmentGuidance =
                            "No chemical treatment is required solely for low-light stress. " +
                                    "Do not apply extra fertilizer simply because the model detected " +
                                    "a low-light pattern.",

                        precaution =
                            "Avoid keeping the plant in excessively dark conditions and " +
                                    "avoid sudden extreme changes in light exposure.",

                        suggestedNutrient =
                            "No specific nutrient deficiency should be assumed from the image alone.",

                        suggestedFertilizer =
                            "No corrective fertilizer is recommended solely for low-light " +
                                    "symptoms. Maintain balanced nutrition according to locally " +
                                    "appropriate agricultural guidance.",

                        prevention =
                            "Maintain suitable light exposure, avoid prolonged deep shade, " +
                                    "and regularly observe new leaves for colour and growth changes.",

                        basicCare =
                            "Provide suitable indirect or filtered light, maintain appropriate " +
                                    "soil moisture, and avoid prolonged waterlogging.",

                        followUp =
                            "Monitor newly emerging leaves after improving light conditions " +
                                    "and re-scan the plant if symptoms persist.",

                        actionPlan =
                            listOf(
                                "Inspect the plant location for excessive shade.",
                                "Improve suitable light exposure gradually.",
                                "Maintain appropriate soil moisture and drainage.",
                                "Avoid unnecessary corrective fertilizer.",
                                "Monitor newly emerging leaves.",
                                "Re-scan the plant during follow-up."
                            )
                    ),


            // ====================================================
            // 2. NITROGEN DEFICIENCY
            // ====================================================

            "Nitrogen Deficiency (ND)" to
                    OfflineRecommendation(

                        displayName =
                            "Nitrogen Deficiency",

                        category =
                            "Nutrient Deficiency",

                        diagnosis =
                            "Nitrogen deficiency",

                        cause =
                            "Possible causes include inadequate available nitrogen, low soil " +
                                    "fertility, poor root activity, nutrient imbalance, or conditions " +
                                    "that reduce nutrient uptake.",

                        symptoms =
                            "Leaves may appear pale yellow. Yellowing may progress toward " +
                                    "the leaf tips and margins, especially in older leaves, and " +
                                    "growth may become weak.",

                        immediateAction =
                            "Check soil moisture, drainage, root-zone condition, and overall " +
                                    "plant nutrition. Where possible, confirm nutrient status before " +
                                    "making a corrective nutrient application.",

                        organicManagement =
                            "Support soil fertility with well-decomposed organic matter or " +
                                    "locally appropriate organic nutrient sources as part of balanced " +
                                    "nutrient management.",

                        treatmentGuidance =
                            "If nitrogen deficiency is confirmed, use an appropriate " +
                                    "nitrogen-containing nutrient source according to soil assessment, " +
                                    "product-label directions, and local agricultural recommendations. " +
                                    "Avoid excessive nitrogen application.",

                        precaution =
                            "Confirm nitrogen status when possible before applying additional " +
                                    "nitrogen. Excess nitrogen can produce weak, imbalanced growth.",

                        suggestedNutrient =
                            "Nitrogen (N)",

                        suggestedFertilizer =
                            "Use a suitable nitrogen-containing fertilizer or well-decomposed " +
                                    "organic manure according to soil-test recommendations and crop needs.",

                        prevention =
                            "Maintain balanced nutrition, suitable soil organic matter, healthy " +
                                    "roots, adequate moisture, and regular plant monitoring.",

                        basicCare =
                            "Maintain adequate soil moisture, support healthy root growth, and " +
                                    "monitor new leaf development after corrective management.",

                        followUp =
                            "Observe whether newer leaves develop healthier colour and growth, " +
                                    "then re-scan the plant to compare progress.",

                        actionPlan =
                            listOf(
                                "Inspect older and newer leaves for yellowing patterns.",
                                "Check soil moisture, drainage, and root-zone condition.",
                                "Confirm nutrient status where possible.",
                                "Apply only locally appropriate balanced nutrient management.",
                                "Monitor new leaf growth for improvement.",
                                "Re-scan the plant during follow-up."
                            )
                    ),


            // ====================================================
            // 3. NORMAL LEAF
            // ====================================================

            "Normal Leaf (NL)" to
                    OfflineRecommendation(

                        displayName =
                            "Normal Healthy Leaf",

                        category =
                            "Normal",

                        diagnosis =
                            "Normal healthy leaf",

                        cause =
                            "No target disease, nutrient-deficiency, or environmental-stress " +
                                    "pattern was detected among the classes recognized by the model.",

                        symptoms =
                            "The leaf appears consistent with the normal class, with healthy " +
                                    "green colour and no major target abnormality detected by the model.",

                        immediateAction =
                            "No corrective treatment is indicated by this scan. Continue normal " +
                                    "plant care and routine observation.",

                        organicManagement =
                            "Maintain healthy soil organic matter and routine balanced care " +
                                    "appropriate for the growing system.",

                        treatmentGuidance =
                            "No disease or deficiency treatment is recommended from this image.",

                        precaution =
                            "Do not apply corrective fertilizer or pest treatment simply because " +
                                    "the plant was scanned.",

                        suggestedNutrient =
                            "No specific corrective nutrient indicated.",

                        suggestedFertilizer =
                            "No corrective fertilizer is recommended from the image. Maintain " +
                                    "routine balanced nutrition according to locally appropriate guidance.",

                        prevention =
                            "Maintain suitable light, moisture, drainage, cleanliness, and balanced " +
                                    "nutrition. Inspect plants regularly for early changes.",

                        basicCare =
                            "Maintain suitable light, soil moisture, drainage, and regularly " +
                                    "monitor the plant for changes in colour, growth, pests, or disease.",

                        followUp =
                            "Continue routine monitoring and re-scan if visible symptoms appear.",

                        actionPlan =
                            listOf(
                                "Continue the current healthy care routine.",
                                "Maintain suitable moisture and drainage.",
                                "Maintain suitable light exposure.",
                                "Avoid unnecessary fertilizer or pest treatment.",
                                "Inspect the plant regularly.",
                                "Re-scan only if symptoms appear or for progress tracking."
                            )
                    ),


            // ====================================================
            // 4. PHOSPHORUS DEFICIENCY
            // ====================================================

            "Phosphorus deficiency (PHD)" to
                    OfflineRecommendation(

                        displayName =
                            "Phosphorus Deficiency",

                        category =
                            "Nutrient Deficiency",

                        diagnosis =
                            "Phosphorus deficiency",

                        cause =
                            "Possible causes include low available phosphorus, nutrient imbalance, " +
                                    "unfavourable root-zone conditions, or poor nutrient uptake.",

                        symptoms =
                            "Possible symptoms include reduced or stunted growth, dark-green or " +
                                    "purplish leaf coloration, and poor root development.",

                        immediateAction =
                            "Inspect overall plant growth and root-zone conditions. Where possible, " +
                                    "check soil nutrient status before making a corrective application.",

                        organicManagement =
                            "Maintain healthy soil organic matter using well-decomposed organic " +
                                    "materials where appropriate and support good root-zone conditions.",

                        treatmentGuidance =
                            "If phosphorus deficiency is confirmed, use an appropriate phosphorus " +
                                    "source according to soil assessment, product-label instructions, and " +
                                    "local agricultural recommendations. Avoid excessive phosphorus use.",

                        precaution =
                            "Confirm phosphorus status when possible before applying additional " +
                                    "phosphorus. Excessive phosphorus can contribute to nutrient imbalance.",

                        suggestedNutrient =
                            "Phosphorus (P)",

                        suggestedFertilizer =
                            "Use an appropriate phosphorus-containing fertilizer according to " +
                                    "soil-test recommendations. Well-decomposed organic manure can also " +
                                    "support balanced nutrient management.",

                        prevention =
                            "Maintain balanced nutrition, healthy roots, suitable soil moisture, " +
                                    "good drainage, and appropriate soil conditions.",

                        basicCare =
                            "Maintain suitable soil moisture and drainage, support healthy root " +
                                    "conditions, and monitor new growth after nutrient management.",

                        followUp =
                            "Monitor new growth and overall plant vigour, then re-scan to compare " +
                                    "the condition after the follow-up period.",

                        actionPlan =
                            listOf(
                                "Inspect growth and leaf colour changes.",
                                "Check soil moisture, drainage, and root-zone condition.",
                                "Confirm phosphorus status where possible.",
                                "Use only locally appropriate balanced nutrient correction.",
                                "Monitor new growth for improvement.",
                                "Re-scan the plant during follow-up."
                            )
                    ),


            // ====================================================
            // 5. POTASSIUM DEFICIENCY
            // ====================================================

            "Potassium Deficiency (PD)" to
                    OfflineRecommendation(

                        displayName =
                            "Potassium Deficiency",

                        category =
                            "Nutrient Deficiency",

                        diagnosis =
                            "Potassium deficiency",

                        cause =
                            "Possible causes include inadequate available potassium, nutrient " +
                                    "imbalance, unsuitable soil conditions, or reduced root uptake.",

                        symptoms =
                            "Older leaves may develop yellowing beginning around the leaf margins " +
                                    "and tips. Leaf edges may become dry in more severe cases.",

                        immediateAction =
                            "Inspect older leaves, check moisture and drainage, and review overall " +
                                    "nutrient management. Confirm nutrient status where possible.",

                        organicManagement =
                            "Maintain healthy soil organic matter and balanced nutrition using " +
                                    "locally appropriate organic nutrient sources where suitable.",

                        treatmentGuidance =
                            "If potassium deficiency is confirmed, use an appropriate potassium " +
                                    "source according to soil assessment, product-label instructions, and " +
                                    "local agricultural recommendations. Avoid unbalanced application.",

                        precaution =
                            "Confirm potassium status when possible before applying additional " +
                                    "potassium fertilizer. Avoid excessive or unbalanced fertilizer use.",

                        suggestedNutrient =
                            "Potassium (K)",

                        suggestedFertilizer =
                            "Use a suitable potassium-containing fertilizer according to soil-test " +
                                    "recommendations and crop nutrient requirements.",

                        prevention =
                            "Maintain balanced plant nutrition, consistent moisture, good drainage, " +
                                    "and a healthy root zone.",

                        basicCare =
                            "Maintain adequate soil moisture and drainage, avoid excessive " +
                                    "fertilization, and monitor older and newly developing leaves.",

                        followUp =
                            "Monitor whether new leaf growth remains healthy and re-scan the plant " +
                                    "to compare progress.",

                        actionPlan =
                            listOf(
                                "Inspect older leaves for marginal yellowing or drying.",
                                "Check soil moisture, drainage, and growing conditions.",
                                "Confirm potassium status where possible.",
                                "Use only locally appropriate balanced nutrient correction.",
                                "Monitor new leaf growth.",
                                "Re-scan the plant during follow-up."
                            )
                    ),


            // ====================================================
            // 6. RED MITE
            // ====================================================

            "Red mite disease (RM)" to
                    OfflineRecommendation(

                        displayName =
                            "Suspected Red Mite Damage",

                        category =
                            "Pest / Disease-like Damage",

                        diagnosis =
                            "Suspected red mite infestation or damage",

                        cause =
                            "The model detected a visual pattern consistent with the red-mite " +
                                    "damage class. Actual mite presence should be confirmed by inspecting " +
                                    "the plant, especially the underside of leaves.",

                        symptoms =
                            "Mite feeding may cause pale or yellow speckling on leaves. Severe " +
                                    "infestation may result in leaf drying and loss.",

                        immediateAction =
                            "Inspect both sides of affected leaves and nearby plants for mites, " +
                                    "fine webbing, or similar damage. Isolate heavily affected material " +
                                    "where practical and remove severely damaged leaves if appropriate.",

                        organicManagement =
                            "Use non-chemical integrated pest-management measures such as plant " +
                                    "inspection, sanitation, removal of heavily affected material, and " +
                                    "reducing plant stress. Seek locally approved biological or organic " +
                                    "management advice if mites are confirmed.",

                        treatmentGuidance =
                            "Do not apply a pesticide solely from the image prediction. If mites " +
                                    "are confirmed and treatment is needed, follow the product label and " +
                                    "local agricultural-extension guidance for an approved mite-management " +
                                    "product.",

                        precaution =
                            "Inspect neighbouring plants and avoid unnecessary pesticide use. " +
                                    "Confirm the pest before treatment.",

                        suggestedNutrient =
                            "No specific nutrient corrects mite infestation.",

                        suggestedFertilizer =
                            "Do not use fertilizer as a treatment for mites. Maintain balanced " +
                                    "plant nutrition according to locally appropriate guidance.",

                        prevention =
                            "Inspect plants regularly, maintain plant hygiene, reduce plant stress, " +
                                    "and monitor nearby plants for early signs of similar damage.",

                        basicCare =
                            "Maintain appropriate moisture and growing conditions, remove badly " +
                                    "damaged material where suitable, and use integrated pest-management " +
                                    "practices if infestation is confirmed.",

                        followUp =
                            "Re-check both sides of leaves and re-scan the plant after management " +
                                    "to determine whether visible damage is progressing.",

                        actionPlan =
                            listOf(
                                "Inspect both sides of affected leaves.",
                                "Check nearby plants for similar symptoms or webbing.",
                                "Remove heavily damaged material where appropriate.",
                                "Use non-chemical integrated pest-management measures first.",
                                "If treatment is necessary, follow locally approved expert guidance.",
                                "Re-scan and monitor the plant during follow-up."
                            )
                    ),


            // ====================================================
            // 7. WATER DEFICIENCY
            // ====================================================

            "Water Deficiency (WD)" to
                    OfflineRecommendation(

                        displayName =
                            "Water Deficiency / Water Stress",

                        category =
                            "Environmental Stress",

                        diagnosis =
                            "Water deficiency / water stress",

                        cause =
                            "Possible causes include insufficient irrigation, irregular watering, " +
                                    "rapid moisture loss, hot conditions, or a root zone that cannot supply " +
                                    "enough water to the plant.",

                        symptoms =
                            "Leaves may wilt, become dry, droop, or lose their normal healthy appearance.",

                        immediateAction =
                            "Check soil moisture and drainage. If the root zone is genuinely dry, " +
                                    "restore suitable moisture gradually rather than overwatering.",

                        organicManagement =
                            "Improve moisture retention using locally appropriate organic matter " +
                                    "or mulching practices where suitable, while maintaining good drainage.",

                        treatmentGuidance =
                            "No chemical treatment is required solely for water stress. Correct " +
                                    "the irrigation and growing conditions first.",

                        precaution =
                            "Check soil moisture before irrigation. Avoid both prolonged dryness " +
                                    "and excessive watering or waterlogging.",

                        suggestedNutrient =
                            "No specific fertilizer should be assumed to correct water stress.",

                        suggestedFertilizer =
                            "No corrective fertilizer is recommended solely for water stress. " +
                                    "Restore suitable moisture conditions first.",

                        prevention =
                            "Maintain a consistent watering routine, suitable drainage, appropriate " +
                                    "moisture retention, and closer monitoring during hot or dry periods.",

                        basicCare =
                            "Provide appropriate irrigation when the soil is dry, maintain good " +
                                    "drainage, and monitor the plant during hot or dry periods.",

                        followUp =
                            "Observe whether leaf posture and new growth improve after moisture " +
                                    "conditions are corrected, then re-scan the plant.",

                        actionPlan =
                            listOf(
                                "Check soil/root-zone moisture.",
                                "Check drainage and recent watering conditions.",
                                "Restore suitable moisture gradually if the root zone is dry.",
                                "Avoid overwatering or waterlogging.",
                                "Monitor leaf posture and new growth.",
                                "Re-scan the plant during follow-up."
                            )
                    ),


            // ====================================================
            // 8. WORM / CATERPILLAR
            // ====================================================

            "Worm Creep Decease (WCD)" to
                    OfflineRecommendation(

                        displayName =
                            "Suspected Worm / Caterpillar Damage",

                        category =
                            "Pest / Disease-like Damage",

                        diagnosis =
                            "Suspected worm or caterpillar feeding damage",

                        cause =
                            "The model detected a visual pattern consistent with the worm/caterpillar " +
                                    "damage class. Actual pest presence should be confirmed by inspecting " +
                                    "the plant for larvae, fresh feeding, or damaged leaf tissue.",

                        symptoms =
                            "Feeding may produce holes, missing leaf portions, irregular damaged " +
                                    "edges, or visible injury to young and mature leaves.",

                        immediateAction =
                            "Inspect affected and nearby leaves for larvae or fresh feeding damage. " +
                                    "Remove severely damaged material where appropriate and maintain field " +
                                    "or container hygiene.",

                        organicManagement =
                            "Use non-chemical integrated pest-management measures such as regular " +
                                    "inspection, manual removal where practical, sanitation, and removal " +
                                    "of heavily damaged material. Seek locally approved biological or " +
                                    "organic pest-management guidance when needed.",

                        treatmentGuidance =
                            "Do not apply a pesticide solely from the image prediction. If a pest " +
                                    "is confirmed and treatment is necessary, follow an approved product " +
                                    "label and local agricultural-extension guidance.",

                        precaution =
                            "Confirm the pest before treatment and inspect neighbouring plants for " +
                                    "similar feeding damage.",

                        suggestedNutrient =
                            "No specific nutrient or fertilizer treats caterpillar feeding damage.",

                        suggestedFertilizer =
                            "Do not use fertilizer as a pest treatment. Maintain balanced plant nutrition.",

                        prevention =
                            "Inspect plants regularly, maintain growing-area hygiene, remove badly " +
                                    "affected material when appropriate, and identify pest activity early.",

                        basicCare =
                            "Monitor the plant regularly for fresh feeding damage, maintain healthy " +
                                    "growing conditions, and use integrated pest-management practices if " +
                                    "the pest is confirmed.",

                        followUp =
                            "Check for new feeding damage and re-scan the plant after management " +
                                    "to compare the visible condition.",

                        actionPlan =
                            listOf(
                                "Inspect affected and nearby leaves for larvae or fresh feeding.",
                                "Remove badly damaged material where appropriate.",
                                "Maintain field/container hygiene.",
                                "Use non-chemical integrated pest-management measures first.",
                                "If treatment is necessary, follow locally approved expert guidance.",
                                "Re-scan and monitor the plant during follow-up."
                            )
                    )
        )


    // ============================================================
    // KANNADA RECOMMENDATIONS
    // ============================================================

    private val kannadaRecommendations =
        mapOf(

            "Low light intensity (LI)" to
                    OfflineLocalizedRecommendation(

                        displayName = "ಕಡಿಮೆ ಬೆಳಕಿನ ತೀವ್ರತೆ",

                        category = "ಪರಿಸರ ಒತ್ತಡ",

                        severity = "",

                        affectedPercentage = 0.0,

                        cause =
                            "ಸಸ್ಯಕ್ಕೆ ಸಾಕಷ್ಟು ಉಪಯುಕ್ತ ಬೆಳಕು ಸಿಗದಿರುವುದು, ಹೆಚ್ಚು ನೆರಳು ಅಥವಾ ಸೂಕ್ತವಲ್ಲದ ಬೆಳೆಯುವ ಸ್ಥಳ ಕಾರಣವಾಗಿರಬಹುದು.",

                        symptoms =
                            "ಎಲೆಗಳು ಮಸುಕಾದ ಹಸಿರು ಅಥವಾ ಹಳದಿ ಬಣ್ಣಕ್ಕೆ ತಿರುಗಬಹುದು ಮತ್ತು ಬೆಳವಣಿಗೆ ದುರ್ಬಲವಾಗಬಹುದು.",

                        immediateAction =
                            "ಸಸ್ಯವು ಹೆಚ್ಚು ನೆರಳಿನಲ್ಲಿ ಇದೆಯೇ ಎಂದು ಪರಿಶೀಲಿಸಿ. ಅತಿಯಾದ ಬಿಸಿಲಿಗೆ ತಕ್ಷಣ ಒಡ್ಡದೆ, ಕ್ರಮೇಣ ಸೂಕ್ತವಾದ ಪರೋಕ್ಷ ಅಥವಾ ಮೃದುವಾದ ಬೆಳಕಿಗೆ ಸ್ಥಳಾಂತರಿಸಿ.",

                        organicManagement =
                            "ಮೊದಲು ಬೆಳೆಯುವ ಪರಿಸರವನ್ನು ಸುಧಾರಿಸಿ. ಸೂಕ್ತವಾದಲ್ಲಿ ಚೆನ್ನಾಗಿ ಕುಟ್ಟಿದ ಸಾವಯವ ಪದಾರ್ಥ ಬಳಸಿ ಮಣ್ಣಿನ ಆರೋಗ್ಯ ಕಾಪಾಡಿ.",

                        treatmentGuidance =
                            "ಕಡಿಮೆ ಬೆಳಕಿನ ಸಮಸ್ಯೆಗೆ ಮಾತ್ರ ಯಾವುದೇ ರಾಸಾಯನಿಕ ಚಿಕಿತ್ಸೆ ಅಗತ್ಯವಿಲ್ಲ. ಹೆಚ್ಚುವರಿ ರಸಗೊಬ್ಬರವನ್ನು ಅಜಾಗರೂಕವಾಗಿ ಬಳಸಬೇಡಿ.",

                        prevention =
                            "ದೀರ್ಘಕಾಲ ಗಾಢ ನೆರಳು ತಪ್ಪಿಸಿ ಮತ್ತು ಹೊಸ ಎಲೆಗಳ ಬಣ್ಣ ಹಾಗೂ ಬೆಳವಣಿಗೆಯನ್ನು ನಿಯಮಿತವಾಗಿ ಗಮನಿಸಿ.",

                        basicCare =
                            "ಸೂಕ್ತ ಪರೋಕ್ಷ ಬೆಳಕು, ಸರಿಯಾದ ಮಣ್ಣಿನ ತೇವಾಂಶ ಮತ್ತು ಉತ್ತಮ ನೀರುಹೊರಹಾಕುವ ವ್ಯವಸ್ಥೆ ಕಾಪಾಡಿ.",

                        followUp =
                            "ಬೆಳಕಿನ ಪರಿಸ್ಥಿತಿ ಸುಧಾರಿಸಿದ ನಂತರ ಹೊಸ ಎಲೆಗಳನ್ನು ಗಮನಿಸಿ ಮತ್ತು ಲಕ್ಷಣಗಳು ಮುಂದುವರಿದರೆ ಮರು-ಸ್ಕ್ಯಾನ್ ಮಾಡಿ.",

                        actionPlan =
                            listOf(
                                "ಸಸ್ಯವು ಹೆಚ್ಚು ನೆರಳಿನಲ್ಲಿ ಇದೆಯೇ ಪರಿಶೀಲಿಸಿ.",
                                "ಸೂಕ್ತ ಬೆಳಕಿನ ಪ್ರಮಾಣವನ್ನು ಕ್ರಮೇಣ ಹೆಚ್ಚಿಸಿ.",
                                "ಮಣ್ಣಿನ ತೇವಾಂಶ ಮತ್ತು ನೀರುಹೊರಹಾಕುವಿಕೆಯನ್ನು ಕಾಪಾಡಿ.",
                                "ಅಗತ್ಯವಿಲ್ಲದ ರಸಗೊಬ್ಬರ ಬಳಕೆಯನ್ನು ತಪ್ಪಿಸಿ.",
                                "ಹೊಸ ಎಲೆಗಳ ಬೆಳವಣಿಗೆಯನ್ನು ಗಮನಿಸಿ.",
                                "ಮುಂದಿನ ಪರಿಶೀಲನೆಯಲ್ಲಿ ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ."
                            )
                    ),


            "Nitrogen Deficiency (ND)" to
                    OfflineLocalizedRecommendation(

                        displayName = "ನೈಟ್ರೋಜನ್ ಕೊರತೆ",

                        category = "ಪೋಷಕಾಂಶ ಕೊರತೆ",

                        severity = "",

                        affectedPercentage = 0.0,

                        cause =
                            "ಲಭ್ಯ ನೈಟ್ರೋಜನ್ ಕಡಿಮೆ ಇರುವುದು, ಮಣ್ಣಿನ ಫಲವತ್ತತೆ ಕಡಿಮೆ ಇರುವುದು, ಬೇರುಗಳ ದುರ್ಬಲ ಚಟುವಟಿಕೆ ಅಥವಾ ಪೋಷಕಾಂಶ ಅಸಮತೋಲನ ಕಾರಣವಾಗಬಹುದು.",

                        symptoms =
                            "ಹಳೆಯ ಎಲೆಗಳಲ್ಲಿ ಹಳದಿ ಬಣ್ಣ ಹೆಚ್ಚಾಗಬಹುದು ಮತ್ತು ಸಸ್ಯದ ಬೆಳವಣಿಗೆ ದುರ್ಬಲವಾಗಬಹುದು.",

                        immediateAction =
                            "ಮಣ್ಣಿನ ತೇವಾಂಶ, ನೀರುಹೊರಹಾಕುವಿಕೆ, ಬೇರು ಪ್ರದೇಶ ಮತ್ತು ಒಟ್ಟು ಪೋಷಕಾಂಶ ನಿರ್ವಹಣೆಯನ್ನು ಪರಿಶೀಲಿಸಿ. ಸಾಧ್ಯವಾದರೆ ಪೋಷಕಾಂಶ ಸ್ಥಿತಿ ದೃಢಪಡಿಸಿ.",

                        organicManagement =
                            "ಚೆನ್ನಾಗಿ ಕುಟ್ಟಿದ ಸಾವಯವ ಗೊಬ್ಬರ ಅಥವಾ ಸ್ಥಳೀಯವಾಗಿ ಸೂಕ್ತವಾದ ಸಾವಯವ ಪೋಷಕ ಮೂಲಗಳನ್ನು ಸಮತೋಲನದ ಪೋಷಕ ನಿರ್ವಹಣೆಯ ಭಾಗವಾಗಿ ಬಳಸಿ.",

                        treatmentGuidance =
                            "ನೈಟ್ರೋಜನ್ ಕೊರತೆ ದೃಢಪಟ್ಟರೆ, ಮಣ್ಣು ಪರೀಕ್ಷೆ, ಉತ್ಪನ್ನ ಲೇಬಲ್ ಮತ್ತು ಸ್ಥಳೀಯ ಕೃಷಿ ಮಾರ್ಗದರ್ಶನದ ಪ್ರಕಾರ ಸೂಕ್ತ ನೈಟ್ರೋಜನ್ ಮೂಲ ಬಳಸಿ. ಅತಿಯಾದ ಬಳಕೆಯನ್ನು ತಪ್ಪಿಸಿ.",

                        prevention =
                            "ಸಮತೋಲನದ ಪೋಷಕಾಂಶ, ಆರೋಗ್ಯಕರ ಬೇರು ಪ್ರದೇಶ, ಸಾಕಷ್ಟು ತೇವಾಂಶ ಮತ್ತು ನಿಯಮಿತ ಗಮನವನ್ನು ಕಾಪಾಡಿ.",

                        basicCare =
                            "ಸರಿಯಾದ ಮಣ್ಣಿನ ತೇವಾಂಶ ಕಾಪಾಡಿ ಮತ್ತು ಹೊಸ ಎಲೆಗಳ ಬೆಳವಣಿಗೆಯನ್ನು ಗಮನಿಸಿ.",

                        followUp =
                            "ಹೊಸ ಎಲೆಗಳ ಬಣ್ಣ ಮತ್ತು ಬೆಳವಣಿಗೆ ಸುಧಾರಿಸುತ್ತಿದೆಯೇ ನೋಡಿ ಮತ್ತು ನಂತರ ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ.",

                        actionPlan =
                            listOf(
                                "ಹಳೆಯ ಮತ್ತು ಹೊಸ ಎಲೆಗಳಲ್ಲಿ ಹಳದಿ ಬಣ್ಣದ ಮಾದರಿಯನ್ನು ಪರಿಶೀಲಿಸಿ.",
                                "ಮಣ್ಣಿನ ತೇವಾಂಶ, ನೀರುಹೊರಹಾಕುವಿಕೆ ಮತ್ತು ಬೇರು ಪ್ರದೇಶ ಪರಿಶೀಲಿಸಿ.",
                                "ಸಾಧ್ಯವಾದರೆ ಪೋಷಕಾಂಶ ಸ್ಥಿತಿ ದೃಢಪಡಿಸಿ.",
                                "ಸ್ಥಳೀಯವಾಗಿ ಸೂಕ್ತವಾದ ಸಮತೋಲನದ ಪೋಷಕ ನಿರ್ವಹಣೆ ಅನುಸರಿಸಿ.",
                                "ಹೊಸ ಎಲೆಗಳ ಬೆಳವಣಿಗೆಯನ್ನು ಗಮನಿಸಿ.",
                                "ಮುಂದಿನ ಪರಿಶೀಲನೆಯಲ್ಲಿ ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ."
                            )
                    ),


            "Normal Leaf (NL)" to
                    OfflineLocalizedRecommendation(

                        displayName = "ಸಾಮಾನ್ಯ ಆರೋಗ್ಯಕರ ಎಲೆ",

                        category = "ಸಾಮಾನ್ಯ",

                        severity = "",

                        affectedPercentage = 0.0,

                        cause =
                            "ಮಾದರಿ ಗುರುತಿಸುವ ಗುರಿ ರೋಗ, ಪೋಷಕಾಂಶ ಕೊರತೆ ಅಥವಾ ಪರಿಸರ ಒತ್ತಡದ ಲಕ್ಷಣಗಳು ಕಂಡುಬಂದಿಲ್ಲ.",

                        symptoms =
                            "ಎಲೆ ಸಾಮಾನ್ಯ ವರ್ಗಕ್ಕೆ ಹೊಂದಿಕೆಯಾಗುತ್ತದೆ ಮತ್ತು ಪ್ರಮುಖ ಗುರಿ ಅಸಾಮಾನ್ಯತೆ ಕಂಡುಬಂದಿಲ್ಲ.",

                        immediateAction =
                            "ಯಾವುದೇ ಸರಿಪಡಿಸುವ ಚಿಕಿತ್ಸೆ ಅಗತ್ಯವಿಲ್ಲ. ಸಾಮಾನ್ಯ ಆರೈಕೆಯನ್ನು ಮುಂದುವರಿಸಿ.",

                        organicManagement =
                            "ಮಣ್ಣಿನ ಸಾವಯವ ಪದಾರ್ಥ ಮತ್ತು ಸಮತೋಲನದ ಸಾಮಾನ್ಯ ಆರೈಕೆಯನ್ನು ಕಾಪಾಡಿ.",

                        treatmentGuidance =
                            "ಈ ಚಿತ್ರ ಆಧಾರದ ಮೇಲೆ ರೋಗ ಅಥವಾ ಪೋಷಕಾಂಶ ಕೊರತೆ ಚಿಕಿತ್ಸೆ ಅಗತ್ಯವಿಲ್ಲ.",

                        prevention =
                            "ಸೂಕ್ತ ಬೆಳಕು, ತೇವಾಂಶ, ನೀರುಹೊರಹಾಕುವಿಕೆ, ಸ್ವಚ್ಛತೆ ಮತ್ತು ಸಮತೋಲನದ ಪೋಷಕಾಂಶ ನಿರ್ವಹಣೆ ಕಾಪಾಡಿ.",

                        basicCare =
                            "ಸೂಕ್ತ ಬೆಳಕು, ಮಣ್ಣಿನ ತೇವಾಂಶ ಮತ್ತು ನೀರುಹೊರಹಾಕುವಿಕೆಯನ್ನು ಕಾಪಾಡಿ.",

                        followUp =
                            "ನಿಯಮಿತವಾಗಿ ಗಮನಿಸಿ; ಹೊಸ ಲಕ್ಷಣಗಳು ಕಂಡುಬಂದರೆ ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ.",

                        actionPlan =
                            listOf(
                                "ಪ್ರಸ್ತುತ ಆರೋಗ್ಯಕರ ಆರೈಕೆಯನ್ನು ಮುಂದುವರಿಸಿ.",
                                "ಸರಿಯಾದ ತೇವಾಂಶ ಮತ್ತು ನೀರುಹೊರಹಾಕುವಿಕೆ ಕಾಪಾಡಿ.",
                                "ಸೂಕ್ತ ಬೆಳಕು ಒದಗಿಸಿ.",
                                "ಅಗತ್ಯವಿಲ್ಲದ ರಸಗೊಬ್ಬರ ಅಥವಾ ಕೀಟನಾಶಕ ಬಳಕೆಯನ್ನು ತಪ್ಪಿಸಿ.",
                                "ಸಸ್ಯವನ್ನು ನಿಯಮಿತವಾಗಿ ಪರಿಶೀಲಿಸಿ.",
                                "ಲಕ್ಷಣಗಳು ಕಾಣಿಸಿಕೊಂಡರೆ ಅಥವಾ ಪ್ರಗತಿ ಹೋಲಿಸಲು ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ."
                            )
                    ),


            "Phosphorus deficiency (PHD)" to
                    OfflineLocalizedRecommendation(

                        displayName = "ಫಾಸ್ಫರಸ್ ಕೊರತೆ",

                        category = "ಪೋಷಕಾಂಶ ಕೊರತೆ",

                        severity = "",

                        affectedPercentage = 0.0,

                        cause =
                            "ಲಭ್ಯ ಫಾಸ್ಫರಸ್ ಕಡಿಮೆ ಇರುವುದು, ಪೋಷಕಾಂಶ ಅಸಮತೋಲನ, ಬೇರು ಪ್ರದೇಶದ ಸಮಸ್ಯೆಗಳು ಅಥವಾ ಪೋಷಕಾಂಶ ಶೋಷಣೆ ಕಡಿಮೆ ಇರುವುದು ಕಾರಣವಾಗಬಹುದು.",

                        symptoms =
                            "ಬೆಳವಣಿಗೆ ಕುಂಠಿತವಾಗುವುದು, ಗಾಢ ಹಸಿರು ಅಥವಾ ನೇರಳೆ ಛಾಯೆ ಮತ್ತು ಬೇರು ಬೆಳವಣಿಗೆ ದುರ್ಬಲವಾಗುವುದು ಕಂಡುಬರಬಹುದು.",

                        immediateAction =
                            "ಒಟ್ಟು ಬೆಳವಣಿಗೆ ಮತ್ತು ಬೇರು ಪ್ರದೇಶ ಪರಿಶೀಲಿಸಿ. ಸಾಧ್ಯವಾದರೆ ಮಣ್ಣಿನ ಪೋಷಕಾಂಶ ಸ್ಥಿತಿ ಪರೀಕ್ಷಿಸಿ.",

                        organicManagement =
                            "ಚೆನ್ನಾಗಿ ಕುಟ್ಟಿದ ಸಾವಯವ ಪದಾರ್ಥ ಬಳಸಿ ಮಣ್ಣಿನ ಆರೋಗ್ಯ ಮತ್ತು ಬೇರು ಪರಿಸ್ಥಿತಿಯನ್ನು ಉತ್ತಮವಾಗಿಡಿ.",

                        treatmentGuidance =
                            "ಫಾಸ್ಫರಸ್ ಕೊರತೆ ದೃಢಪಟ್ಟರೆ, ಮಣ್ಣು ಪರೀಕ್ಷೆ, ಉತ್ಪನ್ನ ಲೇಬಲ್ ಮತ್ತು ಸ್ಥಳೀಯ ಕೃಷಿ ಮಾರ್ಗದರ್ಶನದ ಪ್ರಕಾರ ಸೂಕ್ತ ಫಾಸ್ಫರಸ್ ಮೂಲ ಬಳಸಿ. ಅತಿಯಾದ ಬಳಕೆ ತಪ್ಪಿಸಿ.",

                        prevention =
                            "ಸಮತೋಲನದ ಪೋಷಕಾಂಶ, ಆರೋಗ್ಯಕರ ಬೇರು, ಸರಿಯಾದ ಮಣ್ಣಿನ ತೇವಾಂಶ ಮತ್ತು ನೀರುಹೊರಹಾಕುವಿಕೆ ಕಾಪಾಡಿ.",

                        basicCare =
                            "ಸೂಕ್ತ ತೇವಾಂಶ ಮತ್ತು ನೀರುಹೊರಹಾಕುವಿಕೆ ಕಾಪಾಡಿ ಮತ್ತು ಹೊಸ ಬೆಳವಣಿಗೆಯನ್ನು ಗಮನಿಸಿ.",

                        followUp =
                            "ಹೊಸ ಬೆಳವಣಿಗೆ ಮತ್ತು ಸಸ್ಯದ ಒಟ್ಟು ಚೈತನ್ಯವನ್ನು ಗಮನಿಸಿ, ನಂತರ ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ.",

                        actionPlan =
                            listOf(
                                "ಬೆಳವಣಿಗೆ ಮತ್ತು ಎಲೆ ಬಣ್ಣದ ಬದಲಾವಣೆ ಪರಿಶೀಲಿಸಿ.",
                                "ಮಣ್ಣಿನ ತೇವಾಂಶ, ನೀರುಹೊರಹಾಕುವಿಕೆ ಮತ್ತು ಬೇರು ಪ್ರದೇಶ ಪರಿಶೀಲಿಸಿ.",
                                "ಸಾಧ್ಯವಾದರೆ ಫಾಸ್ಫರಸ್ ಸ್ಥಿತಿ ದೃಢಪಡಿಸಿ.",
                                "ಸ್ಥಳೀಯವಾಗಿ ಸೂಕ್ತವಾದ ಸಮತೋಲನದ ಪೋಷಕ ಸರಿಪಡಿಸುವಿಕೆ ಅನುಸರಿಸಿ.",
                                "ಹೊಸ ಬೆಳವಣಿಗೆಯನ್ನು ಗಮನಿಸಿ.",
                                "ಮುಂದಿನ ಪರಿಶೀಲನೆಯಲ್ಲಿ ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ."
                            )
                    ),


            "Potassium Deficiency (PD)" to
                    OfflineLocalizedRecommendation(

                        displayName = "ಪೊಟ್ಯಾಸಿಯಂ ಕೊರತೆ",

                        category = "ಪೋಷಕಾಂಶ ಕೊರತೆ",

                        severity = "",

                        affectedPercentage = 0.0,

                        cause =
                            "ಲಭ್ಯ ಪೊಟ್ಯಾಸಿಯಂ ಕಡಿಮೆ ಇರುವುದು, ಪೋಷಕಾಂಶ ಅಸಮತೋಲನ, ಸೂಕ್ತವಲ್ಲದ ಮಣ್ಣಿನ ಪರಿಸ್ಥಿತಿ ಅಥವಾ ಬೇರುಗಳಿಂದ ಶೋಷಣೆ ಕಡಿಮೆ ಇರುವುದು ಕಾರಣವಾಗಬಹುದು.",

                        symptoms =
                            "ಹಳೆಯ ಎಲೆಗಳ ಅಂಚು ಮತ್ತು ತುದಿಗಳಲ್ಲಿ ಹಳದಿ ಬಣ್ಣ ಕಾಣಿಸಬಹುದು; ತೀವ್ರವಾಗಿದರೆ ಅಂಚುಗಳು ಒಣಗಬಹುದು.",

                        immediateAction =
                            "ಹಳೆಯ ಎಲೆಗಳನ್ನು ಪರಿಶೀಲಿಸಿ, ಮಣ್ಣಿನ ತೇವಾಂಶ ಮತ್ತು ನೀರುಹೊರಹಾಕುವಿಕೆ ಪರಿಶೀಲಿಸಿ, ಒಟ್ಟು ಪೋಷಕ ನಿರ್ವಹಣೆ ಮರುಪರಿಶೀಲಿಸಿ.",

                        organicManagement =
                            "ಸೂಕ್ತ ಸಾವಯವ ಪದಾರ್ಥ ಮತ್ತು ಸ್ಥಳೀಯವಾಗಿ ಸೂಕ್ತವಾದ ಸಾವಯವ ಪೋಷಕ ಮೂಲಗಳನ್ನು ಸಮತೋಲನದ ಪೋಷಕ ನಿರ್ವಹಣೆಯ ಭಾಗವಾಗಿ ಬಳಸಿ.",

                        treatmentGuidance =
                            "ಪೊಟ್ಯಾಸಿಯಂ ಕೊರತೆ ದೃಢಪಟ್ಟರೆ, ಮಣ್ಣು ಪರೀಕ್ಷೆ, ಉತ್ಪನ್ನ ಲೇಬಲ್ ಮತ್ತು ಸ್ಥಳೀಯ ಕೃಷಿ ಮಾರ್ಗದರ್ಶನದ ಪ್ರಕಾರ ಸೂಕ್ತ ಪೊಟ್ಯಾಸಿಯಂ ಮೂಲ ಬಳಸಿ. ಅತಿಯಾದ ಬಳಕೆ ತಪ್ಪಿಸಿ.",

                        prevention =
                            "ಸಮತೋಲನದ ಪೋಷಕಾಂಶ, ನಿರಂತರ ತೇವಾಂಶ, ಉತ್ತಮ ನೀರುಹೊರಹಾಕುವಿಕೆ ಮತ್ತು ಆರೋಗ್ಯಕರ ಬೇರು ಪ್ರದೇಶ ಕಾಪಾಡಿ.",

                        basicCare =
                            "ಸರಿಯಾದ ಮಣ್ಣಿನ ತೇವಾಂಶ ಕಾಪಾಡಿ, ಅತಿಯಾದ ರಸಗೊಬ್ಬರ ಬಳಕೆ ತಪ್ಪಿಸಿ ಮತ್ತು ಹೊಸ ಎಲೆಗಳನ್ನು ಗಮನಿಸಿ.",

                        followUp =
                            "ಹೊಸ ಎಲೆಗಳ ಬೆಳವಣಿಗೆ ಆರೋಗ್ಯಕರವಾಗಿದೆಯೇ ಗಮನಿಸಿ ಮತ್ತು ನಂತರ ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ.",

                        actionPlan =
                            listOf(
                                "ಹಳೆಯ ಎಲೆಗಳ ಅಂಚಿನ ಹಳದಿ ಅಥವಾ ಒಣ ಭಾಗಗಳನ್ನು ಪರಿಶೀಲಿಸಿ.",
                                "ಮಣ್ಣಿನ ತೇವಾಂಶ ಮತ್ತು ನೀರುಹೊರಹಾಕುವಿಕೆ ಪರಿಶೀಲಿಸಿ.",
                                "ಸಾಧ್ಯವಾದರೆ ಪೊಟ್ಯಾಸಿಯಂ ಸ್ಥಿತಿ ದೃಢಪಡಿಸಿ.",
                                "ಸ್ಥಳೀಯವಾಗಿ ಸೂಕ್ತವಾದ ಸಮತೋಲನದ ಪೋಷಕ ಸರಿಪಡಿಸುವಿಕೆ ಅನುಸರಿಸಿ.",
                                "ಹೊಸ ಎಲೆಗಳ ಬೆಳವಣಿಗೆಯನ್ನು ಗಮನಿಸಿ.",
                                "ಮುಂದಿನ ಪರಿಶೀಲನೆಯಲ್ಲಿ ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ."
                            )
                    ),


            "Red mite disease (RM)" to
                    OfflineLocalizedRecommendation(

                        displayName = "ಶಂಕಿತ ಕೆಂಪು ಮೈಟ್ ಹಾನಿ",

                        category = "ಕೀಟ / ರೋಗಸಮಾನ ಹಾನಿ",

                        severity = "",

                        affectedPercentage = 0.0,

                        cause =
                            "ಮಾದರಿ ಕೆಂಪು ಮೈಟ್ ಹಾನಿ ವರ್ಗಕ್ಕೆ ಹೊಂದುವ ದೃಶ್ಯ ಮಾದರಿಯನ್ನು ಗುರುತಿಸಿದೆ. ನಿಜವಾದ ಮೈಟ್ ಹಾಜರಾತಿಯನ್ನು ಎಲೆಯ ಎರಡೂ ಬದಿಗಳನ್ನು ಪರಿಶೀಲಿಸಿ ದೃಢಪಡಿಸಬೇಕು.",

                        symptoms =
                            "ಎಲೆಗಳಲ್ಲಿ ಸಣ್ಣ ಹಳದಿ ಅಥವಾ ಮಸುಕಾದ ಚುಕ್ಕೆಗಳು ಕಾಣಿಸಬಹುದು; ತೀವ್ರ ಹಾನಿಯಲ್ಲಿ ಎಲೆಗಳು ಒಣಗಬಹುದು.",

                        immediateAction =
                            "ಎಲೆಯ ಮೇಲ್ಭಾಗ ಮತ್ತು ಕೆಳಭಾಗ ಹಾಗೂ ಹತ್ತಿರದ ಸಸ್ಯಗಳಲ್ಲಿ ಮೈಟ್, ಸೂಕ್ಷ್ಮ ಜಾಲ ಅಥವಾ ಹಾನಿ ಪರಿಶೀಲಿಸಿ.",

                        organicManagement =
                            "ನಿಯಮಿತ ಪರಿಶೀಲನೆ, ಸ್ವಚ್ಛತೆ, ಹೆಚ್ಚು ಹಾನಿಗೊಳಗಾದ ಭಾಗಗಳ ತೆಗೆದುಹಾಕುವಿಕೆ ಮತ್ತು ಸಸ್ಯ ಒತ್ತಡ ಕಡಿಮೆ ಮಾಡುವ ಸಮಗ್ರ ಕೀಟ ನಿರ್ವಹಣೆ ಅನುಸರಿಸಿ.",

                        treatmentGuidance =
                            "ಚಿತ್ರದ ಊಹೆ ಆಧರಿಸಿ ಮಾತ್ರ ಕೀಟನಾಶಕ ಬಳಸದಿರಿ. ಮೈಟ್ ದೃಢಪಟ್ಟರೆ, ಸ್ಥಳೀಯ ಕೃಷಿ ತಜ್ಞರ ಮಾರ್ಗದರ್ಶನ ಮತ್ತು ಉತ್ಪನ್ನ ಲೇಬಲ್ ಪ್ರಕಾರ ಅನುಮೋದಿತ ಚಿಕಿತ್ಸೆ ಬಳಸಿ.",

                        prevention =
                            "ಸಸ್ಯಗಳನ್ನು ನಿಯಮಿತವಾಗಿ ಪರಿಶೀಲಿಸಿ, ಸ್ವಚ್ಛತೆ ಕಾಪಾಡಿ ಮತ್ತು ಹತ್ತಿರದ ಸಸ್ಯಗಳಲ್ಲಿ ಆರಂಭಿಕ ಲಕ್ಷಣಗಳನ್ನು ಗಮನಿಸಿ.",

                        basicCare =
                            "ಸರಿಯಾದ ತೇವಾಂಶ ಮತ್ತು ಬೆಳೆಯುವ ಪರಿಸ್ಥಿತಿಯನ್ನು ಕಾಪಾಡಿ ಮತ್ತು ಕೀಟ ದೃಢಪಟ್ಟರೆ ಸಮಗ್ರ ಕೀಟ ನಿರ್ವಹಣೆ ಅನುಸರಿಸಿ.",

                        followUp =
                            "ಎಲೆಯ ಎರಡೂ ಬದಿಗಳನ್ನು ಮರುಪರಿಶೀಲಿಸಿ ಮತ್ತು ನಿರ್ವಹಣೆಯ ನಂತರ ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ.",

                        actionPlan =
                            listOf(
                                "ಎಲೆಯ ಎರಡೂ ಬದಿಗಳನ್ನು ಪರಿಶೀಲಿಸಿ.",
                                "ಹತ್ತಿರದ ಸಸ್ಯಗಳಲ್ಲಿ ಸಮಾನ ಲಕ್ಷಣ ಅಥವಾ ಜಾಲ ಪರಿಶೀಲಿಸಿ.",
                                "ತೀವ್ರವಾಗಿ ಹಾನಿಗೊಳಗಾದ ಭಾಗಗಳನ್ನು ಸೂಕ್ತವಾದಲ್ಲಿ ತೆಗೆದುಹಾಕಿ.",
                                "ಮೊದಲು ರಾಸಾಯನಿಕವಲ್ಲದ ಸಮಗ್ರ ಕೀಟ ನಿರ್ವಹಣೆ ಅನುಸರಿಸಿ.",
                                "ಚಿಕಿತ್ಸೆ ಅಗತ್ಯವಿದ್ದರೆ ಸ್ಥಳೀಯ ತಜ್ಞರ ಮಾರ್ಗದರ್ಶನ ಅನುಸರಿಸಿ.",
                                "ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ ಮತ್ತು ಮುಂದಿನ ಬೆಳವಣಿಗೆಯನ್ನು ಗಮನಿಸಿ."
                            )
                    ),


            "Water Deficiency (WD)" to
                    OfflineLocalizedRecommendation(

                        displayName = "ನೀರಿನ ಕೊರತೆ / ನೀರಿನ ಒತ್ತಡ",

                        category = "ಪರಿಸರ ಒತ್ತಡ",

                        severity = "",

                        affectedPercentage = 0.0,

                        cause =
                            "ಕಡಿಮೆ ನೀರಾವರಿ, ಅಸ್ಥಿರ ನೀರಾವರಿ, ವೇಗವಾದ ತೇವಾಂಶ ನಷ್ಟ, ಬಿಸಿ ಪರಿಸ್ಥಿತಿ ಅಥವಾ ಬೇರು ಪ್ರದೇಶದಿಂದ ಸಾಕಷ್ಟು ನೀರು ದೊರೆಯದಿರುವುದು ಕಾರಣವಾಗಬಹುದು.",

                        symptoms =
                            "ಎಲೆಗಳು ಬಾಡುವುದು, ಒಣಗುವುದು, ಕೆಳಕ್ಕೆ ವಾಲುವುದು ಅಥವಾ ಸಾಮಾನ್ಯ ಆರೋಗ್ಯಕರ ರೂಪ ಕಳೆದುಕೊಳ್ಳುವುದು ಕಂಡುಬರಬಹುದು.",

                        immediateAction =
                            "ಮಣ್ಣಿನ ತೇವಾಂಶ ಮತ್ತು ನೀರುಹೊರಹಾಕುವಿಕೆ ಪರಿಶೀಲಿಸಿ. ಬೇರು ಪ್ರದೇಶ ನಿಜವಾಗಿಯೂ ಒಣಗಿದ್ದರೆ ಕ್ರಮೇಣ ಸರಿಯಾದ ತೇವಾಂಶ ಮರುಸ್ಥಾಪಿಸಿ.",

                        organicManagement =
                            "ಸೂಕ್ತವಾದಲ್ಲಿ ಸಾವಯವ ಪದಾರ್ಥ ಅಥವಾ ಮಲ್ಚಿಂಗ್ ಬಳಸಿ ತೇವಾಂಶ ಉಳಿಕೆ ಸುಧಾರಿಸಿ, ಆದರೆ ಉತ್ತಮ ನೀರುಹೊರಹಾಕುವಿಕೆ ಕಾಪಾಡಿ.",

                        treatmentGuidance =
                            "ನೀರಿನ ಒತ್ತಡಕ್ಕೆ ಮಾತ್ರ ಯಾವುದೇ ರಾಸಾಯನಿಕ ಚಿಕಿತ್ಸೆ ಅಗತ್ಯವಿಲ್ಲ. ಮೊದಲು ನೀರಾವರಿ ಮತ್ತು ಬೆಳೆಯುವ ಪರಿಸ್ಥಿತಿಯನ್ನು ಸರಿಪಡಿಸಿ.",

                        prevention =
                            "ನಿರಂತರ ನೀರಾವರಿ ಕ್ರಮ, ಉತ್ತಮ ನೀರುಹೊರಹಾಕುವಿಕೆ ಮತ್ತು ಬಿಸಿ ಅಥವಾ ಒಣ ಅವಧಿಯಲ್ಲಿ ಹೆಚ್ಚುವರಿ ಗಮನ ಕಾಪಾಡಿ.",

                        basicCare =
                            "ಮಣ್ಣು ಒಣಗಿದ್ದಾಗ ಸೂಕ್ತ ನೀರಾವರಿ ನೀಡಿ, ನೀರು ನಿಂತುಕೊಳ್ಳದಂತೆ ನೋಡಿಕೊಳ್ಳಿ ಮತ್ತು ಬಿಸಿ ಅವಧಿಯಲ್ಲಿ ಸಸ್ಯವನ್ನು ಗಮನಿಸಿ.",

                        followUp =
                            "ತೇವಾಂಶ ಪರಿಸ್ಥಿತಿ ಸರಿಪಡಿಸಿದ ನಂತರ ಎಲೆಗಳ ಸ್ಥಿತಿ ಮತ್ತು ಹೊಸ ಬೆಳವಣಿಗೆ ಸುಧಾರಿಸುತ್ತಿದೆಯೇ ನೋಡಿ, ನಂತರ ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ.",

                        actionPlan =
                            listOf(
                                "ಮಣ್ಣಿನ ಅಥವಾ ಬೇರು ಪ್ರದೇಶದ ತೇವಾಂಶ ಪರಿಶೀಲಿಸಿ.",
                                "ನೀರುಹೊರಹಾಕುವಿಕೆ ಮತ್ತು ಇತ್ತೀಚಿನ ನೀರಾವರಿ ಪರಿಶೀಲಿಸಿ.",
                                "ಮಣ್ಣು ಒಣಗಿದ್ದರೆ ಕ್ರಮೇಣ ಸೂಕ್ತ ತೇವಾಂಶ ಮರುಸ್ಥಾಪಿಸಿ.",
                                "ಅತಿಯಾದ ನೀರಾವರಿ ಅಥವಾ ನೀರು ನಿಂತುಕೊಳ್ಳುವುದನ್ನು ತಪ್ಪಿಸಿ.",
                                "ಎಲೆಗಳ ಸ್ಥಿತಿ ಮತ್ತು ಹೊಸ ಬೆಳವಣಿಗೆಯನ್ನು ಗಮನಿಸಿ.",
                                "ಮುಂದಿನ ಪರಿಶೀಲನೆಯಲ್ಲಿ ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ."
                            )
                    ),


            "Worm Creep Decease (WCD)" to
                    OfflineLocalizedRecommendation(

                        displayName = "ಶಂಕಿತ ಹುಳು / ಇಳಿಹುಳು ಹಾನಿ",

                        category = "ಕೀಟ / ರೋಗಸಮಾನ ಹಾನಿ",

                        severity = "",

                        affectedPercentage = 0.0,

                        cause =
                            "ಮಾದರಿ ಹುಳು ಅಥವಾ ಇಳಿಹುಳು ತಿನ್ನುವ ಹಾನಿ ವರ್ಗಕ್ಕೆ ಹೊಂದುವ ದೃಶ್ಯ ಮಾದರಿಯನ್ನು ಗುರುತಿಸಿದೆ. ನಿಜವಾದ ಕೀಟ ಹಾಜರಾತಿಯನ್ನು ಸಸ್ಯ ಪರಿಶೀಲನೆ ಮೂಲಕ ದೃಢಪಡಿಸಬೇಕು.",

                        symptoms =
                            "ಎಲೆಗಳಲ್ಲಿ ರಂಧ್ರಗಳು, ಕತ್ತರಿಸಿದ ಭಾಗಗಳು, ಅಸಮ ಅಂಚುಗಳು ಅಥವಾ ತಿನ್ನುವ ಹಾನಿ ಕಾಣಿಸಬಹುದು.",

                        immediateAction =
                            "ಬಾಧಿತ ಮತ್ತು ಹತ್ತಿರದ ಎಲೆಗಳಲ್ಲಿ ಹುಳು, ಲಾರ್ವಾ ಅಥವಾ ಹೊಸ ತಿನ್ನುವ ಹಾನಿ ಪರಿಶೀಲಿಸಿ.",

                        organicManagement =
                            "ನಿಯಮಿತ ಪರಿಶೀಲನೆ, ಕೈಯಿಂದ ಕೀಟ ತೆಗೆದುಹಾಕುವಿಕೆ (ಸಾಧ್ಯವಾದರೆ), ಸ್ವಚ್ಛತೆ ಮತ್ತು ಹೆಚ್ಚು ಹಾನಿಯಾದ ಭಾಗಗಳ ತೆಗೆದುಹಾಕುವಿಕೆ ಮುಂತಾದ ಸಮಗ್ರ ಕೀಟ ನಿರ್ವಹಣೆ ಅನುಸರಿಸಿ.",

                        treatmentGuidance =
                            "ಚಿತ್ರದ ಊಹೆ ಆಧರಿಸಿ ಮಾತ್ರ ಕೀಟನಾಶಕ ಬಳಸದಿರಿ. ಕೀಟ ದೃಢಪಟ್ಟರೆ, ಉತ್ಪನ್ನ ಲೇಬಲ್ ಮತ್ತು ಸ್ಥಳೀಯ ಕೃಷಿ ತಜ್ಞರ ಮಾರ್ಗದರ್ಶನ ಅನುಸರಿಸಿ.",

                        prevention =
                            "ಸಸ್ಯಗಳನ್ನು ನಿಯಮಿತವಾಗಿ ಪರಿಶೀಲಿಸಿ, ಬೆಳೆಯುವ ಪ್ರದೇಶ ಸ್ವಚ್ಛವಾಗಿಡಿ ಮತ್ತು ಆರಂಭಿಕ ಹಾನಿಯನ್ನು ಬೇಗ ಗುರುತಿಸಿ.",

                        basicCare =
                            "ಹೊಸ ತಿನ್ನುವ ಹಾನಿ ಗಮನಿಸಿ, ಆರೋಗ್ಯಕರ ಬೆಳೆಯುವ ಪರಿಸ್ಥಿತಿ ಕಾಪಾಡಿ ಮತ್ತು ಕೀಟ ದೃಢಪಟ್ಟರೆ ಸಮಗ್ರ ಕೀಟ ನಿರ್ವಹಣೆ ಅನುಸರಿಸಿ.",

                        followUp =
                            "ಹೊಸ ಹಾನಿ ಇದೆಯೇ ಪರಿಶೀಲಿಸಿ ಮತ್ತು ನಿರ್ವಹಣೆಯ ನಂತರ ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ.",

                        actionPlan =
                            listOf(
                                "ಬಾಧಿತ ಮತ್ತು ಹತ್ತಿರದ ಎಲೆಗಳಲ್ಲಿ ಹುಳು ಅಥವಾ ಹೊಸ ಹಾನಿ ಪರಿಶೀಲಿಸಿ.",
                                "ತೀವ್ರವಾಗಿ ಹಾನಿಯಾದ ಭಾಗಗಳನ್ನು ಸೂಕ್ತವಾದಲ್ಲಿ ತೆಗೆದುಹಾಕಿ.",
                                "ಬೆಳೆಯುವ ಪ್ರದೇಶದ ಸ್ವಚ್ಛತೆ ಕಾಪಾಡಿ.",
                                "ಮೊದಲು ರಾಸಾಯನಿಕವಲ್ಲದ ಸಮಗ್ರ ಕೀಟ ನಿರ್ವಹಣೆ ಅನುಸರಿಸಿ.",
                                "ಚಿಕಿತ್ಸೆ ಅಗತ್ಯವಿದ್ದರೆ ಸ್ಥಳೀಯ ತಜ್ಞರ ಮಾರ್ಗದರ್ಶನ ಅನುಸರಿಸಿ.",
                                "ಮತ್ತೆ ಸ್ಕ್ಯಾನ್ ಮಾಡಿ ಮತ್ತು ಸಸ್ಯವನ್ನು ಗಮನಿಸಿ."
                            )
                    )
        )


    // ============================================================
    // GET ENGLISH RECOMMENDATION
    // ============================================================

    fun getRecommendation(
        condition: String
    ): OfflineRecommendation? {

        return recommendations[
            condition
        ]
    }


    // ============================================================
    // BUILD ENGLISH + KANNADA LOCALIZED OUTPUT
    // ============================================================

    fun buildLocalizedOutput(
        condition: String,
        severityResult: OfflineSeverityResult
    ): OfflineLocalizedOutput? {

        val recommendation =
            recommendations[
                condition
            ] ?: return null


        val kannadaBase =
            kannadaRecommendations[
                condition
            ] ?: return null


        val englishSeverity =
            when (severityResult.severity) {

                "Normal" -> "Normal"

                "Mild" -> "Mild"

                "Moderate" -> "Moderate"

                "Severe" -> "Severe"

                else ->
                    severityResult.severity
            }


        val kannadaSeverity =
            when (severityResult.severity) {

                "Normal" -> "ಸಾಮಾನ್ಯ"

                "Mild" -> "ಸ್ವಲ್ಪ"

                "Moderate" -> "ಮಧ್ಯಮ"

                "Severe" -> "ತೀವ್ರ"

                else ->
                    severityResult.severity
            }


        val english =
            OfflineLocalizedRecommendation(

                displayName =
                    recommendation.displayName,

                category =
                    recommendation.category,

                severity =
                    englishSeverity,

                affectedPercentage =
                    severityResult.affectedPercentage,

                cause =
                    recommendation.cause,

                symptoms =
                    recommendation.symptoms,

                immediateAction =
                    recommendation.immediateAction,

                organicManagement =
                    recommendation.organicManagement,

                treatmentGuidance =
                    recommendation.treatmentGuidance,

                prevention =
                    recommendation.prevention,

                basicCare =
                    recommendation.basicCare,

                followUp =
                    recommendation.followUp,

                actionPlan =
                    recommendation.actionPlan
            )


        val kannada =
            kannadaBase.copy(

                severity =
                    kannadaSeverity,

                affectedPercentage =
                    severityResult.affectedPercentage
            )


        return OfflineLocalizedOutput(
            en = english,
            kn = kannada
        )
    }
// ============================================================
// UI LABELS
// Keeps offline output compatible with the existing UI + TTS
// ============================================================

    fun getUiLabels(): UiLabelsPayload {

        val english =
            UiLabels(
                diagnosis = "Diagnosis",
                severity = "Severity",
                affected_area = "Affected Area",
                confidence = "Confidence",
                cause = "Cause",
                symptoms = "Symptoms",
                immediate_action = "Immediate Action",
                organic_management = "Organic Management",
                treatment_guidance = "Treatment Guidance",
                prevention = "Prevention",
                basic_care = "Basic Care",
                follow_up = "Follow-up",
                action_plan = "Recommended Action Plan",
                listen = "Listen",
                view_solution = "View Solution",
                save_result = "Save Result"
            )

        val kannada =
            UiLabels(
                diagnosis = "ರೋಗನಿರ್ಣಯ",
                severity = "ತೀವ್ರತೆ",
                affected_area = "ಬಾಧಿತ ಪ್ರದೇಶ",
                confidence = "ವಿಶ್ವಾಸ ಮಟ್ಟ",
                cause = "ಕಾರಣ",
                symptoms = "ಲಕ್ಷಣಗಳು",
                immediate_action = "ತಕ್ಷಣದ ಕ್ರಮ",
                organic_management = "ಸಾವಯವ ನಿರ್ವಹಣೆ",
                treatment_guidance = "ಚಿಕಿತ್ಸೆ / ನಿರ್ವಹಣಾ ಮಾರ್ಗದರ್ಶನ",
                prevention = "ತಡೆಗಟ್ಟುವಿಕೆ",
                basic_care = "ಮೂಲ ಆರೈಕೆ",
                follow_up = "ಮುಂದಿನ ಪರಿಶೀಲನೆ",
                action_plan = "ಶಿಫಾರಸು ಮಾಡಿದ ಕ್ರಮಗಳು",
                listen = "ಆಲಿಸಿ",
                view_solution = "ಪರಿಹಾರ ನೋಡಿ",
                save_result = "ಫಲಿತಾಂಶ ಉಳಿಸಿ"
            )

        return UiLabelsPayload(
            en = english,
            kn = kannada
        )
    }
}

