package com.foodorder.app.data.repository

import com.foodorder.app.data.local.DummyData
import com.foodorder.app.data.local.dao.FoodDao
import com.foodorder.app.data.local.entity.Food
import kotlinx.coroutines.flow.Flow

class FoodRepository(private val dao: FoodDao) {

    fun observeFoods(category: String, query: String): Flow<List<Food>> = dao.observeFoods(category, query)

    fun observeFood(id: Long): Flow<Food?> = dao.observeFood(id)

    suspend fun seedIfEmpty() {
        if (dao.count() == 0) dao.insertAll(DummyData.foods)
    }
}
