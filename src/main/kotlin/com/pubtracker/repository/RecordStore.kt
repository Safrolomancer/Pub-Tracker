package com.pubtracker.repository

interface RecordStore<T> {
    fun add(record: T): Boolean
    fun findById(id: Int): T?
    fun findAll(): List<T>
    fun update(record: T): Boolean
    fun delete(id: Int): Boolean
}

internal class InMemoryRecordStore<T : Any>(private val idOf: (T) -> Int) : RecordStore<T> {
    private val records = mutableMapOf<Int, T>()

    override fun add(record: T): Boolean = records.putIfAbsent(idOf(record), record) == null

    override fun findById(id: Int): T? = records[id]

    override fun findAll(): List<T> = records.values.toList()

    override fun update(record: T): Boolean = records.replace(idOf(record), record) != null

    override fun delete(id: Int): Boolean = records.remove(id) != null
}
