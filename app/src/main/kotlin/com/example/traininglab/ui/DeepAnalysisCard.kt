package com.example.traininglab.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traininglab.data.DeepAnalysisSnapshot
import com.example.traininglab.ui.theme.*

@Composable
fun DeepAnalysisCard(
    snapshot: DeepAnalysisSnapshot,
    onAskAgyDebrief: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CyberCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🧠 DEEP ANALYSIS & GAP GATE",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan
                )
                Text(
                    text = if (snapshot.isLiveRemote) "LIVE JSON" else "BASELINE",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = if (snapshot.isLiveRemote) VoltLime else TextMuted
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            DeepMetricRow(
                label = "80/20 Polarized (30d)",
                value = snapshot.polarizedSummary,
                accent = VoltLime
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder, thickness = 0.5.dp)

            DeepMetricRow(
                label = "Workload ACWR & Downhill",
                value = snapshot.acwrSummary,
                accent = CyberCyan
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder, thickness = 0.5.dp)

            DeepMetricRow(
                label = "Sub-2:00 HM Gap & Gate",
                value = "${snapshot.hmGapSummary}\n${snapshot.thresholdGate}",
                accent = if (snapshot.isThresholdGreen) VoltLime else HighEnergyOrange
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder, thickness = 0.5.dp)

            DeepMetricRow(
                label = "Cross-Domain Output",
                value = snapshot.crossDomainSummary,
                accent = TextWhite
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    val prompt = buildString {
                        append("Deep Analysis Debrief: ")
                        append("Polarized=${snapshot.polarizedSummary}; ")
                        append("ACWR=${snapshot.acwrSummary}; ")
                        append("HM=${snapshot.hmGapSummary}; ")
                        append("Gate=${snapshot.thresholdGate}; ")
                        append("CrossDomain=${snapshot.crossDomainSummary}. ")
                        append("Should I do a controlled threshold dose or stay Zone 2 today?")
                    }
                    onAskAgyDebrief(prompt)
                },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "🤖 ASK AGY FOR DEEP DEBRIEF",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan
                )
            }
        }
    }
}

@Composable
private fun DeepMetricRow(
    label: String,
    value: String,
    accent: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = accent
        )
    }
}
