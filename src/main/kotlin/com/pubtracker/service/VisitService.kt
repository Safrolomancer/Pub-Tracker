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
    ): Boolean = createVisitResult(id, userId, pubId) == ChangeResult.SUCCESS

    internal fun createVisitResult(id: Int, userId: Int, pubId: Int): ChangeResult {
        if (id <= 0 || userId <= 0 || pubId <= 0) {
            return ChangeResult.INVALID_ID
        }

        if (userService.getUserById(userId) == null) {
            return ChangeResult.USER_NOT_FOUND
        }

        if (pubService.getPubById(pubId) == null) {
            return ChangeResult.PUB_NOT_FOUND
        }

        val visit = Visit(id, userId, pubId)

        return if (repository.add(visit)) ChangeResult.SUCCESS else ChangeResult.DUPLICATE_ID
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
