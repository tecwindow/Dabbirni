package com.tecwindow.dabbirni.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tecwindow.dabbirni.R
import com.tecwindow.dabbirni.spin.SpinController

/**
 * Full-screen overlay shown while spinning and when a result lands. Tapping the
 * dimmed background dismisses it (once the spin has settled). Port of the iOS
 * `SpinOverlay`.
 */
@Composable
fun SpinOverlay(controller: SpinController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.88f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { if (!controller.isSpinning) controller.dismiss() },
        contentAlignment = Alignment.Center
    ) {
        if (controller.showResult) {
            Box(contentAlignment = Alignment.Center) {
                ConfettiView()
                ResultView(controller)
            }
        } else {
            SpinningView(controller)
        }
    }
}

@Composable
private fun SpinningView(controller: SpinController) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(44.dp)
    ) {
        Text(
            text = stringResource(R.string.picking),
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium
        )

        Box(
            modifier = Modifier
                .padding(horizontal = 36.dp)
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            // The reel text changes too rapidly to announce — hide it from TalkBack;
            // the start/end are announced explicitly by the controller instead.
            AnimatedContent(
                targetState = controller.shuffleText,
                transitionSpec = {
                    (slideInVertically { it } + fadeIn(tween(55)))
                        .togetherWith(slideOutVertically { -it } + fadeOut(tween(55)))
                },
                label = "reel"
            ) { text ->
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .clearAndSetSemantics { }
                )
            }
        }

        PulsingDots(active = controller.isSpinning)
    }
}

@Composable
private fun PulsingDots(active: Boolean) {
    val transition = rememberInfiniteTransition(label = "dots")
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.clearAndSetSemantics { }
    ) {
        repeat(3) { i ->
            val scale by transition.animateFloat(
                initialValue = 0.7f,
                targetValue = 1.4f,
                animationSpec = infiniteRepeatable(
                    animation = tween(550, delayMillis = i * 180),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot$i"
            )
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .scale(if (active) scale else 0.7f)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.5f))
            )
        }
    }
}

@Composable
private fun ResultView(controller: SpinController) {
    val resultName = controller.result?.displayName ?: ""
    val resultLabel = stringResource(R.string.result_announcement, resultName)
    val dismiss = stringResource(R.string.dismiss)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(32.dp),
        modifier = Modifier.padding(horizontal = 28.dp)
    ) {
        Text(text = "🎉", fontSize = 72.sp, modifier = Modifier.clearAndSetSemantics { })

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White.copy(alpha = 0.10f))
                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(26.dp))
                .padding(vertical = 28.dp, horizontal = 32.dp)
                .semantics(mergeDescendants = true) { contentDescription = resultLabel }
        ) {
            Text(
                text = stringResource(R.string.today_youre_having),
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = resultName,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }

        Text(
            text = stringResource(R.string.done),
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.18f))
                .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                .clickable { controller.dismiss() }
                .semantics { contentDescription = dismiss }
                .padding(vertical = 17.dp)
        )
    }
}
