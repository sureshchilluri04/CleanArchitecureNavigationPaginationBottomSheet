package com.verkada.android.catpictures.pagination

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.verkada.android.catpictures.domain.entity.DomainPicture
import com.verkada.android.catpictures.network.PictureService

class PagingDataService(
    private val pictureService: PictureService,
): PagingSource<Int, DomainPicture>() {
    override fun getRefreshKey(state: PagingState<Int, DomainPicture>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, DomainPicture> {
        return try {
            val page = params.key ?: 1
            val response = pictureService.pictures()
            val domainPictures = response.map { DomainPicture(it.url) }

            LoadResult.Page(
                data = domainPictures.toList(),
                prevKey = if (page == 1) null else page.minus(1),
                nextKey = if (domainPictures.isEmpty()) null else page.plus(1),
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}