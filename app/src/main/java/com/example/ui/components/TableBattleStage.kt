package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BetZone
import com.example.model.ChipDenomination
import com.example.model.RoundOutcome
import com.example.model.RoundPhase
import com.example.model.TablePlayerDirectory
import com.example.model.TableSeatPlayer
import com.example.ui.DragonTigerUiState
import com.example.ui.theme.Chip1000Color
import com.example.ui.theme.Chip100Color
import com.example.ui.theme.Chip500Color
import com.example.ui.theme.Chip50Color
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DragonAccent
import com.example.ui.theme.DragonCrimsonDark
import com.example.ui.theme.DragonCrimsonLight
import com.example.ui.theme.EmeraldFeltDark
import com.example.ui.theme.EmeraldFeltLight
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.ImperialGoldDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LossRose
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPearl
import com.example.ui.theme.TieAccent
import com.example.ui.theme.TieJadeDark
import com.example.ui.theme.TieJadeLight
import com.example.ui.theme.TigerAccent
import com.example.ui.theme.TigerAmberDark
import com.example.ui.theme.TigerAmberLight
import com.example.ui.theme.WinGreen

@Composable
fun TopHudBar(
  state: DragonTigerUiState,
  onOpenRules: () -> Unit,
  onReshuffle: () -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Bankroll & Bonus Pill
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Surface(
        color = ObsidianElevated,
        shape = RoundedCornerShape(999.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ImperialGold.copy(alpha = 0.65f)),
        modifier = Modifier.testTag("bankroll_badge")
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Box(
            modifier = Modifier
              .size(16.dp)
              .clip(CircleShape)
              .background(
                Brush.radialGradient(listOf(ImperialGoldBright, ImperialGoldDark))
              )
              .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
          )
          Text(
            text = formatChips(state.bankroll),
            style = MaterialTheme.typography.labelLarge.copy(
              fontFamily = JetBrainsMonoFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp
            ),
            color = ImperialGoldBright
          )
        }
      }
    }

    // Shoe & Utility Icons
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Surface(
        color = ObsidianElevated,
        shape = RoundedCornerShape(999.dp),
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(999.dp))
          .clickable(enabled = state.phase == RoundPhase.BETTING) { onReshuffle() }
          .testTag("shoe_chip")
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Icon(
            imageVector = Icons.Filled.Shuffle,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(14.dp)
          )
          Text(
            text = "${state.shoeCardsRemaining}",
            style = MaterialTheme.typography.labelSmall,
            color = TextPearl
          )
        }
      }

      IconButton(
        onClick = onOpenRules,
        modifier = Modifier.testTag("rules_button")
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.HelpOutline,
          contentDescription = stringResource(R.string.cd_rules_button),
          tint = ImperialGold
        )
      }
    }
  }
}

