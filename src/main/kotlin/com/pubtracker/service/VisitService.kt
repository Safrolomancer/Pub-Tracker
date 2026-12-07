package com.pubtracker.service

import com.pubtracker.model.Pub
import com.pubtracker.model.User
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

    fun getMostVisitedPubs(): List<Pair<Pub, Int>> {
        return rankedVisitCounts(Visit::pubId).mapNotNull { (id, count) ->
            pubService.getPubById(id)?.let { pub -> pub to count }
        }
    }

    fun getMostActiveUsers(): List<Pair<User, Int>> {
        return rankedVisitCounts(Visit::userId).mapNotNull { (id, count) ->
            userService.getUserById(id)?.let { user -> user to count }
        }
    }

    fun getUnvisitedPubs(userId: Int): List<Pub>? {
        if (userService.getUserById(userId) == null) return null

        val visitedPubIds = getVisitsByUserId(userId).map(Visit::pubId).toSet()
        return pubService.getAllPubs().filterNot { pub -> pub.id in visitedPubIds }.sortedBy(Pub::id)
    }

    private fun rankedVisitCounts(byId: (Visit) -> Int): List<Map.Entry<Int, Int>> {
        return getAllVisits().groupingBy(byId).eachCount().entries
            .sortedWith(compareByDescending<Map.Entry<Int, Int>> { it.value }.thenBy { it.key })
    }

    fun deleteVisit(id: Int): Boolean {
        if (id <= 0) {
            return false
        }

        return repository.delete(id)
    }

    fun deleteUser(userId: Int): Boolean =
        repository.findByUserId(userId).isEmpty() && userService.deleteUser(userId)

    fun deletePub(pubId: Int): Boolean =
        repository.findByPubId(pubId).isEmpty() && pubService.deletePub(pubId)
}
