@file:OptIn(ExperimentalMaterial3Api::class)

package com.stroexd.hsdecktracker.ui.tracker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.stroexd.hsdecktracker.R
import com.stroexd.hsdecktracker.overlay.OverlayLauncher
import com.stroexd.hsdecktracker.ui.LocalAppContainer
import com.stroexd.hsdecktracker.ui.components.ClassBadge
import com.stroexd.hsdecktracker.ui.components.EmptyState
import com.stroexd.hsdecktracker.ui.label
import com.stroexd.hsdecktracker.ui.labelRes
import com.stroexd.hsdecktracker.ui.toast

@Composable
fun TrackerScreen(navController: NavHostController) {
    val container = LocalAppContainer.current
    val context = LocalContext.current
    val state by container.tracker.state.collectAsStateWithLifecycle()
    val cardState by container.cards.state.collectAsStateWithLifecycle()
    val settings by container.settings.settings.collectAsStateWithLifecycle()
    val decks by container.decks.decks.collectAsStateWithLifecycle()
    val metaState by container.meta.state.collectAsStateWithLifecycle()

    fun launchPureOverlay(openGame: Boolean = false) {
        if (!OverlayLauncher.canDrawOverlays(context)) {
            context.toast(context.getString(R.string.overlay_permission_hint))
            OverlayLauncher.requestOverlayPermission(context)
            return
        }
        OverlayLauncher.start(context)
        if (openGame && !OverlayLauncher.launchHearthstone(context)) {
            context.toast(context.getString(R.string.hearthstone_not_installed))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("투기장 / 덱 트래커") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = { launchPureOverlay(openGame = false) }) {
                        Icon(Icons.Filled.Layers, contentDescription = stringResource(R.string.show_as_overlay))
                    }
                    IconButton(onClick = {
                        if (!OverlayLauncher.launchHearthstone(context)) {
                            context.toast(context.getString(R.string.hearthstone_not_installed))
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = stringResource(R.string.open_hearthstone))
                    }
                    if (state != null) {
                        IconButton(onClick = {
                            container.tracker.stop()
                            OverlayLauncher.stop(context)
                        }) {
                            Icon(Icons.Filled.Stop, contentDescription = stringResource(R.string.stop_tracker))
                        }
                    }
                },
            )
        },
    ) { padding ->
        val current = state
        if (current == null) {
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
                item {
                    EmptyState(
                        icon = Icons.Filled.Style,
                        title = "투기장 수동 덱 트래커",
                        message = "완성한 투기장 덱을 아래에서 선택하면 화면 공유나 접근성 없이 바로 오버레이가 켜집니다.",
                        actions = {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { launchPureOverlay(openGame = true) }) {
                                    Icon(Icons.Filled.Layers, contentDescription = null)
                                    Text("오버레이 + 하스스톤", Modifier.padding(start = 6.dp))
                                }
                                OutlinedButton(onClick = { navController.popBackStack() }) {
                                    Icon(Icons.Filled.Add, contentDescription = null)
                                    Text("새 덱 만들기", Modifier.padding(start = 6.dp))
                                }
                            }
                        },
                    )
                }
                item {
                    Text(
                        "사용할 투기장 덱 선택 (탭하면 즉시 시작):",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
                items(decks.sortedByDescending { it.updatedAt }, key = { it.id }) { deck ->
                    ListItem(
                        headlineContent = { Text(deck.name) },
                        supportingContent = {
                            Text(
                                stringResource(
                                    R.string.deck_format_cards,
                                    deck.format.label(),
                                    pluralStringResource(R.plurals.card_count, deck.cardCount, deck.cardCount),
                                ),
                            )
                        },
                        leadingContent = { ClassBadge(deck.heroClass) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                container.tracker.start(deck)
                                launchPureOverlay(openGame = false)
                            }
                            .padding(horizontal = 4.dp),
                        tonalElevation = 0.dp,
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
                        trailingContent = {
                            IconButton(onClick = {
                                container.tracker.start(deck)
                                launchPureOverlay(openGame = false)
                            }) {
                                Icon(Icons.Filled.Style, contentDescription = stringResource(R.string.start))
                            }
                        },
                    )
                }
            }
            return@Scaffold
        }
        val predictions = container.predictOpponent(current, metaState)
        Column(Modifier.fillMaxSize().padding(padding)) {
            TrackerPanel(
                state = current,
                db = cardState.db,
                predictions = predictions,
                showOdds = settings.overlayShowOdds,
                compact = false,
                onUpdate = { container.tracker.update(it) },
                onFinish = { result ->
                    container.finishGame(result)
                    context.toast(context.getString(R.string.result_saved, context.getString(result.labelRes())))
                },
                onNewGame = { container.tracker.newGame() },
                modifier = Modifier.fillMaxSize(),
                decks = decks,
                onSelectDeck = { container.selectDeckForCurrentGame(it) },
            )
        }
    }
}
