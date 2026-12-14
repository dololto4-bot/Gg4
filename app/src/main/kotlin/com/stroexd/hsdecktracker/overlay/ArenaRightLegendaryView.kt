package com.stroexd.hsdecktracker.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LegendaryPredictionUi(
    val legendaryName: String,
    val confidencePercent: Int,
    val packageCards: List<String>,
    val playedCards: Set<String>
)

@Composable
fun ArenaRightLegendaryPanel(
    predictions: List<LegendaryPredictionUi>,
    modifier: Modifier = Modifier
) {
    if (predictions.isEmpty()) return
    val top = predictions.first()

    Column(
        modifier = modifier
            .width(200.dp)
            .background(Color(0xDD1A1412), RoundedCornerShape(6.dp))
            .border(1.dp, Color(0xAAE09F3E), RoundedCornerShape(6.dp))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "★ ${top.legendaryName}",
                color = Color(0xFFFFB703),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${top.confidencePercent}%",
                color = Color(0xFF8ECAE6),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }

        top.packageCards.forEach { cardName ->
            val used = top.playedCards.contains(cardName)
            Text(
                text = "• $cardName",
                color = if (used) Color(0xFF90BE6D) else Color.White,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
