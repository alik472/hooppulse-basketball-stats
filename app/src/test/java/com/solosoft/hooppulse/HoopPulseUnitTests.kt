package com.solosoft.hooppulse

import com.revenuecat.purchases.PackageType
import com.solosoft.hooppulse.billing.PaywallCopy
import com.solosoft.hooppulse.data.AppDatabase
import com.solosoft.hooppulse.data.CourtGeometry
import com.solosoft.hooppulse.data.Game
import com.solosoft.hooppulse.data.GameRepository
import com.solosoft.hooppulse.data.PlayEvent
import com.solosoft.hooppulse.data.ShotZone
import com.solosoft.hooppulse.data.StatType
import com.solosoft.hooppulse.data.StatsEngine
import com.solosoft.hooppulse.export.GameExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HoopPulseUnitTests {

    @Test
    fun courtGeometryClassifiesZonesAccurately() {
        assertEquals(ShotZone.PAINT, CourtGeometry.classifyZone(0.50f, 0.22f))
        assertEquals(ShotZone.MID_RANGE, CourtGeometry.classifyZone(0.25f, 0.30f))
        assertEquals(ShotZone.THREE_POINT, CourtGeometry.classifyZone(0.05f, 0.18f)) // left corner 3
        assertEquals(ShotZone.THREE_POINT, CourtGeometry.classifyZone(0.95f, 0.20f)) // right corner 3
        assertEquals(ShotZone.THREE_POINT, CourtGeometry.classifyZone(0.50f, 0.65f)) // top of key 3
        assertTrue(CourtGeometry.isThreePointer(0.50f, 0.65f))
        assertFalse(CourtGeometry.isThreePointer(0.50f, 0.20f))
    }

    @Test
    fun statsEngineComputesBoxScoreAndEfficiency() {
        val team = GameRepository.defaultStarterTeam()
        val p1 = team.players[0]
        val p2 = team.players[1]
        val game = Game(
            teamId = team.id,
            teamName = team.name,
            opponentName = "Tigers",
            currentPeriod = 1,
            roster = team.players,
            events = listOf(
                PlayEvent(period = 1, playerId = p1.id, type = StatType.TWO_MADE, pointsDelta = 2, courtX = 0.50f, courtY = 0.20f, zone = ShotZone.PAINT),
                PlayEvent(period = 1, playerId = p1.id, type = StatType.THREE_MADE, pointsDelta = 3, courtX = 0.50f, courtY = 0.65f, zone = ShotZone.THREE_POINT),
                PlayEvent(period = 1, playerId = p1.id, type = StatType.THREE_MISS, pointsDelta = 0, courtX = 0.06f, courtY = 0.20f, zone = ShotZone.THREE_POINT),
                PlayEvent(period = 1, playerId = p1.id, type = StatType.DREB),
                PlayEvent(period = 1, playerId = p1.id, type = StatType.AST),
                PlayEvent(period = 1, playerId = p2.id, type = StatType.FT_MADE, pointsDelta = 1),
                PlayEvent(period = 1, playerId = p2.id, type = StatType.PF),
                PlayEvent(period = 1, playerId = null, type = StatType.OPP_PTS, pointsDelta = 4),
            ),
        )

        val summary = StatsEngine.summarizeGame(game)
        assertEquals(6, summary.homeScore)
        assertEquals(4, summary.oppScore)
        assertEquals(1, summary.currentPeriodFouls)
        assertEquals(2, summary.fgm)
        assertEquals(3, summary.fga)
        assertEquals(67, summary.fgPct)

        val line1 = summary.playerLines.first { it.player.id == p1.id }
        assertEquals(5, line1.pts)
        assertEquals(1, line1.reb)
        assertEquals(1, line1.ast)
        // EFF = 5 + 1 + 1 - 1 missed FG = 6
        assertEquals(6, line1.eff)
        assertEquals(p1.id, summary.mvp?.player?.id)
    }

    @Test
    fun repositoryJsonRoundTripPreservesDemoGame() {
        val team = GameRepository.defaultStarterTeam()
        val demo = GameRepository.createDemoGame(team)
        val original = AppDatabase(teams = listOf(team), games = listOf(demo), activeGameId = demo.id)

        val encoded = GameRepository.encode(original)
        val decoded = GameRepository.decode(encoded)

        assertEquals(1, decoded.teams.size)
        assertEquals(1, decoded.games.size)
        assertEquals(demo.id, decoded.activeGameId)
        assertEquals(demo.events.size, decoded.games.first().events.size)

        val origSummary = StatsEngine.summarizeGame(demo)
        val decSummary = StatsEngine.summarizeGame(decoded.games.first())
        assertEquals(origSummary.homeScore, decSummary.homeScore)
        assertEquals(origSummary.oppScore, decSummary.oppScore)
    }

    @Test
    fun csvExportContainsHeaderAndTeamTotals() {
        val team = GameRepository.defaultStarterTeam()
        val demo = GameRepository.createDemoGame(team)
        val csv = GameExporter.buildCsvContent(demo)
        assertTrue(csv.contains("Number,Player,Pos,PTS,REB"))
        assertTrue(csv.contains("TEAM TOTALS"))
        assertTrue(csv.contains("Marcus Cole"))
    }

    @Test
    fun paywallCopySortsAnnualFirstAndCalculatesSavings() {
        val sorted = listOf(PackageType.LIFETIME, PackageType.MONTHLY, PackageType.ANNUAL)
            .sortedBy { PaywallCopy.sortOrder(it) }
        assertEquals(listOf(PackageType.ANNUAL, PackageType.MONTHLY, PackageType.LIFETIME), sorted)
        assertEquals(0, PaywallCopy.defaultSelectedIndex(sorted))

        val savings = PaywallCopy.savingsPercent(4_990_000L, 24_990_000L)
        assertEquals(58, savings)
        val copy = PaywallCopy.forPlan(PackageType.ANNUAL, "$24.99", 4_990_000L, 24_990_000L)
        assertEquals("SAVE 58%", copy.badge)
        assertNotNull(copy.ctaLabel)
    }
}
