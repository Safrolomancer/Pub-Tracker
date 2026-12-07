package com.pubtracker.service

import com.pubtracker.model.Pub
import com.pubtracker.repository.PubRepository
import com.pubtracker.repository.VisitRepository

/**
 * Validates and manages pubs.
 *
 * Uses [VisitRepository] only to stop a pub with visits from being deleted.
 */
class PubService(
    private val repository: PubRepository,
    private val visitRepository: VisitRepository,
) {

    /** Adds a pub with a trimmed name and location. Returns [ChangeResult.SUCCESS] or the reason it was rejected. */
    fun createPub(id: Int, name: String, location: String): ChangeResult {
        validateDetails(id, name, location)?.let { return it }

        val pub = Pub(id, name.trim(), location.trim())
        return if (repository.add(pub)) ChangeResult.SUCCESS else ChangeResult.DUPLICATE_ID
    }

    /** Returns the pub with this [id], or `null` if the id is invalid or not found. */
    fun getPubById(id: Int): Pub? {
        if (id <= 0) {
            return null
        }

        return repository.findById(id)
    }

    fun getAllPubs(): List<Pub> {
        return repository.findAll()
    }

    /** Returns pubs whose name contains [query], ignoring case; a blank query returns no pubs. */
    fun searchByName(query: String): List<Pub> = searchPubs(query, Pub::name)

    /** Returns pubs whose location contains [query], ignoring case; a blank query returns no pubs. */
    fun searchByLocation(query: String): List<Pub> = searchPubs(query, Pub::location)

    private fun searchPubs(query: String, field: (Pub) -> String): List<Pub> {
        val term = query.trim()
        if (term.isEmpty()) return emptyList()
        return getAllPubs().filter { pub -> field(pub).contains(term, ignoreCase = true) }
    }

    /** Replaces the name and location of an existing pub. */
    fun updatePub(id: Int, name: String, location: String): ChangeResult {
        validateDetails(id, name, location)?.let { return it }

        val pub = Pub(id, name.trim(), location.trim())
        return if (repository.update(pub)) ChangeResult.SUCCESS else ChangeResult.NOT_FOUND
    }

    private fun validateDetails(id: Int, name: String, location: String): ChangeResult? {
        return when {
            id <= 0 -> ChangeResult.INVALID_ID
            name.isBlank() -> ChangeResult.BLANK_NAME
            location.isBlank() -> ChangeResult.BLANK_LOCATION
            else -> null
        }
    }

    /** Deletes a pub, unless it still has visits ([ChangeResult.HAS_VISITS]). */
    fun deletePub(id: Int): ChangeResult {
        if (id <= 0) return ChangeResult.INVALID_ID
        if (visitRepository.findByPubId(id).isNotEmpty()) {
            return ChangeResult.HAS_VISITS
        }

        return if (repository.delete(id)) ChangeResult.SUCCESS else ChangeResult.NOT_FOUND
    }
}
