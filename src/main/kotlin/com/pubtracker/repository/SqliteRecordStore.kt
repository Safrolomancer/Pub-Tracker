package com.pubtracker.repository

import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet

internal class SqliteRecordStore<T>(
    private val connection: Connection,
    private val accountId: Long,
    table: String,
    columns: List<String>,
    private val idOf: (T) -> Int,
    private val read: (ResultSet) -> T,
    private val bindRecord: (PreparedStatement, T) -> Unit
) : RecordStore<T> {
    private val keyStart = columns.size + 1
    private val keyCondition = "account_id = ? AND id = ?"
    private val insertColumns = (columns + listOf("account_id", "id")).joinToString()
    private val insertValues = List(columns.size + 2) { "?" }.joinToString()
    private val assignments = columns.joinToString { "$it = ?" }
    private val addSql = "INSERT INTO $table ($insertColumns) VALUES ($insertValues) ON CONFLICT(account_id, id) DO NOTHING"
    private val updateSql = "UPDATE $table SET $assignments WHERE $keyCondition"
    private val deleteSql = "DELETE FROM $table WHERE $keyCondition"
    private val getSql = "SELECT * FROM $table WHERE $keyCondition"
    private val listSql = "SELECT * FROM $table WHERE account_id = ? ORDER BY rowid"

    override fun add(record: T): Boolean = write(addSql, record)

    override fun update(record: T): Boolean = write(updateSql, record)

    override fun findById(id: Int): T? = connection.prepareStatement(getSql).use { statement ->
        statement.bindKey(id)
        statement.executeQuery().use { rows ->
            if (rows.next()) read(rows) else null
        }
    }

    override fun findAll(): List<T> = connection.prepareStatement(listSql).use { statement ->
        statement.setLong(1, accountId)
        statement.executeQuery().use { rows ->
            buildList {
                while (rows.next()) add(read(rows))
            }
        }
    }

    override fun delete(id: Int): Boolean = connection.prepareStatement(deleteSql).use { statement ->
        statement.bindKey(id)
        statement.executeUpdate() == 1
    }

    private fun write(sql: String, record: T): Boolean = connection.prepareStatement(sql).use { statement ->
        bindRecord(statement, record)
        statement.bindKey(idOf(record), keyStart)
        statement.executeUpdate() == 1
    }

    private fun PreparedStatement.bindKey(id: Int, start: Int = 1) {
        setLong(start, accountId)
        setInt(start + 1, id)
    }
}
