package com.tecwindow.dabbirni.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import kotlin.random.Random

private val Palette = listOf(
    Color(0xFFE53935), Color(0xFFFB8C00), Color(0xFFFDD835), Color(0xFF43A047),
    Color(0xFF1E88E5), Color(0xFF8E24AA), Color(0xFFEC407A), Color(0xFF26A69A),
    Color(0xFF00ACC1), Color(0xFF3949AB)
)

private data class ConfettiPiece(
    val color: Color,
    val startXFraction: Float,
    val delayMillis: Int,
    val durationMillis: Int,
    val scale: Float,
    val isCircle: Boolean,
    val xWobble: Float,
    val endRotation: Float
)

/**
 * A burst of ~90 confetti pieces falling from the top, shown behind the spin result.
 * Decorative only — cleared from the semantics tree so TalkBack ignores it.
 * Mirrors the iOS `ConfettiView`.
 */
@Composable
fun ConfettiView(modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clearAndSetSemantics { }
    ) {
        val density = LocalDensity.current
        val heightPx = with(density) { maxHeight.toPx() }
        val widthPx = with(density) { maxWidth.toPx() }
        val pieces = remember {
            List(90) { i ->
                ConfettiPiece(
                    color = Palette[i % Palette.size],
                    startXFraction = Random.nextFloat(),
                    delayMillis = Random.nextInt(0, 700),
                    durationMillis = Random.nextInt(1800, 3400),
                    scale = 0.5f + Random.nextFloat() * 1.1f,
                    isCircle = i % 4 == 0,
                    xWobble = Random.nextFloat() * 140f - 70f,
                    endRotation = 360f + Random.nextFloat() * 720f
                )
            }
        }
        pieces.forEach { piece ->
            ConfettiPieceView(piece, heightPx, widthPx)
        }
    }
}

@Composable
private fun ConfettiPieceView(piece: ConfettiPiece, heightPx: Float, widthPx: Float) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(
            durationMillis = piece.durationMillis,
            delayMillis = piece.delayMillis,
            easing = LinearEasing
        ),
        label = "confettiFall"
    )

    val startX = piece.startXFraction * widthPx
    val y = -40f + progress * (heightPx + 100f)
    val x = startX + piece.xWobble * progress
    val rotation = piece.endRotation * progress
    val pieceAlpha =
        if (progress > 0.85f) (1f - (progress - 0.85f) / 0.15f).coerceIn(0f, 1f) else 1f

    Box(
        modifier = Modifier
            .graphicsLayer {
                translationX = x
                translationY = y
                alpha = pieceAlpha
            }
            .rotate(rotation)
            .scale(piece.scale)
    ) {
        if (piece.isCircle) {
            Canvas(modifier = Modifier.size(10.dp)) { drawCircle(piece.color) }
        } else {
            Canvas(modifier = Modifier.size(width = 8.dp, height = 14.dp)) {
                drawRoundRect(color = piece.color, cornerRadius = CornerRadius(4f, 4f))
            }
        }
    }
}
