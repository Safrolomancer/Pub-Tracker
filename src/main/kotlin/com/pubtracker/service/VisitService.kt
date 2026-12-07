package com.pubtracker.service

import com.pubtracker.model.Visit
import com.pubtracker.repository.VisitRepository

class VisitService(
    private val repository: VisitRepository,
    private val userService: UserService,
    private val pubService: PubService
) {

    fun createVisit(
        id: Int,
        userId: Int,
        pubId: Int
    ): Boolean = createVisitResult(Visit(id, userId, pubId)) == ChangeResult.SUCCESS

    internal fun createVisitResult(visit: Visit): ChangeResult {
        validateVisit(visit)?.let { return it }
        return if (repository.add(visit)) ChangeResult.SUCCESS else ChangeResult.DUPLICATE_ID
    }

    internal fun updateVisitResult(visit: Visit): ChangeResult {
        validateVisit(visit)?.let { return it }
        return if (repository.update(visit)) ChangeResult.SUCCESS else ChangeResult.NOT_FOUND
    }

    private fun validateVisit(visit: Visit): ChangeResult? {
        return when {
            visit.id <= 0 || visit.userId <= 0 || visit.pubId <= 0 -> ChangeResult.INVALID_ID
            visit.rating != null && visit.rating !in 1..5 -> ChangeResult.INVALID_RATING
            userService.getUserById(visit.userId) == null -> ChangeResult.USER_NOT_FOUND
            pubService.getPubById(visit.pubId) == null -> ChangeResult.PUB_NOT_FOUND
            else -> null
        }
    }

    fun getVisitById(id: Int): Visit? {
        if (id <= 0) {
            return null
        }

        return repository.findById(id)
    }

    fun getAllVisits(): List<Visit> {
        return repository.findAll()
    }

    fun getVisitsByUserId(userId: Int): List<Visit> {
        if (userId <= 0) {
            return emptyList()
        }

        return repository.findByUserId(userId)
    }

    fun getVisitsByPubId(pubId: Int): List<Visit> {
        if (pubId <= 0) {
            return emptyList()
        }

        return repository.findByPubId(pubId)
    }

    fun deleteVisit(id: Int): Boolean {
        if (id <= 0) {
            return false
        }

        return repository.delete(id)
    }


    fun deleteUser(userId: Int): Boolean {
        if (userId <= 0) {
            return false
        }

        if (repository.findByUserId(userId).isNotEmpty()) {
            return false
        }

        return userService.deleteUser(userId)
    }

    fun deletePub(pubId: Int): Boolean {
        if (pubId <= 0) {
            return false
        }

        if (repository.findByPubId(pubId).isNotEmpty()) {
            return false
        }

        return pubService.deletePub(pubId)
    }

}
