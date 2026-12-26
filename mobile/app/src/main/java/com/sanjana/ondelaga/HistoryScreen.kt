package com.sanjana.ondelaga

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sanjana.ondelaga.data.DiagnosisRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs


@Composable
fun HistoryScreen(
    history: List<DiagnosisRecord>,
    selectedLanguage: String,
    onBack: () -> Unit,
    onClearHistory: () -> Unit,
    onTrackProgress: (DiagnosisRecord) -> Unit
) {

    var showClearDialog by remember {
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
                    )
        ) {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                OutlinedButton(
                    onClick = onBack,
                    shape =
                        RoundedCornerShape(12.dp)
                ) {
                    Text("← ${if (selectedLanguage == "kn") "ಹಿಂದೆ" else "Back"}")
                }

                Spacer(
                    modifier =
                        Modifier.weight(1f)
                )
            }

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            Text(
                text =
                    if (selectedLanguage == "kn") {
                        "ರೋಗನಿರ್ಣಯ ಇತಿಹಾಸ"
                    } else {
                        "Diagnosis History"
                    },
                style =
                    MaterialTheme.typography.headlineMedium,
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
                        "ಉಳಿಸಿದ ಸ್ಕ್ಯಾನ್‌ಗಳನ್ನು ನೋಡಿ ಮತ್ತು ಕಾಲಕ್ರಮೇಣ ತೀವ್ರತೆಯ ಬದಲಾವಣೆಯನ್ನು ಹೋಲಿಸಿ."
                    } else {
                        "View saved scans and compare how the visible severity changes over time."
                    },
                style =
                    MaterialTheme.typography.bodyMedium
            )

            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )

            if (history.isNotEmpty()) {

                Button(
                    onClick = {
                        showClearDialog = true
                    },
                    modifier =
                        Modifier.fillMaxWidth(),
                    shape =
                        RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text =
                            if (selectedLanguage == "kn") {
                                "🗑 ಇತಿಹಾಸ ತೆರವುಗೊಳಿಸಿ"
                            } else {
                                "🗑 Clear History"
                            },
                        fontWeight =
                            FontWeight.SemiBold
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )
            } else {
                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )
            }

            if (history.isEmpty()) {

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
                            Modifier.padding(24.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "🕘",
                            style =
                                MaterialTheme.typography.headlineLarge
                        )

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )

                        Text(
                            text =
                                if (selectedLanguage == "kn") {
                                    "ಇನ್ನೂ ಯಾವುದೇ ಫಲಿತಾಂಶ ಉಳಿಸಿಲ್ಲ"
                                } else {
                                    "No saved results yet"
                                },
                            style =
                                MaterialTheme.typography.titleLarge,
                            fontWeight =
                                FontWeight.Bold,
                            textAlign =
                                TextAlign.Center
                        )

                        Spacer(
                            modifier =
                                Modifier.height(6.dp)
                        )

                        Text(
                            text =
                                if (selectedLanguage == "kn") {
                                    "ರೋಗನಿರ್ಣಯದ ನಂತರ “ಫಲಿತಾಂಶ ಉಳಿಸಿ” ಒತ್ತಿದಾಗ ಅದು ಇಲ್ಲಿ ಕಾಣಿಸುತ್ತದೆ."
                                } else {
                                    "After a diagnosis, tap “Save Result” and it will appear here."
                                },
                            textAlign =
                                TextAlign.Center
                        )
                    }
                }

            } else {

                ProgressOverview(
                    history =
                        history,
                    selectedLanguage =
                        selectedLanguage
                )

                Spacer(
                    modifier =
                        Modifier.height(18.dp)
                )

                Text(
                    text =
                        if (selectedLanguage == "kn") {
                            "ಉಳಿಸಿದ ಸ್ಕ್ಯಾನ್‌ಗಳು"
                        } else {
                            "Saved Scans"
                        },
                    style =
                        MaterialTheme.typography.titleLarge,
                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )

                history.forEach { record ->

                    HistoryCard(
                        record =
                            record,
                        selectedLanguage =
                            selectedLanguage,
                        onTrackProgress =
                            onTrackProgress
                    )

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(24.dp)
            )

            if (showClearDialog) {

                AlertDialog(
                    onDismissRequest = {
                        showClearDialog = false
                    },
                    title = {
                        Text(
                            text =
                                if (selectedLanguage == "kn") {
                                    "ಎಲ್ಲಾ ಇತಿಹಾಸ ತೆರವುಗೊಳಿಸಬೇಕೇ?"
                                } else {
                                    "Clear all history?"
                                },
                            fontWeight =
                                FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            text =
                                if (selectedLanguage == "kn") {
                                    "ಈ ಸಾಧನದಲ್ಲಿ ಉಳಿಸಿರುವ ಎಲ್ಲಾ ರೋಗನಿರ್ಣಯ ದಾಖಲೆಗಳು ಶಾಶ್ವತವಾಗಿ ಅಳಿಸಲಾಗುತ್ತದೆ."
                                } else {
                                    "All saved diagnosis records on this device will be permanently removed."
                                }
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showClearDialog = false
                                onClearHistory()
                            }
                        ) {
                            Text(
                                text =
                                    if (selectedLanguage == "kn") {
                                        "ಎಲ್ಲವನ್ನೂ ತೆರವುಗೊಳಿಸಿ"
                                    } else {
                                        "Clear All"
                                    }
                            )
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = {
                                showClearDialog = false
                            }
                        ) {
                            Text(
                                text =
                                    if (selectedLanguage == "kn") {
                                        "ರದ್ದುಮಾಡಿ"
                                    } else {
                                        "Cancel"
                                    }
                            )
                        }
                    }
                )
            }
        }
    }
}


