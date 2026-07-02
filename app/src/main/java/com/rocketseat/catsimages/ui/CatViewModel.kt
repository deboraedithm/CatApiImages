package com.rocketseat.catsimages.ui

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rocketseat.catsimages.data.CatImage
import com.rocketseat.catsimages.data.RetrofitClient
import kotlinx.coroutines.launch


sealed interface CatUiState {
    object Loading : CatUiState
    data class Success(val cats: List<CatImage>, val isLoadingMore: Boolean = false) : CatUiState
    data class Error(val message: String) : CatUiState
}

class CatViewModel : ViewModel() {
    var catUiState: CatUiState by mutableStateOf(CatUiState.Loading)
        private set

    private var currentPage = 0

    init {
        getCatImages()
    }

    fun getCatImages() {
        viewModelScope.launch {
            catUiState = CatUiState.Loading
            try {
                val result = RetrofitClient.apiService.getCats(page = currentPage)
                catUiState = CatUiState.Success(result)
                Log.d("CatViewModel", "Successfully fetched ${result.size} cats")
            } catch (e: Exception) {
                Log.e("CatViewModel", "Error fetching cats", e)
                catUiState = CatUiState.Error("Não foi possível carregar as imagens. Tente novamente mais tarde.")
            }
        }
    }
    fun loadMoreCats() {
        val currentState = catUiState
        if (currentState is CatUiState.Success && !currentState.isLoadingMore) {
            viewModelScope.launch {
                catUiState = currentState.copy(isLoadingMore = true)
                try {
                    currentPage++
                    val newCats = RetrofitClient.apiService.getCats(page = currentPage)

                    val updatedList = currentState.cats + newCats

                    catUiState = CatUiState.Success(cats = updatedList, isLoadingMore = false)
                } catch (e: Exception) {
                    catUiState = currentState.copy(isLoadingMore = false)
                }
            }
        }
    }
}
