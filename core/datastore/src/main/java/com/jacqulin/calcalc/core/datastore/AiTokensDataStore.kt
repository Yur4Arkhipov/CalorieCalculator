package com.jacqulin.calcalc.core.datastore

import android.util.Log
import androidx.datastore.core.DataStore
import com.jacqulin.calcalc.core.datastore.model.AiTokens
import com.jacqulin.calcalc.core.datastore.model.toAiData
import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.calcalc.core.util.errors.ErrorHandler
import com.jacqulin.taskmanager.core.model.AiData
import com.jacqulin.taskmanager.core.model.YandexModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AiTokensDataStore @Inject constructor(
    private val dataStore: DataStore<AiTokens>
) {
    suspend fun getAiTokens(): AiData =
        dataStore.data.first().toAiData()

    suspend fun saveAiTokens(aiData: AiData): Result<Unit, AppError> {
        return try {
            dataStore.updateData { saved ->
                val token = aiData.token.ifBlank { saved.token }
                val folderId = aiData.folderId.ifBlank { saved.folderId }
                require(token.isNotBlank() && folderId.isNotBlank())
                saved.copy(token = token, folderId = folderId)
            }
            Log.d("TokenDataStore", "Tokens saved successfully")
            Result.Success(Unit)
        } catch (e: Exception) {
            Log.e("TokenDataStore", "Error saving tokens", e)
            Result.Error(ErrorHandler.mapError(e))
        }
    }

    suspend fun checkAiTokensSaved(): Result<Boolean, AppError> =
        try {
            val saved = dataStore.data.first()
            val areTokensSaved = saved.token.isNotBlank() && saved.folderId.isNotBlank()
            Result.Success(areTokensSaved)
        } catch (e: Exception) {
            Result.Error(ErrorHandler.mapError(e))
        }

    fun observeSelectedModel() = dataStore.data.map { it.selectedModel }.distinctUntilChanged()

    suspend fun setSelectedModel(model: YandexModel) {
        dataStore.updateData { it.copy(selectedModel = model) }
    }

    suspend fun clearAiTokens() {
        dataStore.updateData {
            it.copy(token = "", folderId = "")
        }
        Log.d("TokenDataStore", "Tokens cleared successfully")
    }
}
