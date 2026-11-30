package com.solosoft.hooppulse.data

import kotlin.math.roundToInt

data class PlayerBoxLine(
    val player: Player,
    val pts: Int = 0,
    val fgm: Int = 0,
    val fga: Int = 0,
    val tpm: Int = 0,
    val tpa: Int = 0,
    val ftm: Int = 0,
    val fta: Int = 0,
    val oreb: Int = 0,
    val dreb: Int = 0,
    val ast: Int = 0,
    val stl: Int = 0,
    val blk: Int = 0,
    val tov: Int = 0,
    val pf: Int = 0,
) {
    val reb: Int get() = oreb + dreb
    val fgPct: Int get() = if (fga > 0) ((fgm * 100.0) / fga).roundToInt() else 0
    val tpPct: Int get() = if (tpa > 0) ((tpm * 100.0) / tpa).roundToInt() else 0
    val ftPct: Int get() = if (fta > 0) ((ftm * 100.0) / fta).roundToInt() else 0
    val eff: Int get() = pts + reb + ast + stl + blk - (fga - fgm) - (fta - ftm) - tov
}

data class ZoneStat(
    val zone: ShotZone,
    val made: Int = 0,
    val attempts: Int = 0,
) {
    val pct: Int get() = if (attempts > 0) ((made * 100.0) / attempts).roundToInt() else 0
}

data class TeamGameSummary(
    val homeScore: Int,
    val oppScore: Int,
    val fgm: Int,
    val fga: Int,
    val tpm: Int,
    val tpa: Int,
    val ftm: Int,
    val fta: Int,
    val reb: Int,
    val ast: Int,
    val stl: Int,
    val blk: Int,
    val tov: Int,
    val pf: Int,
    val currentPeriodFouls: Int,
    val playerLines: List<PlayerBoxLine>,
    val zoneStats: Map<ShotZone, ZoneStat>,
    val mvp: PlayerBoxLine?,
) {
    val fgPct: Int get() = if (fga > 0) ((fgm * 100.0) / fga).roundToInt() else 0
    val tpPct: Int get() = if (tpa > 0) ((tpm * 100.0) / tpa).roundToInt() else 0
    val ftPct: Int get() = if (fta > 0) ((ftm * 100.0) / fta).roundToInt() else 0
}

data class SeasonPlayerLine(
    val playerName: String,
    val jersey: String,
    val teamName: String,
    val gamesPlayed: Int,
    val totalPts: Int,
    val totalReb: Int,
    val totalAst: Int,
    val totalStl: Int,
    val totalBlk: Int,
    val fgm: Int,
    val fga: Int,
    val tpm: Int,
    val tpa: Int,
    val ftm: Int,
    val fta: Int,
    val totalEff: Int,
) {
    val ppg: Double get() = if (gamesPlayed > 0) totalPts.toDouble() / gamesPlayed else 0.0
    val rpg: Double get() = if (gamesPlayed > 0) totalReb.toDouble() / gamesPlayed else 0.0
    val apg: Double get() = if (gamesPlayed > 0) totalAst.toDouble() / gamesPlayed else 0.0
    val effAvg: Double get() = if (gamesPlayed > 0) totalEff.toDouble() / gamesPlayed else 0.0
    val fgPct: Int get() = if (fga > 0) ((fgm * 100.0) / fga).roundToInt() else 0
    val tpPct: Int get() = if (tpa > 0) ((tpm * 100.0) / tpa).roundToInt() else 0
}

data class SeasonOverview(
    val gamesCount: Int,
    val wins: Int,
    val losses: Int,
    val ties: Int,
    val avgPointsFor: Double,
    val avgPointsAgainst: Double,
    val leaders: List<SeasonPlayerLine>,
)

