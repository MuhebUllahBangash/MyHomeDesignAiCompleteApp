package com.myhome.aidesign.ui.ai

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.myhome.aidesign.R
import com.myhome.aidesign.components.BeforeAfterComparisonSlider
import com.myhome.aidesign.ui.theme.*
import com.myhome.aidesign.utils.MediaUtils
import kotlinx.coroutines.launch

@Composable
fun AiResultScreen(
    viewModel: AiDesignViewModel,
    onGenerateAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val state by viewModel.uiState.collectAsState()
    val savedMsg = stringResource(R.string.design_saved_msg)

    val beforeUri = state.selectedPhotoUri
    val afterUri = state.generatedPhotoUri

    var showFullScreen by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmWhite)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.result_ready_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )
            if (afterUri != null) {
                IconButton(onClick = { showFullScreen = true }) {
                    Icon(Icons.Rounded.Fullscreen, contentDescription = "Full screen", tint = CharcoalBlack)
                }
            }
        }

        if (beforeUri != null && afterUri != null) {
            BeforeAfterComparisonSlider(
                beforeUri = beforeUri,
                afterUri = afterUri,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            )
        } else {
            Text("No generated image available.", color = WarmGray)
        }

        if (afterUri != null) {
            Button(
                onClick = {
                    if (!isSaving) {
                        isSaving = true
                        scope.launch {
                            val res = MediaUtils.saveUriToGallery(context, afterUri, "MyHomeAI_${state.style}")
                            isSaving = false
                            Toast.makeText(
                                context,
                                if (res.isSuccess) savedMsg else "Save failed: ${res.exceptionOrNull()?.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isSaving) "Saving..." else stringResource(R.string.save_to_gallery),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            MediaUtils.shareUriImage(context, afterUri, "${state.style} ${state.primaryOption}")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AntiqueGold)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.share_design), color = CharcoalBlack, maxLines = 1)
                }

                OutlinedButton(
                    onClick = onGenerateAgain,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.generate_again), maxLines = 1)
                }
            }
        }

        TextButton(
            onClick = onBackHome,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(stringResource(R.string.back_to_home), color = WarmGray, fontWeight = FontWeight.SemiBold)
        }
    }

    if (showFullScreen && afterUri != null) {
        Dialog(
            onDismissRequest = { showFullScreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .systemBarsPadding()
            ) {
                AsyncImage(
                    model = afterUri,
                    contentDescription = "Full screen result",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
                IconButton(
                    onClick = { showFullScreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}