@Composable
private fun ProgressOverview(
    history: List<DiagnosisRecord>,
    selectedLanguage: String
) {

    if (history.size < 2) {
        return
    }

    val latest =
        history.firstOrNull { record ->
            record.trackingId.isNotBlank() &&
                    history.count {
                        it.trackingId == record.trackingId
                    } >= 2
        }
            ?: return

    val previous =
        history
            .dropWhile {
                it.id != latest.id
            }
            .drop(1)
            .firstOrNull {
                it.trackingId == latest.trackingId
            }
            ?: return

    val difference =
        latest.affectedPercentage -
                previous.affectedPercentage

    val status =
        when {
            difference < -3.0 ->
                "Improving"

            difference > 3.0 ->
                "Worsening"

            else ->
                "Stable"
        }

    val statusText =
        if (selectedLanguage == "kn") {
            when (status) {
                "Improving" -> "ಸುಧಾರಿಸುತ್ತಿದೆ"
                "Worsening" -> "ಹೆಚ್ಚುತ್ತಿದೆ"
                else -> "ಸ್ಥಿರವಾಗಿದೆ"
            }
        } else {
            status
        }

    val symbol =
        when (status) {
            "Improving" -> "↓"
            "Worsening" -> "↑"
            else -> "↔"
        }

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

        Column(
            modifier =
                Modifier.padding(20.dp)
        ) {

            Text(
                text =
                    if (selectedLanguage == "kn") {
                        "🌱 ಪ್ರಗತಿ ಹೋಲಿಕೆ"
                    } else {
                        "🌱 Progress Comparison"
                    },
                style =
                    MaterialTheme.typography.titleLarge,
                fontWeight =
                    FontWeight.Bold
            )

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            Text(
                text =
                    latest.trackingId,
                style =
                    MaterialTheme.typography.titleMedium,
                fontWeight =
                    FontWeight.Bold
            )

            Text(
                text =
                    latest.condition,
                fontWeight =
                    FontWeight.SemiBold
            )

            Spacer(
                modifier =
                    Modifier.height(12.dp)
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
                            if (selectedLanguage == "kn") {
                                "ಹಿಂದಿನದು"
                            } else {
                                "Previous"
                            },
                        style =
                            MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text =
                            "${formatHistoryPercent(previous.affectedPercentage)}%",
                        style =
                            MaterialTheme.typography.titleMedium,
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
                            if (selectedLanguage == "kn") {
                                "ಇತ್ತೀಚಿನದು"
                            } else {
                                "Latest"
                            },
                        style =
                            MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text =
                            "${formatHistoryPercent(latest.affectedPercentage)}%",
                        style =
                            MaterialTheme.typography.titleMedium,
                        fontWeight =
                            FontWeight.Bold
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            HorizontalDivider()

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            Text(
                text =
                    "$symbol $statusText",
                style =
                    MaterialTheme.typography.titleLarge,
                fontWeight =
                    FontWeight.Bold
            )

            Text(
                text =
                    if (selectedLanguage == "kn") {
                        "ಬದಲಾವಣೆ: ${formatHistoryPercent(abs(difference))} ಶೇಕಡಾ ಅಂಕಗಳು"
                    } else {
                        "Change: ${formatHistoryPercent(abs(difference))} percentage points"
                    },
                style =
                    MaterialTheme.typography.bodyMedium
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    if (selectedLanguage == "kn") {
                        "ಈ ಪ್ರಗತಿ ಸ್ಥಿತಿ ಆಪ್‌ನ ಟ್ರ್ಯಾಕಿಂಗ್ ನಿಯಮವನ್ನು ಆಧರಿಸಿದೆ; ಇದು ವೈದ್ಯಕೀಯ ಅಥವಾ ಕೃಷಿ ತಜ್ಞರ ಮೌಲ್ಯಮಾಪನವಲ್ಲ."
                    } else {
                        "Progress status uses the app's tracking rule and is not a medical or agronomic expert assessment."
                    },
                style =
                    MaterialTheme.typography.bodySmall
            )
        }
    }
}


