package mx.utng.utngrunner.presentation.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import mx.utng.utngrunner.domain.model.GamePhase
import mx.utng.utngrunner.domain.model.Player
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    viewModel: GameViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()
    var frame by remember { mutableLongStateOf(0L) }

    LaunchedEffect(state.phase) {
        while (state.phase == GamePhase.PLAYING) {
            delay(16L)
            frame++
        }
    }

    val hapticFeedback = LocalHapticFeedback.current
    LaunchedEffect(Unit) {
        viewModel.hapticEvents.collect { type ->
            when (type) {
                HapticType.JUMP -> hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                HapticType.HIT  -> hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onRotaryScrollEvent { event ->
                if (event.verticalScrollPixels < 0) {
                    viewModel.onJump()
                } else {
                    viewModel.onSlide()
                }
                true
            }
            .clickable { viewModel.onJump() }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawIntoCanvas { canvas ->
                GameRenderer.draw(canvas, size, state, frame)
            }
        }

        when (state.phase) {
            GamePhase.IDLE -> IdleOverlay(onStart = viewModel::onJump)
            GamePhase.DEAD -> GameOverOverlay(
                score = state.score,
                highScore = state.highScore,
                onRetry = viewModel::onJump
            )
            else -> Unit
        }
    }
}

@Composable
private fun IdleOverlay(onStart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBB000000))
            .clickable(onClick = onStart),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "UTNG Runner",
                style = MaterialTheme.typography.title3,
                color = Color(0xFFF9A825),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Toca o gira la corona",
                style = MaterialTheme.typography.body2,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun GameOverOverlay(score: Int, highScore: Int, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBB000000))
            .clickable(onClick = onRetry),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "FIN DE JUEGO",
                style = MaterialTheme.typography.title3,
                color = Color(0xFFD32F2F),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Puntos: $score",
                style = MaterialTheme.typography.body1,
                color = Color.White
            )
            Text(
                text = "Récord: $highScore",
                style = MaterialTheme.typography.body2,
                color = Color(0xFFFFD700)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Toca para reintentar",
                style = MaterialTheme.typography.caption2,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}
