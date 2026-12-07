package com.example.model

enum class Suit(val symbol: String, val displayName: String, val isRed: Boolean) {
  SPADES("♠", "Spades", false),
  HEARTS("♥", "Hearts", true),
  DIAMONDS("♦", "Diamonds", true),
  CLUBS("♣", "Clubs", false)
}

enum class Rank(val value: Int, val label: String) {
  ACE(1, "A"),
  TWO(2, "2"),
  THREE(3, "3"),
  FOUR(4, "4"),
  FIVE(5, "5"),
  SIX(6, "6"),
  SEVEN(7, "7"),
  EIGHT(8, "8"),
  NINE(9, "9"),
  TEN(10, "10"),
  JACK(11, "J"),
  QUEEN(12, "Q"),
  KING(13, "K")
}

data class PlayingCard(
  val suit: Suit,
  val rank: Rank
) {
  val shortName: String get() = "${rank.label}${suit.symbol}"
}

enum class BetZone {
  DRAGON,
  TIE,
  TIGER
}

enum class RoundOutcome {
  DRAGON_WIN,
  TIGER_WIN,
  TIE
}

enum class RoundPhase {
  BETTING,
  DEALING_DRAGON,
  DEALING_TIGER,
  RESULT
}

enum class ChipDenomination(val amount: Long, val label: String) {
  CHIP_10(10L, "10"),
  CHIP_50(50L, "50"),
  CHIP_100(100L, "100"),
  CHIP_500(500L, "500"),
  CHIP_1000(1000L, "1K"),
  CHIP_5000(5000L, "5K")
}

data class BetAction(
  val zone: BetZone,
  val amount: Long
)

data class RoundSettlement(
  val outcome: RoundOutcome,
  val dragonCard: PlayingCard,
  val tigerCard: PlayingCard,
  val totalStaked: Long,
  val totalPayout: Long,
  val netProfit: Long
)

data class TableSeatPlayer(
  val seatId: Int,
  val name: String,
  val initials: String,
  val avatarIndex: Int,
  val betZone: BetZone? = null,
  val betAmount: Long = 0L,
  val lastPayout: Long = 0L,
  val isYou: Boolean = false
)

data class TablePotSummary(
  val activeBettors: Int,
  val totalPot: Long,
  val dragonTotal: Long,
  val tieTotal: Long,
  val tigerTotal: Long
)

data class RoadmapPercentages(
  val dragonPercent: Int,
  val tiePercent: Int,
  val tigerPercent: Int
)

object TablePlayerDirectory {
  const val MIN_USERS = 1000
  const val MAX_USERS = 2500

  fun randomUserCount(): Int = kotlin.random.Random.nextInt(MIN_USERS, MAX_USERS + 1)

  fun randomRoadmapPercentages(): RoadmapPercentages {
    val tie = kotlin.random.Random.nextInt(5, 16)
    val remaining = 100 - tie
    val dragon = kotlin.random.Random.nextInt((remaining * 38) / 100, (remaining * 62) / 100 + 1)
    val tiger = remaining - dragon
    return RoadmapPercentages(
      dragonPercent = dragon,
      tiePercent = tie,
      tigerPercent = tiger
    )
  }

  private val firstNames = arrayOf(
    "Aarav", "Priya", "Rohan", "Kabir", "Neha", "Vikram", "Ananya", "Dev",
    "Zoya", "Arjun", "Meera", "Siddharth", "Ishita", "Karan", "Sneha", "Aditya",
    "Riya", "Vivaan", "Diya", "Yash", "Tanya", "Nikhil", "Pooja", "Rahul",
    "Simran", "Manish", "Kavya", "Varun", "Nisha", "Harsh", "Shruti", "Aman"
  )

  private val betAmounts = longArrayOf(10L, 50L, 100L, 200L, 500L, 1000L, 2000L, 5000L)

  private fun hash(seatId: Int, roundSeed: Int): Int {
    var x = seatId * 73856093 xor roundSeed * 19349663
    x = ((x ushr 16) xor x) * 0x45d9f3b
    x = ((x ushr 16) xor x) * 0x45d9f3b
    x = (x ushr 16) xor x
    return x and 0x7FFFFFFF
  }

  private fun amountToCoin(amount: Long): ChipDenomination = when {
    amount >= 5000L -> ChipDenomination.CHIP_5000
    amount >= 1000L -> ChipDenomination.CHIP_1000
    amount >= 500L -> ChipDenomination.CHIP_500
    amount >= 100L -> ChipDenomination.CHIP_100
    amount >= 50L -> ChipDenomination.CHIP_50
    else -> ChipDenomination.CHIP_10
  }

  private fun tiePercentForRound(roundSeed: Int): Int {
    // Out of 100 users, only 5 to 9 bet on Tie
    return 5 + (hash(77, roundSeed) % 5)
  }

