package com.foodorder.app.ui.search

import androidx.lifecycle.viewModelScope
import com.foodorder.app.data.local.entity.Food
import com.foodorder.app.data.repository.CartRepository
import com.foodorder.app.data.repository.FoodRepository
import com.foodorder.app.data.repository.WishlistRepository
import com.foodorder.app.domain.FoodCategory
import com.foodorder.app.ui.common.FoodActionsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

data class SearchUiState(
    val hasQuery: Boolean = false,
    val results: List<Food> = emptyList(),
    val wishlistIds: Set<Long> = emptySet()
)

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(
    foodRepository: FoodRepository,
    cartRepository: CartRepository,
    wishlistRepository: WishlistRepository
) : FoodActionsViewModel(cartRepository, wishlistRepository) {

    val popularSearches = listOf("Nasi Goreng", "Ayam Geprek", "Mie", "Burger", "Matcha", "Es Teh")

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val uiState: StateFlow<SearchUiState> = _query.flatMapLatest { raw ->
        val trimmed = raw.trim()
        val foods = if (trimmed.isEmpty()) flowOf(emptyList())
        else foodRepository.observeFoods(FoodCategory.ALL, trimmed)
        combine(foods, wishlistRepository.observeIds()) { results, ids ->
            SearchUiState(hasQuery = trimmed.isNotEmpty(), results = results, wishlistIds = ids)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState())

    fun onQueryChange(value: String) {
        _query.value = value
    }
}
