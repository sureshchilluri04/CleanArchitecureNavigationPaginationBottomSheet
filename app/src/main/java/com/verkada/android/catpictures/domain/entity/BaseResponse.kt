package com.verkada.android.catpictures.domain.entity

sealed class BaseResponse {
    data class OnSuccess(val pictures: List<DomainPicture>): BaseResponse()
    data class OnError(val error:String): BaseResponse()
}