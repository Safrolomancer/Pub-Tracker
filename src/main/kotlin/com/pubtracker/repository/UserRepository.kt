package com.pubtracker.repository

import com.pubtracker.model.User

class UserRepository internal constructor(store: RecordStore<User>) : RecordStore<User> by store {
    constructor() : this(InMemoryRecordStore(User::id))
}
