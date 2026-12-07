package com.pubtracker.repository

import com.pubtracker.model.Pub

class PubRepository internal constructor(store: RecordStore<Pub>) : RecordStore<Pub> by store {
    constructor() : this(InMemoryRecordStore(Pub::id))
}
