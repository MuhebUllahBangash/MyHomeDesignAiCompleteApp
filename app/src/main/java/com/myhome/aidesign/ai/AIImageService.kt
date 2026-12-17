package com.myhome.aidesign.ai

import com.myhome.aidesign.models.AiGenerationRequest
import com.myhome.aidesign.models.AiGenerationResult

interface AIImageService {
    suspend fun generateRoomDesign(request: AiGenerationRequest): AiGenerationResult
    suspend fun generateHomeDesign(request: AiGenerationRequest): AiGenerationResult
    suspend fun generateFlooringDesign(request: AiGenerationRequest): AiGenerationResult
    suspend fun generateWallDesign(request: AiGenerationRequest): AiGenerationResult
}