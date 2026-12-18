package com.myhome.aidesign.ui.ai

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.myhome.aidesign.R
import com.myhome.aidesign.data.PreferencesManager
import com.myhome.aidesign.models.AiMode
import com.myhome.aidesign.models.LimitReason
import com.myhome.aidesign.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun AiDesignScreen(
    viewModel: AiDesignViewModel,
    onNavigateToResult: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val remainingFree by viewModel.remainingFreeToday.collectAsState()
    var showCamera by remember { mutableStateOf(false) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.setSelectedPhoto(uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showCamera = true
        } else {
            Toast.makeText(context, "Camera permission is required to take a photo.", Toast.LENGTH_LONG).show()
        }
    }

    val openGallery = {
        galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    val openCamera = {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            showCamera = true
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (showCamera) {
        CameraCaptureScreen(
            onPhotoCaptured = { uri ->
                showCamera = false
                viewModel.setSelectedPhoto(uri)
            },
            onClose = { showCamera = false }
        )
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmWhite)
            .systemBarsPadding()
    ) {
        val isCompact = maxWidth < 360.dp
        val hPadding = if (isCompact) 14.dp else 18.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = hPadding, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SoftBeige)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CharcoalBlack)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.ai_screen_title),
                        fontSize = if (isCompact) 19.sp else 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = CharcoalBlack
                    )
                    Text(
                        text = stringResource(R.string.ai_screen_subtitle),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Sleek Daily Free Credits Status Bar
            Surface(
                onClick = { viewModel.openPaywallPreview() },
                shape = RoundedCornerShape(14.dp),
                color = if (remainingFree > 0) SoftBeige else Color(0xFFFFEFEA),
                border = BorderStroke(
                    1.dp,
                    if (remainingFree > 0) AntiqueGold.copy(alpha = 0.45f) else ErrorCrimson.copy(alpha = 0.35f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (remainingFree > 0) Icons.Rounded.AutoAwesome else Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (remainingFree > 0) AntiqueGold else ErrorCrimson,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (remainingFree > 0) {
                                "Free Today: $remainingFree / ${PreferencesManager.DAILY_FREE_LIMIT} left"
                            } else {
                                "Daily Free Limit Reached (0 / ${PreferencesManager.DAILY_FREE_LIMIT})"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CharcoalBlack
                        )
                    }
                    Surface(
                        color = CharcoalBlack,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFFF3D88B),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("PRO", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AiMode.entries) { mode ->
                    val selected = state.mode == mode
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setMode(mode) },
                        label = {
                            Text(
                                mode.displayName,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AntiqueGold,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            val photo = state.selectedPhotoUri
            if (photo != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.22f),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    border = BorderStroke(1.5.dp, AntiqueGold.copy(alpha = 0.6f))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = photo,
                            contentDescription = "Selected photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                                    )
                                )
                        )
                        IconButton(
                            onClick = { viewModel.setSelectedPhoto(null) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .size(36.dp)
                                .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove image", tint = Color.White, modifier = Modifier.size(18.dp))
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = openGallery,
                                color = Color.White.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = CharcoalBlack, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Change Photo", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CharcoalBlack)
                                }
                            }
                            Surface(
                                onClick = openCamera,
                                color = AntiqueGold,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Retake", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF28221C), Color(0xFF1A1612))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .drawBehind {
                                    drawRoundRect(
                                        color = Color(0xFFD4AF37).copy(alpha = 0.55f),
                                        style = Stroke(
                                            width = 3f,
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
                                        ),
                                        cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
                                    )
                                }
                                .clickable(onClick = openGallery)
                                .padding(horizontal = 18.dp, vertical = if (isCompact) 20.dp else 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(78.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(AntiqueGold.copy(alpha = 0.35f), Color.Transparent)
                                            )
                                        )
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = AntiqueGold,
                                    shadowElevation = 8.dp,
                                    modifier = Modifier.size(58.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Add Your Space Photo",
                                color = Color.White,
                                fontSize = if (isCompact) 16.sp else 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Upload a clear photo of your ${state.mode.displayName.lowercase()} for realistic AI transformation",
                                color = SoftBeige.copy(alpha = 0.78f),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 17.sp
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = openGallery,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = Color(0xFFF5DF99), modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.upload_from_gallery),
                                        color = Color.White,
                                        fontSize = if (isCompact) 11.sp else 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                onClick = openCamera,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = AntiqueGold
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.PhotoCamera, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.take_photo),
                                        color = Color.White,
                                        fontSize = if (isCompact) 11.sp else 13.sp,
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

            val primaryLabel = when (state.mode) {
                AiMode.ROOM_DESIGN -> "Room Type"
                AiMode.HOME_DESIGN -> "Property Type"
                AiMode.FLOORING_DESIGN -> "Flooring Material"
                AiMode.WALL_DESIGN -> "Wall Treatment"
            }

            val primaryOptions = remember(state.mode) {
                when (state.mode) {
                    AiMode.ROOM_DESIGN -> listOf("Living Room", "Bedroom", "Kitchen", "Bathroom", "Dining Room", "Home Office", "Kids Room", "Other")
                    AiMode.HOME_DESIGN -> listOf("Modern House", "Luxury Villa", "Minimalist Home", "Townhouse", "Scandinavian Home", "Courtyard Home")
                    AiMode.FLOORING_DESIGN -> listOf("Marble", "Wooden", "Ceramic Tiles", "Porcelain", "Modern Luxury", "Minimalist")
                    AiMode.WALL_DESIGN -> listOf("Wallpaper", "Marble Wall", "Wooden Panels", "Modern TV Wall", "Decorative Wall", "Stone Wall", "Luxury Wall Design")
                }
            }

            OptionChipGroup(
                title = primaryLabel,
                options = primaryOptions,
                selectedOption = state.primaryOption,
                onSelect = viewModel::setPrimaryOption
            )

            val designStyles = listOf("Modern", "Luxury", "Minimalist", "Scandinavian", "Industrial", "Bohemian", "Classic", "Contemporary", "Rustic", "Japanese")
            OptionChipGroup(
                title = "Design Style",
                options = designStyles,
                selectedOption = state.style,
                onSelect = viewModel::setStyle
            )

            val colorOptions = listOf("White", "Beige", "Grey", "Black", "Brown", "Green", "Custom")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Color Preference", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(colorOptions) { colorName ->
                        val selected = colorName == state.colorPreference
                        val swatchColor = when (colorName) {
                            "White" -> Color(0xFFFAFAFA)
                            "Beige" -> Color(0xFFE5D3B3)
                            "Grey" -> Color(0xFF9CA3AF)
                            "Black" -> Color(0xFF1F1F1F)
                            "Brown" -> Color(0xFF7B5438)
                            "Green" -> Color(0xFF4F775A)
                            else -> AntiqueGold
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.setColorPreference(colorName) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(1.dp, Color.Gray.copy(alpha = 0.5f), CircleShape)
                                )
                            },
                            label = { Text(colorName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CharcoalBlack,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (state.colorPreference == "Custom") {
                OutlinedTextField(
                    value = state.customColorName,
                    onValueChange = viewModel::setCustomColorName,
                    label = { Text("Enter custom color palette") },
                    placeholder = { Text("e.g., Warm Ivory & Brushed Brass") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = state.customPrompt,
                onValueChange = viewModel::setCustomPrompt,
                label = { Text(stringResource(R.string.prompt_hint)) },
                placeholder = { Text(stringResource(R.string.prompt_placeholder)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 100.dp),
                shape = RoundedCornerShape(16.dp),
                maxLines = 4
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(DeepBronze, AntiqueGold, Color(0xFFD1A44B))
                        )
                    )
                    .clickable { viewModel.generateDesign(onNavigateToResult) },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.generate_with_ai),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
        }

        if (state.isGenerating && state.selectedPhotoUri != null) {
            AiGeneratingOverlay(sourceUri = state.selectedPhotoUri!!)
        }

        state.showPaywallReason?.let { reason ->
            SubscriptionPaywallDialog(
                reason = reason,
                onDismiss = viewModel::dismissPaywall
            )
        }

        if (state.dialogTitle != null && state.dialogMessage != null) {
            AlertDialog(
                onDismissRequest = viewModel::dismissDialog,
                icon = {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = AntiqueGold)
                },
                title = { Text(state.dialogTitle!!) },
                text = { Text(state.dialogMessage!!) },
                confirmButton = {
                    Button(
                        onClick = viewModel::dismissDialog,
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold)
                    ) {
                        Text("OK", color = Color.White)
                    }
                }
            )
        }
    }
}

