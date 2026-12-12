package com.jacqulin.calcalc.core.network.service

import com.jacqulin.calcalc.core.network.dto.yandex.request.YandexChatRequestDto
import com.jacqulin.calcalc.core.network.dto.yandex.response.YandexChatResponseDto
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface YandexAiApiService {
    @POST("v1/chat/completions")
    suspend fun chat(
        @Header("Authorization") authorization: String,
        @Header("OpenAI-Project") folderId: String,
        @Body request: YandexChatRequestDto
    ): YandexChatResponseDto
}
