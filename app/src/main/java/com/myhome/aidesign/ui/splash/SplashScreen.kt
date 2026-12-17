package com.myhome.aidesign.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.myhome.aidesign.R
import com.myhome.aidesign.ui.theme.AntiqueGold
import com.myhome.aidesign.ui.theme.SoftBeige
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isLanguageSelected: Boolean?,
    onFinished: (goToLanguage: Boolean) -> Unit
) {
    var step1 by remember { mutableStateOf(false) }
    var step2 by remember { mutableStateOf(false) }

    val logoScale by animateFloatAsState(
        targetValue = if (step1) 1f else 0.45f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScale"
    )

    val logoAlpha by animateFloatAsState(
        targetValue = if (step1) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "logoAlpha"
    )

    val textAlpha by animateFloatAsState(
        targetValue = if (step2) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "textAlpha"
    )

    val textOffsetY by animateDpAsState(
        targetValue = if (step2) 0.dp else 22.dp,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "textOffsetY"
    )

    val dividerWidth by animateDpAsState(
        targetValue = if (step2) 92.dp else 0.dp,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "dividerWidth"
    )

    val infinite = rememberInfiniteTransition(label = "splashInfinite")

    val outerRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outerRot"
    )

    val innerRotation by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "innerRot"
    )

    val glowPulse by infinite.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    val shimmerProgress by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    LaunchedEffect(isLanguageSelected) {
        step1 = true
        delay(280)
        step2 = true
        if (isLanguageSelected != null) {
            delay(2450)
            onFinished(!isLanguageSelected)
        }
    }

    val champagneGold = Color(0xFFF3D88B)
    val deepObsidian = Color(0xFF0E0C0A)
    val warmUmber = Color(0xFF281F15)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(deepObsidian, Color(0xFF1A1510), warmUmber, deepObsidian)
                )
            )
            .systemBarsPadding()
    ) {
        // Subtle ambient architectural lights & floating champagne dust
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AntiqueGold.copy(alpha = 0.16f * glowPulse), Color.Transparent),
                    center = Offset(size.width * 0.22f, size.height * 0.24f),
                    radius = size.minDimension * 0.55f
                ),
                center = Offset(size.width * 0.22f, size.height * 0.24f),
                radius = size.minDimension * 0.55f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(champagneGold.copy(alpha = 0.12f * glowPulse), Color.Transparent),
                    center = Offset(size.width * 0.80f, size.height * 0.75f),
                    radius = size.minDimension * 0.50f
                ),
                center = Offset(size.width * 0.80f, size.height * 0.75f),
                radius = size.minDimension * 0.50f
            )

            val particlePoints = listOf(
                0.15f to 0.18f, 0.84f to 0.22f, 0.25f to 0.72f,
                0.76f to 0.65f, 0.52f to 0.12f, 0.12f to 0.52f, 0.90f to 0.48f
            )
            particlePoints.forEachIndexed { idx, (px, py) ->
                val pAlpha = if (idx % 2 == 0) glowPulse * 0.45f else (1f - glowPulse) * 0.45f + 0.15f
                drawCircle(
                    color = champagneGold.copy(alpha = pAlpha.coerceIn(0.1f, 0.6f)),
                    radius = if (idx % 2 == 0) 3.dp.toPx() else 2.dp.toPx(),
                    center = Offset(size.width * px, size.height * py)
                )
            }
        }

        // Center Hero Choreography
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(210.dp)
                    .alpha(logoAlpha)
                    .scale(logoScale)
            ) {
                // Soft golden halo behind logo
                Box(
                    modifier = Modifier
                        .size(196.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    champagneGold.copy(alpha = glowPulse * 0.55f),
                                    AntiqueGold.copy(alpha = glowPulse * 0.22f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Outer dashed rotating architectural orbit
                Canvas(
                    modifier = Modifier
                        .size(178.dp)
                        .rotate(outerRotation)
                ) {
                    drawCircle(
                        color = champagneGold.copy(alpha = 0.45f),
                        style = Stroke(
                            width = 1.6.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
                        )
                    )
                }

                // Inner sleek sweep-gradient gold arc
                Canvas(
                    modifier = Modifier
                        .size(152.dp)
                        .rotate(innerRotation)
                ) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(Color.Transparent, AntiqueGold, champagneGold, Color.Transparent)
                        ),
                        startAngle = 0f,
                        sweepAngle = 240f,
                        useCenter = false,
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Crisp circular logo with luxury gold rim
                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = stringResource(R.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(124.dp)
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(champagneGold, AntiqueGold)),
                            shape = CircleShape
                        )
                )
            }

            Spacer(Modifier.height(22.dp))

            // Staggered Title & Subtitle reveal
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset(y = textOffsetY)
                    .alpha(textAlpha)
            ) {
                Surface(
                    color = AntiqueGold.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(1.dp, champagneGold.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "\u2726  AI INTERIOR STUDIO  \u2726",
                        color = champagneGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.app_name),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                // Expanding luxury gold divider
                Box(
                    modifier = Modifier
                        .width(dividerWidth)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, champagneGold, AntiqueGold, Color.Transparent)
                            )
                        )
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.splash_tagline),
                    color = SoftBeige.copy(alpha = 0.85f),
                    fontSize = 15.sp,
                    letterSpacing = 0.3.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Bottom Sleek Shimmer Loader
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 42.dp)
                .alpha(textAlpha),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(170.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colorStops = arrayOf(
                                    (shimmerProgress - 0.30f).coerceIn(0f, 1f) to Color.Transparent,
                                    shimmerProgress.coerceIn(0f, 1f) to champagneGold,
                                    (shimmerProgress + 0.30f).coerceIn(0f, 1f) to Color.Transparent
                                )
                            )
                        )
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Designing your experience...",
                color = SoftBeige.copy(alpha = 0.55f),
                fontSize = 11.sp,
                letterSpacing = 0.6.sp
            )
        }
    }
}