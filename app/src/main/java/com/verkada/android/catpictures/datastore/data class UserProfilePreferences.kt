package com.verkada.android.catpictures.datastore

import kotlinx.serialization.Serializable

@Serializable
data class UserProfilePreferences(val favSetPictures: List<String>)