  private fun zoneForSeat(h: Int, roundSeed: Int): BetZone {
    val tiePercent = tiePercentForRound(roundSeed)
    val tigerCutoff = 100 - tiePercent
    val dragonCutoff = tigerCutoff / 2
    val zoneRoll = (h / 13) % 100
    return when {
      zoneRoll < dragonCutoff -> BetZone.DRAGON
      zoneRoll < tigerCutoff -> BetZone.TIGER
      else -> BetZone.TIE
    }
  }

  fun seatForRound(
    seatId: Int,
    roundSeed: Int,
    secondsRemaining: Int,
    phase: RoundPhase,
    outcome: RoundOutcome?
  ): TableSeatPlayer {
    val baseName = firstNames[seatId % firstNames.size]
    val tag = 100 + ((seatId * 37) % 899)
    val displayName = "${baseName}_$tag"
    val initials = baseName.take(2).uppercase()
    val avatarIdx = seatId % 6

    val h = hash(seatId, roundSeed)
    val activationSecond = (h % 12) + 2
    val hasBetYet = phase != RoundPhase.BETTING || secondsRemaining <= activationSecond

    if (!hasBetYet) {
      return TableSeatPlayer(
        seatId = seatId,
        name = displayName,
        initials = initials,
        avatarIndex = avatarIdx,
        betZone = null,
        betAmount = 0L,
        lastPayout = 0L,
        isYou = false
      )
    }

    val zone = zoneForSeat(h, roundSeed)
    val tieBetAmounts = longArrayOf(10L, 50L, 100L)
    val betAmount = if (zone == BetZone.TIE) {
      tieBetAmounts[(h / 101) % tieBetAmounts.size]
    } else {
      betAmounts[(h / 101) % betAmounts.size]
    }

    val payout = if (phase == RoundPhase.RESULT && outcome != null) {
      when (outcome) {
        RoundOutcome.DRAGON_WIN -> if (zone == BetZone.DRAGON) betAmount * 2L else 0L
        RoundOutcome.TIGER_WIN -> if (zone == BetZone.TIGER) betAmount * 2L else 0L
        RoundOutcome.TIE -> when (zone) {
          BetZone.TIE -> betAmount * 9L
          BetZone.DRAGON, BetZone.TIGER -> betAmount / 2L
        }
      }
    } else {
      0L
    }

    return TableSeatPlayer(
      seatId = seatId,
      name = displayName,
      initials = initials,
      avatarIndex = avatarIdx,
      betZone = zone,
      betAmount = betAmount,
      lastPayout = payout,
      isYou = false
    )
  }

  fun computePotSummary(
    roundSeed: Int,
    totalUsers: Int,
    secondsRemaining: Int,
    phase: RoundPhase
  ): TablePotSummary {
    var activeCount = 0
    for (seatId in 1 until totalUsers) {
      val h = hash(seatId, roundSeed)
      val activationSecond = (h % 12) + 2
      if (phase != RoundPhase.BETTING || secondsRemaining <= activationSecond) {
        activeCount++
      }
    }

    val progress = if (phase == RoundPhase.BETTING) {
      ((15 - secondsRemaining).coerceIn(0, 15) / 15f)
    } else {
      1f
    }

    val dragonStart = 100_000L + ((hash(101, roundSeed) % 500) * 100L)
    val dragonEnd = (dragonStart + 40_000L + ((hash(102, roundSeed) % 1101) * 100L)).coerceIn(100_000L, 300_000L)
    val dragonTotal = (((dragonStart + (dragonEnd - dragonStart) * progress).toLong() / 10L) * 10L)
      .coerceIn(100_000L, 300_000L)

    val tigerStart = 100_000L + ((hash(201, roundSeed) % 500) * 100L)
    val tigerEnd = (tigerStart + 40_000L + ((hash(202, roundSeed) % 1101) * 100L)).coerceIn(100_000L, 300_000L)
    val tigerTotal = (((tigerStart + (tigerEnd - tigerStart) * progress).toLong() / 10L) * 10L)
      .coerceIn(100_000L, 300_000L)

    val tieStart = 1_000L + ((hash(301, roundSeed) % 25) * 10L)
    val tieEnd = (tieStart + 250L + ((hash(302, roundSeed) % 52) * 10L)).coerceIn(1_000L, 2_000L)
    val tieTotal = (((tieStart + (tieEnd - tieStart) * progress).toLong() / 10L) * 10L)
      .coerceIn(1_000L, 2_000L)

    return TablePotSummary(
      activeBettors = activeCount,
      totalPot = dragonTotal + tieTotal + tigerTotal,
      dragonTotal = dragonTotal,
      tieTotal = tieTotal,
      tigerTotal = tigerTotal
    )
  }

