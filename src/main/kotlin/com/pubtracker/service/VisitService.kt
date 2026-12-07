package com.pubtracker.service

import com.pubtracker.model.Pub
import com.pubtracker.model.User
import com.pubtracker.model.Visit
import com.pubtracker.repository.VisitRepository

/**
 * Records visits and builds the reports.
 *
 * A visit is only saved when its user and pub exist and its rating, if given, is from 1 to 5.
 */
class VisitService(
    private val repository: VisitRepository,
    private val userService: UserService,
    private val pubService: PubService,
) {

    /** Validates and saves a new [visit]. */
    fun createVisit(visit: Visit): ChangeResult {
        validateVisit(visit)?.let { return it }
        return if (repository.add(visit)) ChangeResult.SUCCESS else ChangeResult.DUPLICATE_ID
    }

    /** Validates [visit] and replaces the stored visit with the same id. */
    fun updateVisit(visit: Visit): ChangeResult {
        validateVisit(visit)?.let { return it }
        return if (repository.update(visit)) ChangeResult.SUCCESS else ChangeResult.NOT_FOUND
    }

    private fun validateVisit(visit: Visit): ChangeResult? {
        return when {
            visit.id <= 0 || visit.userId <= 0 || visit.pubId <= 0 -> ChangeResult.INVALID_ID
            visit.rating != null && visit.rating !in RATINGS -> ChangeResult.INVALID_RATING
            userService.getUserById(visit.userId) == null -> ChangeResult.USER_NOT_FOUND
            pubService.getPubById(visit.pubId) == null -> ChangeResult.PUB_NOT_FOUND
            else -> null
        }
    }

    /** Returns the visit with this [id], or `null` if the id is invalid or not found. */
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

    /** Pubs with their visit counts, most visited first (ties by pub id). */
    fun getMostVisitedPubs(): List<Pair<Pub, Int>> {
        return rankedVisitCounts(Visit::pubId).mapNotNull { (id, count) ->
            pubService.getPubById(id)?.let { pub -> pub to count }
        }
    }

    /** Users with their visit counts, most active first (ties by user id). */
    fun getMostActiveUsers(): List<Pair<User, Int>> {
        return rankedVisitCounts(Visit::userId).mapNotNull { (id, count) ->
            userService.getUserById(id)?.let { user -> user to count }
        }
    }

    /**
     * Rated visits with a rating of at least [minRating], highest rating first (ties by visit id).
     * Unrated visits are left out. [minRating] must be in [RATINGS].
     */
    fun getVisitsWithMinRating(minRating: Int): List<Visit> {
        require(minRating in RATINGS) { "Minimum rating must be in $RATINGS" }
        return getAllVisits()
            .filter { visit -> visit.rating != null && visit.rating >= minRating }
            .sortedWith(compareByDescending<Visit> { it.rating }.thenBy { it.id })
    }

    /** Pubs the user has never visited, sorted by id. Callers check that the user exists first. */
    fun getUnvisitedPubs(userId: Int): List<Pub> {
        val visitedPubIds = getVisitsByUserId(userId).map(Visit::pubId).toSet()
        return pubService.getAllPubs().filterNot { pub -> pub.id in visitedPubIds }.sortedBy(Pub::id)
    }

    private fun rankedVisitCounts(byId: (Visit) -> Int): List<Map.Entry<Int, Int>> {
        return getAllVisits().groupingBy(byId).eachCount().entries
            .sortedWith(compareByDescending<Map.Entry<Int, Int>> { it.value }.thenBy { it.key })
    }

    /** Deletes a visit; returns `false` if the id is invalid or not found. */
    fun deleteVisit(id: Int): Boolean {
        if (id <= 0) {
            return false
        }

        return repository.delete(id)
    }

    companion object {
        /** The ratings a visit can have. */
        val RATINGS = 1..5
    }
}
