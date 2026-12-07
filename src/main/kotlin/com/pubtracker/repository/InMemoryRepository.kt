package com.pubtracker.repository

open class InMemoryRepository<T>(private val idOf: (T) -> Int) {

    private val items = mutableMapOf<Int, T>()

    fun add(item: T): Boolean {
        if (items.containsKey(idOf(item))) {
            return false
        }

        items[idOf(item)] = item
        return true
    }

    fun findById(id: Int): T? {
        return items[id]
    }

    fun findAll(): List<T> {
        return items.values.toList()
    }

    fun update(item: T): Boolean {
        if (!items.containsKey(idOf(item))) {
            return false
        }

        items[idOf(item)] = item
        return true
    }

    fun delete(id: Int): Boolean {
        return items.remove(id) != null
    }
}
