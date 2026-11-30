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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.Undo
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.solosoft.hooppulse.R
import com.solosoft.hooppulse.data.Game
import com.solosoft.hooppulse.data.PlayerBoxLine
import com.solosoft.hooppulse.data.StatType
import com.solosoft.hooppulse.data.StatsEngine
import com.solosoft.hooppulse.ui.components.ButtonTone
import com.solosoft.hooppulse.ui.components.CourtsideButton
import com.solosoft.hooppulse.ui.components.CourtsidePanel
import com.solosoft.hooppulse.ui.components.CourtsideSegmentedToggle
import com.solosoft.hooppulse.ui.components.CourtsideTag
import com.solosoft.hooppulse.ui.components.HalfCourtCanvas
import com.solosoft.hooppulse.ui.theme.CourtsideColors
import com.solosoft.hooppulse.ui.theme.DisplayFont
import com.solosoft.hooppulse.ui.theme.UiFont

@Composable
fun LiveGameScreen(
    game: Game?,
    selectedPlayerId: String?,
    clockRunning: Boolean,
    onSelectPlayer: (String) -> Unit,
    onLogStat: (StatType) -> Unit,
    onLogCourtShot: (Float, Float, Boolean) -> Unit,
    onLogOppPoints: (Int) -> Unit,
    onUndo: () -> Unit,
    onToggleClock: () -> Unit,
    onAdvancePeriod: () -> Unit,
    onOpenBoxScore: (String) -> Unit,
    onFinishGame: () -> Unit,
    onQuickTipOff: () -> Unit,
) {
    if (game == null) {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            CourtsidePanel(
                accentBorder = CourtsideColors.BlazeOrange.copy(alpha = 0.5f),
                contentPadding = PaddingValues(22.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    stringResource(R.string.empty_live_title).uppercase(),
                    fontFamily = DisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    color = Color.White,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.empty_live_sub),
                    fontFamily = UiFont,
                    fontSize = 14.sp,
                    color = CourtsideColors.TextSecondary,
                )
                Spacer(Modifier.height(16.dp))
                CourtsideButton(
                    label = stringResource(R.string.btn_quick_game),
                    icon = Icons.Default.Bolt,
                    onClick = onQuickTipOff,
                    tone = ButtonTone.PRIMARY,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        return
    }

    val haptic = LocalHapticFeedback.current
    val summary = remember(game) { StatsEngine.summarizeGame(game) }
    val boxByPlayer = remember(summary) { summary.playerLines.associateBy { it.player.id } }
    val activePlayerId = selectedPlayerId ?: game.roster.firstOrNull()?.id
    var inputMode by remember { mutableIntStateOf(0) } // 0 = STAT PAD, 1 = SHOT COURT
    var courtShotMade by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Broadcast LED Scoreboard
        CourtsidePanel(
            accentBorder = CourtsideColors.BlazeOrange.copy(alpha = 0.65f),
            backgroundColor = Color(0xFF0E1524),
            contentPadding = PaddingValues(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Home Team
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                    Text(
                        game.teamName.uppercase(),
                        fontFamily = DisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = CourtsideColors.BlazeOrange,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${summary.homeScore}",
                        fontFamily = DisplayFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 44.sp,
                        color = Color.White,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            "${stringResource(R.string.team_fouls)} ${summary.currentPeriodFouls}",
                            fontFamily = UiFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = CourtsideColors.TextSecondary,
                        )
                        if (summary.currentPeriodFouls >= 5) {
                            CourtsideTag(stringResource(R.string.bonus_badge), CourtsideColors.RimCrimson)
                        }
                    }
                }

                // Center Period + Clock
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CourtsideColors.ElevatedSlate)
                            .border(1.dp, CourtsideColors.ChalkBorder, RoundedCornerShape(8.dp))
                            .clickable(onClick = onAdvancePeriod)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Text(
                            StatsEngine.periodLabel(game.currentPeriod),
                            fontFamily = DisplayFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = CourtsideColors.ScoreboardGold,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (clockRunning) CourtsideColors.BlazeOrange.copy(alpha = 0.2f) else CourtsideColors.InsetPanel)
                            .border(
                                1.2.dp,
                                if (clockRunning) CourtsideColors.BlazeOrange else CourtsideColors.ChalkBorder,
                                RoundedCornerShape(10.dp),
                            )
                            .clickable(onClick = onToggleClock)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            if (clockRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Clock",
                            tint = if (clockRunning) CourtsideColors.BlazeOrange else CourtsideColors.TextSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            StatsEngine.formatClock(game.clockSecondsRemaining),
                            fontFamily = DisplayFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = CourtsideColors.ScoreboardGold,
                        )
                    }
                }

                // Opponent + Quick Score Taps
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(
                        game.opponentName.uppercase(),
                        fontFamily = DisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = CourtsideColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${summary.oppScore}",
                        fontFamily = DisplayFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 44.sp,
                        color = CourtsideColors.TextPrimary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(1, 2, 3).forEach { pts ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CourtsideColors.ElevatedSlate)
                                    .border(1.dp, CourtsideColors.ChalkBorder, RoundedCornerShape(6.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onLogOppPoints(pts)
                                    }
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    "+$pts",
                                    fontFamily = DisplayFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = CourtsideColors.TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Player Jersey Selector Strip
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
        ) {
            items(game.roster, key = { it.id }) { player ->
                val line = boxByPlayer[player.id]
                val selected = player.id == activePlayerId
                JerseySelectorPill(
                    number = player.number,
                    name = player.name.substringBefore(" "),
                    line = line,
                    selected = selected,
                    onClick = { onSelectPlayer(player.id) },
                )
            }
        }

        // 3. Mode Toggle (STAT PAD vs SHOT COURT)
        CourtsideSegmentedToggle(
            options = listOf(stringResource(R.string.mode_stat_pad), stringResource(R.string.mode_court_tap)),
            selectedIndex = inputMode,
            onSelect = { inputMode = it },
        )

        // 4. Stat Input Panel
        if (inputMode == 0) {
            TactileStatPad(
                onStat = { type ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLogStat(type)
                },
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutcomePill(
                        label = stringResource(R.string.shot_made),
                        selected = courtShotMade,
                        color = CourtsideColors.SwishEmerald,
                        onClick = { courtShotMade = true },
                        modifier = Modifier.weight(1f),
                    )
                    OutcomePill(
                        label = stringResource(R.string.shot_missed),
                        selected = !courtShotMade,
                        color = CourtsideColors.RimCrimson,
                        onClick = { courtShotMade = false },
                        modifier = Modifier.weight(1f),
                    )
                }
                HalfCourtCanvas(
                    shots = game.events.filter { it.type.isShot && it.courtX != null && it.courtY != null },
                    interactive = true,
                    onCourtTap = { nx, ny ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLogCourtShot(nx, ny, courtShotMade)
                    },
                )
                Text(
                    stringResource(R.string.tap_court_hint),
                    fontFamily = UiFont,
                    fontSize = 12.sp,
                    color = CourtsideColors.TextMuted,
                )
            }
        }

        // 5. Last Play Ticker + Controls
        CourtsidePanel(
            backgroundColor = CourtsideColors.InsetPanel,
            contentPadding = PaddingValues(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            val lastEv = game.events.lastOrNull()
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (lastEv == null) {
                        Text(
                            stringResource(R.string.no_plays_yet),
                            fontFamily = UiFont,
                            fontSize = 12.sp,
                            color = CourtsideColors.TextMuted,
                        )
                    } else {
                        val p = game.roster.firstOrNull { it.id == lastEv.playerId }
                        val desc = if (lastEv.type == StatType.OPP_PTS) {
                            "${game.opponentName} +${lastEv.pointsDelta} PTS"
                        } else {
                            "#${p?.number ?: "-"} ${p?.name ?: ""} · ${lastEv.type.shortLabel}"
                        }
                        Text(
                            "${StatsEngine.periodLabel(lastEv.period)} ${StatsEngine.formatClock(lastEv.clockSec)}",
                            fontFamily = DisplayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = CourtsideColors.ScoreboardGold,
                        )
                        Text(
                            desc,
                            fontFamily = UiFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = CourtsideColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                CourtsideButton(
                    label = stringResource(R.string.btn_undo),
                    icon = Icons.AutoMirrored.Filled.Undo,
                    onClick = onUndo,
                    enabled = game.events.isNotEmpty(),
                    tone = ButtonTone.DANGER,
                    compact = true,
                )
            }
        }

        // 6. Box Score & Finish Game Row
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CourtsideButton(
                label = stringResource(R.string.btn_box_score),
                icon = Icons.Default.BarChart,
                onClick = { onOpenBoxScore(game.id) },
                tone = ButtonTone.SECONDARY,
                compact = true,
                modifier = Modifier.weight(1f),
            )
            CourtsideButton(
                label = stringResource(R.string.btn_end_game),
                icon = Icons.Default.CheckCircle,
                onClick = onFinishGame,
                tone = ButtonTone.GOLD,
                compact = true,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun JerseySelectorPill(
    number: String,
    name: String,
    line: PlayerBoxLine?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    val fouls = line?.pf ?: 0
    Column(
        modifier = Modifier
            .width(82.dp)
            .clip(shape)
            .background(if (selected) Color(0xFF28170D) else CourtsideColors.SlateCard)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) CourtsideColors.BlazeOrange else CourtsideColors.ChalkBorder,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = "#$number",
            fontFamily = DisplayFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = if (selected) CourtsideColors.BlazeOrange else Color.White,
        )
        Text(
            text = name,
            fontFamily = UiFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = CourtsideColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "${line?.pts ?: 0}P · ${line?.reb ?: 0}R",
            fontFamily = DisplayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = CourtsideColors.ScoreboardGold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(5) { idx ->
                val filled = idx < fouls
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                filled && fouls >= 4 -> CourtsideColors.RimCrimson
                                filled -> CourtsideColors.ScoreboardGold
                                else -> CourtsideColors.SubtleBorder
                            },
                        ),
                )
            }
        }
    }
}

