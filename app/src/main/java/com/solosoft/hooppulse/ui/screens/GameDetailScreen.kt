package com.solosoft.hooppulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TableChart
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.solosoft.hooppulse.R
import com.solosoft.hooppulse.data.Game
import com.solosoft.hooppulse.data.ShotZone
import com.solosoft.hooppulse.data.StatType
import com.solosoft.hooppulse.data.StatsEngine
import com.solosoft.hooppulse.export.GameExporter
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
fun GameDetailScreen(
    game: Game,
    isPro: Boolean,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onShowPaywall: (String?) -> Unit,
) {
    val context = LocalContext.current
    val summary = remember(game) { StatsEngine.summarizeGame(game) }
    var subTab by remember { mutableIntStateOf(0) } // 0 = Box Score, 1 = Shot Chart, 2 = Play-by-Play
    var filterPlayerId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CourtsideColors.Obsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(CourtsideColors.ElevatedSlate)
                    .border(1.dp, CourtsideColors.ChalkBorder, CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "${game.teamName} vs ${game.opponentName}".uppercase(),
                    fontFamily = DisplayFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${summary.homeScore} - ${summary.oppScore}  ·  ${if (game.isFinished) stringResource(R.string.final_badge) else StatsEngine.periodLabel(game.currentPeriod)}",
                    fontFamily = DisplayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = CourtsideColors.ScoreboardGold,
                )
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(CourtsideColors.RimCrimson.copy(alpha = 0.14f))
                    .border(1.dp, CourtsideColors.RimCrimson.copy(alpha = 0.4f), CircleShape)
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.btn_delete), tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
            }
        }

        // Export Bar (Pro-Gated)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CourtsideButton(
                label = stringResource(R.string.btn_share_card),
                icon = if (isPro) Icons.Default.Image else Icons.Default.Lock,
                onClick = {
                    if (isPro) GameExporter.exportShareCardPng(context, game)
                    else onShowPaywall("Unlock HoopPulse Pro to generate broadcast Box-Score PNG cards.")
                },
                tone = ButtonTone.PRIMARY,
                compact = true,
                modifier = Modifier.weight(1f),
            )
            CourtsideButton(
                label = stringResource(R.string.btn_export_pdf),
                icon = if (isPro) Icons.Default.Description else Icons.Default.Lock,
                onClick = {
                    if (isPro) GameExporter.exportPdfAndShare(context, game)
                    else onShowPaywall("Unlock HoopPulse Pro to export printable Coach PDF reports.")
                },
                tone = ButtonTone.SECONDARY,
                compact = true,
                modifier = Modifier.weight(1f),
            )
            CourtsideButton(
                label = "CSV",
                icon = if (isPro) Icons.Default.TableChart else Icons.Default.Lock,
                onClick = {
                    if (isPro) GameExporter.exportCsvAndShare(context, game)
                    else onShowPaywall("Unlock HoopPulse Pro to export CSV spreadsheets.")
                },
                tone = ButtonTone.SECONDARY,
                compact = true,
            )
        }

        // Sub-tab switcher
        CourtsideSegmentedToggle(
            options = listOf(
                stringResource(R.string.btn_box_score),
                stringResource(R.string.btn_shot_chart),
                stringResource(R.string.btn_play_by_play),
            ),
            selectedIndex = subTab,
            onSelect = { subTab = it },
        )

        when (subTab) {
            0 -> {
                // Team Splits + MVP
                summary.mvp?.let { mvp ->
                    CourtsidePanel(
                        accentBorder = CourtsideColors.ScoreboardGold.copy(alpha = 0.6f),
                        backgroundColor = Color(0xFF1A1E2E),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.WorkspacePremium, null, tint = CourtsideColors.ScoreboardGold, modifier = Modifier.size(16.dp))
                            Text(
                                "GAME MVP  ·  #${mvp.player.number} ${mvp.player.name.uppercase()}",
                                fontFamily = DisplayFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = CourtsideColors.ScoreboardGold,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${mvp.pts} PTS  ·  ${mvp.reb} REB  ·  ${mvp.ast} AST  ·  ${mvp.stl} STL  ·  ${mvp.fgm}/${mvp.fga} FG  ·  EFF ${mvp.eff}",
                            fontFamily = UiFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White,
                        )
                    }
                }

                // Scrollable Box Score Table
                CourtsidePanel(
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.horizontalScroll(rememberScrollState())) {
                        BoxScoreRow(
                            cells = listOf("#", "PLAYER", "PTS", "REB", "AST", "STL", "BLK", "TO", "PF", "FG", "3PT", "FT", "EFF"),
                            isHeader = true,
                        )
                        summary.playerLines.forEachIndexed { idx, l ->
                            BoxScoreRow(
                                cells = listOf(
                                    l.player.number,
                                    l.player.name.take(14),
                                    "${l.pts}",
                                    "${l.reb}",
                                    "${l.ast}",
                                    "${l.stl}",
                                    "${l.blk}",
                                    "${l.tov}",
                                    "${l.pf}",
                                    "${l.fgm}-${l.fga}",
                                    "${l.tpm}-${l.tpa}",
                                    "${l.ftm}-${l.fta}",
                                    "${l.eff}",
                                ),
                                isHeader = false,
                                alt = idx % 2 == 1,
                            )
                        }
                        BoxScoreRow(
                            cells = listOf(
                                "",
                                "TEAM TOTAL",
                                "${summary.homeScore}",
                                "${summary.reb}",
                                "${summary.ast}",
                                "${summary.stl}",
                                "${summary.blk}",
                                "${summary.tov}",
                                "${summary.pf}",
                                "${summary.fgm}-${summary.fga}",
                                "${summary.tpm}-${summary.tpa}",
                                "${summary.ftm}-${summary.fta}",
                                "${summary.fgPct}%",
                            ),
                            isHeader = true,
                        )
                    }
                }
            }

            1 -> {
                // Player Filter Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            label = stringResource(R.string.all_players),
                            selected = filterPlayerId == null,
                            onClick = { filterPlayerId = null },
                        )
                    }
                    items(game.roster, key = { it.id }) { p ->
                        FilterChip(
                            label = "#${p.number} ${p.name.substringBefore(" ")}",
                            selected = filterPlayerId == p.id,
                            onClick = { filterPlayerId = p.id },
                        )
                    }
                }

                val filteredShots = remember(game, filterPlayerId) {
                    game.events.filter {
                        it.type.isShot && it.courtX != null && it.courtY != null &&
                            (filterPlayerId == null || it.playerId == filterPlayerId)
                    }
                }
                HalfCourtCanvas(shots = filteredShots, interactive = false)

                // Zone Efficiency Breakdown (Pro Highlight)
                if (isPro) {
                    val pZ = summary.zoneStats[ShotZone.PAINT]
                    val mZ = summary.zoneStats[ShotZone.MID_RANGE]
                    val tZ = summary.zoneStats[ShotZone.THREE_POINT]
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ZoneStatCard(stringResource(R.string.paint_zone), pZ?.made ?: 0, pZ?.attempts ?: 0, pZ?.pct ?: 0, Modifier.weight(1f))
                        ZoneStatCard(stringResource(R.string.mid_zone), mZ?.made ?: 0, mZ?.attempts ?: 0, mZ?.pct ?: 0, Modifier.weight(1f))
                        ZoneStatCard(stringResource(R.string.three_zone), tZ?.made ?: 0, tZ?.attempts ?: 0, tZ?.pct ?: 0, Modifier.weight(1f))
                    }
                } else {
                    CourtsidePanel(
                        accentBorder = CourtsideColors.ScoreboardGold.copy(alpha = 0.6f),
                        onClick = { onShowPaywall("Unlock Zone Efficiency Heatmaps (Paint, Mid-Range, 3-Point %) with HoopPulse Pro.") },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.Lock, null, tint = CourtsideColors.ScoreboardGold, modifier = Modifier.size(20.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "ZONE EFFICIENCY SPLITS",
                                    fontFamily = DisplayFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = CourtsideColors.ScoreboardGold,
                                )
                                Text(
                                    "Unlock Paint, Mid-Range & 3PT % breakdowns with HoopPulse Pro.",
                                    fontFamily = UiFont,
                                    fontSize = 12.sp,
                                    color = CourtsideColors.TextSecondary,
                                )
                            }
                            CourtsideTag("PRO", CourtsideColors.ScoreboardGold)
                        }
                    }
                }
            }

            2 -> {
                if (game.events.isEmpty()) {
                    Text(stringResource(R.string.no_plays_yet), color = CourtsideColors.TextMuted, fontSize = 14.sp)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        game.events.asReversed().forEach { ev ->
                            val p = game.roster.firstOrNull { it.id == ev.playerId }
                            val label = if (ev.type == StatType.OPP_PTS) {
                                "${game.opponentName} +${ev.pointsDelta} PTS"
                            } else {
                                "#${p?.number ?: "-"} ${p?.name ?: ""} — ${ev.type.shortLabel}"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CourtsideColors.SlateCard)
                                    .border(1.dp, CourtsideColors.SubtleBorder, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "${StatsEngine.periodLabel(ev.period)} ${StatsEngine.formatClock(ev.clockSec)}",
                                    fontFamily = DisplayFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = CourtsideColors.ScoreboardGold,
                                    modifier = Modifier.width(64.dp),
                                )
                                Text(
                                    label,
                                    fontFamily = UiFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f),
                                )
                                if (ev.pointsDelta > 0) {
                                    CourtsideTag("+${ev.pointsDelta}", if (ev.type == StatType.OPP_PTS) CourtsideColors.TextSecondary else CourtsideColors.SwishEmerald)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun BoxScoreRow(cells: List<String>, isHeader: Boolean, alt: Boolean = false) {
    val widths = listOf(34.dp, 126.dp, 42.dp, 42.dp, 42.dp, 40.dp, 40.dp, 38.dp, 38.dp, 54.dp, 54.dp, 54.dp, 46.dp)
    Row(
        modifier = Modifier
            .background(
                when {
                    isHeader -> CourtsideColors.ElevatedSlate
                    alt -> CourtsideColors.InsetPanel
                    else -> CourtsideColors.SlateCard
                },
            )
            .padding(vertical = if (isHeader) 9.dp else 8.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        cells.forEachIndexed { idx, value ->
            val w = widths.getOrElse(idx) { 44.dp }
            Text(
                text = value,
                fontFamily = if (isHeader || idx == 2 || idx == 12) DisplayFont else UiFont,
                fontWeight = if (isHeader || idx <= 2 || idx == 12) FontWeight.Bold else FontWeight.Medium,
                fontSize = if (isHeader) 12.sp else 13.sp,
                color = when {
                    isHeader -> CourtsideColors.ScoreboardGold
                    idx == 2 -> CourtsideColors.BlazeOrange
                    else -> CourtsideColors.TextPrimary
                },
                textAlign = if (idx == 1) TextAlign.Start else TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(w),
            )
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(9.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) CourtsideColors.BlazeOrange else CourtsideColors.SlateCard)
            .border(1.dp, if (selected) CourtsideColors.BlazeOrange else CourtsideColors.ChalkBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(
            label,
            fontFamily = UiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (selected) Color.White else CourtsideColors.TextSecondary,
        )
    }
}

@Composable
private fun ZoneStatCard(label: String, made: Int, attempts: Int, pct: Int, modifier: Modifier = Modifier) {
    CourtsidePanel(
        modifier = modifier,
        contentPadding = PaddingValues(10.dp),
    ) {
        Text(label.uppercase(), fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = CourtsideColors.TextMuted)
        Text("$pct%", fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = CourtsideColors.SwishEmerald)
        Text("$made / $attempts", fontFamily = UiFont, fontSize = 12.sp, color = CourtsideColors.TextSecondary)
    }
}
