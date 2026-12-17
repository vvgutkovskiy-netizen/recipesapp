package com.example.recipesapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.recipesapp.domain.model.Recipe
import com.example.recipesapp.domain.usecase.GetRecipesPageUseCase
import com.example.recipesapp.domain.usecase.ObserveSavedRecipeIdsUseCase
import com.example.recipesapp.domain.usecase.ObserveSavedRecipesUseCase
import com.example.recipesapp.domain.usecase.ToggleSaveRecipeUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HomeTab {
    NETWORK,
    SAVED
}

data class HomeUiState(
    val activeTab: HomeTab = HomeTab.NETWORK,
    val selectedRecipe: Recipe? = null,
    val savedRecipes: List<Recipe> = emptyList(),
    val savedRecipeIds: Set<Int> = emptySet()
)

class HomeViewModel(
    private val getRecipesPageUseCase: GetRecipesPageUseCase,
    observeSavedRecipesUseCase: ObserveSavedRecipesUseCase,
    observeSavedRecipeIdsUseCase: ObserveSavedRecipeIdsUseCase,
    private val toggleSaveRecipeUseCase: ToggleSaveRecipeUseCase
) : ViewModel() {

    private val activeTab = MutableStateFlow(HomeTab.NETWORK)
    private val selectedRecipe = MutableStateFlow<Recipe?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        activeTab,
        selectedRecipe,
        observeSavedRecipesUseCase(),
        observeSavedRecipeIdsUseCase()
    ) { tab, selected, savedList, savedIds ->
        val validSelected = if (tab == HomeTab.SAVED && selected != null && selected.id !in savedIds) {
            null
        } else {
            selected
        }
        HomeUiState(
            activeTab = tab,
            selectedRecipe = validSelected,
            savedRecipes = savedList,
            savedRecipeIds = savedIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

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

    fun selectTab(tab: HomeTab) {
        if (activeTab.value != tab) {
            activeTab.value = tab
            selectedRecipe.value = null
        }
    }

    fun selectRecipe(recipe: Recipe) {
        selectedRecipe.value = recipe
    }

    fun clearSelection() {
        selectedRecipe.value = null
    }

    fun toggleSaveRecipe(recipe: Recipe) {
        viewModelScope.launch {
            toggleSaveRecipeUseCase(recipe)
        }
    }

    companion object {
        private const val PAGE_SIZE = 10
        private const val INITIAL_LOAD_SIZE = 20
    }
}