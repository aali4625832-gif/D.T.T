package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.RoundHistoryEntity
import com.example.model.RoadmapPercentages
import com.example.model.RoundOutcome
import com.example.ui.DragonTigerUiState
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DragonAccent
import com.example.ui.theme.DragonCrimsonLight
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LossRose
import com.example.ui.theme.ObsidianCardBorder
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPearl
import com.example.ui.theme.TieAccent
import com.example.ui.theme.TieJadeLight
import com.example.ui.theme.TigerAccent
import com.example.ui.theme.TigerAmberLight
import com.example.ui.theme.WinGreen

@Composable
fun CompactBeadRoadStrip(
  history: List<RoundHistoryEntity>,
  roadmapPercentages: RoadmapPercentages,
  onOpenTrends: () -> Unit,
  modifier: Modifier = Modifier
) {
  val latestFirst = history.take(36)

  Surface(
    color = ObsidianSurface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, ObsidianCardBorder),
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable { onOpenTrends() }
      .testTag("bead_road_strip")
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Filled.Analytics,
          contentDescription = stringResource(R.string.cd_trends_button),
          tint = ImperialGold,
          modifier = Modifier.size(16.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "D ${roadmapPercentages.dragonPercent}%",
            style = MaterialTheme.typography.labelSmall,
            color = DragonAccent
          )
          Text(
            text = "Tie ${roadmapPercentages.tiePercent}%",
            style = MaterialTheme.typography.labelSmall,
            color = TieAccent
          )
          Text(
            text = "T ${roadmapPercentages.tigerPercent}%",
            style = MaterialTheme.typography.labelSmall,
            color = TigerAccent
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      if (latestFirst.isEmpty()) {
        Text(
          text = "Place chips and deal to start recording shoe bead-road trends.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextMuted
        )
      } else {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(5.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          latestFirst.forEach { round ->
            BeadDot(outcomeName = round.outcome, size = 22.dp)
          }
        }
      }
    }
  }
}

@Composable
fun BeadDot(
  outcomeName: String,
  size: Dp,
  modifier: Modifier = Modifier
) {
  val (bg, border, label) = when (outcomeName) {
    RoundOutcome.DRAGON_WIN.name -> Triple(DragonCrimsonLight, DragonAccent, "D")
    RoundOutcome.TIGER_WIN.name -> Triple(TigerAmberLight, TigerAccent, "T")
    else -> Triple(TieJadeLight, TieAccent, "=")
  }

  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(bg)
      .border(1.5.dp, border, CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = label,
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = (size.value * 0.45f).sp,
      color = TextPearl
    )
  }
}

