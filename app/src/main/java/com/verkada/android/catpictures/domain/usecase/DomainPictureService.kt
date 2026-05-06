package com.verkada.android.catpictures.domain.usecase

import androidx.paging.PagingData
import com.verkada.android.catpictures.data.DataPictureService
import com.verkada.android.catpictures.domain.entity.BaseResponse
import com.verkada.android.catpictures.domain.entity.DomainPicture
import kotlinx.coroutines.flow.Flow

class DomainPictureService {

    suspend fun getListOfPictures(): Flow<BaseResponse> {
        return DataPictureService().getListOfPictures()
    }

    fun getListOfPicturesWithPagination():
            Flow<PagingData<DomainPicture>>{
        return DataPictureService().getListOfPicturesWithPagination()
    }
}