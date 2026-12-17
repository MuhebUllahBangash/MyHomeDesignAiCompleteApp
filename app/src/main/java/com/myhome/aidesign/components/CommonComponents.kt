package com.myhome.aidesign.components

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.myhome.aidesign.R
import com.myhome.aidesign.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun BrandLogoBadge(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.app_logo),
        contentDescription = stringResource(R.string.app_name),
        modifier = modifier
            .size(42.dp)
            .clip(CircleShape),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun PremiumBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        Triple("home", stringResource(R.string.nav_home), Icons.Rounded.Home),
        Triple("ai_design", "AI Studio", Icons.Rounded.AutoAwesome),
        Triple("settings", stringResource(R.string.nav_settings), Icons.Rounded.Settings)
    )

    Surface(
        color = CardCream,
        tonalElevation = 6.dp,
        shadowElevation = 14.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        border = BorderStroke(1.dp, SoftBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (route, label, icon) ->
                val selected = currentRoute == route
                val tint by animateColorAsState(if (selected) AntiqueGold else WarmGray, label = "navTint")
                val bg by animateColorAsState(if (selected) SoftBeige else Color.Transparent, label = "navBg")

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(bg)
                        .clickable { onNavigate(route) }
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun BeforeAfterComparisonSlider(
    beforeUri: Uri,
    afterUri: Uri,
    modifier: Modifier = Modifier
) {
    var sliderFraction by remember { mutableFloatStateOf(0.5f) }
    var containerWidthPx by remember { mutableIntStateOf(1) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .onSizeChanged { containerWidthPx = it.width.coerceAtLeast(1) }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    sliderFraction = (sliderFraction + dragAmount / containerWidthPx.toFloat()).coerceIn(0.05f, 0.95f)
                }
            }
    ) {
        AsyncImage(
            model = afterUri,
            contentDescription = "After Design",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        AsyncImage(
            model = beforeUri,
            contentDescription = "Before Design",
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    clipRect(right = size.width * sliderFraction) {
                        this@drawWithContent.drawContent()
                    }
                },
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .offset { IntOffset((containerWidthPx * sliderFraction).roundToInt() - 2, 0) }
                .fillMaxHeight()
                .width(3.dp)
                .background(Color.White)
        )

        Surface(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset((containerWidthPx * sliderFraction).roundToInt() - 20, 0) },
            shape = CircleShape,
            color = AntiqueGold,
            shadowElevation = 6.dp,
            border = BorderStroke(2.dp, Color.White)
        ) {
            Icon(
                Icons.Rounded.CompareArrows,
                contentDescription = "Slide to compare",
                tint = Color.White,
                modifier = Modifier
                    .size(40.dp)
                    .padding(8.dp)
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            color = Color.Black.copy(alpha = 0.6f),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Before", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
            color = AntiqueGold.copy(alpha = 0.9f),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("After AI", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
        }
    }
}