@Composable
fun BattleArenaStage(
  state: DragonTigerUiState,
  modifier: Modifier = Modifier
) {
  val outcome = state.lastSettlement?.outcome
  val dragonWon = state.phase == RoundPhase.RESULT && outcome == RoundOutcome.DRAGON_WIN
  val tigerWon = state.phase == RoundPhase.RESULT && outcome == RoundOutcome.TIGER_WIN
  val tieWon = state.phase == RoundPhase.RESULT && outcome == RoundOutcome.TIE

  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp)
      .clip(RoundedCornerShape(22.dp))
      .background(
        Brush.radialGradient(
          colors = listOf(EmeraldFeltLight, EmeraldFeltDark),
          radius = 900f
        )
      )
      .border(1.5.dp, ImperialGold.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
  ) {
    // Subtle gold table filigree frame
    Canvas(modifier = Modifier.matchParentSize()) {
      drawRoundRect(
        color = ImperialGold.copy(alpha = 0.22f),
        topLeft = Offset(8.dp.toPx(), 8.dp.toPx()),
        size = androidx.compose.ui.geometry.Size(
          size.width - 16.dp.toPx(),
          size.height - 16.dp.toPx()
        ),
        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
        style = Stroke(width = 1.dp.toPx())
      )
    }

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Status / Timer Header Pill
      PhaseStatusBanner(state = state)

      Spacer(modifier = Modifier.height(10.dp))

      // Dragon vs Tiger Face-Off Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // DRAGON SIDE
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.weight(1f)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Image(
              painter = painterResource(id = R.drawable.dragon_emblem_1796654983669),
              contentDescription = stringResource(R.string.cd_dragon_emblem),
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .border(1.5.dp, DragonAccent, CircleShape)
            )
            Text(
              text = stringResource(R.string.dragon_label),
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
              ),
              color = if (dragonWon) ImperialGoldBright else DragonAccent
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          PlayingCardSlot(
            card = state.dragonCard,
            revealed = state.dragonCardRevealed,
            sideLabel = "DRAGON",
            accentColor = DragonAccent,
            isWinner = dragonWon || tieWon,
            modifier = Modifier.width(86.dp)
          )
        }

        // CENTER VS + TIMER RING
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
          modifier = Modifier.padding(horizontal = 6.dp)
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.size(62.dp)) {
            if (state.phase == RoundPhase.BETTING && state.autoTimerEnabled) {
              val progress = state.secondsRemaining.toFloat() / DragonTigerUiState.BETTING_DURATION_SECONDS.toFloat()
              CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(58.dp),
                color = if (state.secondsRemaining <= 4) DragonAccent else ImperialGoldBright,
                trackColor = Color.White.copy(alpha = 0.14f),
                strokeWidth = 3.5.dp
              )
            } else {
              Box(
                modifier = Modifier
                  .size(54.dp)
                  .clip(CircleShape)
                  .border(1.5.dp, ImperialGold.copy(alpha = 0.6f), CircleShape)
              )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              if (state.phase == RoundPhase.BETTING && state.autoTimerEnabled) {
                Text(
                  text = "${state.secondsRemaining}s",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 16.sp,
                  color = if (state.secondsRemaining <= 4) DragonAccent else ImperialGoldBright
                )
              } else {
                Text(
                  text = stringResource(R.string.vs_label),
                  fontFamily = CinzelFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 18.sp,
                  color = ImperialGoldBright
                )
              }
            }
          }

          if (state.totalCurrentBet > 0L) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "BET ${formatChips(state.totalCurrentBet)}",
              style = MaterialTheme.typography.labelSmall,
              color = ImperialGoldBright
            )
          }
        }

        // TIGER SIDE
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.weight(1f)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = stringResource(R.string.tiger_label),
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
              ),
              color = if (tigerWon) ImperialGoldBright else TigerAccent
            )
            Image(
              painter = painterResource(id = R.drawable.tiger_emblem_1796654984053),
              contentDescription = stringResource(R.string.cd_tiger_emblem),
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .border(1.5.dp, TigerAccent, CircleShape)
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          PlayingCardSlot(
            card = state.tigerCard,
            revealed = state.tigerCardRevealed,
            sideLabel = "TIGER",
            accentColor = TigerAccent,
            isWinner = tigerWon || tieWon,
            modifier = Modifier.width(86.dp)
          )
        }
      }

      // Floating Outcome / Payout Announcement
      AnimatedVisibility(
        visible = state.phase == RoundPhase.RESULT && state.lastSettlement != null,
        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.85f),
        exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.9f)
      ) {
        state.lastSettlement?.let { settlement ->
          Spacer(modifier = Modifier.height(10.dp))
          val (bannerTitle, bannerColor) = when (settlement.outcome) {
            RoundOutcome.DRAGON_WIN -> stringResource(R.string.dragon_wins) to DragonAccent
            RoundOutcome.TIGER_WIN -> stringResource(R.string.tiger_wins) to TigerAccent
            RoundOutcome.TIE -> stringResource(R.string.tie_wins) to TieAccent
          }
          Surface(
            color = ObsidianNight.copy(alpha = 0.9f),
            shape = RoundedCornerShape(999.dp),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, bannerColor)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Text(
                text = bannerTitle,
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = bannerColor
              )
              if (settlement.totalStaked > 0L) {
                val profitText = when {
                  settlement.netProfit > 0L -> "+${formatChips(settlement.totalPayout)}"
                  settlement.totalPayout > 0L -> "50% Back (+${formatChips(settlement.totalPayout)})"
                  else -> "-${formatChips(settlement.totalStaked)}"
                }
                val profitColor = when {
                  settlement.netProfit > 0L -> WinGreen
                  settlement.totalPayout > 0L -> ImperialGoldBright
                  else -> LossRose
                }
                Text(
                  text = profitText,
                  fontFamily = JetBrainsMonoFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = profitColor
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PhaseStatusBanner(state: DragonTigerUiState) {
  val text = when {
    state.statusMessage != null -> state.statusMessage
    state.shoeReshuffledNotice && state.phase != RoundPhase.BETTING -> "8-DECK SHOE RESHUFFLED • DEALING"
    state.phase == RoundPhase.BETTING -> stringResource(R.string.place_your_bets)
    state.phase == RoundPhase.DEALING_DRAGON || state.phase == RoundPhase.DEALING_TIGER -> stringResource(R.string.dealing_cards)
    state.phase == RoundPhase.RESULT -> "ROUND COMPLETE"
    else -> stringResource(R.string.place_your_bets)
  }

  Surface(
    color = ObsidianNight.copy(alpha = 0.68f),
    shape = RoundedCornerShape(999.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, ImperialGold.copy(alpha = 0.35f))
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp
      ),
      color = ImperialGoldBright,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
    )
  }
}

@Composable
fun BettingFeltGrid(
  state: DragonTigerUiState,
  onPlaceBet: (BetZone) -> Unit,
  modifier: Modifier = Modifier
) {
  val haptics = LocalHapticFeedback.current
  val canBet = state.phase == RoundPhase.BETTING
  val outcome = state.lastSettlement?.outcome
  val isResult = state.phase == RoundPhase.RESULT

  val infiniteTransition = rememberInfiniteTransition(label = "winPulse")
  val winGlowAlpha by infiniteTransition.animateFloat(
    initialValue = 0.45f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
    label = "winGlowAlpha"
  )

  val dragonTableCoins = remember(state.roundSeed, state.secondsRemaining, state.phase) {
    TablePlayerDirectory.tableCoinsForZone(
      zone = BetZone.DRAGON,
      roundSeed = state.roundSeed,
      secondsRemaining = state.secondsRemaining,
      phase = state.phase
    )
  }
  val tieTableCoins = remember(state.roundSeed, state.secondsRemaining, state.phase) {
    TablePlayerDirectory.tableCoinsForZone(
      zone = BetZone.TIE,
      roundSeed = state.roundSeed,
      secondsRemaining = state.secondsRemaining,
      phase = state.phase
    )
  }
  val tigerTableCoins = remember(state.roundSeed, state.secondsRemaining, state.phase) {
    TablePlayerDirectory.tableCoinsForZone(
      zone = BetZone.TIGER,
      roundSeed = state.roundSeed,
      secondsRemaining = state.secondsRemaining,
      phase = state.phase
    )
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    // Professional Casino Felt Betting Mat
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(
          Brush.verticalGradient(
            listOf(Color(0xFF14211D), Color(0xFF0A1412))
          )
        )
        .border(1.5.dp, ImperialGold.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
        .padding(7.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
      ) {
        BetZoneCard(
          title = stringResource(R.string.dragon_label),
          payoutText = stringResource(R.string.payout_one_to_one),
          userBetAmount = state.currentBets[BetZone.DRAGON] ?: 0L,
          zoneTotalAmount = state.zoneTotals[BetZone.DRAGON] ?: 0L,
          tableCoins = dragonTableCoins,
          emblemResId = R.drawable.dragon_emblem_1796654983669,
          emblemAtEnd = false,
          gradientColors = listOf(DragonCrimsonLight, DragonCrimsonDark),
          accentColor = DragonAccent,
          isWinningZone = isResult && outcome == RoundOutcome.DRAGON_WIN,
          glowAlpha = winGlowAlpha,
          enabled = canBet,
          testTag = "bet_zone_dragon",
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onPlaceBet(BetZone.DRAGON)
          },
          modifier = Modifier.weight(1.18f)
        )

        BetZoneCard(
          title = stringResource(R.string.tie_label),
          payoutText = stringResource(R.string.payout_tie),
          userBetAmount = state.currentBets[BetZone.TIE] ?: 0L,
          zoneTotalAmount = state.zoneTotals[BetZone.TIE] ?: 0L,
          tableCoins = tieTableCoins,
          emblemResId = null,
          emblemAtEnd = false,
          gradientColors = listOf(TieJadeLight, TieJadeDark),
          accentColor = TieAccent,
          isWinningZone = isResult && outcome == RoundOutcome.TIE,
          glowAlpha = winGlowAlpha,
          enabled = canBet,
          testTag = "bet_zone_tie",
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onPlaceBet(BetZone.TIE)
          },
          modifier = Modifier.weight(0.92f)
        )

        BetZoneCard(
          title = stringResource(R.string.tiger_label),
          payoutText = stringResource(R.string.payout_one_to_one),
          userBetAmount = state.currentBets[BetZone.TIGER] ?: 0L,
          zoneTotalAmount = state.zoneTotals[BetZone.TIGER] ?: 0L,
          tableCoins = tigerTableCoins,
          emblemResId = R.drawable.tiger_emblem_1796654984053,
          emblemAtEnd = true,
          gradientColors = listOf(TigerAmberLight, TigerAmberDark),
          accentColor = TigerAccent,
          isWinningZone = isResult && outcome == RoundOutcome.TIGER_WIN,
          glowAlpha = winGlowAlpha,
          enabled = canBet,
          testTag = "bet_zone_tiger",
          onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onPlaceBet(BetZone.TIGER)
          },
          modifier = Modifier.weight(1.18f)
        )
      }
    }

    TablePlayersBox(
      state = state,
      modifier = Modifier.testTag("table_players_box")
    )
  }
}

