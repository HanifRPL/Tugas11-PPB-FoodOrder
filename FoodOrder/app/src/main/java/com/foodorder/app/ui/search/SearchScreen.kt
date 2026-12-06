package com.foodorder.app.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.foodorder.app.ui.common.AppViewModelProvider
import com.foodorder.app.ui.components.AppTextField
import com.foodorder.app.ui.components.AppTopBar
import com.foodorder.app.ui.components.CollectMessages
import com.foodorder.app.ui.components.EmptyState
import com.foodorder.app.ui.components.FoodCard
import com.foodorder.app.ui.components.SectionTitle

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onFoodClick: (Long) -> Unit,
    viewModel: SearchViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    CollectMessages(viewModel.messages, snackbar)

    Scaffold(
        topBar = { AppTopBar("Search") },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            AppTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                label = "Search food",
                leadingIcon = Icons.Filled.Search,
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                } else null,
                imeAction = ImeAction.Search
            )
            Spacer(Modifier.height(16.dp))

            when {
                !state.hasQuery -> {
                    SectionTitle("Popular Searches")
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        viewModel.popularSearches.forEach { term ->
                            SuggestionChip(
                                onClick = { viewModel.onQueryChange(term) },
                                label = { Text(term) },
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }
                }
                state.results.isEmpty() -> EmptyState(
                    icon = Icons.Filled.Search,
                    title = "No food found",
                    subtitle = "We couldn't find \"${query.trim()}\". Try a different keyword."
                )
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(state.results, key = { it.id }) { food ->
                        FoodCard(
                            food = food,
                            isWishlisted = food.id in state.wishlistIds,
                            onClick = { onFoodClick(food.id) },
                            onToggleWishlist = { viewModel.toggleWishlist(food.id) },
                            onAddToCart = { viewModel.addToCart(food) }
                        )
                    }
                }
            }
        }
    }
}
