package com.example.recipesapp.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import androidx.window.core.layout.WindowHeightSizeClass
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass
import com.example.recipesapp.domain.model.Recipe
import org.jetbrains.compose.resources.stringResource
import recipesapp.shared.generated.resources.Res
import recipesapp.shared.generated.resources.action_remove_saved_recipe
import recipesapp.shared.generated.resources.action_save_recipe
import recipesapp.shared.generated.resources.btn_back
import recipesapp.shared.generated.resources.btn_logout
import recipesapp.shared.generated.resources.btn_refresh
import recipesapp.shared.generated.resources.btn_retry
import recipesapp.shared.generated.resources.home_subtitle
import recipesapp.shared.generated.resources.home_title
import recipesapp.shared.generated.resources.recipe_calories
import recipesapp.shared.generated.resources.recipe_ingredients_title
import recipesapp.shared.generated.resources.recipe_instructions_title
import recipesapp.shared.generated.resources.recipe_servings
import recipesapp.shared.generated.resources.recipe_time_min
import recipesapp.shared.generated.resources.recipes_append_error
import recipesapp.shared.generated.resources.recipes_empty
import recipesapp.shared.generated.resources.recipes_loading_error
import recipesapp.shared.generated.resources.recipes_select_prompt
import recipesapp.shared.generated.resources.saved_recipes_empty_desc
import recipesapp.shared.generated.resources.saved_recipes_empty_title
import recipesapp.shared.generated.resources.tab_recipes
import recipesapp.shared.generated.resources.tab_saved

private val BookmarkFilledIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "BookmarkFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(17f, 3f)
            horizontalLineTo(7f)
            curveTo(5.9f, 3f, 5f, 3.9f, 5f, 5f)
            verticalLineTo(21f)
            lineTo(12f, 18f)
            lineTo(19f, 21f)
            verticalLineTo(5f)
            curveTo(19f, 3.9f, 18.1f, 3f, 17f, 3f)
            close()
        }
    }.build()
}

private val BookmarkOutlineIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "BookmarkOutline",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.EvenOdd
        ) {
            moveTo(17f, 3f)
            horizontalLineTo(7f)
            curveTo(5.9f, 3f, 5f, 3.9f, 5f, 5f)
            verticalLineTo(21f)
            lineTo(12f, 18f)
            lineTo(19f, 21f)
            verticalLineTo(5f)
            curveTo(19f, 3.9f, 18.1f, 3f, 17f, 3f)
            close()

            moveTo(17f, 18f)
            lineTo(12f, 15.82f)
            lineTo(7f, 18f)
            verticalLineTo(5f)
            horizontalLineTo(17f)
            verticalLineTo(18f)
            close()
        }
    }.build()
}

