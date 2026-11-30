package com.solosoft.hooppulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.solosoft.hooppulse.R
import com.solosoft.hooppulse.billing.FreeTierLimits
import com.solosoft.hooppulse.data.Game
import com.solosoft.hooppulse.data.StatsEngine
import com.solosoft.hooppulse.data.Team
import com.solosoft.hooppulse.ui.components.ButtonTone
import com.solosoft.hooppulse.ui.components.CourtsideButton
import com.solosoft.hooppulse.ui.components.CourtsideDialog
import com.solosoft.hooppulse.ui.components.CourtsidePanel
import com.solosoft.hooppulse.ui.components.CourtsideSegmentedToggle
import com.solosoft.hooppulse.ui.components.CourtsideTag
import com.solosoft.hooppulse.ui.components.CourtsideTextField
import com.solosoft.hooppulse.ui.theme.CourtsideColors
import com.solosoft.hooppulse.ui.theme.DisplayFont
import com.solosoft.hooppulse.ui.theme.UiFont
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GamesScreen(
    teams: List<Team>,
    games: List<Game>,
    isPro: Boolean,
    onStartNewGame: (teamId: String, opponent: String, quarterMins: Int) -> Unit,
    onQuickTipOff: () -> Unit,
    onLoadDemo: () -> Unit,
    onOpenGame: (String) -> Unit,
    onResumeLive: (String) -> Unit,
    onShowPaywall: (String?) -> Unit,
) {
    var showNewGameDialog by remember { mutableStateOf(false) }
    val freeGamesLimitMsg = stringResource(R.string.free_limit_games)

    fun attemptNewGame(quick: Boolean) {
        if (!isPro && games.size >= FreeTierLimits.MAX_FREE_GAMES) {
            onShowPaywall(freeGamesLimitMsg)
        } else if (quick) {
            onQuickTipOff()
        } else {
            showNewGameDialog = true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Broadcast Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.header_courtside),
                        fontFamily = UiFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        color = CourtsideColors.BlazeOrange,
                    )
                    Text(
                        text = stringResource(R.string.app_name).uppercase(),
                        fontFamily = DisplayFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp,
                        letterSpacing = 0.8.sp,
                        color = Color.White,
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isPro) CourtsideColors.SwishEmerald.copy(alpha = 0.16f)
                            else CourtsideColors.ScoreboardGold.copy(alpha = 0.16f),
                        )
                        .border(
                            1.dp,
                            if (isPro) CourtsideColors.SwishEmerald else CourtsideColors.ScoreboardGold,
                            RoundedCornerShape(10.dp),
                        )
                        .clickable { if (!isPro) onShowPaywall(null) }
                        .padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = if (isPro) CourtsideColors.SwishEmerald else CourtsideColors.ScoreboardGold,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isPro) "PRO" else stringResource(R.string.btn_unlock_pro).uppercase(),
                        fontFamily = DisplayFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        letterSpacing = 0.8.sp,
                        color = if (isPro) CourtsideColors.SwishEmerald else CourtsideColors.ScoreboardGold,
                    )
                }
            }
        }

        // Action Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CourtsideButton(
                    label = stringResource(R.string.btn_new_game),
                    icon = Icons.Default.Add,
                    onClick = { attemptNewGame(quick = false) },
                    tone = ButtonTone.PRIMARY,
                    modifier = Modifier.weight(1f),
                )
                CourtsideButton(
                    label = stringResource(R.string.btn_quick_game),
                    icon = Icons.Default.Bolt,
                    onClick = { attemptNewGame(quick = true) },
                    tone = ButtonTone.SECONDARY,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (games.isEmpty()) {
            item {
                CourtsidePanel(
                    accentBorder = CourtsideColors.BlazeOrange.copy(alpha = 0.45f),
                    backgroundColor = CourtsideColors.SlateCard,
                    contentPadding = PaddingValues(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(CourtsideColors.BlazeOrange, CourtsideColors.ScoreboardGold))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.SportsBasketball, null, tint = CourtsideColors.Obsidian, modifier = Modifier.size(30.dp))
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.empty_games_title).uppercase(),
                        fontFamily = DisplayFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        color = Color.White,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.empty_games_sub),
                        fontFamily = UiFont,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = CourtsideColors.TextSecondary,
                    )
                    Spacer(Modifier.height(16.dp))
                    CourtsideButton(
                        label = stringResource(R.string.btn_load_demo),
                        icon = Icons.Default.PlayArrow,
                        onClick = onLoadDemo,
                        tone = ButtonTone.GOLD,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            items(games, key = { it.id }) { game ->
                GameBroadcastCard(
                    game = game,
                    onOpenDetail = { onOpenGame(game.id) },
                    onResume = { onResumeLive(game.id) },
                )
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }

    if (showNewGameDialog) {
        NewGameDialog(
            teams = teams,
            onDismiss = { showNewGameDialog = false },
            onConfirm = { teamId, opp, mins ->
                showNewGameDialog = false
                onStartNewGame(teamId, opp, mins)
            },
        )
    }
}

