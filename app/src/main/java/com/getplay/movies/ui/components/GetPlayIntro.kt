package com.getplay.movies.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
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
    subtitle: String = "STREAMING CINEMA",
    onFinished: () -> Unit
) {
    val logoScale = remember { Animatable(0.65f) }
    val logoAlpha = remember { Animatable(0f) }
    val beamProgress = remember { Animatable(0f) }
    var showWordmark by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(1.08f, animationSpec = tween(900, easing = FastOutSlowInEasing))
            logoScale.animateTo(1f, animationSpec = tween(350))
        }
        launch {
            delay(350)
            showWordmark = true
            beamProgress.animateTo(1f, animationSpec = tween(750, easing = FastOutSlowInEasing))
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
                        Color(0xFF2B0306),
                        Color(0xFF0A0A0E),
                        Color(0xFF050507)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Netflix-style vertical light streaks
        Row(
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.28f * beamProgress.value),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val streakColors = listOf(
                Color(0xFFE50914),
                Color(0xFFB20710),
                Color(0xFFFF2E3B),
                Color(0xFF8C040B),
                Color(0xFFE50914)
            )
            streakColors.forEachIndexed { idx, color ->
                Box(
                    modifier = Modifier
                        .width((8 + (idx % 3) * 6).dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    color,
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(logoScale.value)
                .alpha(logoAlpha.value)
        ) {
            // Crimson Play Emblem
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFFE50914),
                shadowElevation = 24.dp,
                modifier = Modifier.size(84.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Get Play Logo",
                        tint = Color.White,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            AnimatedVisibility(
                visible = showWordmark,
                enter = fadeIn(animationSpec = tween(500))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "GET PLAY",
                        color = Color(0xFFE50914),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 6.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = subtitle,
                        color = Color(0xFFD0D0DA),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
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
