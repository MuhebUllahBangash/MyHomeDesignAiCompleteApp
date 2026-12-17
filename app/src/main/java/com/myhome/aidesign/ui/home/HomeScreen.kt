package com.myhome.aidesign.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.myhome.aidesign.R
import com.myhome.aidesign.components.BrandLogoBadge
import com.myhome.aidesign.models.AiMode
import com.myhome.aidesign.ui.theme.*

private data class AiToolCardData(
    val title: String,
    @DrawableRes val imageRes: Int,
    val mode: AiMode
)

@Composable
fun HomeScreen(
    onOpenAiMode: (AiMode) -> Unit,
    onOpenSettings: () -> Unit
) {
    val aiCards = listOf(
        AiToolCardData("Room Design AI", R.drawable.design_room_1, AiMode.ROOM_DESIGN),
        AiToolCardData("Home Design AI", R.drawable.design_home_1, AiMode.HOME_DESIGN),
        AiToolCardData("Floor Design AI", R.drawable.design_flooring_1, AiMode.FLOORING_DESIGN),
        AiToolCardData("Wall Design AI", R.drawable.design_wall_1, AiMode.WALL_DESIGN)
    )
    val ctaText = stringResource(R.string.start_designing)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmWhite)
    ) {
        val isCompact = maxWidth < 360.dp
        val hPadding = if (isCompact) 14.dp else 18.dp
        val gap = if (isCompact) 10.dp else 14.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = hPadding, end = hPadding, top = 14.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        BrandLogoBadge()
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.welcome_greeting),
                                fontSize = if (isCompact) 10.sp else 11.sp,
                                color = WarmGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.app_name),
                                fontSize = if (isCompact) 15.sp else 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = CharcoalBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(SoftBeige)
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = CharcoalBlack)
                    }
                }
            }

            // Sleek Studio Label
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(AntiqueGold)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "AI INTERIOR & EXTERIOR STUDIO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp,
                        color = AntiqueGold
                    )
                }
            }

            // 2x2 AI Design Cards Grid
            val rows = aiCards.chunked(2)
            items(rows.size) { rowIndex ->
                val pair = rows[rowIndex]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    pair.forEach { card ->
                        MainAiFeatureCard(
                            title = card.title,
                            imageRes = card.imageRes,
                            ctaText = ctaText,
                            isCompact = isCompact,
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenAiMode(card.mode) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainAiFeatureCard(
    title: String,
    @DrawableRes imageRes: Int,
    ctaText: String,
    isCompact: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardCream),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        border = BorderStroke(1.dp, SoftBorder)
    ) {
        Column {
            Image(
                painter = painterResource(imageRes),
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.05f)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isCompact) 10.dp else 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = title,
                    color = CharcoalBlack,
                    fontSize = if (isCompact) 14.sp else 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(CharcoalBlack, Color(0xFF3A2E20), AntiqueGold)
                            )
                        )
                        .padding(vertical = if (isCompact) 9.dp else 11.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFF6DE9C),
                            modifier = Modifier.size(if (isCompact) 14.dp else 16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = ctaText,
                            color = Color.White,
                            fontSize = if (isCompact) 11.sp else 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}