object StatsEngine {
    fun summarizeGame(game: Game): TeamGameSummary {
        val map = game.roster.associate { it.id to MutableLine(it) }.toMutableMap()
        var oppScore = 0
        var currentPeriodFouls = 0
        val zoneMade = mutableMapOf(ShotZone.PAINT to 0, ShotZone.MID_RANGE to 0, ShotZone.THREE_POINT to 0)
        val zoneAtt = mutableMapOf(ShotZone.PAINT to 0, ShotZone.MID_RANGE to 0, ShotZone.THREE_POINT to 0)

        for (ev in game.events) {
            if (ev.type == StatType.OPP_PTS) {
                oppScore += ev.pointsDelta
                continue
            }
            val line = ev.playerId?.let { map[it] } ?: continue
            when (ev.type) {
                StatType.TWO_MADE -> { line.pts += 2; line.fgm++; line.fga++ }
                StatType.TWO_MISS -> { line.fga++ }
                StatType.THREE_MADE -> { line.pts += 3; line.fgm++; line.fga++; line.tpm++; line.tpa++ }
                StatType.THREE_MISS -> { line.fga++; line.tpa++ }
                StatType.FT_MADE -> { line.pts += 1; line.ftm++; line.fta++ }
                StatType.FT_MISS -> { line.fta++ }
                StatType.OREB -> line.oreb++
                StatType.DREB -> line.dreb++
                StatType.AST -> line.ast++
                StatType.STL -> line.stl++
                StatType.BLK -> line.blk++
                StatType.TO -> line.tov++
                StatType.PF -> {
                    line.pf++
                    if (ev.period == game.currentPeriod) currentPeriodFouls++
                }
                StatType.OPP_PTS -> Unit
            }
            if (ev.type.isShot) {
                val zone = ev.zone ?: when (ev.type) {
                    StatType.THREE_MADE, StatType.THREE_MISS -> ShotZone.THREE_POINT
                    else -> if (ev.courtX != null && ev.courtY != null) CourtGeometry.classifyZone(ev.courtX, ev.courtY) else ShotZone.PAINT
                }
                zoneAtt[zone] = (zoneAtt[zone] ?: 0) + 1
                if (ev.type.isMade) zoneMade[zone] = (zoneMade[zone] ?: 0) + 1
            }
        }

        val lines = map.values
            .map { it.toImmutable() }
            .sortedWith(compareByDescending<PlayerBoxLine> { it.pts }.thenByDescending { it.eff }.thenBy { it.player.number.toIntOrNull() ?: 999 })

        val homeScore = lines.sumOf { it.pts }
        val zoneStats = ShotZone.entries.associateWith { z ->
            ZoneStat(z, zoneMade[z] ?: 0, zoneAtt[z] ?: 0)
        }
        val mvp = lines.maxByOrNull { it.eff * 10 + it.pts }?.takeIf { it.pts > 0 || it.reb > 0 || it.ast > 0 }

        return TeamGameSummary(
            homeScore = homeScore,
            oppScore = oppScore,
            fgm = lines.sumOf { it.fgm },
            fga = lines.sumOf { it.fga },
            tpm = lines.sumOf { it.tpm },
            tpa = lines.sumOf { it.tpa },
            ftm = lines.sumOf { it.ftm },
            fta = lines.sumOf { it.fta },
            reb = lines.sumOf { it.reb },
            ast = lines.sumOf { it.ast },
            stl = lines.sumOf { it.stl },
            blk = lines.sumOf { it.blk },
            tov = lines.sumOf { it.tov },
            pf = lines.sumOf { it.pf },
            currentPeriodFouls = currentPeriodFouls,
            playerLines = lines,
            zoneStats = zoneStats,
            mvp = mvp,
        )
    }

    fun summarizeSeason(games: List<Game>): SeasonOverview {
        if (games.isEmpty()) return SeasonOverview(0, 0, 0, 0, 0.0, 0.0, emptyList())
        var wins = 0
        var losses = 0
        var ties = 0
        var pfSum = 0
        var paSum = 0

        data class Acc(
            val name: String,
            val jersey: String,
            val team: String,
            var gp: Int = 0,
            var pts: Int = 0,
            var reb: Int = 0,
            var ast: Int = 0,
            var stl: Int = 0,
            var blk: Int = 0,
            var fgm: Int = 0,
            var fga: Int = 0,
            var tpm: Int = 0,
            var tpa: Int = 0,
            var ftm: Int = 0,
            var fta: Int = 0,
            var eff: Int = 0,
        )

        val playerAcc = linkedMapOf<String, Acc>()
        for (game in games) {
            val s = summarizeGame(game)
            pfSum += s.homeScore
            paSum += s.oppScore
            when {
                s.homeScore > s.oppScore -> wins++
                s.homeScore < s.oppScore -> losses++
                else -> ties++
            }
            for (line in s.playerLines) {
                val key = "${game.teamId}:${line.player.id}"
                val acc = playerAcc.getOrPut(key) {
                    Acc(line.player.name, line.player.number, game.teamName)
                }
                acc.gp++
                acc.pts += line.pts
                acc.reb += line.reb
                acc.ast += line.ast
                acc.stl += line.stl
                acc.blk += line.blk
                acc.fgm += line.fgm
                acc.fga += line.fga
                acc.tpm += line.tpm
                acc.tpa += line.tpa
                acc.ftm += line.ftm
                acc.fta += line.fta
                acc.eff += line.eff
            }
        }

        val leaders = playerAcc.values.map {
            SeasonPlayerLine(
                playerName = it.name,
                jersey = it.jersey,
                teamName = it.team,
                gamesPlayed = it.gp,
                totalPts = it.pts,
                totalReb = it.reb,
                totalAst = it.ast,
                totalStl = it.stl,
                totalBlk = it.blk,
                fgm = it.fgm,
                fga = it.fga,
                tpm = it.tpm,
                tpa = it.tpa,
                ftm = it.ftm,
                fta = it.fta,
                totalEff = it.eff,
            )
        }.sortedWith(compareByDescending<SeasonPlayerLine> { it.ppg }.thenByDescending { it.effAvg })

        return SeasonOverview(
            gamesCount = games.size,
            wins = wins,
            losses = losses,
            ties = ties,
            avgPointsFor = pfSum.toDouble() / games.size,
            avgPointsAgainst = paSum.toDouble() / games.size,
            leaders = leaders,
        )
    }

    fun formatClock(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val m = safe / 60
        val s = safe % 60
        return "%d:%02d".format(m, s)
    }

    fun periodLabel(period: Int): String = if (period <= 4) "Q$period" else "OT${period - 4}"

    private class MutableLine(val player: Player) {
        var pts = 0; var fgm = 0; var fga = 0; var tpm = 0; var tpa = 0
        var ftm = 0; var fta = 0; var oreb = 0; var dreb = 0; var ast = 0
        var stl = 0; var blk = 0; var tov = 0; var pf = 0

        fun toImmutable() = PlayerBoxLine(player, pts, fgm, fga, tpm, tpa, ftm, fta, oreb, dreb, ast, stl, blk, tov, pf)
    }
}
