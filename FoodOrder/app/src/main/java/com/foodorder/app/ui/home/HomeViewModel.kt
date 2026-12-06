package com.foodorder.app.ui.home

import androidx.lifecycle.viewModelScope
import com.foodorder.app.data.local.entity.Food
import com.foodorder.app.data.repository.CartRepository
import com.foodorder.app.data.repository.FoodRepository
import com.foodorder.app.data.repository.UserRepository
import com.foodorder.app.data.repository.WishlistRepository
import com.foodorder.app.data.session.SessionManager
import com.foodorder.app.domain.FoodCategory
import com.foodorder.app.ui.common.FoodActionsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val userName: String = "",
    val selectedCategory: String = FoodCategory.ALL,
    val recommended: List<Food> = emptyList(),
    val bestSellers: List<Food> = emptyList(),
    val wishlistIds: Set<Long> = emptySet(),
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean get() = !isLoading && bestSellers.isEmpty()
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    foodRepository: FoodRepository,
    cartRepository: CartRepository,
    wishlistRepository: WishlistRepository,
    userRepository: UserRepository,
    session: SessionManager
) : FoodActionsViewModel(cartRepository, wishlistRepository) {

    private val selectedCategory = MutableStateFlow(FoodCategory.ALL)

    private val userName = session.userId
        .flatMapLatest { userRepository.observeUser(it) }
        .map { it?.name?.substringBefore(" ") ?: "there" }

    val uiState: StateFlow<HomeUiState> = selectedCategory.flatMapLatest { category ->
        combine(
            foodRepository.observeFoods(category, ""),
            wishlistRepository.observeIds(),
            userName
        ) { foods, wishlistIds, name ->
            HomeUiState(
                userName = name,
                selectedCategory = category,
                recommended = foods.sortedByDescending { it.rating }.take(5),
                bestSellers = foods.sortedByDescending { it.sold },
                wishlistIds = wishlistIds,
                isLoading = false
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun selectCategory(category: String) {
        selectedCategory.value = category
    }
}