  fun tableCoinsForZone(
    zone: BetZone,
    roundSeed: Int,
    secondsRemaining: Int,
    phase: RoundPhase,
    maxCoins: Int = 6
  ): List<ChipDenomination> {
    val result = ArrayList<ChipDenomination>(maxCoins)
    for (seatId in 1..120) {
      val h = hash(seatId, roundSeed)
      val activationSecond = (h % 12) + 2
      if (phase != RoundPhase.BETTING || secondsRemaining <= activationSecond) {
        val seatZone = zoneForSeat(h, roundSeed)
        if (seatZone == zone) {
          val amount = betAmounts[(h / 101) % betAmounts.size]
          result.add(amountToCoin(amount))
          if (result.size >= maxCoins) break
        }
      }
    }
    return result
  }

  fun coinsForAmount(amount: Long, maxCoins: Int = 5): List<ChipDenomination> {
    if (amount <= 0L) return emptyList()
    var remaining = amount
    val chips = mutableListOf<ChipDenomination>()
    val descending = ChipDenomination.entries.sortedByDescending { it.amount }
    for (denom in descending) {
      while (remaining >= denom.amount && chips.size < maxCoins) {
        chips.add(denom)
        remaining -= denom.amount
      }
      if (chips.size >= maxCoins) break
    }
    if (chips.isEmpty()) chips.add(ChipDenomination.CHIP_10)
    return chips
  }
}

class DragonTigerEngine(
  private val deckCount: Int = 8
) {
  private val shoe = ArrayDeque<PlayingCard>()

  init {
    reshuffle()
  }

  val cardsRemaining: Int
    get() = shoe.size

  val totalShoeCards: Int
    get() = deckCount * 52

  fun reshuffle() {
    shoe.clear()
    val allCards = buildList {
      repeat(deckCount) {
        for (suit in Suit.entries) {
          for (rank in Rank.entries) {
            add(PlayingCard(suit, rank))
          }
        }
      }
    }.shuffled()
    shoe.addAll(allCards)
  }

  fun needsReshuffle(): Boolean = shoe.size < 30

  fun drawCard(): PlayingCard {
    if (shoe.size < 2) {
      reshuffle()
    }
    return shoe.removeFirst()
  }

  fun drawRoundPair(tieRoll: Int = kotlin.random.Random.nextInt(100)): Pair<PlayingCard, PlayingCard> {
    if (shoe.size < 2) {
      reshuffle()
    }
    val shouldTie = tieRoll < 10 // Exactly 10% Tie chance out of 100%
    val dragonCard = shoe.removeFirst()

    val matchingIndex = if (shouldTie) {
      shoe.indexOfFirst { it.rank == dragonCard.rank }
    } else {
      shoe.indexOfFirst { it.rank != dragonCard.rank }
    }

    val tigerCard = if (matchingIndex >= 0) {
      val iterator = shoe.iterator()
      var idx = 0
      var found: PlayingCard? = null
      while (iterator.hasNext()) {
        val item = iterator.next()
        if (idx == matchingIndex) {
          found = item
          iterator.remove()
          break
        }
        idx++
      }
      found ?: drawCard()
    } else {
      reshuffle()
      val idx2 = if (shouldTie) {
        shoe.indexOfFirst { it.rank == dragonCard.rank }
      } else {
        shoe.indexOfFirst { it.rank != dragonCard.rank }
      }
      if (idx2 >= 0) {
        val iterator = shoe.iterator()
        var idx = 0
        var found: PlayingCard? = null
        while (iterator.hasNext()) {
          val item = iterator.next()
          if (idx == idx2) {
            found = item
            iterator.remove()
            break
          }
          idx++
        }
        found ?: shoe.removeFirst()
      } else {
        shoe.removeFirst()
      }
    }

    return dragonCard to tigerCard
  }

  companion object {
    fun evaluateRound(
      dragonCard: PlayingCard,
      tigerCard: PlayingCard,
      bets: Map<BetZone, Long>
    ): RoundSettlement {
      val outcome = when {
        dragonCard.rank.value > tigerCard.rank.value -> RoundOutcome.DRAGON_WIN
        tigerCard.rank.value > dragonCard.rank.value -> RoundOutcome.TIGER_WIN
        else -> RoundOutcome.TIE
      }

      val dragonBet = bets[BetZone.DRAGON] ?: 0L
      val tigerBet = bets[BetZone.TIGER] ?: 0L
      val tieBet = bets[BetZone.TIE] ?: 0L

      val totalStaked = dragonBet + tigerBet + tieBet

      val totalPayout = when (outcome) {
        RoundOutcome.DRAGON_WIN -> dragonBet * 2L
        RoundOutcome.TIGER_WIN -> tigerBet * 2L
        RoundOutcome.TIE -> {
          // Authentic Dragon Tiger rule: 50% of Dragon/Tiger bets are returned on Tie
          (dragonBet / 2L) + (tigerBet / 2L) + (tieBet * 9L)
        }
      }

      val netProfit = totalPayout - totalStaked
      return RoundSettlement(
        outcome = outcome,
        dragonCard = dragonCard,
        tigerCard = tigerCard,
        totalStaked = totalStaked,
        totalPayout = totalPayout,
        netProfit = netProfit
      )
    }
  }
}
