package com.solosoft.hooppulse.data

import java.util.UUID

enum class StatType(val shortLabel: String, val points: Int = 0, val isShot: Boolean = false, val isMade: Boolean = false) {
    TWO_MADE("2PT", 2, true, true),
    TWO_MISS("2M", 0, true, false),
    THREE_MADE("3PT", 3, true, true),
    THREE_MISS("3M", 0, true, false),
    FT_MADE("FT", 1, false, true),
    FT_MISS("FTM", 0, false, false),
    OREB("OREB"),
    DREB("DREB"),
    AST("AST"),
    STL("STL"),
    BLK("BLK"),
    TO("TO"),
    PF("PF"),
    OPP_PTS("OPP"),
}

enum class ShotZone {
    PAINT,
    MID_RANGE,
    THREE_POINT,
}

data class Player(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val number: String,
    val position: String = "G",
)

data class Team(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val players: List<Player>,
)

data class PlayEvent(
    val id: String = UUID.randomUUID().toString(),
    val timestampMs: Long = System.currentTimeMillis(),
    val period: Int = 1,
    val clockSec: Int = 480,
    val playerId: String? = null,
    val type: StatType,
    val pointsDelta: Int = type.points,
    val courtX: Float? = null,
    val courtY: Float? = null,
    val zone: ShotZone? = null,
)

data class Game(
    val id: String = UUID.randomUUID().toString(),
    val teamId: String,
    val teamName: String,
    val opponentName: String,
    val createdAtMs: Long = System.currentTimeMillis(),
    val quarterLengthMin: Int = 8,
    val currentPeriod: Int = 1,
    val clockSecondsRemaining: Int = 480,
    val isFinished: Boolean = false,
    val roster: List<Player>,
    val events: List<PlayEvent> = emptyList(),
)

data class AppDatabase(
    val teams: List<Team> = emptyList(),
    val games: List<Game> = emptyList(),
    val activeGameId: String? = null,
)
