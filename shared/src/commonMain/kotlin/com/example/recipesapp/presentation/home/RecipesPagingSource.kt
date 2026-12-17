package com.example.recipesapp.presentation.home

import androidx.paging.PagingSource
import androidx.paging.PagingState
import co.touchlab.kermit.Logger
import com.example.recipesapp.domain.model.Recipe
import com.example.recipesapp.domain.usecase.GetRecipesPageUseCase

class RecipesPagingSource(
    private val getRecipesPageUseCase: GetRecipesPageUseCase
) : PagingSource<Int, Recipe>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Recipe> {
        val skip = params.key ?: 0
        val loadSize = params.loadSize

        Logger.d("RecipesPagingSource") { "Loading page: skip=$skip, loadSize=$loadSize" }

        return getRecipesPageUseCase(limit = loadSize, skip = skip).fold(
            onSuccess = { page ->
                val nextKey = if (page.hasMore && page.items.isNotEmpty()) {
                    skip + page.items.size
                } else {
                    null
                }
                val prevKey = if (skip == 0) null else (skip - loadSize).coerceAtLeast(0)

                Logger.d("RecipesPagingSource") {
                    "Loaded ${page.items.size} items (total=${page.total}), nextKey=$nextKey"
                }

                LoadResult.Page(
                    data = page.items,
                    prevKey = prevKey,
                    nextKey = nextKey
                )
            },
            onFailure = { throwable ->
                Logger.w("RecipesPagingSource") { "Page load error at skip=$skip: ${throwable.message}" }
                LoadResult.Error(throwable)
            }
        )
    }

    override fun getRefreshKey(state: PagingState<Int, Recipe>): Int? = null
}