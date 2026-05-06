package com.verkada.android.catpictures.domain.entity

import com.google.gson.annotations.SerializedName

data class DomainPicture (
    @SerializedName("download_url")
    val url: String,
)