@Composable
private fun HistoryCard(
    record: DiagnosisRecord,
    selectedLanguage: String,
    onTrackProgress: (DiagnosisRecord) -> Unit
) {

    val formatter =
        SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.getDefault()
        )

    val formattedDate =
        formatter.format(
            Date(record.timestamp)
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
                    if (record.trackingId.isBlank()) {
                        if (selectedLanguage == "kn") {
                            "ಹಳೆಯ ದಾಖಲೆ"
                        } else {
                            "Legacy record"
                        }
                    } else {
                        record.trackingId
                    },
                style =
                    MaterialTheme.typography.labelLarge,
                fontWeight =
                    FontWeight.Bold
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text =
                        record.condition,
                    modifier =
                        Modifier.weight(1f),
                    style =
                        MaterialTheme.typography.titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )

                Text(
                    text =
                        record.severity,
                    fontWeight =
                        FontWeight.SemiBold
                )
            }

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    if (selectedLanguage == "kn") {
                        "ಬಾಧಿತ ಪ್ರದೇಶ: ${formatHistoryPercent(record.affectedPercentage)}%"
                    } else {
                        "Affected area: ${formatHistoryPercent(record.affectedPercentage)}%"
                    },
                fontWeight =
                    FontWeight.SemiBold
            )

            Text(
                text =
                    if (selectedLanguage == "kn") {
                        "AI ವಿಶ್ವಾಸ ಮಟ್ಟ: ${formatHistoryPercent(record.diagnosisConfidence)}%"
                    } else {
                        "AI confidence: ${formatHistoryPercent(record.diagnosisConfidence)}%"
                    }
            )

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            Text(
                text =
                    formattedDate,
                style =
                    MaterialTheme.typography.bodySmall
            )

            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )

            OutlinedButton(
                onClick = {
                    onTrackProgress(record)
                },
                modifier =
                    Modifier.fillMaxWidth(),
                shape =
                    RoundedCornerShape(12.dp)
            ) {

                Text(
                    text =
                        if (selectedLanguage == "kn") {
                            "🌱 ಪ್ರಗತಿ ಟ್ರ್ಯಾಕ್ ಮಾಡಿ / ಮರು-ಸ್ಕ್ಯಾನ್"
                        } else {
                            "🌱 Track Progress / Re-scan"
                        },
                    fontWeight =
                        FontWeight.SemiBold
                )
            }
        }
    }
}


private fun formatHistoryPercent(
    value: Double
): String {

    return String.format(
        Locale.US,
        "%.2f",
        value
    )
}
