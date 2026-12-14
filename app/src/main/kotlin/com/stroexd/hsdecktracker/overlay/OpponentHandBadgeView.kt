package com.stroexd.hsdecktracker.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class CreatedSourceType(val emoji: String) {
    NONE(""),
    COIN("🪙"),
    DISCOVER("👁️"),
    EXCAVATE("⛏️"),
    SPELL("⚡"),
    MINION("⚙️"),
    GIFT("🎁")
}

data class OpponentHandBadgeItem(
    val index: Int,
    val source: CreatedSourceType
)

@Composable
fun OpponentHandBadgeRow(
    items: List<OpponentHandBadgeItem>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { item ->
            if (item.source.emoji.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(Color(0xCC111318), RoundedCornerShape(11.dp))
                        .border(1.dp, Color(0x88FFD15C), RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = item.source.emoji, fontSize = 11.sp)
                }
            } else {
                Spacer(modifier = Modifier.size(22.dp))
            }
        }
    }
}
