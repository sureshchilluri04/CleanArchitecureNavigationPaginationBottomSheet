package com.verkada.android.catpictures.datastore

import android.content.Context
import androidx.datastore.dataStore
import kotlinx.coroutines.flow.Flow

val Context.dataStore by dataStore("my_file.json", UserProfilePreferenceSerializer)

class PicturesDataStore(val mContext: Context){

    fun getShowCompleted(): Flow<UserProfilePreferences> = mContext.dataStore.data

    suspend fun setShowCompleted(userProfilePreferences: UserProfilePreferences) {
        mContext.dataStore.updateData { userProfilePreferences }
    }
}