@Composable
fun RoadmapTrendsDialog(
  state: DragonTigerUiState,
  onDismiss: () -> Unit
) {
  val stats = state.stats
  val total = stats.totalRounds.coerceAtLeast(1)
  val chronological = state.roundHistory.reversed()
  val bigRoadColumns = buildBigRoadColumns(chronological)

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      color = ObsidianSurface,
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.5.dp, ImperialGold.copy(alpha = 0.6f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = stringResource(R.string.roadmap_title),
            style = MaterialTheme.typography.titleLarge,
            color = ImperialGoldBright
          )
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = stringResource(R.string.cd_close_dialog),
              tint = TextMuted
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Summary KPI Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          StatPill("Rounds", "${stats.totalRounds}", ImperialGoldBright, Modifier.weight(1f))
          StatPill("Best Streak", "${stats.bestWinStreak}", WinGreen, Modifier.weight(1f))
          StatPill("Best Win", formatChips(stats.biggestWin), TigerAccent, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Distribution Bar
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "Dragon: ${stats.dragonWins} (${state.roadmapPercentages.dragonPercent}%)",
            style = MaterialTheme.typography.labelSmall,
            color = DragonAccent
          )
          Text(
            text = "Tie: ${stats.tieWins} (${state.roadmapPercentages.tiePercent}%)",
            style = MaterialTheme.typography.labelSmall,
            color = TieAccent
          )
          Text(
            text = "Tiger: ${stats.tigerWins} (${state.roadmapPercentages.tigerPercent}%)",
            style = MaterialTheme.typography.labelSmall,
            color = TigerAccent
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = "BIG ROAD STREAKS",
          style = MaterialTheme.typography.labelSmall,
          color = ImperialGold
        )
        Spacer(modifier = Modifier.height(6.dp))

        if (bigRoadColumns.isEmpty()) {
          Text(
            text = "No rounds dealt yet.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
          )
        } else {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(ObsidianElevated)
              .padding(8.dp)
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            bigRoadColumns.takeLast(18).reversed().forEach { col ->
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                col.reversed().take(6).forEach { item ->
                  BeadDot(outcomeName = item.outcome, size = 20.dp)
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = "RECENT HANDS",
          style = MaterialTheme.typography.labelSmall,
          color = ImperialGold
        )
        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 200.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          items(state.roundHistory.take(25)) { item ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ObsidianElevated)
                .padding(horizontal = 10.dp, vertical = 7.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                BeadDot(outcomeName = item.outcome, size = 20.dp)
                Text(
                  text = "D ${item.dragonRank}${item.dragonSuit} vs T ${item.tigerRank}${item.tigerSuit}",
                  style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                  color = TextPearl
                )
              }
              if (item.totalBet > 0L) {
                Text(
                  text = if (item.netProfit >= 0L) "+${formatChips(item.payout)}" else "-${formatChips(item.totalBet)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (item.netProfit > 0L) WinGreen else if (item.payout > 0L) ImperialGoldBright else LossRose
                )
              } else {
                Text(
                  text = "Observed",
                  style = MaterialTheme.typography.labelSmall,
                  color = TextMuted
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun buildBigRoadColumns(chronological: List<RoundHistoryEntity>): List<List<RoundHistoryEntity>> {
  val columns = mutableListOf<MutableList<RoundHistoryEntity>>()
  var lastMainSide: String? = null
  for (entry in chronological) {
    val side = when (entry.outcome) {
      RoundOutcome.DRAGON_WIN.name -> RoundOutcome.DRAGON_WIN.name
      RoundOutcome.TIGER_WIN.name -> RoundOutcome.TIGER_WIN.name
      else -> lastMainSide ?: RoundOutcome.TIE.name
    }
    if (columns.isEmpty() || (side != lastMainSide && entry.outcome != RoundOutcome.TIE.name)) {
      columns.add(mutableListOf(entry))
      lastMainSide = side
    } else {
      columns.last().add(entry)
    }
  }
  return columns
}

@Composable
private fun StatPill(
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(ObsidianElevated)
      .padding(vertical = 8.dp, horizontal = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge,
      color = valueColor
    )
  }
}

@Composable
fun RulesAndPayoutsDialog(
  onDismiss: () -> Unit
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      color = ObsidianSurface,
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.5.dp, ImperialGold.copy(alpha = 0.6f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = stringResource(R.string.rules_title),
            style = MaterialTheme.typography.titleLarge,
            color = ImperialGoldBright
          )
          IconButton(onClick = onDismiss) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close_dialog), tint = TextMuted)
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = "Two single cards are dealt from an 8-deck shoe — one to Dragon and one to Tiger. The higher rank wins!",
          style = MaterialTheme.typography.bodyMedium,
          color = TextPearl
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Rank Order (Lowest to Highest): A < 2 < 3 < 4 < 5 < 6 < 7 < 8 < 9 < 10 < J < Q < K",
          style = MaterialTheme.typography.labelSmall,
          color = ImperialGoldBright
        )

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = ObsidianCardBorder)
        Spacer(modifier = Modifier.height(10.dp))

        PayoutRow("Dragon / Tiger", "1 : 1", "50% stake returned on Tie")
        PayoutRow("Tie (Same Rank)", "8 : 1", "Any suit match of equal rank")

        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          color = ObsidianElevated,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = stringResource(R.string.virtual_chips_notice),
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            modifier = Modifier.padding(10.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun PayoutRow(name: String, odds: String, note: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 5.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(text = name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp), color = TextPearl)
      Text(text = note, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp), color = TextMuted)
    }
    Surface(
      color = ImperialGold.copy(alpha = 0.16f),
      shape = RoundedCornerShape(8.dp)
    ) {
      Text(
        text = odds,
        style = MaterialTheme.typography.labelLarge,
        color = ImperialGoldBright,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
      )
    }
  }
}

@Composable
fun BonusAndRefillDialog(
  state: DragonTigerUiState,
  onClaimDailyBonus: () -> Unit,
  onClaimFreeRefill: () -> Unit,
  onDismiss: () -> Unit
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      color = ObsidianSurface,
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.5.dp, ImperialGoldBright.copy(alpha = 0.7f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = stringResource(R.string.daily_bonus),
            fontFamily = CinzelFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = ImperialGoldBright
          )
          IconButton(onClick = onDismiss) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close_dialog), tint = TextMuted)
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = "Current Balance: ${formatChips(state.bankroll)} Chips",
          style = MaterialTheme.typography.titleMedium,
          color = TextPearl
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Current Win Streak: ${state.stats.currentWinStreak} • Best: ${state.stats.bestWinStreak}",
          style = MaterialTheme.typography.bodyMedium,
          color = TextMuted
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = {
            onClaimDailyBonus()
            onDismiss()
          },
          enabled = state.canClaimDailyBonus,
          colors = ButtonDefaults.buttonColors(
            containerColor = ImperialGold,
            contentColor = ObsidianNight
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("claim_daily_bonus_button")
        ) {
          val label = if (state.canClaimDailyBonus) {
            stringResource(R.string.claim_bonus)
          } else {
            val hours = state.millisUntilNextBonus / (1000L * 60L * 60L)
            val mins = (state.millisUntilNextBonus / (1000L * 60L)) % 60L
            "Next Bonus in ${hours}h ${mins}m"
          }
          Text(text = label, fontWeight = FontWeight.Bold)
        }

        if (state.canClaimFreeRefill) {
          Spacer(modifier = Modifier.height(10.dp))
          Button(
            onClick = {
              onClaimFreeRefill()
              onDismiss()
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = WinGreen,
              contentColor = ObsidianNight
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("claim_free_refill_button")
          ) {
            Text(text = stringResource(R.string.refill_chips), fontWeight = FontWeight.Bold)
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = stringResource(R.string.virtual_chips_notice),
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
          color = TextMuted
        )
      }
    }
  }
}
