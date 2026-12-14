package com.stroexd.hsdecktracker.overlay

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ArenaCombinedOverlay(
    myDeckCards: List<LeftDeckCard>,
    opponentHandBadges: List<OpponentHandBadgeItem>,
    legendaryPredictions: List<LegendaryPredictionUi>,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        ArenaLeftDeckView(
            cards = myDeckCards,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 8.dp)
        )

        OpponentHandBadgeRow(
            items = opponentHandBadges,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 36.dp)
        )

        ArenaRightLegendaryPanel(
            predictions = legendaryPredictions,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 56.dp, end = 12.dp)
        )
    }
}
