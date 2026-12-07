package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsManager
import com.example.data.DragonTigerRepository
import com.example.data.PlayerStatsEntity
import com.example.data.RoundHistoryEntity
import com.example.model.BetAction
import com.example.model.BetZone
import com.example.model.ChipDenomination
import com.example.model.DragonTigerEngine
import com.example.model.PlayingCard
import com.example.model.RoadmapPercentages
import com.example.model.RoundOutcome
import com.example.model.RoundPhase
import com.example.model.RoundSettlement
import com.example.model.TablePlayerDirectory
import com.example.model.TablePotSummary
import com.example.model.TableSeatPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DragonTigerUiState(
  val bankroll: Long = 10_000L,
  val selectedChip: ChipDenomination = ChipDenomination.CHIP_100,
  val currentBets: Map<BetZone, Long> = emptyMap(),
  val previousBets: Map<BetZone, Long> = emptyMap(),
  val betHistoryStack: List<BetAction> = emptyList(),
  val phase: RoundPhase = RoundPhase.BETTING,
  val secondsRemaining: Int = BETTING_DURATION_SECONDS,
  val dragonCard: PlayingCard? = null,
  val tigerCard: PlayingCard? = null,
  val dragonCardRevealed: Boolean = false,
  val tigerCardRevealed: Boolean = false,
  val lastSettlement: RoundSettlement? = null,
  val shoeCardsRemaining: Int = 416,
  val shoeTotalCards: Int = 416,
  val shoeReshuffledNotice: Boolean = false,
  val roundHistory: List<RoundHistoryEntity> = emptyList(),
  val stats: PlayerStatsEntity = PlayerStatsEntity(),
  val soundEnabled: Boolean = true,
  val autoTimerEnabled: Boolean = true,
  val statusMessage: String? = null,
  val isModalOpen: Boolean = false,
  val roundSeed: Int = 1,
  val totalTableUsers: Int = TablePlayerDirectory.MIN_USERS,
  val activeTableBettors: Int = 0,
  val tableTotalPot: Long = 0L,
  val zoneTotals: Map<BetZone, Long> = emptyMap(),
  val roadmapPercentages: RoadmapPercentages = TablePlayerDirectory.randomRoadmapPercentages(),
  val yourSeat: TableSeatPlayer = defaultYouSeat()
) {
  val totalCurrentBet: Long
    get() = currentBets.values.sum()

  val canRebet: Boolean
    get() = phase == RoundPhase.BETTING &&
      previousBets.isNotEmpty() &&
      currentBets.isEmpty() &&
      bankroll >= previousBets.values.sum()

  val canDouble: Boolean
    get() = phase == RoundPhase.BETTING &&
      totalCurrentBet > 0L &&
      bankroll >= totalCurrentBet

  val canClaimDailyBonus: Boolean
    get() {
      val now = System.currentTimeMillis()
      return (now - stats.lastBonusClaimMs) >= DAILY_BONUS_COOLDOWN_MS
    }

  val canClaimFreeRefill: Boolean
    get() = phase == RoundPhase.BETTING && bankroll < 100L && totalCurrentBet == 0L

  val millisUntilNextBonus: Long
    get() {
      val elapsed = System.currentTimeMillis() - stats.lastBonusClaimMs
      return (DAILY_BONUS_COOLDOWN_MS - elapsed).coerceAtLeast(0L)
    }

  companion object {
    const val BETTING_DURATION_SECONDS = 15
    const val DAILY_BONUS_AMOUNT = 2_500L
    const val FREE_REFILL_AMOUNT = 5_000L
    const val DAILY_BONUS_COOLDOWN_MS = 24L * 60L * 60L * 1000L

    fun defaultYouSeat(): TableSeatPlayer = TableSeatPlayer(
      seatId = 0,
      name = "You",
      initials = "YOU",
      avatarIndex = 0,
      isYou = true
    )
  }
}