@Composable
private fun GameBroadcastCard(
    game: Game,
    onOpenDetail: () -> Unit,
    onResume: () -> Unit,
) {
    val summary = remember(game) { StatsEngine.summarizeGame(game) }
    val dateStr = remember(game.createdAtMs) {
        SimpleDateFormat("MMM d · HH:mm", Locale.getDefault()).format(Date(game.createdAtMs))
    }
    val win = summary.homeScore > summary.oppScore
    val tie = summary.homeScore == summary.oppScore
    val statusColor = when {
        !game.isFinished -> CourtsideColors.BlazeOrange
        win -> CourtsideColors.SwishEmerald
        tie -> CourtsideColors.ScoreboardGold
        else -> CourtsideColors.RimCrimson
    }
    val statusText = when {
        !game.isFinished -> "${stringResource(R.string.live_badge)} · ${StatsEngine.periodLabel(game.currentPeriod)}"
        win -> "W · ${stringResource(R.string.final_badge)}"
        tie -> "T · ${stringResource(R.string.final_badge)}"
        else -> "L · ${stringResource(R.string.final_badge)}"
    }

    CourtsidePanel(
        accentBorder = if (!game.isFinished) CourtsideColors.BlazeOrange.copy(alpha = 0.7f) else CourtsideColors.ChalkBorder,
        onClick = onOpenDetail,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            CourtsideTag(statusText, statusColor)
            Spacer(Modifier.weight(1f))
            Text(dateStr, fontFamily = UiFont, fontSize = 12.sp, color = CourtsideColors.TextMuted)
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = game.teamName.uppercase(),
                    fontFamily = DisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "vs ${game.opponentName}",
                    fontFamily = UiFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = CourtsideColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${summary.homeScore}",
                    fontFamily = DisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 36.sp,
                    color = CourtsideColors.ScoreboardGold,
                )
                Text(
                    text = " - ",
                    fontFamily = DisplayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = CourtsideColors.TextMuted,
                )
                Text(
                    text = "${summary.oppScore}",
                    fontFamily = DisplayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = CourtsideColors.TextSecondary,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CourtsideColors.InsetPanel)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            MiniSplit("FG", "${summary.fgPct}%")
            MiniSplit("3PT", "${summary.tpPct}%")
            MiniSplit("REB", "${summary.reb}")
            MiniSplit("AST", "${summary.ast}")
            MiniSplit("STL", "${summary.stl}")
        }
        if (!game.isFinished) {
            Spacer(Modifier.height(10.dp))
            CourtsideButton(
                label = stringResource(R.string.btn_resume_live),
                icon = Icons.Default.PlayArrow,
                onClick = onResume,
                tone = ButtonTone.PRIMARY,
                compact = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun MiniSplit(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = CourtsideColors.TextMuted)
        Text(value, fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CourtsideColors.TextPrimary)
    }
}

@Composable
private fun NewGameDialog(
    teams: List<Team>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int) -> Unit,
) {
    var selectedTeamIdx by remember { mutableIntStateOf(0) }
    var opponent by remember { mutableStateOf("") }
    val quarterOptions = listOf(8, 10, 12)
    var qIdx by remember { mutableIntStateOf(0) }

    CourtsideDialog(
        title = stringResource(R.string.dialog_new_game_title),
        onDismiss = onDismiss,
    ) {
        if (teams.size > 1) {
            Text(
                stringResource(R.string.label_select_team).uppercase(),
                fontFamily = UiFont,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = CourtsideColors.TextSecondary,
            )
            Spacer(Modifier.height(6.dp))
            CourtsideSegmentedToggle(
                options = teams.take(3).map { it.name.take(12) },
                selectedIndex = selectedTeamIdx.coerceIn(0, (teams.size - 1).coerceAtLeast(0)),
                onSelect = { selectedTeamIdx = it },
            )
            Spacer(Modifier.height(12.dp))
        }

        CourtsideTextField(
            value = opponent,
            onValueChange = { opponent = it },
            label = stringResource(R.string.label_opponent),
            placeholder = "e.g. Oakridge Tigers",
        )
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.label_quarter_mins).uppercase(),
            fontFamily = UiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = CourtsideColors.TextSecondary,
        )
        Spacer(Modifier.height(6.dp))
        CourtsideSegmentedToggle(
            options = quarterOptions.map { "${it}m" },
            selectedIndex = qIdx,
            onSelect = { qIdx = it },
        )
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CourtsideButton(
                label = stringResource(R.string.btn_cancel),
                onClick = onDismiss,
                tone = ButtonTone.SECONDARY,
                compact = true,
                modifier = Modifier.weight(1f),
            )
            CourtsideButton(
                label = stringResource(R.string.btn_new_game),
                onClick = {
                    val t = teams.getOrElse(selectedTeamIdx) { teams.first() }
                    onConfirm(t.id, opponent.ifBlank { "Visitors" }, quarterOptions[qIdx])
                },
                tone = ButtonTone.PRIMARY,
                compact = true,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
