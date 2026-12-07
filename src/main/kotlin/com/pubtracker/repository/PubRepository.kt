package com.pubtracker.repository

import com.pubtracker.model.Pub

class PubRepository : InMemoryRepository<Pub>(Pub::id)
