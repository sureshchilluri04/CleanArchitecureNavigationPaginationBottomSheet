package com.verkada.android.catpictures.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.Card
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.verkada.android.catpictures.R
import com.verkada.android.catpictures.datastore.PicturesDataStore
import com.verkada.android.catpictures.datastore.UserProfilePreferences
import com.verkada.android.catpictures.domain.entity.DomainPicture
import com.verkada.android.catpictures.presentation.PictureServiceViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

val imageStatus = mutableStateOf("")
val favSet: MutableSet<String> = mutableSetOf()

@Composable
fun HomeScreen(picturesDataStore: PicturesDataStore) {
    val pictureServiceViewModel = PictureServiceViewModel()
    ObserveUI(pictureServiceViewModel, picturesDataStore)
    LaunchedEffect(Unit) {
        pictureServiceViewModel.getListOfPictures()
    }
}

@Composable
fun ObserveUI(pictureServiceViewModel: PictureServiceViewModel, picturesDataStore:PicturesDataStore) {
    val mState = pictureServiceViewModel.uiState.collectAsState().value
    when (mState) {
        is PictureServiceViewModel.UIState.OnSuccess -> OnSuccess(mState.pictures, picturesDataStore)
        is PictureServiceViewModel.UIState.OnError -> OnError(mState.error)
        is PictureServiceViewModel.UIState.IsLoading -> IsLoading(mState.status)
        is PictureServiceViewModel.UIState.Initializer -> ""
    }
}

@Composable
fun OnSuccess(pictures: List<DomainPicture>, picturesDataStore:PicturesDataStore) {

    val userProfilePreferences = picturesDataStore.getShowCompleted().collectAsState(UserProfilePreferences(emptyList()))
    favSet.addAll(userProfilePreferences.value.favSetPictures   )

    Column(modifier = Modifier.fillMaxSize()) {

        if (imageStatus.value.length > 0) {

            val imageResource = remember { mutableStateOf(R.drawable.fav_empty) }

            if (favSet.contains(imageStatus.value))
                imageResource.value = R.drawable.fav_filled
            else
                imageResource.value = R.drawable.fav_empty

            Box(contentAlignment = Alignment.BottomEnd) {
                AsyncImage(
                    model = imageStatus.value,
                    contentDescription = "Sample image"
                )
                Image(
                    modifier = Modifier
                        .clickable {

                            if (favSet.contains(imageStatus.value)) {
                                favSet.remove(imageStatus.value)
                                imageResource.value = R.drawable.fav_empty
                            } else {
                                favSet.add(imageStatus.value)
                                imageResource.value = R.drawable.fav_filled
                            }
                            CoroutineScope(Dispatchers.IO).launch {
                                picturesDataStore.setShowCompleted(UserProfilePreferences(favSet.toList()))
                            }
                        }
                        .padding(20.dp), painter = painterResource(imageResource.value),
                    contentDescription = "Fav Image"
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize()
        ) {
            items(pictures.size) { index ->
                Card(
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth(),
                    elevation = 4.dp
                ) {
                    AsyncImage(
                        modifier = Modifier.clickable {
                            imageStatus.value = pictures[index].url
                        },
                        model = pictures[index].url,
                        contentDescription = "Sample image"
                    )
                }
            }
        }
    }
}

@Composable
fun OnError(error: String) {


}

@Composable
fun IsLoading(status: Boolean) {

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(progress = 1f)
    }
}


@Composable
fun SearchScreen(dataStore: PicturesDataStore) {
    val userProfilePreferences = dataStore.getShowCompleted().collectAsState(UserProfilePreferences(emptyList()))
    val favListPictures =  userProfilePreferences.value.favSetPictures.toList()
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize()
    ) {
        items(favListPictures.size) { index ->
            Card(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth(),
                elevation = 4.dp
            ) {
                AsyncImage(
                    model = favListPictures[index],
                    contentDescription = "Sample image"
                )
            }
        }
    }
}

@Composable
fun PagingListScreen() {
    val pictureServiceViewModel = PictureServiceViewModel()
    val pictures = pictureServiceViewModel.picturesPagination.collectAsLazyPagingItems()

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize()
    ) {
        items(pictures.itemCount) { index ->
            Card(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth(),
                elevation = 4.dp
            ) {
                AsyncImage(
                    modifier = Modifier.clickable {
                        imageStatus.value = pictures[index]?.url.toString()
                    },
                    model = pictures[index]?.url,
                    contentDescription = "Sample image"
                )
            }
        }

        when (val state = pictures.loadState.refresh) { //FIRST LOAD
            is LoadState.Error -> {
                //TODO Error Item
                //state.error to get error message
            }
            is LoadState.Loading -> { // Loading UI
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            modifier = Modifier
                                .padding(8.dp),
                            text = "Refresh Loading"
                        )

                        CircularProgressIndicator(color = Color.Black)
                    }
                }
            }
            else -> {}
        }

        when (val state = pictures.loadState.append) { // Pagination
            is LoadState.Error -> {
                //TODO Pagination Error Item
                //state.error to get error message
            }
            is LoadState.Loading -> { // Pagination Loading UI
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(text = "Pagination Loading")

                        CircularProgressIndicator(color = Color.Black)
                    }
                }
            }
            else -> {}
        }
    }
}