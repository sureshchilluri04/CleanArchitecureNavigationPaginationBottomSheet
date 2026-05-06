package com.verkada.android.catpictures.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.verkada.android.catpictures.domain.entity.BaseResponse
import com.verkada.android.catpictures.domain.entity.DomainPicture
import com.verkada.android.catpictures.domain.usecase.DomainPictureService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class PictureServiceViewModel : ViewModel() {

    private val stateFlow = MutableStateFlow<UIState>(UIState.Initializer)

    val uiState: MutableStateFlow<UIState> get() = stateFlow

    val picturesPagination: Flow<PagingData<DomainPicture>> = DomainPictureService().getListOfPicturesWithPagination().cachedIn(viewModelScope)

    suspend fun getListOfPictures() {

        viewModelScope.launch {
            DomainPictureService().getListOfPictures()
                .onStart {
                    stateFlow.value = UIState.IsLoading(true)
                }
                .catch {ex->
                    stateFlow.value = UIState.IsLoading(false)
                    stateFlow.value = UIState.OnError(""+ex.message)
                }
                .collect {baseResponse->
                    stateFlow.value = UIState.IsLoading(false)
                    when(baseResponse){
                        is BaseResponse.OnSuccess->stateFlow.value = UIState.OnSuccess(baseResponse.pictures)
                        is BaseResponse.OnError->stateFlow.value = UIState.OnError(baseResponse.error)
                    }

                }
        }
    }


    sealed class UIState {
        object Initializer : UIState()
        data class OnSuccess(val pictures: List<DomainPicture>) : UIState()
        data class OnError(val error: String) : UIState()
        data class IsLoading(val status: Boolean) : UIState()
    }

}