@Composable
private fun TactileStatPad(onStat: (StatType) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Row 1: Made Shots (Swish Emerald)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatKey("+2 PT", "MAKE", CourtsideColors.SwishEmerald, Modifier.weight(1f)) { onStat(StatType.TWO_MADE) }
            StatKey("+3 PT", "MAKE", CourtsideColors.SwishEmerald, Modifier.weight(1f)) { onStat(StatType.THREE_MADE) }
            StatKey("+1 FT", "MAKE", CourtsideColors.SwishEmerald, Modifier.weight(1f)) { onStat(StatType.FT_MADE) }
        }
        // Row 2: Missed Shots (Rim Crimson)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatKey("2PT", "MISS", CourtsideColors.RimCrimson, Modifier.weight(1f)) { onStat(StatType.TWO_MISS) }
            StatKey("3PT", "MISS", CourtsideColors.RimCrimson, Modifier.weight(1f)) { onStat(StatType.THREE_MISS) }
            StatKey("FT", "MISS", CourtsideColors.RimCrimson, Modifier.weight(1f)) { onStat(StatType.FT_MISS) }
        }
        // Row 3: Playmaking & Boards (Broadcast Cyan)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatKey("OREB", "BOARD", CourtsideColors.BroadcastCyan, Modifier.weight(1f)) { onStat(StatType.OREB) }
            StatKey("DREB", "BOARD", CourtsideColors.BroadcastCyan, Modifier.weight(1f)) { onStat(StatType.DREB) }
            StatKey("AST", "PASS", CourtsideColors.BroadcastCyan, Modifier.weight(1f)) { onStat(StatType.AST) }
        }
        // Row 4: Defense & Mistakes
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatKey("STL", "DEF", CourtsideColors.ScoreboardGold, Modifier.weight(1f)) { onStat(StatType.STL) }
            StatKey("BLK", "DEF", CourtsideColors.ScoreboardGold, Modifier.weight(1f)) { onStat(StatType.BLK) }
            StatKey("TO", "ERR", Color(0xFFF97316), Modifier.weight(1f)) { onStat(StatType.TO) }
            StatKey("FOUL", "PF", CourtsideColors.RimCrimson, Modifier.weight(1f)) { onStat(StatType.PF) }
        }
    }
}

@Composable
private fun StatKey(
    main: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(11.dp)
    Column(
        modifier = modifier
            .height(58.dp)
            .clip(shape)
            .background(accent.copy(alpha = 0.13f))
            .border(1.2.dp, accent.copy(alpha = 0.6f), shape)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = main,
            fontFamily = DisplayFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = Color.White,
        )
        Text(
            text = sub,
            fontFamily = UiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.8.sp,
            color = accent,
        )
    }
}

@Composable
private fun OutcomePill(
    label: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(shape)
            .background(if (selected) color.copy(alpha = 0.24f) else CourtsideColors.SlateCard)
            .border(if (selected) 1.8.dp else 1.dp, if (selected) color else CourtsideColors.ChalkBorder, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.uppercase(),
            fontFamily = DisplayFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            letterSpacing = 0.8.sp,
            color = if (selected) color else CourtsideColors.TextSecondary,
        )
    }
}
