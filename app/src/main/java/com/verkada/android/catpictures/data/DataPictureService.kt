package com.verkada.android.catpictures.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.verkada.android.catpictures.domain.entity.BaseResponse
import com.verkada.android.catpictures.domain.entity.DomainPicture
import com.verkada.android.catpictures.pagination.PagingDataService
import kotlinx.coroutines.flow.flow

class DataPictureService {

    suspend fun getListOfPictures() = flow<BaseResponse>{

        try{
            val pictures = ApiClient.apiService.pictures()

            val domainPictures = ArrayList<DomainPicture>()
            pictures.forEach { picture->
                domainPictures.add(DomainPicture((picture.url)))
            }

            emit(BaseResponse.OnSuccess(domainPictures))

        }catch (ex: Exception){
            emit(BaseResponse.OnError(""+ex.message))
        }
    }

    fun getListOfPicturesWithPagination() = Pager(
        config = PagingConfig(
            pageSize = 20,
        ),
        pagingSourceFactory = {
            PagingDataService(pictureService = ApiClient.apiService)
        }
    ).flow
}