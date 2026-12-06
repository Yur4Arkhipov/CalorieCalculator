package com.jacqulin.calcalc.core.datastore

import android.util.Log
import androidx.datastore.core.DataStore
import com.jacqulin.calcalc.core.datastore.model.AiTokens
import com.jacqulin.calcalc.core.datastore.model.toAiData
import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.calcalc.core.util.errors.ErrorHandler
import com.jacqulin.taskmanager.core.model.AiData
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AiTokensDataStore @Inject constructor(
    private val dataStore: DataStore<AiTokens>
) {
    suspend fun getAiTokens(): AiData =
        dataStore.data.first().toAiData()

    suspend fun saveAiTokens(aiData: AiData): Result<Unit, AppError> {
        return try {
            dataStore.updateData {
                AiTokens(aiData.token, aiData.folderId)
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
            val areTokensSaved = dataStore.data.first().token.isNotBlank()
//                dataStore.data.first().url.isNotEmpty()
            Result.Success(areTokensSaved)
        } catch (e: Exception) {
            Result.Error(ErrorHandler.mapError(e))
        }

    suspend fun clearAiTokens() {
        dataStore.updateData {
            AiTokens("", "")
        }
        Log.d("TokenDataStore", "Tokens cleared successfully")
    }
}
