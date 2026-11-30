package com.solosoft.hooppulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.solosoft.hooppulse.billing.ProManager
import com.solosoft.hooppulse.ui.components.CourtsideNavBar
import com.solosoft.hooppulse.ui.components.NavTabItem
import com.solosoft.hooppulse.ui.screens.GameDetailScreen
import com.solosoft.hooppulse.ui.screens.GamesScreen
import com.solosoft.hooppulse.ui.screens.HoopPulsePaywallDialog
import com.solosoft.hooppulse.ui.screens.LiveGameScreen
import com.solosoft.hooppulse.ui.screens.SeasonStatsScreen
import com.solosoft.hooppulse.ui.screens.TeamsScreen
import com.solosoft.hooppulse.ui.theme.CourtsideColors
import com.solosoft.hooppulse.ui.theme.HoopPulseTheme

class MainActivity : ComponentActivity() {
    private val vm: HoopPulseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            HoopPulseTheme {
                val db by vm.db.collectAsState()
                val selectedTab by vm.selectedTab.collectAsState()
                val viewingGameId by vm.viewingGameId.collectAsState()
                val selectedPlayerId by vm.selectedPlayerId.collectAsState()
                val clockRunning by vm.clockRunning.collectAsState()
                val isPro by ProManager.isPro.collectAsState()

                var showPaywall by remember { mutableStateOf(false) }
                var paywallReason by remember { mutableStateOf<String?>(null) }

                val openPaywall: (String?) -> Unit = { reason ->
                    paywallReason = reason
                    showPaywall = true
                }

                val viewingGame = viewingGameId?.let { id -> db.games.firstOrNull { it.id == id } }

                if (viewingGame != null) {
                    GameDetailScreen(
                        game = viewingGame,
                        isPro = isPro,
                        onBack = { vm.closeGameDetail() },
                        onDelete = { vm.deleteGame(viewingGame.id) },
                        onShowPaywall = openPaywall,
                    )
                } else {
                    val tabs = listOf(
                        NavTabItem("games", stringResource(R.string.nav_games), Icons.Default.SportsBasketball),
                        NavTabItem("live", stringResource(R.string.nav_live), Icons.Default.RadioButtonChecked),
                        NavTabItem("teams", stringResource(R.string.nav_teams), Icons.Default.Groups),
                        NavTabItem("stats", stringResource(R.string.nav_stats), Icons.Default.Leaderboard),
                    )
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(CourtsideColors.Obsidian)
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                        ) {
                            when (selectedTab) {
                                0 -> GamesScreen(
                                    teams = db.teams,
                                    games = db.games,
                                    isPro = isPro,
                                    onStartNewGame = { tid, opp, mins -> vm.startNewGame(tid, opp, mins) },
                                    onQuickTipOff = { vm.quickTipOff() },
                                    onLoadDemo = { vm.loadDemoGame() },
                                    onOpenGame = { vm.openGameDetail(it) },
                                    onResumeLive = { vm.resumeGame(it) },
                                    onShowPaywall = openPaywall,
                                )
                                1 -> {
                                    val liveGame = db.activeGameId?.let { id -> db.games.firstOrNull { it.id == id } }
                                        ?: db.games.firstOrNull { !it.isFinished }
                                    LiveGameScreen(
                                        game = liveGame,
                                        selectedPlayerId = selectedPlayerId,
                                        clockRunning = clockRunning,
                                        onSelectPlayer = { vm.selectPlayer(it) },
                                        onLogStat = { vm.logStat(it) },
                                        onLogCourtShot = { x, y, m -> vm.logCourtShot(x, y, m) },
                                        onLogOppPoints = { vm.logOpponentPoints(it) },
                                        onUndo = { vm.undoLastPlay() },
                                        onToggleClock = { vm.toggleClock() },
                                        onAdvancePeriod = { vm.advancePeriod() },
                                        onOpenBoxScore = { vm.openGameDetail(it) },
                                        onFinishGame = { vm.finishActiveGame() },
                                        onQuickTipOff = { vm.quickTipOff() },
                                    )
                                }
                                2 -> TeamsScreen(
                                    teams = db.teams,
                                    isPro = isPro,
                                    onAddTeam = { vm.addTeam(it) },
                                    onAddPlayer = { tid, n, num, pos -> vm.addPlayer(tid, n, num, pos) },
                                    onRemovePlayer = { tid, pid -> vm.removePlayer(tid, pid) },
                                    onShowPaywall = openPaywall,
                                )
                                else -> SeasonStatsScreen(games = db.games)
                            }
                        }

                        CourtsideNavBar(
                            tabs = tabs,
                            selectedIndex = selectedTab,
                            onSelect = { vm.selectTab(it) },
                        )
                    }
                }

                if (showPaywall) {
                    HoopPulsePaywallDialog(
                        activity = this@MainActivity,
                        reasonHint = paywallReason,
                        onDismiss = { showPaywall = false },
                        onUnlocked = { showPaywall = false },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        ProManager.refreshEntitlement()
    }
}
