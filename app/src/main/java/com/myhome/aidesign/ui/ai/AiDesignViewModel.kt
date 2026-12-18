package com.myhome.aidesign.ui.ai

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.myhome.aidesign.ai.AIImageService
import com.myhome.aidesign.ai.ServerlessAIImageService
import com.myhome.aidesign.data.PreferencesManager
import com.myhome.aidesign.models.AiGenerationRequest
import com.myhome.aidesign.models.AiGenerationResult
import com.myhome.aidesign.models.AiMode
import com.myhome.aidesign.models.LimitReason
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AiUiState(
    val mode: AiMode = AiMode.ROOM_DESIGN,
    val selectedPhotoUri: Uri? = null,
    val generatedPhotoUri: Uri? = null,
    val primaryOption: String = "Living Room",
    val style: String = "Luxury",
    val colorPreference: String = "Beige",
    val customColorName: String = "",
    val customPrompt: String = "",
    val isGenerating: Boolean = false,
    val showPaywallReason: LimitReason? = null,
    val dialogTitle: String? = null,
    val dialogMessage: String? = null
)

class AiDesignViewModel(application: Application) : AndroidViewModel(application) {

    private val aiService: AIImageService = ServerlessAIImageService(application.applicationContext)
    private val prefs = PreferencesManager(application.applicationContext)

    val remainingFreeToday: StateFlow<Int> = prefs.remainingFreeToday
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PreferencesManager.DAILY_FREE_LIMIT)

    private val _uiState = MutableStateFlow(AiUiState())
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    fun setMode(mode: AiMode) {
        val defaultPrimary = when (mode) {
            AiMode.ROOM_DESIGN -> "Living Room"
            AiMode.HOME_DESIGN -> "Modern House"
            AiMode.FLOORING_DESIGN -> "Marble"
            AiMode.WALL_DESIGN -> "Modern TV Wall"
        }
        _uiState.update {
            it.copy(
                mode = mode,
                primaryOption = defaultPrimary,
                style = "Luxury",
                dialogTitle = null,
                dialogMessage = null
            )
        }
    }

    fun setSelectedPhoto(uri: Uri?) {
        _uiState.update { it.copy(selectedPhotoUri = uri, generatedPhotoUri = null) }
    }

    fun setPrimaryOption(option: String) = _uiState.update { it.copy(primaryOption = option) }
    fun setStyle(style: String) = _uiState.update { it.copy(style = style) }
    fun setColorPreference(color: String) = _uiState.update { it.copy(colorPreference = color) }
    fun setCustomColorName(text: String) = _uiState.update { it.copy(customColorName = text) }
    fun setCustomPrompt(text: String) = _uiState.update { it.copy(customPrompt = text) }
    fun dismissDialog() = _uiState.update { it.copy(dialogTitle = null, dialogMessage = null) }
    fun dismissPaywall() = _uiState.update { it.copy(showPaywallReason = null) }
    fun openPaywallPreview() = _uiState.update { it.copy(showPaywallReason = LimitReason.USER_DAILY_LIMIT) }

    fun generateDesign(onSuccessNavigate: () -> Unit) {
        val current = _uiState.value
        val photoUri = current.selectedPhotoUri
        if (photoUri == null) {
            _uiState.update {
                it.copy(
                    dialogTitle = "Photo Required",
                    dialogMessage = "Please upload a photo from your gallery or take a photo first."
                )
            }
            return
        }

        val resolvedColor = if (current.colorPreference == "Custom" && current.customColorName.isNotBlank()) {
            current.customColorName.trim()
        } else {
            current.colorPreference
        }

        val request = AiGenerationRequest(
            mode = current.mode,
            sourceImageUri = photoUri,
            primaryOption = current.primaryOption,
            style = current.style,
            colorPreference = resolvedColor,
            customPrompt = current.customPrompt
        )

        viewModelScope.launch {
            if (!prefs.canGenerateFreeToday()) {
                _uiState.update { it.copy(showPaywallReason = LimitReason.USER_DAILY_LIMIT) }
                return@launch
            }

            _uiState.update { it.copy(isGenerating = true, dialogTitle = null, dialogMessage = null) }
            val result = when (current.mode) {
                AiMode.ROOM_DESIGN -> aiService.generateRoomDesign(request)
                AiMode.HOME_DESIGN -> aiService.generateHomeDesign(request)
                AiMode.FLOORING_DESIGN -> aiService.generateFlooringDesign(request)
                AiMode.WALL_DESIGN -> aiService.generateWallDesign(request)
            }

            when (result) {
                is AiGenerationResult.Success -> {
                    prefs.recordFreeGenerationUsed()
                    _uiState.update {
                        it.copy(isGenerating = false, generatedPhotoUri = result.generatedImageUri)
                    }
                    onSuccessNavigate()
                }
                is AiGenerationResult.DailyLimitReached -> {
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            showPaywallReason = result.reason
                        )
                    }
                }
                is AiGenerationResult.NotConfigured -> {
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            dialogTitle = result.title,
                            dialogMessage = result.message
                        )
                    }
                }
                is AiGenerationResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            dialogTitle = "Generation Error",
                            dialogMessage = result.message
                        )
                    }
                }
            }
        }
    }
}