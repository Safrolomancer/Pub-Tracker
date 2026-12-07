package com.pubtracker.repository

import com.pubtracker.model.User

class UserRepository : InMemoryRepository<User>(User::id)
