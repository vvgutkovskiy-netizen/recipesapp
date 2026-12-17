package com.example.recipesapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.recipesapp.domain.model.Recipe
import com.example.recipesapp.domain.usecase.GetRecipesPageUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HomeUiState(
    val selectedRecipe: Recipe? = null
)

class HomeViewModel(
    private val getRecipesPageUseCase: GetRecipesPageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val recipesFlow: Flow<PagingData<Recipe>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = INITIAL_LOAD_SIZE,
            prefetchDistance = 3,
            enablePlaceholders = false
        ),
        pagingSourceFactory = {
            RecipesPagingSource(getRecipesPageUseCase = getRecipesPageUseCase)
        }
    ).flow.cachedIn(viewModelScope)

    fun selectRecipe(recipe: Recipe) {
        _uiState.update { it.copy(selectedRecipe = recipe) }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedRecipe = null) }
    }

    companion object {
        private const val PAGE_SIZE = 10
        private const val INITIAL_LOAD_SIZE = 20
    }
}