@Composable
private fun SubscriptionPaywallDialog(
    reason: LimitReason,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedPlan by remember { mutableStateOf("yearly") }

    val champagne = Color(0xFFF5DC93)
    val headlineText = when (reason) {
        LimitReason.USER_DAILY_LIMIT -> "Daily Free Limit Reached"
        LimitReason.GLOBAL_QUOTA_EXHAUSTED -> "Today's Free AI Quota Is Full"
    }
    val subText = when (reason) {
        LimitReason.USER_DAILY_LIMIT ->
            "You've used your 2 free AI designs for today. Come back tomorrow for 2 more free designs, or upgrade to Pro for unlimited access."
        LimitReason.GLOBAL_QUOTA_EXHAUSTED ->
            "Due to high demand, today's free community AI credits are finished. Free access resets tomorrow, or unlock priority unlimited servers with Pro."
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1612)),
                border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(champagne, AntiqueGold)))
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            color = AntiqueGold.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(50.dp),
                            border = BorderStroke(1.dp, champagne.copy(alpha = 0.45f)),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = champagne,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "MY HOME AI PRO",
                                    color = champagne,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(32.dp)
                                .background(Color.White.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Surface(
                        shape = CircleShape,
                        color = AntiqueGold,
                        shadowElevation = 10.dp,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Icon(
                            Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.padding(15.dp)
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = headlineText,
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = subText,
                        color = SoftBeige.copy(alpha = 0.82f),
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(16.dp))

                    // Pro Benefits Box
                    Surface(
                        color = Color.White.copy(alpha = 0.06f),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            listOf(
                                "Unlimited Room, Home, Floor & Wall AI Designs",
                                "Priority High-Speed Dedicated AI Servers",
                                "HD Exports & Full Before/After Comparisons",
                                "All Luxury Architectural & Interior Styles"
                            ).forEach { benefit ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = champagne,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(9.dp))
                                    Text(
                                        text = benefit,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Plan Preview Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PlanPreviewCard(
                            title = "Monthly",
                            subtitle = "Flexible Plan",
                            badge = "PRO",
                            selected = selectedPlan == "monthly",
                            modifier = Modifier.weight(1f),
                            onClick = { selectedPlan = "monthly" }
                        )
                        PlanPreviewCard(
                            title = "Yearly",
                            subtitle = "Best Value",
                            badge = "SAVE 50%",
                            selected = selectedPlan == "yearly",
                            modifier = Modifier.weight(1f),
                            onClick = { selectedPlan = "yearly" }
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(listOf(DeepBronze, AntiqueGold, champagne))
                            )
                            .clickable {
                                Toast.makeText(
                                    context,
                                    "Pro subscription packages are launching in the next update! Free daily credits reset tomorrow.",
                                    Toast.LENGTH_LONG
                                ).show()
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Pro Plans Launching Soon",
                            color = CharcoalBlack,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Come Back Tomorrow (Free Reset)",
                            color = SoftBeige.copy(alpha = 0.78f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanPreviewCard(
    title: String,
    subtitle: String,
    badge: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val champagne = Color(0xFFF5DC93)
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) AntiqueGold.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) champagne else Color.White.copy(alpha = 0.14f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                color = if (selected) champagne else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = badge,
                    color = if (selected) CharcoalBlack else Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Text(text = title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(text = subtitle, color = SoftBeige.copy(alpha = 0.72f), fontSize = 11.sp)
            Text(text = "Coming Soon", color = champagne, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun OptionChipGroup(
    title: String,
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { option ->
                val selected = option == selectedOption
                FilterChip(
                    selected = selected,
                    onClick = { onSelect(option) },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CharcoalBlack,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
    }
}

@Composable
private fun AiGeneratingOverlay(sourceUri: Uri) {
    val messages = remember {
        listOf(
            "Analyzing your space...",
            "Understanding your room layout...",
            "Creating your new design...",
            "Adding beautiful details...",
            "Almost ready..."
        )
    }
    var msgIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2200)
            msgIndex = (msgIndex + 1) % messages.size
        }
    }

    val pulse = rememberInfiniteTransition(label = "aiPulse")
    val borderAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "borderAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF2151210)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(
                        width = 3.dp,
                        brush = Brush.linearGradient(
                            listOf(AntiqueGold.copy(alpha = borderAlpha), Color.White.copy(alpha = 0.6f))
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                AsyncImage(
                    model = sourceUri,
                    contentDescription = "Original image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(Modifier.height(28.dp))
            CircularProgressIndicator(color = AntiqueGold, strokeWidth = 3.dp)
            Spacer(Modifier.height(18.dp))
            Text(
                text = messages[msgIndex],
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Waiting for AI image generation...",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 13.sp
            )
        }
    }
}