@Composable
private fun TablePlayersBox(
  state: DragonTigerUiState,
  modifier: Modifier = Modifier
) {
  val avatarColors = listOf(
    ImperialGold,
    DragonCrimsonLight,
    Chip100Color,
    Chip500Color,
    Chip50Color,
    Chip1000Color
  )

  Surface(
    color = ObsidianSurface,
    shape = RoundedCornerShape(16.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, ObsidianCardBorder),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "TABLE PLAYERS",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
          ),
          color = ImperialGoldBright
        )
        Text(
          text = "Table Pot: ${formatChips(state.tableTotalPot)}",
          style = MaterialTheme.typography.labelSmall,
          color = TextPearl
        )
      }

      val outcome = state.lastSettlement?.outcome
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .height(164.dp)
          .testTag("table_players_scroll_list"),
        verticalArrangement = Arrangement.spacedBy(5.dp)
      ) {
        item(key = 0) {
          TablePlayerLineRow(
            seat = state.yourSeat,
            phase = state.phase,
            avatarColor = avatarColors[0]
          )
        }
        items(count = state.totalTableUsers - 1, key = { it + 1 }) { index ->
          val seat = TablePlayerDirectory.seatForRound(
            seatId = index + 1,
            roundSeed = state.roundSeed,
            secondsRemaining = state.secondsRemaining,
            phase = state.phase,
            outcome = outcome
          )
          TablePlayerLineRow(
            seat = seat,
            phase = state.phase,
            avatarColor = avatarColors[seat.avatarIndex % avatarColors.size]
          )
        }
      }
    }
  }
}

