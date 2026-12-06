package com.jacqulin.calcalc.core.datastore

import android.util.Log
import androidx.datastore.core.DataStore
import com.jacqulin.calcalc.core.datastore.model.AiTokens
import com.jacqulin.calcalc.core.datastore.model.toAiData
import com.jacqulin.taskmanager.core.model.AiData
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AiTokensDataStore @Inject constructor(
    private val dataStore: DataStore<AiTokens>
) {

    suspend fun getAiTokens(): AiData =
        dataStore.data.first().toAiData()

    suspend fun saveAiTokens(aiData: AiData) {
        dataStore.updateData {
            AiTokens(aiData.token, aiData.url)
        }
        Log.d("TokenDataStore", "Tokens saved successfully")
    }


    suspend fun clearAiTokens() {
        dataStore.updateData {
            AiTokens("", "")
        }
        Log.d("TokenDataStore", "Tokens cleared successfully")
    }
}
