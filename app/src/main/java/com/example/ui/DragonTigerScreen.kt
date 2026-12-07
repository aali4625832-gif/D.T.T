package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.RoundPhase
import com.example.ui.components.BattleArenaStage
import com.example.ui.components.BettingFeltGrid
import com.example.ui.components.ChipRack
import com.example.ui.components.CompactBeadRoadStrip
import com.example.ui.components.RoadmapTrendsDialog
import com.example.ui.components.RulesAndPayoutsDialog
import com.example.ui.components.TopHudBar
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.WinGreen

private enum class ActiveModal {
  NONE,
  TRENDS,
  RULES
}

@Composable
fun DragonTigerScreen(
  viewModel: DragonTigerViewModel,
  modifier: Modifier = Modifier
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  var activeModal by rememberSaveable { mutableStateOf(ActiveModal.NONE) }

  LaunchedEffect(activeModal) {
    viewModel.setModalOpen(activeModal != ActiveModal.NONE)
  }

  BackHandler(enabled = activeModal != ActiveModal.NONE) {
    activeModal = ActiveModal.NONE
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = ObsidianNight,
    contentWindowInsets = WindowInsets.safeDrawing
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0xFF150D1A), ObsidianNight, Color(0xFF070509))
          )
        )
        .padding(innerPadding)
    ) {
      BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
      ) {
        val isWide = maxWidth >= 720.dp

        if (isWide) {
          // Expanded tablet / landscape salon layout
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Column(
              modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
              verticalArrangement = Arrangement.SpaceBetween
            ) {
              TopHudBar(
                state = state,
                onOpenRules = { activeModal = ActiveModal.RULES },
                onReshuffle = viewModel::manualReshuffleShoe
              )
              BattleArenaStage(state = state)
              Spacer(Modifier.height(8.dp))
              BettingFeltGrid(state = state, onPlaceBet = viewModel::placeBet)
              Spacer(Modifier.height(8.dp))
              ChipRack(
                selectedChip = state.selectedChip,
                bankroll = state.bankroll,
                enabled = state.phase == RoundPhase.BETTING,
                onSelectChip = viewModel::selectChip
              )
            }

            Column(
              modifier = Modifier
                .weight(0.75f)
                .fillMaxHeight()
                .background(ObsidianSurface, RoundedCornerShape(20.dp))
                .padding(vertical = 10.dp),
              verticalArrangement = Arrangement.SpaceBetween
            ) {
              CompactBeadRoadStrip(
                history = state.roundHistory,
                roadmapPercentages = state.roadmapPercentages,
                onOpenTrends = { activeModal = ActiveModal.TRENDS }
              )
              if (state.canClaimFreeRefill) {
                Button(
                  onClick = viewModel::claimFreeRefill,
                  colors = ButtonDefaults.buttonColors(
                    containerColor = WinGreen,
                    contentColor = ObsidianNight
                  ),
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .height(48.dp)
                    .testTag("inline_refill_button")
                ) {
                  Text(stringResource(R.string.refill_chips), fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        } else {
          // Handheld Portrait Primary Casino Table Layout
          Column(
            modifier = Modifier
              .widthIn(max = 560.dp)
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(bottom = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              TopHudBar(
                state = state,
                onOpenRules = { activeModal = ActiveModal.RULES },
                onReshuffle = viewModel::manualReshuffleShoe
              )

              BattleArenaStage(state = state)

              if (state.canClaimFreeRefill) {
                Button(
                  onClick = viewModel::claimFreeRefill,
                  colors = ButtonDefaults.buttonColors(
                    containerColor = WinGreen,
                    contentColor = ObsidianNight
                  ),
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .height(48.dp)
                    .testTag("inline_refill_button")
                ) {
                  Text(stringResource(R.string.refill_chips), fontWeight = FontWeight.Bold)
                }
              }

              BettingFeltGrid(
                state = state,
                onPlaceBet = viewModel::placeBet
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              ChipRack(
                selectedChip = state.selectedChip,
                bankroll = state.bankroll,
                enabled = state.phase == RoundPhase.BETTING,
                onSelectChip = viewModel::selectChip
              )

              CompactBeadRoadStrip(
                history = state.roundHistory,
                roadmapPercentages = state.roadmapPercentages,
                onOpenTrends = { activeModal = ActiveModal.TRENDS }
              )
            }
          }
        }
      }
    }
  }

  when (activeModal) {
    ActiveModal.TRENDS -> RoadmapTrendsDialog(
      state = state,
      onDismiss = { activeModal = ActiveModal.NONE }
    )
    ActiveModal.RULES -> RulesAndPayoutsDialog(
      onDismiss = { activeModal = ActiveModal.NONE }
    )
    ActiveModal.NONE -> Unit
  }
}
