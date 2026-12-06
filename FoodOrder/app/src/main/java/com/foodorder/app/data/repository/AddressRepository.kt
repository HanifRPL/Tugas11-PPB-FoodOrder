package com.foodorder.app.data.repository

import com.foodorder.app.data.local.dao.AddressDao
import com.foodorder.app.data.local.entity.Address

class AddressRepository(private val dao: AddressDao) {
    suspend fun getAddress(userId: Long): Address? = dao.getByUser(userId)
    suspend fun save(address: Address) { dao.upsert(address) }
}
