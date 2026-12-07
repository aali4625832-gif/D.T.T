package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChipDenomination
import com.example.ui.theme.Chip1000Color
import com.example.ui.theme.Chip100Color
import com.example.ui.theme.Chip10Color
import com.example.ui.theme.Chip5000Color
import com.example.ui.theme.Chip500Color
import com.example.ui.theme.Chip50Color
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.TextPearl
import java.text.NumberFormat
import java.util.Locale

fun chipPrimaryColor(chip: ChipDenomination): Color = when (chip) {
  ChipDenomination.CHIP_10 -> Chip10Color
  ChipDenomination.CHIP_50 -> Chip50Color
  ChipDenomination.CHIP_100 -> Chip100Color
  ChipDenomination.CHIP_500 -> Chip500Color
  ChipDenomination.CHIP_1000 -> Chip1000Color
  ChipDenomination.CHIP_5000 -> Chip5000Color
}

fun formatChips(amount: Long): String {
  return NumberFormat.getNumberInstance(Locale.US).format(amount)
}

@Composable
fun ChipRack(
  selectedChip: ChipDenomination,
  bankroll: Long,
  enabled: Boolean,
  onSelectChip: (ChipDenomination) -> Unit,
  modifier: Modifier = Modifier
) {
  val haptics = LocalHapticFeedback.current
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 6.dp),
    horizontalArrangement = Arrangement.SpaceEvenly,
    verticalAlignment = Alignment.CenterVertically
  ) {
    ChipDenomination.entries.forEach { chip ->
      val isSelected = chip == selectedChip
      val isAffordable = bankroll >= chip.amount
      val liftOffset by animateDpAsState(
        targetValue = if (isSelected) (-6).dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chipLift"
      )
      val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.12f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chipScale"
      )

      CasinoChipView(
        chip = chip,
        size = 46.dp,
        isSelected = isSelected,
        dimmed = !enabled || !isAffordable,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .offset(y = liftOffset)
          .scale(scale)
          .testTag("chip_${chip.amount}")
          .clip(CircleShape)
          .clickable(enabled = enabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelectChip(chip)
          }
      )
    }
  }
}

@Composable
fun CasinoChipView(
  chip: ChipDenomination,
  size: Dp,
  isSelected: Boolean,
  dimmed: Boolean = false,
  modifier: Modifier = Modifier
) {
  val baseColor = chipPrimaryColor(chip)
  val alpha = if (dimmed) 0.45f else 1f
  val ringColor = if (chip == ChipDenomination.CHIP_5000 || chip == ChipDenomination.CHIP_1000) {
    ImperialGoldBright
  } else {
    Color.White
  }

  Box(
    modifier = modifier
      .size(size)
      .then(
        if (isSelected) {
          Modifier
            .shadow(10.dp, CircleShape, ambientColor = ImperialGoldBright, spotColor = ImperialGoldBright)
            .border(2.dp, ImperialGoldBright, CircleShape)
        } else {
          Modifier.shadow(3.dp, CircleShape)
        }
      )
      .clip(CircleShape)
      .background(baseColor.copy(alpha = alpha)),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.size(size)) {
      // Outer dashed casino rim
      drawCircle(
        color = ringColor.copy(alpha = 0.85f * alpha),
        radius = this.size.minDimension / 2f - 3.dp.toPx(),
        style = Stroke(
          width = 3.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
        )
      )
      // Inner solid circle
      drawCircle(
        color = Color.Black.copy(alpha = 0.25f * alpha),
        radius = this.size.minDimension * 0.34f
      )
      drawCircle(
        color = ImperialGold.copy(alpha = 0.7f * alpha),
        radius = this.size.minDimension * 0.34f,
        style = Stroke(width = 1.dp.toPx())
      )
    }
    Text(
      text = chip.label,
      color = TextPearl.copy(alpha = alpha),
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSize = if (chip.label.length >= 3) 10.sp else 11.sp
    )
  }
}

@Composable
fun BetChipBadge(
  amount: Long,
  modifier: Modifier = Modifier
) {
  if (amount <= 0L) return
  val chipColor = when {
    amount >= 5000L -> Chip5000Color
    amount >= 1000L -> Chip1000Color
    amount >= 500L -> Chip500Color
    amount >= 100L -> Chip100Color
    amount >= 50L -> Chip50Color
    else -> Chip10Color
  }

  Row(
    modifier = modifier
      .shadow(4.dp, RoundedCornerShape(999.dp))
      .clip(RoundedCornerShape(999.dp))
      .background(ObsidianNight.copy(alpha = 0.88f))
      .border(1.dp, ImperialGoldBright, RoundedCornerShape(999.dp))
      .padding(horizontal = 8.dp, vertical = 3.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp)
  ) {
    Box(
      modifier = Modifier
        .size(12.dp)
        .clip(CircleShape)
        .background(chipColor)
        .border(1.dp, ImperialGoldBright, CircleShape)
    )
    Text(
      text = formatChips(amount),
      style = MaterialTheme.typography.labelSmall.copy(
        fontFamily = JetBrainsMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp
      ),
      color = ImperialGoldBright
    )
  }
}

@Composable
fun MiniTableCoin(
  chip: ChipDenomination,
  size: Dp = 24.dp,
  highlighted: Boolean = false,
  modifier: Modifier = Modifier
) {
  val baseColor = chipPrimaryColor(chip)
  val ringColor = if (highlighted || chip == ChipDenomination.CHIP_5000 || chip == ChipDenomination.CHIP_1000) {
    ImperialGoldBright
  } else {
    Color.White
  }

  Box(
    modifier = modifier
      .size(size)
      .shadow(if (highlighted) 6.dp else 3.dp, CircleShape)
      .clip(CircleShape)
      .background(baseColor)
      .border(if (highlighted) 1.5.dp else 1.dp, ringColor.copy(alpha = 0.9f), CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.size(size)) {
      drawCircle(
        color = ringColor.copy(alpha = 0.8f),
        radius = this.size.minDimension / 2f - 2.dp.toPx(),
        style = Stroke(
          width = 1.8.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f), 0f)
        )
      )
      drawCircle(
        color = Color.Black.copy(alpha = 0.28f),
        radius = this.size.minDimension * 0.33f
      )
    }
    Text(
      text = chip.label,
      color = TextPearl,
      fontFamily = JetBrainsMonoFontFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSize = when {
        size <= 20.dp -> 6.sp
        chip.label.length >= 3 -> 7.sp
        else -> 8.sp
      }
    )
  }
}

@Composable
fun CompactGoldCoin(
  size: Dp = 13.dp,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(ImperialGold)
      .border(1.dp, ImperialGoldBright, CircleShape),
    contentAlignment = Alignment.Center
  ) {
    Box(
      modifier = Modifier
        .size(size * 0.45f)
        .clip(CircleShape)
        .background(ObsidianNight.copy(alpha = 0.45f))
    )
  }
}

