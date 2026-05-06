package com.verkada.android.catpictures.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import kotlinx.coroutines.Dispatchers  
import kotlinx.coroutines.withContext  
import kotlinx.serialization.SerializationException  
import kotlinx.serialization.json.Json  
import java.io.InputStream  
import java.io.OutputStream  
  
object UserProfilePreferenceSerializer : Serializer<UserProfilePreferences> {  
    override val defaultValue: UserProfilePreferences = UserProfilePreferences(listOf())
  
    override suspend fun readFrom(input: InputStream): UserProfilePreferences {  
        try {  
            return Json.decodeFromString(  
                deserializer = UserProfilePreferences.serializer(),  
                string = input.readBytes().decodeToString()  
            )  
        } catch (e: SerializationException) {  
            throw CorruptionException("Unable to read UserProfilePreferences", e)  
        }  
    }  
  
    override suspend fun writeTo(t: UserProfilePreferences, output: OutputStream) =  
        withContext(Dispatchers.IO) {  
            output.write(  
                Json.encodeToString(  
                    serializer = UserProfilePreferences.serializer(),  
                    value = t  
                ).encodeToByteArray()  
            )  
        }  
}