@Composable
private fun TablePlayerLineRow(
  seat: TableSeatPlayer,
  phase: RoundPhase,
  avatarColor: Color,
  modifier: Modifier = Modifier
) {
  val didWin = phase == RoundPhase.RESULT && seat.betAmount > 0L && seat.lastPayout > seat.betAmount
  val halfBack = phase == RoundPhase.RESULT && seat.betAmount > 0L && seat.lastPayout > 0L && seat.lastPayout < seat.betAmount
  val didLose = phase == RoundPhase.RESULT && seat.betAmount > 0L && seat.lastPayout == 0L

  val zoneBadge = when (seat.betZone) {
    BetZone.DRAGON -> "DRAGON" to DragonAccent
    BetZone.TIGER -> "TIGER" to TigerAccent
    BetZone.TIE -> "TIE" to TieAccent
    null -> null
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(10.dp))
      .background(if (seat.isYou) ObsidianElevated.copy(alpha = 0.95f) else ObsidianElevated.copy(alpha = 0.65f))
      .border(
        width = if (didWin || seat.isYou) 1.dp else 0.5.dp,
        color = when {
          didWin -> WinGreen
          seat.isYou -> ImperialGold.copy(alpha = 0.55f)
          else -> ObsidianCardBorder
        },
        shape = RoundedCornerShape(10.dp)
      )
      .padding(horizontal = 10.dp, vertical = 7.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    // Left: Avatar + Name
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.weight(1f)
    ) {
      Box(
        modifier = Modifier
          .size(26.dp)
          .clip(CircleShape)
          .background(avatarColor.copy(alpha = 0.25f))
          .border(1.dp, avatarColor, CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = seat.initials.take(2),
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
          ),
          color = TextPearl
        )
      }

      Text(
        text = seat.name,
        style = MaterialTheme.typography.bodyMedium.copy(
          fontSize = 13.sp,
          fontWeight = if (seat.isYou) FontWeight.Bold else FontWeight.SemiBold
        ),
        color = if (seat.isYou) ImperialGoldBright else TextPearl,
        maxLines = 1
      )
    }

    // Right: Bet Zone Pill + Bet / Payout Amount
    if (zoneBadge != null && seat.betAmount > 0L) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Surface(
          color = zoneBadge.second.copy(alpha = 0.16f),
          shape = RoundedCornerShape(6.dp),
          border = androidx.compose.foundation.BorderStroke(0.8.dp, zoneBadge.second.copy(alpha = 0.55f))
        ) {
          Text(
            text = zoneBadge.first,
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold
            ),
            color = zoneBadge.second,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
          )
        }

        val amountText = when {
          didWin -> "+${formatChips(seat.lastPayout)}"
          halfBack -> "50% (+${formatChips(seat.lastPayout)})"
          didLose -> "-${formatChips(seat.betAmount)}"
          else -> formatChips(seat.betAmount)
        }
        val amountColor = when {
          didWin -> WinGreen
          halfBack -> ImperialGoldBright
          didLose -> LossRose
          else -> ImperialGoldBright
        }
        Text(
          text = amountText,
          style = MaterialTheme.typography.labelLarge.copy(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          ),
          color = amountColor,
          maxLines = 1
        )
      }
    } else {
      Text(
        text = "Waiting…",
        style = MaterialTheme.typography.labelSmall,
        color = TextMuted
      )
    }
  }
}

