package com.verkada.android.catpictures.data

import com.verkada.android.catpictures.network.PictureService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(PictureService.ROOT_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}

object ApiClient {
    val apiService: PictureService by lazy {
        RetrofitClient.retrofit.create(PictureService::class.java)
    }
}