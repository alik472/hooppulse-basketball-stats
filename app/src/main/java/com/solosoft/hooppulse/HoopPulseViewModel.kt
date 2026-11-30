package com.solosoft.hooppulse

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.solosoft.hooppulse.billing.FreeTierLimits
import com.solosoft.hooppulse.data.AppDatabase
import com.solosoft.hooppulse.data.CourtGeometry
import com.solosoft.hooppulse.data.Game
import com.solosoft.hooppulse.data.GameRepository
import com.solosoft.hooppulse.data.PlayEvent
import com.solosoft.hooppulse.data.Player
import com.solosoft.hooppulse.data.ShotZone
import com.solosoft.hooppulse.data.StatType
import com.solosoft.hooppulse.data.Team
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HoopPulseViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = GameRepository(app)

    private val _db = MutableStateFlow(repo.load())
    val db: StateFlow<AppDatabase> = _db.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _viewingGameId = MutableStateFlow<String?>(null)
    val viewingGameId: StateFlow<String?> = _viewingGameId.asStateFlow()

    private val _selectedPlayerId = MutableStateFlow<String?>(null)
    val selectedPlayerId: StateFlow<String?> = _selectedPlayerId.asStateFlow()

    private val _clockRunning = MutableStateFlow(false)
    val clockRunning: StateFlow<Boolean> = _clockRunning.asStateFlow()

    private var clockJob: Job? = null

    init {
        syncSelectedPlayer()
    }

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    fun openGameDetail(gameId: String) {
        _viewingGameId.value = gameId
    }

    fun closeGameDetail() {
        _viewingGameId.value = null
    }

    fun selectPlayer(playerId: String) {
        _selectedPlayerId.value = playerId
    }

    fun activeGame(): Game? {
        val current = _db.value
        val byId = current.activeGameId?.let { id -> current.games.firstOrNull { it.id == id } }
        return byId ?: current.games.firstOrNull { !it.isFinished }
    }

    fun canCreateNewGame(isPro: Boolean): Boolean =
        isPro || _db.value.games.size < FreeTierLimits.MAX_FREE_GAMES

    fun canCreateNewTeam(isPro: Boolean): Boolean =
        isPro || _db.value.teams.size < FreeTierLimits.MAX_FREE_TEAMS

    fun startNewGame(teamId: String, opponentName: String, quarterLengthMin: Int) {
        val team = _db.value.teams.firstOrNull { it.id == teamId } ?: _db.value.teams.first()
        val game = Game(
            teamId = team.id,
            teamName = team.name,
            opponentName = opponentName.trim().ifBlank { "Visitors" },
            quarterLengthMin = quarterLengthMin.coerceIn(4, 20),
            currentPeriod = 1,
            clockSecondsRemaining = quarterLengthMin.coerceIn(4, 20) * 60,
            isFinished = false,
            roster = team.players,
        )
        stopClock()
        updateDb { old ->
            old.copy(
                games = listOf(game) + old.games,
                activeGameId = game.id,
            )
        }
        _selectedPlayerId.value = game.roster.firstOrNull()?.id
        _viewingGameId.value = null
        _selectedTab.value = 1
    }

    fun quickTipOff() {
        val team = _db.value.teams.firstOrNull() ?: GameRepository.defaultStarterTeam()
        startNewGame(team.id, "Rivals", 8)
    }

    fun loadDemoGame() {
        val team = _db.value.teams.firstOrNull() ?: GameRepository.defaultStarterTeam()
        val demo = GameRepository.createDemoGame(team)
        updateDb { old ->
            old.copy(games = listOf(demo) + old.games)
        }
        _viewingGameId.value = demo.id
    }

    fun resumeGame(gameId: String) {
        stopClock()
        updateDb { old ->
            old.copy(
                games = old.games.map { if (it.id == gameId) it.copy(isFinished = false) else it },
                activeGameId = gameId,
            )
        }
        syncSelectedPlayer()
        _viewingGameId.value = null
        _selectedTab.value = 1
    }

    fun logStat(type: StatType) {
        val game = activeGame() ?: return
        val playerId = _selectedPlayerId.value ?: game.roster.firstOrNull()?.id ?: return
        val zone = when (type) {
            StatType.THREE_MADE, StatType.THREE_MISS -> ShotZone.THREE_POINT
            StatType.TWO_MADE, StatType.TWO_MISS -> ShotZone.PAINT
            else -> null
        }
        val ev = PlayEvent(
            period = game.currentPeriod,
            clockSec = game.clockSecondsRemaining,
            playerId = playerId,
            type = type,
            pointsDelta = type.points,
            zone = zone,
        )
        appendEvent(game.id, ev)
    }

    fun logCourtShot(normX: Float, normY: Float, made: Boolean) {
        val game = activeGame() ?: return
        val playerId = _selectedPlayerId.value ?: game.roster.firstOrNull()?.id ?: return
        val zone = CourtGeometry.classifyZone(normX, normY)
        val type = when {
            zone == ShotZone.THREE_POINT && made -> StatType.THREE_MADE
            zone == ShotZone.THREE_POINT && !made -> StatType.THREE_MISS
            made -> StatType.TWO_MADE
            else -> StatType.TWO_MISS
        }
        val ev = PlayEvent(
            period = game.currentPeriod,
            clockSec = game.clockSecondsRemaining,
            playerId = playerId,
            type = type,
            pointsDelta = type.points,
            courtX = normX,
            courtY = normY,
            zone = zone,
        )
        appendEvent(game.id, ev)
    }

    fun logOpponentPoints(points: Int) {
        val game = activeGame() ?: return
        val ev = PlayEvent(
            period = game.currentPeriod,
            clockSec = game.clockSecondsRemaining,
            playerId = null,
            type = StatType.OPP_PTS,
            pointsDelta = points,
        )
        appendEvent(game.id, ev)
    }

    fun undoLastPlay() {
        val game = activeGame() ?: return
        if (game.events.isEmpty()) return
        updateDb { old ->
            old.copy(
                games = old.games.map { g ->
                    if (g.id == game.id) g.copy(events = g.events.dropLast(1)) else g
                },
            )
        }
    }

    fun toggleClock() {
        val game = activeGame() ?: return
        if (_clockRunning.value) {
            stopClock()
        } else {
            if (game.clockSecondsRemaining <= 0) {
                resetPeriodClock()
            }
            _clockRunning.value = true
            clockJob?.cancel()
            clockJob = viewModelScope.launch {
                while (_clockRunning.value) {
                    delay(1000L)
                    val cur = activeGame()
                    if (cur == null || cur.clockSecondsRemaining <= 0) {
                        stopClock()
                        break
                    }
                    updateDb { old ->
                        old.copy(
                            games = old.games.map { g ->
                                if (g.id == cur.id) g.copy(clockSecondsRemaining = (g.clockSecondsRemaining - 1).coerceAtLeast(0)) else g
                            },
                        )
                    }
                }
            }
        }
    }

    fun resetPeriodClock() {
        val game = activeGame() ?: return
        stopClock()
        updateDb { old ->
            old.copy(
                games = old.games.map { g ->
                    if (g.id == game.id) g.copy(clockSecondsRemaining = g.quarterLengthMin * 60) else g
                },
            )
        }
    }

    fun advancePeriod() {
        val game = activeGame() ?: return
        stopClock()
        val next = if (game.currentPeriod >= 6) 1 else game.currentPeriod + 1
        val nextClock = if (next <= 4) game.quarterLengthMin * 60 else 5 * 60
        updateDb { old ->
            old.copy(
                games = old.games.map { g ->
                    if (g.id == game.id) g.copy(currentPeriod = next, clockSecondsRemaining = nextClock) else g
                },
            )
        }
    }

    fun finishActiveGame() {
        val game = activeGame() ?: return
        stopClock()
        updateDb { old ->
            old.copy(
                games = old.games.map { g -> if (g.id == game.id) g.copy(isFinished = true) else g },
                activeGameId = null,
            )
        }
        _viewingGameId.value = game.id
        _selectedTab.value = 0
    }

    fun deleteGame(gameId: String) {
        if (_db.value.activeGameId == gameId) stopClock()
        updateDb { old ->
            old.copy(
                games = old.games.filterNot { it.id == gameId },
                activeGameId = if (old.activeGameId == gameId) null else old.activeGameId,
            )
        }
        if (_viewingGameId.value == gameId) _viewingGameId.value = null
    }

    fun addTeam(name: String) {
        val clean = name.trim()
        if (clean.isBlank()) return
        val newTeam = Team(
            name = clean,
            players = listOf(
                Player(name = "Player 1", number = "1", position = "PG"),
                Player(name = "Player 2", number = "5", position = "SG"),
                Player(name = "Player 3", number = "12", position = "SF"),
                Player(name = "Player 4", number = "24", position = "PF"),
                Player(name = "Player 5", number = "33", position = "C"),
            ),
        )
        updateDb { old -> old.copy(teams = old.teams + newTeam) }
    }

    fun addPlayer(teamId: String, name: String, number: String, position: String) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val cleanNum = number.trim().ifBlank { "0" }.take(3)
        val newPlayer = Player(name = cleanName, number = cleanNum, position = position)
        updateDb { old ->
            old.copy(
                teams = old.teams.map { t ->
                    if (t.id == teamId) t.copy(players = t.players + newPlayer) else t
                },
                games = old.games.map { g ->
                    if (g.teamId == teamId && !g.isFinished) g.copy(roster = g.roster + newPlayer) else g
                },
            )
        }
    }

    fun removePlayer(teamId: String, playerId: String) {
        updateDb { old ->
            old.copy(
                teams = old.teams.map { t ->
                    if (t.id == teamId && t.players.size > 1) {
                        t.copy(players = t.players.filterNot { it.id == playerId })
                    } else t
                },
            )
        }
    }

    private fun appendEvent(gameId: String, ev: PlayEvent) {
        updateDb { old ->
            old.copy(
                games = old.games.map { g ->
                    if (g.id == gameId) g.copy(events = g.events + ev) else g
                },
            )
        }
    }

    private fun stopClock() {
        _clockRunning.value = false
        clockJob?.cancel()
        clockJob = null
    }

    private fun syncSelectedPlayer() {
        val g = activeGame()
        if (g != null && g.roster.none { it.id == _selectedPlayerId.value }) {
            _selectedPlayerId.value = g.roster.firstOrNull()?.id
        }
    }

    private fun updateDb(transform: (AppDatabase) -> AppDatabase) {
        val next = transform(_db.value)
        _db.value = next
        repo.save(next)
    }
}
