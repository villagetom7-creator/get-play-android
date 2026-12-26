package com.getplay.movies.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GetPlayIntro(
    durationMillis: Long = 2200L,
    showSkipButton: Boolean = false,
    subtitle: String = "YOUR PERSONAL CINEMA",
    onFinished: () -> Unit
) {
    val logoScale = remember { Animatable(0.55f) }
    val logoAlpha = remember { Animatable(0f) }
    val beamProgress = remember { Animatable(0f) }
    val ringScale = remember { Animatable(0.8f) }
    var showWordmark by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(500, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(1.12f, animationSpec = tween(800, easing = FastOutSlowInEasing))
            logoScale.animateTo(1f, animationSpec = tween(350))
        }
        launch {
            ringScale.animateTo(1.25f, animationSpec = tween(1400, easing = FastOutSlowInEasing))
        }
        launch {
            delay(320)
            showWordmark = true
            beamProgress.animateTo(1f, animationSpec = tween(800, easing = FastOutSlowInEasing))
        }
        delay(durationMillis)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3A040A),
                        Color(0xFF10070C),
                        Color(0xFF050507)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Vertical cinema light beams
        Row(
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f * beamProgress.value),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val streakColors = listOf(
                Color(0xFFE50914),
                Color(0xFFFFB703),
                Color(0xFFFF2E3B),
                Color(0xFFB20710),
                Color(0xFFE50914)
            )
            streakColors.forEachIndexed { idx, color ->
                Box(
                    modifier = Modifier
                        .width((6 + (idx % 3) * 5).dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, color, Color.Transparent)
                            )
                        )
                )
            }
        }

        // Expanding outer halo ring
        Box(
            modifier = Modifier
                .size(148.dp)
                .scale(ringScale.value)
                .alpha(0.35f * logoAlpha.value)
                .border(2.dp, Color(0xFFFFB703), CircleShape)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(logoScale.value)
                .alpha(logoAlpha.value)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFFE50914),
                shadowElevation = 28.dp,
                modifier = Modifier
                    .size(92.dp)
                    .border(3.dp, Color(0xFFFFB703), CircleShape)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Get Play",
                        tint = Color.White,
                        modifier = Modifier.size(58.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            AnimatedVisibility(
                visible = showWordmark,
                enter = fadeIn(animationSpec = tween(480))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "GET PLAY",
                        color = Color.White,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 7.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = subtitle,
                        color = Color(0xFFFFB703),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp
                    )
                }
            }
        }

        if (showSkipButton) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xAA1A1A22),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp)
                    .clickable { onFinished() }
            ) {
                Text(
                    text = "Skip Intro",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
    }
}
