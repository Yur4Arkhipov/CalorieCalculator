package com.jacqulin.calcalc.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import com.jacqulin.calcalc.core.datastore.AiTokensSerializer
import com.jacqulin.calcalc.core.datastore.model.AiTokens
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

private val Context.uiPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ui_preferences",
)

private const val AI_TOKENS_DATASTORE_FILE = "ai_tokens.json"

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    internal fun provideUiPreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.uiPreferencesDataStore

    @Singleton
    @Provides
    fun provideAiTokensDataStore(
        @ApplicationContext context: Context,
        aead: Aead,
    ): DataStore<AiTokens> = DataStore.Builder(
        storage = FileStorage(
            serializer = AeadSerializer(
                aead = aead,
                wrappedSerializer = AiTokensSerializer,
                associatedData = AI_TOKENS_DATASTORE_FILE.encodeToByteArray()
            ),
            produceFile = { context.dataStoreFile(AI_TOKENS_DATASTORE_FILE) }
        ),
        context = CoroutineScope(SupervisorJob() + Dispatchers.IO).coroutineContext
    )
        // Decryption failures surface as CorruptionException, so an unreadable session resets to logged out.
        .setCorruptionHandler(ReplaceFileCorruptionHandler { AiTokens("", "") })
        .build()
}
