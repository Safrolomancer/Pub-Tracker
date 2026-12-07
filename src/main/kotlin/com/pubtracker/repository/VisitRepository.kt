package com.pubtracker.repository

import com.pubtracker.model.Visit

class VisitRepository internal constructor(store: RecordStore<Visit>) : RecordStore<Visit> by store {
    constructor() : this(InMemoryRecordStore(Visit::id))

    fun findByUserId(userId: Int): List<Visit> {
        return findAll().filter { visit ->
            visit.userId == userId
        }
    }

    fun findByPubId(pubId: Int): List<Visit> {
        return findAll().filter { visit ->
            visit.pubId == pubId
        }
    }
}