private val RecipesListIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "RecipesList",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 6f); horizontalLineTo(5f); verticalLineTo(8f); horizontalLineTo(3f); close()
            moveTo(7f, 6f); horizontalLineTo(21f); verticalLineTo(8f); horizontalLineTo(7f); close()
            moveTo(3f, 11f); horizontalLineTo(5f); verticalLineTo(13f); horizontalLineTo(3f); close()
            moveTo(7f, 11f); horizontalLineTo(21f); verticalLineTo(13f); horizontalLineTo(7f); close()
            moveTo(3f, 16f); horizontalLineTo(5f); verticalLineTo(18f); horizontalLineTo(3f); close()
            moveTo(7f, 16f); horizontalLineTo(21f); verticalLineTo(18f); horizontalLineTo(7f); close()
        }
    }.build()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    username: String,
    viewModel: HomeViewModel,
    onLogout: () -> Unit,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
) {
    val uiState by viewModel.uiState.collectAsState()
    val recipes = viewModel.recipesFlow.collectAsLazyPagingItems()

    val widthClass = windowSizeClass.windowWidthSizeClass
    val heightClass = windowSizeClass.windowHeightSizeClass
    val isTwoPane = widthClass != WindowWidthSizeClass.COMPACT ||
        heightClass == WindowHeightSizeClass.COMPACT

    val selectedRecipe = uiState.selectedRecipe
    val showingCompactDetail = !isTwoPane && selectedRecipe != null

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    if (showingCompactDetail) {
                        TextButton(onClick = viewModel::clearSelection) {
                            Text("← ${stringResource(Res.string.btn_back)}")
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = when {
                                showingCompactDetail -> selectedRecipe?.name.orEmpty()
                                uiState.activeTab == HomeTab.SAVED -> stringResource(Res.string.tab_saved)
                                else -> stringResource(Res.string.home_title)
                            },
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!showingCompactDetail && username.isNotBlank()) {
                            Text(
                                text = stringResource(Res.string.home_subtitle, username),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    if (showingCompactDetail && selectedRecipe != null) {
                        val isSelectedSaved = selectedRecipe.id in uiState.savedRecipeIds
                        SaveToggleButton(
                            isSaved = isSelectedSaved,
                            onToggle = { viewModel.toggleSaveRecipe(selectedRecipe) }
                        )
                    } else {
                        if (uiState.activeTab == HomeTab.NETWORK) {
                            TextButton(onClick = { recipes.refresh() }) {
                                Text(stringResource(Res.string.btn_refresh))
                            }
                        }
                        TextButton(onClick = onLogout) {
                            Text(stringResource(Res.string.btn_logout))
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (!showingCompactDetail) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    NavigationBarItem(
                        selected = uiState.activeTab == HomeTab.NETWORK,
                        onClick = { viewModel.selectTab(HomeTab.NETWORK) },
                        icon = {
                            Icon(
                                imageVector = RecipesListIcon,
                                contentDescription = stringResource(Res.string.tab_recipes)
                            )
                        },
                        label = { Text(stringResource(Res.string.tab_recipes)) }
                    )
                    NavigationBarItem(
                        selected = uiState.activeTab == HomeTab.SAVED,
                        onClick = { viewModel.selectTab(HomeTab.SAVED) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.activeTab == HomeTab.SAVED) {
                                    BookmarkFilledIcon
                                } else {
                                    BookmarkOutlineIcon
                                },
                                contentDescription = stringResource(Res.string.tab_saved)
                            )
                        },
                        label = {
                            val savedCount = uiState.savedRecipes.size
                            val baseLabel = stringResource(Res.string.tab_saved)
                            Text(if (savedCount > 0) "$baseLabel ($savedCount)" else baseLabel)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (isTwoPane) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (uiState.activeTab == HomeTab.NETWORK) {
                        RecipesListPane(
                            recipes = recipes,
                            selectedRecipeId = selectedRecipe?.id,
                            savedRecipeIds = uiState.savedRecipeIds,
                            onRecipeClick = viewModel::selectRecipe,
                            onToggleSave = viewModel::toggleSaveRecipe,
                            modifier = Modifier
                                .weight(0.45f)
                                .fillMaxHeight()
                        )
                    } else {
                        SavedRecipesListPane(
                            savedRecipes = uiState.savedRecipes,
                            selectedRecipeId = selectedRecipe?.id,
                            onRecipeClick = viewModel::selectRecipe,
                            onToggleSave = viewModel::toggleSaveRecipe,
                            modifier = Modifier
                                .weight(0.45f)
                                .fillMaxHeight()
                        )
                    }

                    VerticalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )

                    Box(
                        modifier = Modifier
                            .weight(0.55f)
                            .fillMaxHeight()
                    ) {
                        if (selectedRecipe != null) {
                            RecipeDetailPane(
                                recipe = selectedRecipe,
                                isSaved = selectedRecipe.id in uiState.savedRecipeIds,
                                showSaveButton = true,
                                onToggleSave = { viewModel.toggleSaveRecipe(selectedRecipe) },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            EmptyDetailPlaceholder(modifier = Modifier.fillMaxSize())
                        }
                    }
                }
            } else {
                if (selectedRecipe != null) {
                    RecipeDetailPane(
                        recipe = selectedRecipe,
                        isSaved = selectedRecipe.id in uiState.savedRecipeIds,
                        showSaveButton = false,
                        onToggleSave = { viewModel.toggleSaveRecipe(selectedRecipe) },
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (uiState.activeTab == HomeTab.NETWORK) {
                    RecipesListPane(
                        recipes = recipes,
                        selectedRecipeId = null,
                        savedRecipeIds = uiState.savedRecipeIds,
                        onRecipeClick = viewModel::selectRecipe,
                        onToggleSave = viewModel::toggleSaveRecipe,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    SavedRecipesListPane(
                        savedRecipes = uiState.savedRecipes,
                        selectedRecipeId = null,
                        onRecipeClick = viewModel::selectRecipe,
                        onToggleSave = viewModel::toggleSaveRecipe,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun SaveToggleButton(
    isSaved: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onToggle,
        modifier = modifier
    ) {
        Icon(
            imageVector = if (isSaved) BookmarkFilledIcon else BookmarkOutlineIcon,
            contentDescription = stringResource(
                if (isSaved) Res.string.action_remove_saved_recipe else Res.string.action_save_recipe
            ),
            tint = if (isSaved) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

@Composable
private fun SavedRecipesListPane(
    savedRecipes: List<Recipe>,
    selectedRecipeId: Int?,
    onRecipeClick: (Recipe) -> Unit,
    onToggleSave: (Recipe) -> Unit,
    modifier: Modifier = Modifier
) {
    if (savedRecipes.isEmpty()) {
        Box(
            modifier = modifier.padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = BookmarkOutlineIcon,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                )
                Text(
                    text = stringResource(Res.string.saved_recipes_empty_title),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(Res.string.saved_recipes_empty_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = savedRecipes,
                key = { it.id }
            ) { recipe ->
                RecipeListItemCard(
                    recipe = recipe,
                    isSelected = recipe.id == selectedRecipeId,
                    isSaved = true,
                    onClick = { onRecipeClick(recipe) },
                    onToggleSave = { onToggleSave(recipe) }
                )
            }
        }
    }
}

@Composable
private fun RecipesListPane(
    recipes: LazyPagingItems<Recipe>,
    selectedRecipeId: Int?,
    savedRecipeIds: Set<Int>,
    onRecipeClick: (Recipe) -> Unit,
    onToggleSave: (Recipe) -> Unit,
    modifier: Modifier = Modifier
) {
    val refreshState = recipes.loadState.refresh

    when {
        refreshState is LoadState.Loading && recipes.itemCount == 0 -> {
            Box(
                modifier = modifier,
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        refreshState is LoadState.Error && recipes.itemCount == 0 -> {
            Box(
                modifier = modifier.padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "⚠️", fontSize = 40.sp)
                    Text(
                        text = stringResource(Res.string.recipes_loading_error),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    val detail = refreshState.error.message
                    if (!detail.isNullOrBlank()) {
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                            textAlign = TextAlign.Center
                        )
                    }
                    Button(onClick = { recipes.retry() }) {
                        Text(stringResource(Res.string.btn_retry))
                    }
                }
            }
        }

        refreshState is LoadState.NotLoading && recipes.itemCount == 0 -> {
            Box(
                modifier = modifier.padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.recipes_empty),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(onClick = { recipes.refresh() }) {
                        Text(stringResource(Res.string.btn_refresh))
                    }
                }
            }
        }

        else -> {
            LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (refreshState is LoadState.Loading) {
                    item(key = "refresh_loading_banner") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.5.dp
                            )
                        }
                    }
                } else if (refreshState is LoadState.Error) {
                    item(key = "refresh_error_banner") {
                        InlineErrorCard(
                            message = stringResource(Res.string.recipes_loading_error),
                            onRetry = { recipes.retry() }
                        )
                    }
                }

                items(
                    count = recipes.itemCount,
                    key = recipes.itemKey { it.id }
                ) { index ->
                    val recipe = recipes[index]
                    if (recipe != null) {
                        RecipeListItemCard(
                            recipe = recipe,
                            isSelected = recipe.id == selectedRecipeId,
                            isSaved = recipe.id in savedRecipeIds,
                            onClick = { onRecipeClick(recipe) },
                            onToggleSave = { onToggleSave(recipe) }
                        )
                    }
                }

                when (recipes.loadState.append) {
                    is LoadState.Loading -> {
                        item(key = "append_loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(32.dp),
                                    strokeWidth = 3.dp
                                )
                            }
                        }
                    }

                    is LoadState.Error -> {
                        item(key = "append_error") {
                            InlineErrorCard(
                                message = stringResource(Res.string.recipes_append_error),
                                onRetry = { recipes.retry() }
                            )
                        }
                    }

                    is LoadState.NotLoading -> Unit
                }
            }
        }
    }
}

@Composable
private fun RecipeListItemCard(
    recipe: Recipe,
    isSelected: Boolean,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit
) {
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val border = if (isSelected) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = border,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "★ ${recipe.rating}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                SaveToggleButton(
                    isSaved = isSaved,
                    onToggle = onToggleSave
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (recipe.cuisine.isNotBlank()) {
                    Text(
                        text = recipe.cuisine,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (recipe.difficulty.isNotBlank()) {
                    Text(
                        text = "• ${recipe.difficulty}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
                if (recipe.totalTimeMinutes > 0) {
                    Text(
                        text = "• ⏱ ${stringResource(Res.string.recipe_time_min, recipe.totalTimeMinutes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecipeDetailPane(
    recipe: Recipe,
    isSaved: Boolean,
    showSaveButton: Boolean,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = recipe.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (showSaveButton) {
                SaveToggleButton(
                    isSaved = isSaved,
                    onToggle = onToggleSave
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (recipe.cuisine.isNotBlank()) {
                MetadataBadge(text = "🍽 ${recipe.cuisine}")
            }
            if (recipe.difficulty.isNotBlank()) {
                MetadataBadge(text = recipe.difficulty)
            }
            MetadataBadge(text = "★ ${recipe.rating} (${recipe.reviewCount})")
            if (recipe.totalTimeMinutes > 0) {
                MetadataBadge(text = "⏱ ${stringResource(Res.string.recipe_time_min, recipe.totalTimeMinutes)}")
            }
            if (recipe.servings > 0) {
                MetadataBadge(text = stringResource(Res.string.recipe_servings, recipe.servings))
            }
            if (recipe.caloriesPerServing > 0) {
                MetadataBadge(text = stringResource(Res.string.recipe_calories, recipe.caloriesPerServing))
            }
        }

        if (recipe.tags.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                recipe.tags.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = "#$tag",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

        if (recipe.ingredients.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.recipe_ingredients_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recipe.ingredients.forEach { ingredient ->
                        Text(
                            text = "• $ingredient",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        if (recipe.instructions.isNotEmpty()) {
            Text(
                text = stringResource(Res.string.recipe_instructions_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    recipe.instructions.forEachIndexed { index, step ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${index + 1}.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun MetadataBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun EmptyDetailPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "📖", fontSize = 48.sp)
            Text(
                text = stringResource(Res.string.recipes_select_prompt),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun InlineErrorCard(
    message: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Button(onClick = onRetry) {
                Text(stringResource(Res.string.btn_retry))
            }
        }
    }
}