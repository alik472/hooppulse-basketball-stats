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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import java.util.Locale

@Composable
fun TeamsScreen(
    teams: List<Team>,
    isPro: Boolean,
    onAddTeam: (String) -> Unit,
    onAddPlayer: (teamId: String, name: String, number: String, pos: String) -> Unit,
    onRemovePlayer: (teamId: String, playerId: String) -> Unit,
    onShowPaywall: (String?) -> Unit,
) {
    var showAddTeam by remember { mutableStateOf(false) }
    var addPlayerForTeamId by remember { mutableStateOf<String?>(null) }
    val freeTeamsMsg = stringResource(R.string.free_limit_teams)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.nav_teams).uppercase(),
                    fontFamily = DisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                CourtsideButton(
                    label = stringResource(R.string.btn_add_team),
                    icon = Icons.Default.Add,
                    onClick = {
                        if (!isPro && teams.size >= FreeTierLimits.MAX_FREE_TEAMS) {
                            onShowPaywall(freeTeamsMsg)
                        } else {
                            showAddTeam = true
                        }
                    },
                    tone = ButtonTone.PRIMARY,
                    compact = true,
                )
            }
        }

        items(teams, key = { it.id }) { team ->
            CourtsidePanel(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            team.name.uppercase(),
                            fontFamily = DisplayFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = CourtsideColors.BlazeOrange,
                        )
                        Text(
                            "${team.players.size} players on roster",
                            fontFamily = UiFont,
                            fontSize = 12.sp,
                            color = CourtsideColors.TextSecondary,
                        )
                    }
                    CourtsideButton(
                        label = stringResource(R.string.btn_add_player),
                        icon = Icons.Default.PersonAdd,
                        onClick = { addPlayerForTeamId = team.id },
                        tone = ButtonTone.SECONDARY,
                        compact = true,
                    )
                }
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    team.players.forEach { p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(CourtsideColors.InsetPanel)
                                .border(1.dp, CourtsideColors.SubtleBorder, RoundedCornerShape(9.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(38.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CourtsideColors.BlazeOrange.copy(alpha = 0.16f))
                                    .padding(vertical = 3.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "#${p.number}",
                                    fontFamily = DisplayFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = CourtsideColors.BlazeOrange,
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                p.name,
                                fontFamily = UiFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Color.White,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            CourtsideTag(p.position, CourtsideColors.BroadcastCyan)
                            if (team.players.size > 1) {
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove",
                                    tint = CourtsideColors.TextMuted,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { onRemovePlayer(team.id, p.id) },
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }

    if (showAddTeam) {
        var name by remember { mutableStateOf("") }
        CourtsideDialog(title = stringResource(R.string.dialog_add_team_title), onDismiss = { showAddTeam = false }) {
            CourtsideTextField(value = name, onValueChange = { name = it }, label = stringResource(R.string.label_team_name), placeholder = "e.g. Varsity Falcons")
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CourtsideButton(stringResource(R.string.btn_cancel), { showAddTeam = false }, Modifier.weight(1f), ButtonTone.SECONDARY, compact = true)
                CourtsideButton(
                    stringResource(R.string.btn_save),
                    {
                        if (name.isNotBlank()) {
                            onAddTeam(name)
                            showAddTeam = false
                        }
                    },
                    Modifier.weight(1f),
                    ButtonTone.PRIMARY,
                    compact = true,
                )
            }
        }
    }

    addPlayerForTeamId?.let { tid ->
        var pName by remember { mutableStateOf("") }
        var pNum by remember { mutableStateOf("") }
        val positions = listOf("PG", "SG", "SF", "PF", "C")
        var posIdx by remember { mutableIntStateOf(0) }
        CourtsideDialog(title = stringResource(R.string.dialog_add_player_title), onDismiss = { addPlayerForTeamId = null }) {
            CourtsideTextField(value = pName, onValueChange = { pName = it }, label = stringResource(R.string.label_player_name), placeholder = "e.g. Jordan Bell")
            Spacer(Modifier.height(10.dp))
            CourtsideTextField(value = pNum, onValueChange = { pNum = it.filter(Char::isDigit).take(2) }, label = stringResource(R.string.label_jersey), placeholder = "23", keyboardType = KeyboardType.Number)
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.label_position).uppercase(), fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = CourtsideColors.TextSecondary)
            Spacer(Modifier.height(6.dp))
            CourtsideSegmentedToggle(options = positions, selectedIndex = posIdx, onSelect = { posIdx = it })
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CourtsideButton(stringResource(R.string.btn_cancel), { addPlayerForTeamId = null }, Modifier.weight(1f), ButtonTone.SECONDARY, compact = true)
                CourtsideButton(
                    stringResource(R.string.btn_save),
                    {
                        if (pName.isNotBlank()) {
                            onAddPlayer(tid, pName, pNum.ifBlank { "0" }, positions[posIdx])
                            addPlayerForTeamId = null
                        }
                    },
                    Modifier.weight(1f),
                    ButtonTone.PRIMARY,
                    compact = true,
                )
            }
        }
    }
}

@Composable
fun SeasonStatsScreen(games: List<Game>) {
    val season = remember(games) { StatsEngine.summarizeSeason(games) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                stringResource(R.string.empty_stats_title).uppercase(),
                fontFamily = DisplayFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                color = Color.White,
            )
        }

        if (season.gamesCount == 0) {
            item {
                CourtsidePanel(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                    Text(
                        stringResource(R.string.empty_stats_sub),
                        fontFamily = UiFont,
                        fontSize = 14.sp,
                        color = CourtsideColors.TextSecondary,
                    )
                }
            }
        } else {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SeasonSummaryTile("RECORD", "${season.wins}-${season.losses}", CourtsideColors.SwishEmerald, Modifier.weight(1f))
                    SeasonSummaryTile("AVG PTS", String.format(Locale.US, "%.1f", season.avgPointsFor), CourtsideColors.BlazeOrange, Modifier.weight(1f))
                    SeasonSummaryTile("OPP PTS", String.format(Locale.US, "%.1f", season.avgPointsAgainst), CourtsideColors.ScoreboardGold, Modifier.weight(1f))
                }
            }

            items(season.leaders) { player ->
                CourtsidePanel(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CourtsideColors.BlazeOrange.copy(alpha = 0.16f))
                                .padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("#${player.jersey}", fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = CourtsideColors.BlazeOrange)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(player.playerName, fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${player.teamName} · ${player.gamesPlayed} GP · FG ${player.fgPct}% · 3P ${player.tpPct}%", fontFamily = UiFont, fontSize = 12.sp, color = CourtsideColors.TextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                String.format(Locale.US, "%.1f PPG", player.ppg),
                                fontFamily = DisplayFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                color = CourtsideColors.ScoreboardGold,
                            )
                            Text(
                                String.format(Locale.US, "%.1fR · %.1fA", player.rpg, player.apg),
                                fontFamily = UiFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = CourtsideColors.TextMuted,
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun SeasonSummaryTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    CourtsidePanel(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        Text(label, fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 0.8.sp, color = CourtsideColors.TextMuted)
        Text(value, fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, color = color)
    }
}
