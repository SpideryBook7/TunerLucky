package com.spiderybook.tunerlucky.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * RedMagic / Meizu Lucky 08 5G inspired boot animation when entering Game Space.
 */
@Composable
fun MeizuIntroOverlay(
    visible: Boolean,
    onFinished: () -> Unit
) {
    val progress = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val infiniteTransition = rememberInfiniteTransition(label = "meizu_intro")

    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "ringRotation"
    )
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Reverse),
        label = "scanLineY"
    )

    LaunchedEffect(visible) {
        if (visible) {
            titleAlpha.animateTo(1f, animationSpec = tween(450, easing = FastOutSlowInEasing))
            progress.animateTo(1f, animationSpec = tween(1550, easing = FastOutSlowInEasing))
            delay(200)
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(tween(350)) + scaleOut(targetScale = 1.06f, animationSpec = tween(350))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0A142D),
                            Color(0xFF040711),
                            Color(0xFF010206)
                        )
                    )
                )
        ) {
            // Tactical RedMagic-style cyber grid + rotating energy core + laser scanline
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val center = Offset(w / 2f, h / 2f)

                // Subtle cyber grid
                val gridStep = 48.dp.toPx()
                var x = 0f
                while (x < w) {
                    drawLine(
                        color = Color(0xFF4F7BFF).copy(alpha = 0.06f),
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = 1f
                    )
                    x += gridStep
                }
                var y = 0f
                while (y < h) {
                    drawLine(
                        color = Color(0xFF9A57FF).copy(alpha = 0.05f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1f
                    )
                    y += gridStep
                }

                // Horizontal laser scanline
                val laserY = h * scanLineY
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color(0xFF00E5FF).copy(alpha = 0.55f), Color.Transparent)
                    ),
                    start = Offset(0f, laserY),
                    end = Offset(w, laserY),
                    strokeWidth = 3f
                )

                // Rotating reactor rings
                val outerRadius = minOf(w, h) * 0.30f
                rotate(degrees = ringRotation, pivot = center) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(Color(0xFF00E5FF), Color(0xFF4F7BFF), Color(0xFFFF2E54), Color.Transparent)
                        ),
                        startAngle = 0f,
                        sweepAngle = 240f,
                        useCenter = false,
                        topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                        size = Size(outerRadius * 2, outerRadius * 2),
                        style = Stroke(width = 6f, cap = StrokeCap.Round)
                    )
                }

                val innerRadius = outerRadius * 0.78f
                rotate(degrees = -ringRotation * 1.4f, pivot = center) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(Color(0xFF9A57FF), Color(0xFF00E5FF), Color.Transparent)
                        ),
                        startAngle = 45f,
                        sweepAngle = 200f,
                        useCenter = false,
                        topLeft = Offset(center.x - innerRadius, center.y - innerRadius),
                        size = Size(innerRadius * 2, innerRadius * 2),
                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                    )
                }
            }

            // Center emblem & telemetry
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .alpha(titleAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFF2E54).copy(alpha = 0.16f))
                        .border(1.dp, Color(0xFFFF2E54).copy(alpha = 0.7f), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "MEIZU LUCKY 08 5G  •  GAME SPACE",
                        color = Color(0xFFFF758F),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }

                Text(
                    text = "LUCKY TUNER X",
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp
                )

                Text(
                    text = "SNAPDRAGON 7s GEN 2  •  ADRENO 710  •  144Hz LTPO",
                    color = Color(0xFF00E5FF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Progress bar
                Box(
                    modifier = Modifier
                        .width(260.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.value)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF00E5FF), Color(0xFF4F7BFF), Color(0xFFFF2E54))
                                )
                            )
                    )
                }

                val statusText = when {
                    progress.value < 0.35f -> "INICIALIZANDO MOTOR SHIZUKU..."
                    progress.value < 0.70f -> "CALIBRANDO ADRENO 710 Y 144Hz..."
                    else -> "SISTEMA LISTO PARA JUGAR"
                }
                Text(
                    text = statusText,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                )
            }

            // Skip button
            Text(
                text = "SALTAR >>",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onFinished)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