class DragonTigerViewModel(
  private val repository: DragonTigerRepository,
  private val soundManager: SoundEffectsManager
) : ViewModel() {

  private val engine = DragonTigerEngine(deckCount = 8)
  private val _uiState = MutableStateFlow(DragonTigerUiState())
  val uiState: StateFlow<DragonTigerUiState> = _uiState.asStateFlow()

  private var roundJob: Job? = null
  private var timerJob: Job? = null

  init {
    viewModelScope.launch {
      val initialStats = repository.ensureInitialized()
      soundManager.enabled = initialStats.soundEnabled
      val initialSeed = initialStats.totalRounds + 1
      val initialUserCount = TablePlayerDirectory.randomUserCount()
      val initialSummary = TablePlayerDirectory.computePotSummary(
        roundSeed = initialSeed,
        totalUsers = initialUserCount,
        secondsRemaining = DragonTigerUiState.BETTING_DURATION_SECONDS,
        phase = RoundPhase.BETTING
      )
      _uiState.update {
        it.copy(
          bankroll = initialStats.chips,
          stats = initialStats,
          soundEnabled = initialStats.soundEnabled,
          autoTimerEnabled = true,
          shoeCardsRemaining = engine.cardsRemaining,
          shoeTotalCards = engine.totalShoeCards,
          roundSeed = initialSeed,
          totalTableUsers = initialUserCount,
          activeTableBettors = initialSummary.activeBettors,
          tableTotalPot = initialSummary.totalPot,
          zoneTotals = combineZoneTotals(initialSummary, emptyMap()),
          roadmapPercentages = TablePlayerDirectory.randomRoadmapPercentages()
        )
      }

      launch {
        repository.playerStats.collectLatest { stats ->
          if (stats != null) {
            soundManager.enabled = stats.soundEnabled
            _uiState.update { state ->
              val syncedBankroll = if (state.phase == RoundPhase.BETTING && state.totalCurrentBet == 0L) {
                stats.chips
              } else {
                state.bankroll
              }
              state.copy(
                bankroll = syncedBankroll,
                stats = stats,
                soundEnabled = stats.soundEnabled,
                autoTimerEnabled = true
              )
            }
          }
        }
      }

      launch {
        repository.recentHistory.collectLatest { history ->
          _uiState.update { it.copy(roundHistory = history) }
        }
      }

      startBettingCountdown()
    }
  }

  fun setModalOpen(isOpen: Boolean) {
    _uiState.update { it.copy(isModalOpen = isOpen) }
  }

  fun selectChip(chip: ChipDenomination) {
    soundManager.playChipPlace()
    _uiState.update { it.copy(selectedChip = chip, statusMessage = null) }
  }

  fun placeBet(zone: BetZone) {
    val state = _uiState.value
    if (state.phase != RoundPhase.BETTING) return

    val chipAmount = state.selectedChip.amount
    if (state.bankroll < chipAmount) {
      val fallbackChip = ChipDenomination.entries
        .filter { it.amount <= state.bankroll }
        .maxByOrNull { it.amount }
      if (fallbackChip == null) {
        _uiState.update {
          it.copy(statusMessage = "Not enough chips! Tap Free Top-Up or Daily Bonus.")
        }
        return
      }
      soundManager.playChipPlace()
      applyBet(zone, fallbackChip.amount)
      _uiState.update { it.copy(selectedChip = fallbackChip) }
      return
    }

    soundManager.playChipPlace()
    applyBet(zone, chipAmount)
  }

  private fun applyBet(zone: BetZone, amount: Long) {
    _uiState.update { state ->
      val updatedMap = state.currentBets.toMutableMap()
      updatedMap[zone] = (updatedMap[zone] ?: 0L) + amount
      val totalUserBet = updatedMap.values.sum()
      val primaryZone = updatedMap.maxByOrNull { it.value }?.key ?: zone
      val summary = TablePlayerDirectory.computePotSummary(
        roundSeed = state.roundSeed,
        totalUsers = state.totalTableUsers,
        secondsRemaining = state.secondsRemaining,
        phase = state.phase
      )
      state.copy(
        bankroll = state.bankroll - amount,
        currentBets = updatedMap,
        betHistoryStack = state.betHistoryStack + BetAction(zone, amount),
        yourSeat = state.yourSeat.copy(betZone = primaryZone, betAmount = totalUserBet),
        activeTableBettors = summary.activeBettors + 1,
        tableTotalPot = summary.totalPot + totalUserBet,
        zoneTotals = combineZoneTotals(summary, updatedMap),
        statusMessage = null
      )
    }
  }

  fun undoLastBet() {
    val state = _uiState.value
    if (state.phase != RoundPhase.BETTING || state.betHistoryStack.isEmpty()) return

    val lastAction = state.betHistoryStack.last()
    val updatedMap = state.currentBets.toMutableMap()
    val remaining = (updatedMap[lastAction.zone] ?: 0L) - lastAction.amount
    if (remaining <= 0L) {
      updatedMap.remove(lastAction.zone)
    } else {
      updatedMap[lastAction.zone] = remaining
    }

    soundManager.playChipPlace()
    _uiState.update {
      it.copy(
        bankroll = it.bankroll + lastAction.amount,
        currentBets = updatedMap,
        betHistoryStack = it.betHistoryStack.dropLast(1),
        statusMessage = null
      )
    }
  }

  fun clearBets() {
    val state = _uiState.value
    if (state.phase != RoundPhase.BETTING || state.totalCurrentBet == 0L) return

    soundManager.playChipPlace()
    _uiState.update {
      it.copy(
        bankroll = it.bankroll + it.totalCurrentBet,
        currentBets = emptyMap(),
        betHistoryStack = emptyList(),
        statusMessage = null
      )
    }
  }

  fun rebetPrevious() {
    val state = _uiState.value
    if (!state.canRebet) return

    val totalRequired = state.previousBets.values.sum()
    val actions = state.previousBets.map { (zone, amt) -> BetAction(zone, amt) }
    soundManager.playChipPlace()
    _uiState.update {
      it.copy(
        bankroll = it.bankroll - totalRequired,
        currentBets = state.previousBets,
        betHistoryStack = actions,
        statusMessage = null
      )
    }
  }

  fun doubleBets() {
    val state = _uiState.value
    if (!state.canDouble) {
      if (state.phase == RoundPhase.BETTING && state.totalCurrentBet > 0L) {
        _uiState.update { it.copy(statusMessage = "Not enough chips to 2x double bet.") }
      }
      return
    }

    val additional = state.totalCurrentBet
    val doubled = state.currentBets.mapValues { (_, v) -> v * 2L }
    val addedActions = state.currentBets.map { (zone, amt) -> BetAction(zone, amt) }
    soundManager.playChipPlace()
    _uiState.update {
      it.copy(
        bankroll = it.bankroll - additional,
        currentBets = doubled,
        betHistoryStack = it.betHistoryStack + addedActions,
        statusMessage = null
      )
    }
  }

  fun dealNow() {
    val state = _uiState.value
    if (state.phase != RoundPhase.BETTING) return
    if (roundJob?.isActive == true) return
    startDealSequence()
  }

  private fun startBettingCountdown() {
    timerJob?.cancel()
    timerJob = viewModelScope.launch {
      while (true) {
        delay(1000L)
        val current = _uiState.value
        if (current.phase == RoundPhase.BETTING && current.autoTimerEnabled && !current.isModalOpen) {
          if (current.secondsRemaining > 1) {
            val nextSeconds = current.secondsRemaining - 1
            val summary = TablePlayerDirectory.computePotSummary(
              roundSeed = current.roundSeed,
              totalUsers = current.totalTableUsers,
              secondsRemaining = nextSeconds,
              phase = RoundPhase.BETTING
            )
            _uiState.update {
              val userBet = it.totalCurrentBet
              it.copy(
                secondsRemaining = nextSeconds,
                activeTableBettors = summary.activeBettors + if (userBet > 0L) 1 else 0,
                tableTotalPot = summary.totalPot + userBet,
                zoneTotals = combineZoneTotals(summary, it.currentBets)
              )
            }
          } else {
            val summary = TablePlayerDirectory.computePotSummary(
              roundSeed = current.roundSeed,
              totalUsers = current.totalTableUsers,
              secondsRemaining = 0,
              phase = RoundPhase.BETTING
            )
            _uiState.update {
              val userBet = it.totalCurrentBet
              it.copy(
                secondsRemaining = 0,
                activeTableBettors = summary.activeBettors + if (userBet > 0L) 1 else 0,
                tableTotalPot = summary.totalPot + userBet,
                zoneTotals = combineZoneTotals(summary, it.currentBets)
              )
            }
            if (roundJob?.isActive != true) {
              startDealSequence()
            }
          }
        }
      }
    }
  }

  private fun startDealSequence() {
    roundJob?.cancel()
    roundJob = viewModelScope.launch {
      val snapshotState = _uiState.value
      val placedBets = snapshotState.currentBets
      val hasBets = placedBets.values.sum() > 0L

      val reshuffled = if (engine.needsReshuffle()) {
        engine.reshuffle()
        true
      } else {
        false
      }

      val (dragonCard, tigerCard) = engine.drawRoundPair()
      val settlement = DragonTigerEngine.evaluateRound(dragonCard, tigerCard, placedBets)

      // Step 1: Deal Dragon Card
      _uiState.update {
        it.copy(
          phase = RoundPhase.DEALING_DRAGON,
          dragonCard = dragonCard,
          tigerCard = tigerCard,
          dragonCardRevealed = false,
          tigerCardRevealed = false,
          lastSettlement = null,
          shoeCardsRemaining = engine.cardsRemaining,
          shoeReshuffledNotice = reshuffled,
          statusMessage = null
        )
      }
      delay(220L)
      soundManager.playCardFlip()
      _uiState.update { it.copy(dragonCardRevealed = true) }

      // Step 2: Deal Tiger Card
      delay(560L)
      _uiState.update { it.copy(phase = RoundPhase.DEALING_TIGER) }
      delay(180L)
      soundManager.playCardFlip()
      _uiState.update { it.copy(tigerCardRevealed = true) }

      // Step 3: Reveal Outcome & Settle Bankroll
      delay(550L)
      val newBankroll = snapshotState.bankroll + settlement.totalPayout

      when (settlement.outcome) {
        RoundOutcome.TIE -> {
          if (settlement.totalPayout > 0L || !hasBets) soundManager.playTieChime()
        }
        else -> {
          if (settlement.netProfit > 0L) soundManager.playWinChime()
        }
      }

      val currentStats = snapshotState.stats
      val wonRound = settlement.netProfit > 0L
      val updatedStreak = when {
        !hasBets -> currentStats.currentWinStreak
        wonRound -> currentStats.currentWinStreak + 1
        settlement.netProfit == 0L -> currentStats.currentWinStreak
        else -> 0
      }

      val updatedStats = currentStats.copy(
        chips = newBankroll,
        totalRounds = currentStats.totalRounds + 1,
        dragonWins = currentStats.dragonWins + if (settlement.outcome == RoundOutcome.DRAGON_WIN) 1 else 0,
        tigerWins = currentStats.tigerWins + if (settlement.outcome == RoundOutcome.TIGER_WIN) 1 else 0,
        tieWins = currentStats.tieWins + if (settlement.outcome == RoundOutcome.TIE) 1 else 0,
        currentWinStreak = updatedStreak,
        bestWinStreak = maxOf(currentStats.bestWinStreak, updatedStreak),
        biggestWin = maxOf(currentStats.biggestWin, settlement.totalPayout),
        totalWon = currentStats.totalWon + settlement.totalPayout
      )

      repository.updateStats(updatedStats)
      repository.recordRound(
        RoundHistoryEntity(
          roundNumber = updatedStats.totalRounds,
          dragonRank = dragonCard.rank.label,
          dragonSuit = dragonCard.suit.symbol,
          tigerRank = tigerCard.rank.label,
          tigerSuit = tigerCard.suit.symbol,
          outcome = settlement.outcome.name,
          totalBet = settlement.totalStaked,
          payout = settlement.totalPayout,
          netProfit = settlement.netProfit
        )
      )

      val summary = TablePlayerDirectory.computePotSummary(
        roundSeed = snapshotState.roundSeed,
        totalUsers = snapshotState.totalTableUsers,
        secondsRemaining = 0,
        phase = RoundPhase.RESULT
      )

      _uiState.update {
        it.copy(
          phase = RoundPhase.RESULT,
          bankroll = newBankroll,
          lastSettlement = settlement,
          stats = updatedStats,
          previousBets = if (hasBets) placedBets else it.previousBets,
          yourSeat = it.yourSeat.copy(lastPayout = settlement.totalPayout),
          activeTableBettors = summary.activeBettors + if (hasBets) 1 else 0,
          tableTotalPot = summary.totalPot + settlement.totalStaked,
          zoneTotals = combineZoneTotals(summary, placedBets)
        )
      }

      // Hold result banner for dramatic effect before starting next round
      delay(2800L)

      val nextSeed = snapshotState.roundSeed + 1
      val nextUserCount = TablePlayerDirectory.randomUserCount()
      val nextSummary = TablePlayerDirectory.computePotSummary(
        roundSeed = nextSeed,
        totalUsers = nextUserCount,
        secondsRemaining = DragonTigerUiState.BETTING_DURATION_SECONDS,
        phase = RoundPhase.BETTING
      )

      _uiState.update {
        it.copy(
          phase = RoundPhase.BETTING,
          currentBets = emptyMap(),
          betHistoryStack = emptyList(),
          dragonCard = null,
          tigerCard = null,
          dragonCardRevealed = false,
          tigerCardRevealed = false,
          lastSettlement = null,
          secondsRemaining = DragonTigerUiState.BETTING_DURATION_SECONDS,
          shoeReshuffledNotice = false,
          roundSeed = nextSeed,
          totalTableUsers = nextUserCount,
          yourSeat = DragonTigerUiState.defaultYouSeat(),
          activeTableBettors = nextSummary.activeBettors,
          tableTotalPot = nextSummary.totalPot,
          zoneTotals = combineZoneTotals(nextSummary, emptyMap()),
          roadmapPercentages = TablePlayerDirectory.randomRoadmapPercentages()
        )
      }
    }
  }

  private fun combineZoneTotals(
    summary: TablePotSummary,
    userBets: Map<BetZone, Long>
  ): Map<BetZone, Long> = mapOf(
    BetZone.DRAGON to summary.dragonTotal + (userBets[BetZone.DRAGON] ?: 0L),
    BetZone.TIE to summary.tieTotal + (userBets[BetZone.TIE] ?: 0L),
    BetZone.TIGER to summary.tigerTotal + (userBets[BetZone.TIGER] ?: 0L)
  )

  fun toggleSound() {
    val next = !_uiState.value.soundEnabled
    soundManager.enabled = next
    _uiState.update { it.copy(soundEnabled = next) }
    viewModelScope.launch {
      val updated = _uiState.value.stats.copy(soundEnabled = next)
      repository.updateStats(updated)
    }
  }

  fun toggleAutoTimer() {
    val next = !_uiState.value.autoTimerEnabled
    _uiState.update {
      it.copy(
        autoTimerEnabled = next,
        secondsRemaining = if (next && it.secondsRemaining == 0) DragonTigerUiState.BETTING_DURATION_SECONDS else it.secondsRemaining
      )
    }
    viewModelScope.launch {
      val updated = _uiState.value.stats.copy(autoTimerEnabled = next)
      repository.updateStats(updated)
    }
  }

  fun claimDailyBonus() {
    val state = _uiState.value
    if (!state.canClaimDailyBonus) return
    val newChips = state.bankroll + DragonTigerUiState.DAILY_BONUS_AMOUNT
    val updatedStats = state.stats.copy(
      chips = state.stats.chips + DragonTigerUiState.DAILY_BONUS_AMOUNT,
      lastBonusClaimMs = System.currentTimeMillis()
    )
    soundManager.playWinChime()
    _uiState.update {
      it.copy(
        bankroll = newChips,
        stats = updatedStats,
        statusMessage = "+2,500 Daily Bonus chips added!"
      )
    }
    viewModelScope.launch {
      repository.updateStats(updatedStats)
    }
  }

  fun claimFreeRefill() {
    val state = _uiState.value
    if (!state.canClaimFreeRefill) return
    val newChips = state.bankroll + DragonTigerUiState.FREE_REFILL_AMOUNT
    val updatedStats = state.stats.copy(
      chips = state.stats.chips + DragonTigerUiState.FREE_REFILL_AMOUNT
    )
    soundManager.playWinChime()
    _uiState.update {
      it.copy(
        bankroll = newChips,
        stats = updatedStats,
        statusMessage = "+5,000 Free Top-Up chips added!"
      )
    }
    viewModelScope.launch {
      repository.updateStats(updatedStats)
    }
  }

  fun manualReshuffleShoe() {
    if (_uiState.value.phase != RoundPhase.BETTING) return
    engine.reshuffle()
    soundManager.playCardFlip()
    _uiState.update {
      it.copy(
        shoeCardsRemaining = engine.cardsRemaining,
        shoeReshuffledNotice = true,
        statusMessage = "8-Deck Shoe Reshuffled"
      )
    }
  }
}
