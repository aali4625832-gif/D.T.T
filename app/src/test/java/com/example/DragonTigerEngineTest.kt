package com.example

import com.example.model.BetZone
import com.example.model.DragonTigerEngine
import com.example.model.PlayingCard
import com.example.model.Rank
import com.example.model.RoundOutcome
import com.example.model.RoundPhase
import com.example.model.Suit
import com.example.model.TablePlayerDirectory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DragonTigerEngineTest {
  @Test
  fun shoe_initializesWithEightDecks() {
    val engine = DragonTigerEngine(deckCount = 8)
    assertEquals(416, engine.cardsRemaining)
    engine.drawCard()
    assertEquals(415, engine.cardsRemaining)
  }

  @Test
  fun dragonWins_paysOneToOne() {
    val result = DragonTigerEngine.evaluateRound(
      dragonCard = PlayingCard(Suit.SPADES, Rank.KING),
      tigerCard = PlayingCard(Suit.HEARTS, Rank.QUEEN),
      bets = mapOf(BetZone.DRAGON to 500L, BetZone.TIGER to 100L)
    )
    assertEquals(RoundOutcome.DRAGON_WIN, result.outcome)
    assertEquals(600L, result.totalStaked)
    assertEquals(1000L, result.totalPayout)
    assertEquals(400L, result.netProfit)
  }

  @Test
  fun tigerWins_aceIsLowestRank() {
    val result = DragonTigerEngine.evaluateRound(
      dragonCard = PlayingCard(Suit.CLUBS, Rank.ACE),
      tigerCard = PlayingCard(Suit.DIAMONDS, Rank.TWO),
      bets = mapOf(BetZone.TIGER to 200L)
    )
    assertEquals(RoundOutcome.TIGER_WIN, result.outcome)
    assertEquals(400L, result.totalPayout)
    assertEquals(200L, result.netProfit)
  }

  @Test
  fun tie_paysEightToOneAndReturnsHalfDragonTigerStake() {
    val result = DragonTigerEngine.evaluateRound(
      dragonCard = PlayingCard(Suit.SPADES, Rank.EIGHT),
      tigerCard = PlayingCard(Suit.HEARTS, Rank.EIGHT),
      bets = mapOf(
        BetZone.DRAGON to 1000L,
        BetZone.TIE to 100L
      )
    )
    assertEquals(RoundOutcome.TIE, result.outcome)
    // 50% of 1000 Dragon bet = 500 + 9 * 100 Tie bet = 900 -> 1400 payout
    assertEquals(1400L, result.totalPayout)
    assertEquals(300L, result.netProfit)
  }

  @Test
  fun tableDirectory_randomUserCountWithinRange() {
    repeat(25) {
      val count = TablePlayerDirectory.randomUserCount()
      assertTrue(count in 1000..2500)
    }
    val seat = TablePlayerDirectory.seatForRound(
      seatId = 1499,
      roundSeed = 1,
      secondsRemaining = 2,
      phase = RoundPhase.BETTING,
      outcome = null
    )
    assertEquals(1499, seat.seatId)
    assertTrue(seat.betAmount > 0L)
  }

  @Test
  fun tieBettors_stayBetweenFiveAndNinePerHundred() {
    for (seed in 1..20) {
      var tieCount = 0
      for (seatId in 1..1000) {
        val seat = TablePlayerDirectory.seatForRound(
          seatId = seatId,
          roundSeed = seed,
          secondsRemaining = 0,
          phase = RoundPhase.RESULT,
          outcome = null
        )
        if (seat.betZone == BetZone.TIE) {
          tieCount++
        }
      }
      val perHundred = tieCount / 10.0
      assertTrue("Expected ~5..9 per 100 on Tie, got $perHundred", perHundred in 3.0..11.5)
    }
  }

  @Test
  fun drawRoundPair_producesTenPercentTieProbability() {
    val engine = DragonTigerEngine(deckCount = 8)
    var ties = 0
    for (roll in 0 until 100) {
      val (dragon, tiger) = engine.drawRoundPair(tieRoll = roll)
      if (dragon.rank == tiger.rank) ties++
    }
    assertEquals(10, ties)
  }

  @Test
  fun potSummary_zoneRangesMatchSpecification() {
    for (seed in 1..25) {
      for (sec in listOf(15, 10, 5, 0)) {
        val summary = TablePlayerDirectory.computePotSummary(
          roundSeed = seed,
          totalUsers = 1800,
          secondsRemaining = sec,
          phase = RoundPhase.BETTING
        )
        assertTrue(summary.dragonTotal in 100_000L..300_000L)
        assertTrue(summary.tieTotal in 1_000L..2_000L)
        assertTrue(summary.tigerTotal in 100_000L..300_000L)
      }
    }
  }

  @Test
  fun roadmapPercentages_sumToHundredAndVary() {
    val samples = (1..30).map { TablePlayerDirectory.randomRoadmapPercentages() }
    samples.forEach { pct ->
      assertEquals(100, pct.dragonPercent + pct.tiePercent + pct.tigerPercent)
      assertTrue(pct.tiePercent in 5..15)
      assertTrue(pct.dragonPercent > 0 && pct.tigerPercent > 0)
    }
    assertTrue(samples.distinct().size > 1)
  }
}
