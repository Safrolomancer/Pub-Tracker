package com.pubtracker.service

import com.pubtracker.model.User
import com.pubtracker.repository.UserRepository
import com.pubtracker.repository.VisitRepository

/**
 * Validates and manages users.
 *
 * Uses [VisitRepository] only to stop a user with visits from being deleted.
 */
class UserService(
    private val repository: UserRepository,
    private val visitRepository: VisitRepository,
) {

    /** Adds a user with a trimmed name. Returns [ChangeResult.SUCCESS] or the reason it was rejected. */
    fun createUser(id: Int, name: String): ChangeResult {
        if (id <= 0) return ChangeResult.INVALID_ID
        if (name.isBlank()) return ChangeResult.BLANK_NAME

        val user = User(id, name.trim())
        return if (repository.add(user)) ChangeResult.SUCCESS else ChangeResult.DUPLICATE_ID
    }

    /** Returns the user with this [id], or `null` if the id is invalid or not found. */
    fun getUserById(id: Int): User? {
        if (id <= 0) {
            return null
        }

        return repository.findById(id)
    }

    fun getAllUsers(): List<User> {
        return repository.findAll()
    }

    /** Replaces the name of an existing user. */
    fun updateUser(id: Int, name: String): ChangeResult {
        if (id <= 0) return ChangeResult.INVALID_ID
        if (name.isBlank()) return ChangeResult.BLANK_NAME

        val user = User(id, name.trim())
        return if (repository.update(user)) ChangeResult.SUCCESS else ChangeResult.NOT_FOUND
    }

    /** Deletes a user, unless they still have visits ([ChangeResult.HAS_VISITS]). */
    fun deleteUser(id: Int): ChangeResult {
        if (id <= 0) return ChangeResult.INVALID_ID
        if (visitRepository.findByUserId(id).isNotEmpty()) {
            return ChangeResult.HAS_VISITS
        }

        return if (repository.delete(id)) ChangeResult.SUCCESS else ChangeResult.NOT_FOUND
    }
}
