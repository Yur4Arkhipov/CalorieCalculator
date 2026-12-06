package com.jacqulin.calcalc.core.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.jacqulin.calcalc.core.datastore.model.AiTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

object AiTokensSerializer : Serializer<AiTokens> {

    override val defaultValue: AiTokens = AiTokens(
        token = "",
        folderId = ""
    )

    override suspend fun readFrom(input: InputStream): AiTokens {
        return try {
            Json.decodeFromString(
                deserializer = AiTokens.serializer(),
                string = input.readBytes().decodeToString()
            )
        } catch (e: SerializationException) {
            throw CorruptionException("Unable to deserialize SessionData", e)
        }
    }

    override suspend fun writeTo(t: AiTokens, output: OutputStream) {
        withContext(Dispatchers.IO) {
            output.write(Json.encodeToString(AiTokens.serializer(), t).encodeToByteArray())
        }
    }
}
