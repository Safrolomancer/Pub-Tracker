
package com.pubtracker.service

import com.pubtracker.model.User
import com.pubtracker.repository.UserRepository
import com.pubtracker.repository.VisitRepository

class UserService(
    private val repository: UserRepository,
    private val visitRepository: VisitRepository
) {

    fun createUser(id: Int, name: String): Boolean =
        createUserResult(id, name) == ChangeResult.SUCCESS

    internal fun createUserResult(id: Int, name: String): ChangeResult {
        if (id <= 0) return ChangeResult.INVALID_ID
        if (name.isBlank()) return ChangeResult.BLANK_NAME

        val user = User(id, name.trim())
        return if (repository.add(user)) ChangeResult.SUCCESS else ChangeResult.DUPLICATE_ID
    }

    fun getUserById(id: Int): User? {
        if (id <= 0) {
            return null
        }

        return repository.findById(id)
    }

    fun getAllUsers(): List<User> {
        return repository.findAll()
    }

    fun updateUser(id: Int, name: String): Boolean =
        updateUserResult(id, name) == ChangeResult.SUCCESS

    internal fun updateUserResult(id: Int, name: String): ChangeResult {
        if (id <= 0) return ChangeResult.INVALID_ID
        if (name.isBlank()) return ChangeResult.BLANK_NAME

        val user = User(id, name.trim())
        return if (repository.update(user)) ChangeResult.SUCCESS else ChangeResult.NOT_FOUND
    }

    fun deleteUser(id: Int): Boolean = deleteUserResult(id) == ChangeResult.SUCCESS

    internal fun deleteUserResult(id: Int): ChangeResult {
        if (id <= 0) return ChangeResult.INVALID_ID
        if (visitRepository.findByUserId(id).isNotEmpty()) {
            return ChangeResult.HAS_VISITS
        }

        return if (repository.delete(id)) ChangeResult.SUCCESS else ChangeResult.NOT_FOUND
    }
}
