package com.pubtracker.repository

import com.pubtracker.model.Visit

class VisitRepository : InMemoryRepository<Visit>(Visit::id) {

    fun findByUserId(userId: Int): List<Visit> {
        return findAll().filter { visit -> visit.userId == userId }
    }

    fun findByPubId(pubId: Int): List<Visit> {
        return findAll().filter { visit -> visit.pubId == pubId }
    }
}
