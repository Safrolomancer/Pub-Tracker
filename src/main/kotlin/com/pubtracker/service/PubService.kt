package com.pubtracker.service

import com.pubtracker.model.Pub
import com.pubtracker.repository.PubRepository
import com.pubtracker.repository.VisitRepository


class PubService(
    private val repository: PubRepository,
    private val visitRepository: VisitRepository
) {


    fun createPub(
        id: Int,
        name: String,
        location: String
    ): Boolean = createPubResult(id, name, location) == ChangeResult.SUCCESS

    internal fun createPubResult(id: Int, name: String, location: String): ChangeResult {
        if (id <= 0) return ChangeResult.INVALID_ID
        if (name.isBlank()) return ChangeResult.BLANK_NAME
        if (location.isBlank()) return ChangeResult.BLANK_LOCATION

        val pub = Pub(id, name.trim(), location.trim())
        return if (repository.add(pub)) ChangeResult.SUCCESS else ChangeResult.DUPLICATE_ID
    }

    fun getPubById(id: Int): Pub? {
        if (id <= 0) {
            return null
        }

        return repository.findById(id)
    }

    fun getAllPubs(): List<Pub> {
        return repository.findAll()
    }

    fun searchByName(query: String): List<Pub> = searchPubs(query, Pub::name)

    fun searchByLocation(query: String): List<Pub> = searchPubs(query, Pub::location)

    private fun searchPubs(query: String, field: (Pub) -> String): List<Pub> {
        val term = query.trim()
        if (term.isEmpty()) return emptyList()
        return getAllPubs().filter { pub -> field(pub).contains(term, ignoreCase = true) }
    }

    fun updatePub(
        id: Int,
        name: String,
        location: String
    ): Boolean = updatePubResult(id, name, location) == ChangeResult.SUCCESS

    internal fun updatePubResult(id: Int, name: String, location: String): ChangeResult {
        if (id <= 0) return ChangeResult.INVALID_ID
        if (name.isBlank()) return ChangeResult.BLANK_NAME
        if (location.isBlank()) return ChangeResult.BLANK_LOCATION

        val pub = Pub(id, name.trim(), location.trim())
        return if (repository.update(pub)) ChangeResult.SUCCESS else ChangeResult.NOT_FOUND
    }


    fun deletePub(id: Int): Boolean = deletePubResult(id) == ChangeResult.SUCCESS

    internal fun deletePubResult(id: Int): ChangeResult {
        if (id <= 0) return ChangeResult.INVALID_ID
        if (visitRepository.findByPubId(id).isNotEmpty()) {
            return ChangeResult.HAS_VISITS
        }

        return if (repository.delete(id)) ChangeResult.SUCCESS else ChangeResult.NOT_FOUND
    }

}
