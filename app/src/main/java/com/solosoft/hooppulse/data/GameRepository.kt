package com.solosoft.hooppulse.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class GameRepository(private val dbFile: File) {

    constructor(context: Context) : this(File(context.filesDir, "hooppulse_db.json"))

    fun load(): AppDatabase {
        if (!dbFile.exists()) return createInitialDefaultDb()
        return runCatching {
            val raw = dbFile.readText()
            if (raw.isBlank()) createInitialDefaultDb() else decode(raw)
        }.getOrElse { createInitialDefaultDb() }
    }

    fun save(db: AppDatabase) {
        dbFile.parentFile?.mkdirs()
        val tmp = File(dbFile.parentFile, "${dbFile.name}.tmp")
        tmp.writeText(encode(db))
        if (!tmp.renameTo(dbFile)) {
            dbFile.writeText(tmp.readText())
            tmp.delete()
        }
    }

    companion object {
        fun defaultStarterTeam(): Team = Team(
            id = "team-hawks",
            name = "Metro Hawks",
            players = listOf(
                Player("p-1", "Marcus Cole", "4", "PG"),
                Player("p-2", "Devon Brooks", "11", "SG"),
                Player("p-3", "Liam Carter", "23", "SF"),
                Player("p-4", "Noah Reed", "34", "PF"),
                Player("p-5", "Jalen Ortiz", "50", "C"),
                Player("p-6", "Caleb Shaw", "7", "G"),
                Player("p-7", "Eli Vance", "15", "F"),
            ),
        )

        fun createInitialDefaultDb(): AppDatabase = AppDatabase(
            teams = listOf(defaultStarterTeam()),
            games = emptyList(),
            activeGameId = null,
        )

        fun createDemoGame(team: Team): Game {
            val p = team.players
            fun pId(idx: Int) = p.getOrElse(idx) { p.first() }.id
            val events = mutableListOf<PlayEvent>()
            var ts = System.currentTimeMillis() - 3_600_000L

            fun shot(period: Int, clock: Int, idx: Int, x: Float, y: Float, made: Boolean) {
                val zone = CourtGeometry.classifyZone(x, y)
                val type = when {
                    zone == ShotZone.THREE_POINT && made -> StatType.THREE_MADE
                    zone == ShotZone.THREE_POINT && !made -> StatType.THREE_MISS
                    made -> StatType.TWO_MADE
                    else -> StatType.TWO_MISS
                }
                events += PlayEvent(
                    timestampMs = ts,
                    period = period,
                    clockSec = clock,
                    playerId = pId(idx),
                    type = type,
                    pointsDelta = type.points,
                    courtX = x,
                    courtY = y,
                    zone = zone,
                )
                ts += 15_000L
            }

            fun stat(period: Int, clock: Int, idx: Int, type: StatType) {
                events += PlayEvent(
                    timestampMs = ts,
                    period = period,
                    clockSec = clock,
                    playerId = pId(idx),
                    type = type,
                    pointsDelta = type.points,
                )
                ts += 8_000L
            }

            fun opp(period: Int, clock: Int, pts: Int) {
                events += PlayEvent(
                    timestampMs = ts,
                    period = period,
                    clockSec = clock,
                    playerId = null,
                    type = StatType.OPP_PTS,
                    pointsDelta = pts,
                )
                ts += 12_000L
            }

            // Q1
            shot(1, 445, 2, 0.48f, 0.21f, true)
            stat(1, 444, 0, StatType.AST)
            opp(1, 420, 2)
            shot(1, 395, 1, 0.06f, 0.18f, true) // corner 3
            stat(1, 394, 0, StatType.AST)
            shot(1, 355, 3, 0.54f, 0.26f, false)
            stat(1, 352, 4, StatType.OREB)
            shot(1, 350, 4, 0.52f, 0.17f, true)
            opp(1, 310, 3)
            shot(1, 270, 0, 0.22f, 0.56f, true) // wing 3
            stat(1, 240, 2, StatType.STL)
            shot(1, 232, 2, 0.46f, 0.19f, true)
            opp(1, 180, 6)
            stat(1, 140, 3, StatType.DREB)
            shot(1, 110, 1, 0.80f, 0.52f, false)
            opp(1, 60, 4)

            // Q2
            shot(2, 450, 0, 0.50f, 0.62f, true) // top 3
            stat(2, 420, 4, StatType.BLK)
            stat(2, 418, 4, StatType.DREB)
            shot(2, 385, 2, 0.30f, 0.35f, true) // mid-range
            opp(2, 340, 7)
            shot(2, 300, 3, 0.55f, 0.24f, true)
            stat(2, 299, 0, StatType.AST)
            stat(2, 260, 1, StatType.FT_MADE)
            stat(2, 260, 1, StatType.FT_MADE)
            shot(2, 210, 5, 0.94f, 0.19f, true) // right corner 3
            stat(2, 180, 3, StatType.PF)
            opp(2, 130, 8)
            shot(2, 75, 2, 0.72f, 0.34f, false)
            stat(2, 50, 0, StatType.TO)

            // Q3
            shot(3, 440, 2, 0.51f, 0.20f, true)
            stat(3, 439, 1, StatType.AST)
            shot(3, 400, 1, 0.18f, 0.50f, true) // wing 3
            stat(3, 360, 4, StatType.DREB)
            opp(3, 330, 9)
            shot(3, 290, 4, 0.44f, 0.25f, true)
            shot(3, 250, 0, 0.68f, 0.56f, false)
            stat(3, 220, 2, StatType.DREB)
            shot(3, 195, 2, 0.49f, 0.18f, true)
            stat(3, 195, 2, StatType.FT_MADE)
            opp(3, 130, 7)
            shot(3, 80, 6, 0.38f, 0.31f, true)
            stat(3, 40, 4, StatType.PF)

            // Q4 crunch time
            shot(4, 430, 0, 0.78f, 0.53f, true) // wing 3
            stat(4, 400, 3, StatType.STL)
            shot(4, 388, 2, 0.52f, 0.19f, true)
            opp(4, 340, 8)
            shot(4, 295, 1, 0.50f, 0.63f, true) // top 3
            stat(4, 294, 0, StatType.AST)
            shot(4, 240, 3, 0.58f, 0.28f, false)
            stat(4, 238, 4, StatType.OREB)
            shot(4, 235, 4, 0.53f, 0.18f, true)
            opp(4, 180, 7)
            shot(4, 120, 2, 0.27f, 0.38f, true) // mid-range
            stat(4, 85, 2, StatType.FT_MADE)
            stat(4, 85, 2, StatType.FT_MISS)
            stat(4, 82, 3, StatType.DREB)
            opp(4, 45, 5)
            stat(4, 18, 0, StatType.FT_MADE)
            stat(4, 18, 0, StatType.FT_MADE)

            return Game(
                teamId = team.id,
                teamName = team.name,
                opponentName = "Ridgeview Prep",
                quarterLengthMin = 8,
                currentPeriod = 4,
                clockSecondsRemaining = 0,
                isFinished = true,
                roster = team.players,
                events = events,
            )
        }

        fun encode(db: AppDatabase): String {
            val root = JSONObject()
            root.put("activeGameId", db.activeGameId ?: JSONObject.NULL)

            val teamsArr = JSONArray()
            for (t in db.teams) {
                val tj = JSONObject().put("id", t.id).put("name", t.name)
                val pj = JSONArray()
                for (p in t.players) {
                    pj.put(JSONObject().put("id", p.id).put("name", p.name).put("number", p.number).put("position", p.position))
                }
                tj.put("players", pj)
                teamsArr.put(tj)
            }
            root.put("teams", teamsArr)

            val gamesArr = JSONArray()
            for (g in db.games) {
                val gj = JSONObject()
                    .put("id", g.id)
                    .put("teamId", g.teamId)
                    .put("teamName", g.teamName)
                    .put("opponentName", g.opponentName)
                    .put("createdAtMs", g.createdAtMs)
                    .put("quarterLengthMin", g.quarterLengthMin)
                    .put("currentPeriod", g.currentPeriod)
                    .put("clockSecondsRemaining", g.clockSecondsRemaining)
                    .put("isFinished", g.isFinished)

                val rosterArr = JSONArray()
                for (p in g.roster) {
                    rosterArr.put(JSONObject().put("id", p.id).put("name", p.name).put("number", p.number).put("position", p.position))
                }
                gj.put("roster", rosterArr)

                val evArr = JSONArray()
                for (e in g.events) {
                    val ej = JSONObject()
                        .put("id", e.id)
                        .put("timestampMs", e.timestampMs)
                        .put("period", e.period)
                        .put("clockSec", e.clockSec)
                        .put("playerId", e.playerId ?: JSONObject.NULL)
                        .put("type", e.type.name)
                        .put("pointsDelta", e.pointsDelta)
                    if (e.courtX != null) ej.put("courtX", e.courtX.toDouble())
                    if (e.courtY != null) ej.put("courtY", e.courtY.toDouble())
                    if (e.zone != null) ej.put("zone", e.zone.name)
                    evArr.put(ej)
                }
                gj.put("events", evArr)
                gamesArr.put(gj)
            }
            root.put("games", gamesArr)
            return root.toString()
        }

        fun decode(raw: String): AppDatabase {
            val root = JSONObject(raw)
            val activeGameId = if (root.isNull("activeGameId")) null else root.optString("activeGameId").ifBlank { null }

            val teams = mutableListOf<Team>()
            val teamsArr = root.optJSONArray("teams") ?: JSONArray()
            for (i in 0 until teamsArr.length()) {
                val tj = teamsArr.getJSONObject(i)
                val players = decodePlayers(tj.optJSONArray("players") ?: JSONArray())
                teams += Team(id = tj.getString("id"), name = tj.getString("name"), players = players)
            }

            val games = mutableListOf<Game>()
            val gamesArr = root.optJSONArray("games") ?: JSONArray()
            for (i in 0 until gamesArr.length()) {
                val gj = gamesArr.getJSONObject(i)
                val roster = decodePlayers(gj.optJSONArray("roster") ?: JSONArray())
                val events = mutableListOf<PlayEvent>()
                val evArr = gj.optJSONArray("events") ?: JSONArray()
                for (j in 0 until evArr.length()) {
                    val ej = evArr.getJSONObject(j)
                    val type = runCatching { StatType.valueOf(ej.getString("type")) }.getOrNull() ?: continue
                    val zone = if (ej.has("zone") && !ej.isNull("zone")) {
                        runCatching { ShotZone.valueOf(ej.getString("zone")) }.getOrNull()
                    } else null
                    events += PlayEvent(
                        id = ej.getString("id"),
                        timestampMs = ej.optLong("timestampMs", 0L),
                        period = ej.optInt("period", 1),
                        clockSec = ej.optInt("clockSec", 480),
                        playerId = if (ej.isNull("playerId")) null else ej.optString("playerId").ifBlank { null },
                        type = type,
                        pointsDelta = ej.optInt("pointsDelta", type.points),
                        courtX = if (ej.has("courtX") && !ej.isNull("courtX")) ej.getDouble("courtX").toFloat() else null,
                        courtY = if (ej.has("courtY") && !ej.isNull("courtY")) ej.getDouble("courtY").toFloat() else null,
                        zone = zone,
                    )
                }
                games += Game(
                    id = gj.getString("id"),
                    teamId = gj.getString("teamId"),
                    teamName = gj.getString("teamName"),
                    opponentName = gj.getString("opponentName"),
                    createdAtMs = gj.optLong("createdAtMs", 0L),
                    quarterLengthMin = gj.optInt("quarterLengthMin", 8),
                    currentPeriod = gj.optInt("currentPeriod", 1),
                    clockSecondsRemaining = gj.optInt("clockSecondsRemaining", 480),
                    isFinished = gj.optBoolean("isFinished", false),
                    roster = roster,
                    events = events,
                )
            }

            return AppDatabase(
                teams = if (teams.isEmpty()) listOf(defaultStarterTeam()) else teams,
                games = games,
                activeGameId = activeGameId,
            )
        }

        private fun decodePlayers(arr: JSONArray): List<Player> {
            val out = mutableListOf<Player>()
            for (i in 0 until arr.length()) {
                val pj = arr.getJSONObject(i)
                out += Player(
                    id = pj.getString("id"),
                    name = pj.getString("name"),
                    number = pj.optString("number", "0"),
                    position = pj.optString("position", "G"),
                )
            }
            return out
        }
    }
}