@Composable
private fun BetZoneCard(
  title: String,
  payoutText: String,
  userBetAmount: Long,
  zoneTotalAmount: Long,
  tableCoins: List<ChipDenomination>,
  emblemResId: Int?,
  emblemAtEnd: Boolean,
  gradientColors: List<Color>,
  accentColor: Color,
  isWinningZone: Boolean,
  glowAlpha: Float,
  enabled: Boolean,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val borderColor = when {
    isWinningZone -> ImperialGoldBright.copy(alpha = glowAlpha)
    userBetAmount > 0L -> ImperialGoldBright
    else -> ImperialGold.copy(alpha = 0.42f)
  }
  val userCoins = remember(userBetAmount) {
    TablePlayerDirectory.coinsForAmount(userBetAmount, maxCoins = 4)
  }

  Box(
    modifier = modifier
      .height(142.dp)
      .minimumInteractiveComponentSize()
      .then(
        if (isWinningZone) {
          Modifier.shadow(16.dp, RoundedCornerShape(14.dp), ambientColor = accentColor, spotColor = ImperialGoldBright)
        } else {
          Modifier.shadow(4.dp, RoundedCornerShape(14.dp))
        }
      )
      .clip(RoundedCornerShape(14.dp))
      .background(Brush.verticalGradient(gradientColors))
      .border(if (isWinningZone || userBetAmount > 0L) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
      .clickable(enabled = enabled, onClick = onClick)
      .testTag(testTag)
  ) {
    // Inner casino felt filigree border & circular coin-drop target
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawRoundRect(
        color = ImperialGold.copy(alpha = 0.25f),
        topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
        size = androidx.compose.ui.geometry.Size(
          size.width - 8.dp.toPx(),
          size.height - 8.dp.toPx()
        ),
        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
        style = Stroke(width = 0.9.dp.toPx())
      )
      drawCircle(
        color = ImperialGold.copy(alpha = if (userBetAmount > 0L) 0.55f else 0.28f),
        radius = (size.minDimension * 0.28f),
        center = Offset(size.width / 2f, size.height * 0.54f),
        style = Stroke(
          width = 1.2.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
        )
      )
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 6.dp, vertical = 7.dp)
    ) {
      // Top Professional Header: Emblem + Title + Odds Pill
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
      ) {
        if (emblemResId != null && !emblemAtEnd) {
          Image(
            painter = painterResource(id = emblemResId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(16.dp)
              .clip(CircleShape)
              .border(1.dp, accentColor, CircleShape)
          )
          Spacer(modifier = Modifier.width(3.dp))
        }

        Text(
          text = title,
          fontFamily = CinzelFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 11.5.sp,
          letterSpacing = 0.4.sp,
          color = if (isWinningZone) ImperialGoldBright else TextPearl,
          maxLines = 1,
          softWrap = false
        )

        Spacer(modifier = Modifier.width(3.dp))

        Surface(
          color = ObsidianNight.copy(alpha = 0.55f),
          shape = RoundedCornerShape(6.dp),
          border = androidx.compose.foundation.BorderStroke(0.6.dp, ImperialGold.copy(alpha = 0.45f))
        ) {
          Text(
            text = payoutText,
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 8.5.sp,
              fontWeight = FontWeight.Bold
            ),
            color = ImperialGoldBright,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
          )
        }

        if (emblemResId != null && emblemAtEnd) {
          Spacer(modifier = Modifier.width(3.dp))
          Image(
            painter = painterResource(id = emblemResId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(16.dp)
              .clip(CircleShape)
              .border(1.dp, accentColor, CircleShape)
          )
        }
      }

      // Center Felt Arena: Live Table Coins + Your Stacked Coins
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentAlignment = Alignment.Center
      ) {
        if (tableCoins.isEmpty() && userCoins.isEmpty()) {
          Text(
            text = "TAP TO BET",
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 9.sp,
              letterSpacing = 0.6.sp
            ),
            color = Color.White.copy(alpha = 0.4f),
            textAlign = TextAlign.Center
          )
        } else {
          // Scattered table player coins on the felt
          val scatterOffsets = remember {
            listOf(
              (-22).dp to (-6).dp,
              20.dp to (-8).dp,
              (-16).dp to 10.dp,
              22.dp to 9.dp,
              (-4).dp to (-12).dp,
              6.dp to 12.dp
            )
          }
          tableCoins.forEachIndexed { index, coin ->
            val (dx, dy) = scatterOffsets[index % scatterOffsets.size]
            MiniTableCoin(
              chip = coin,
              size = 20.dp,
              highlighted = false,
              modifier = Modifier.offset(x = dx, y = dy)
            )
          }

          // Your own prominent stacked betting coins in center foreground
          if (userCoins.isNotEmpty()) {
            Box(contentAlignment = Alignment.Center) {
              userCoins.forEachIndexed { idx, coin ->
                MiniTableCoin(
                  chip = coin,
                  size = 25.dp,
                  highlighted = true,
                  modifier = Modifier.offset(y = (-idx * 3).dp)
                )
              }
            }
          }
        }

        // User's personal bet chip tag pinned neatly when user has bet
        if (userBetAmount > 0L) {
          Surface(
            color = ObsidianNight.copy(alpha = 0.92f),
            shape = RoundedCornerShape(999.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, ImperialGoldBright),
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .padding(bottom = 1.dp)
          ) {
            Text(
              text = "YOU ${formatChips(userBetAmount)}",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
              ),
              color = ImperialGoldBright,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
            )
          }
        }
      }

      // Bottom Table Coins Total Bar
      Surface(
        color = ObsidianNight.copy(alpha = 0.62f),
        shape = RoundedCornerShape(999.dp),
        border = androidx.compose.foundation.BorderStroke(0.6.dp, ImperialGold.copy(alpha = 0.3f))
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          CompactGoldCoin(size = 11.dp)
          Text(
            text = formatChips(zoneTotalAmount),
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold
            ),
            color = TextPearl,
            maxLines = 1
          )
        }
      }
    }
  }
}
