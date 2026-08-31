package com.pickleball.analyzer.presentation.analysis

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pickleball.analyzer.analysis.AnalysisStage

@Composable
fun AnalysisScreen(
    onAnalysisComplete: () -> Unit,
    viewModel: AnalysisViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) {
            onAnalysisComplete()
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Analyzing video...",
                style = MaterialTheme.typography.headlineSmall,
            )

            LinearProgressIndicator(
                progress = { uiState.progress },
                modifier = Modifier.fillMaxWidth(),
            )

            StageIndicator(
                label = "Ball detection",
                active = uiState.stage >= AnalysisStage.BALL_DETECTION,
            )
            StageIndicator(
                label = "Player detection",
                active = uiState.stage >= AnalysisStage.PLAYER_DETECTION,
            )
            StageIndicator(
                label = "Shot detection",
                active = uiState.stage >= AnalysisStage.SHOT_DETECTION,
            )
            StageIndicator(
                label = "Speed estimation",
                active = uiState.stage >= AnalysisStage.SPEED_ESTIMATION,
            )

            uiState.error?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun StageIndicator(label: String, active: Boolean) {
    Text(
        text = if (active) "✓ $label" else "○ $label",
        color = if (active) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        },
    )
}
