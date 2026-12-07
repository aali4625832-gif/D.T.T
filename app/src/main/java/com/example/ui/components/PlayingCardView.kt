package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PlayingCard
import com.example.ui.theme.CardBackMaroon
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CardSuitBlack
import com.example.ui.theme.CardSuitRed
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.ImperialGoldDark

@Composable
fun PlayingCardSlot(
  card: PlayingCard?,
  revealed: Boolean,
  sideLabel: String,
  accentColor: Color,
  isWinner: Boolean,
  modifier: Modifier = Modifier
) {
  val density = LocalDensity.current.density
  val rotation by animateFloatAsState(
    targetValue = if (card != null && revealed) 180f else 0f,
    animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing),
    label = "cardFlip"
  )

  val borderBrush = if (isWinner) {
    Brush.linearGradient(listOf(ImperialGoldBright, accentColor, ImperialGoldBright))
  } else {
    Brush.linearGradient(listOf(ImperialGold.copy(alpha = 0.45f), ImperialGoldDark.copy(alpha = 0.35f)))
  }

  Box(
    modifier = modifier
      .aspectRatio(0.70f)
      .then(
        if (isWinner) {
          Modifier.shadow(16.dp, RoundedCornerShape(12.dp), ambientColor = accentColor, spotColor = ImperialGoldBright)
        } else {
          Modifier.shadow(6.dp, RoundedCornerShape(12.dp))
        }
      )
      .clip(RoundedCornerShape(12.dp))
      .background(Color.Black.copy(alpha = 0.25f))
      .border(
        width = if (isWinner) 2.5.dp else 1.dp,
        brush = borderBrush,
        shape = RoundedCornerShape(12.dp)
      ),
    contentAlignment = Alignment.Center
  ) {
    if (card == null) {
      // Empty etched slot waiting for deal
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
          .fillMaxSize()
          .padding(6.dp)
          .border(
            width = 1.dp,
            color = ImperialGold.copy(alpha = 0.22f),
            shape = RoundedCornerShape(8.dp)
          )
      ) {
        Text(
          text = sideLabel,
          style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = CinzelFontFamily,
            letterSpacing = 1.2.sp,
            fontSize = 10.sp
          ),
          color = ImperialGold.copy(alpha = 0.5f)
        )
      }
    } else {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .graphicsLayer {
            rotationY = rotation
            cameraDistance = 14f * density
          }
      ) {
        if (rotation <= 90f) {
          CardBackFace()
        } else {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .graphicsLayer { rotationY = 180f }
          ) {
            CardFrontFace(card = card, isWinner = isWinner)
          }
        }
      }
    }
  }
}

@Composable
private fun CardBackFace() {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.linearGradient(
          colors = listOf(CardBackMaroon, Color(0xFF33060C))
        )
      )
      .padding(5.dp)
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawRoundRect(
        color = ImperialGold.copy(alpha = 0.75f),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        style = Stroke(width = 1.5.dp.toPx())
      )
      val step = 10.dp.toPx()
      var x = step
      while (x < size.width - 4.dp.toPx()) {
        drawLine(
          color = ImperialGold.copy(alpha = 0.22f),
          start = Offset(x, 4.dp.toPx()),
          end = Offset(size.width - x, size.height - 4.dp.toPx()),
          strokeWidth = 0.8.dp.toPx()
        )
        drawLine(
          color = ImperialGold.copy(alpha = 0.22f),
          start = Offset(size.width - x, 4.dp.toPx()),
          end = Offset(x, size.height - 4.dp.toPx()),
          strokeWidth = 0.8.dp.toPx()
        )
        x += step
      }
      drawCircle(
        color = ImperialGold.copy(alpha = 0.85f),
        radius = size.minDimension * 0.16f,
        style = Stroke(width = 1.5.dp.toPx())
      )
    }
  }
}

@Composable
private fun CardFrontFace(
  card: PlayingCard,
  isWinner: Boolean
) {
  val suitColor = if (card.suit.isRed) CardSuitRed else CardSuitBlack
  val bgColor = if (isWinner) Color(0xFFFFFDF7) else CardIvory

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(bgColor)
      .padding(horizontal = 6.dp, vertical = 5.dp)
  ) {
    // Top-left corner index
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.align(Alignment.TopStart)
    ) {
      Text(
        text = card.rank.label,
        color = suitColor,
        fontSize = 15.sp,
        fontWeight = FontWeight.ExtraBold,
        lineHeight = 16.sp
      )
      Text(
        text = card.suit.symbol,
        color = suitColor,
        fontSize = 12.sp,
        lineHeight = 13.sp
      )
    }

    // Center royal suit pip
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.align(Alignment.Center)
    ) {
      Text(
        text = card.suit.symbol,
        color = suitColor,
        fontSize = 32.sp,
        lineHeight = 34.sp
      )
      if (card.rank.value >= 11 || card.rank.value == 1) {
        Text(
          text = card.rank.label,
          color = suitColor.copy(alpha = 0.85f),
          fontFamily = CinzelFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp
        )
      }
    }

    // Bottom-right corner index (inverted)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.BottomEnd),
      horizontalArrangement = Arrangement.End
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.graphicsLayer { rotationZ = 180f }
      ) {
        Text(
          text = card.rank.label,
          color = suitColor,
          fontSize = 15.sp,
          fontWeight = FontWeight.ExtraBold,
          lineHeight = 16.sp
        )
        Text(
          text = card.suit.symbol,
          color = suitColor,
          fontSize = 12.sp,
          lineHeight = 13.sp
        )
      }
    }
  }
}
