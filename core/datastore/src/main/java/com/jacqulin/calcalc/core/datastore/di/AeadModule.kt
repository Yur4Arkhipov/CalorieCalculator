package com.jacqulin.calcalc.core.datastore.di

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplate
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.security.InvalidKeyException
import java.security.KeyStore
import javax.inject.Singleton
import androidx.core.content.edit

private const val AI_TOKENS_KEYSET_NAME = "ai_tokens_keyset"
private const val AI_TOKENS_KEYSET_PREFS_FILE = "ai_tokens_keyset_prefs"
private const val MASTER_KEY_ALIAS = "master_key"
private const val MASTER_KEY_URI = "android-keystore://$MASTER_KEY_ALIAS"

@Module
@InstallIn(SingletonComponent::class)
object AeadModule {

    @Provides
    @Singleton
    fun provideAead(@ApplicationContext context: Context): Aead {
        AeadConfig.register()
        return try {
            openAead(context)
        } catch (error: InvalidKeyException) {
            // Older backups may restore the encrypted keyset without its installation's key.
            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val prefs = context.getSharedPreferences(AI_TOKENS_KEYSET_PREFS_FILE, Context.MODE_PRIVATE)
            if (keyStore.containsAlias(MASTER_KEY_ALIAS) || !prefs.contains(AI_TOKENS_KEYSET_NAME)) {
                throw error
            }

            // DataStore's corruption handler resets the unreadable token file on first read.
            if (!prefs.edit(commit = true) { remove(AI_TOKENS_KEYSET_NAME) }) throw error
            openAead(context)
        }
    }

    private fun openAead(context: Context): Aead =
        AndroidKeysetManager.Builder()
            .withSharedPref(context, AI_TOKENS_KEYSET_NAME, AI_TOKENS_KEYSET_PREFS_FILE)
            .withKeyTemplate(KeyTemplate.createFrom(PredefinedAeadParameters.AES256_GCM))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(com.google.crypto.tink.RegistryConfiguration.get(), Aead::class.java)
}
