package com.foodorder.app.data.repository

import com.foodorder.app.data.local.dao.UserDao
import com.foodorder.app.data.local.entity.User
import com.foodorder.app.util.PasswordHasher
import kotlinx.coroutines.flow.Flow

class UserRepository(private val dao: UserDao) {

    suspend fun register(name: String, email: String, password: String): Result<User> {
        val normalized = email.trim().lowercase()
        if (dao.findByEmail(normalized) != null) {
            return Result.failure(IllegalStateException("This email is already registered"))
        }
        val id = dao.insert(User(name = name.trim(), email = normalized, password = PasswordHasher.hash(password)))
        val user = dao.getById(id) ?: return Result.failure(IllegalStateException("Failed to create account"))
        return Result.success(user)
    }

    suspend fun login(email: String, password: String): Result<User> {
        val user = dao.findByEmail(email.trim().lowercase())
        return if (user != null && user.password == PasswordHasher.hash(password)) {
            Result.success(user)
        } else {
            Result.failure(IllegalArgumentException("Invalid email or password"))
        }
    }

    suspend fun emailExists(email: String): Boolean = dao.findByEmail(email.trim().lowercase()) != null

    suspend fun resetPassword(email: String, newPassword: String): Boolean =
        dao.updatePassword(email.trim().lowercase(), PasswordHasher.hash(newPassword)) > 0

    fun observeUser(id: Long): Flow<User?> = dao.observeById(id)
}
