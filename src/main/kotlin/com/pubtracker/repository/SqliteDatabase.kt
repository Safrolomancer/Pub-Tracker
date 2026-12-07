package com.pubtracker.repository

import com.pubtracker.model.Pub
import com.pubtracker.model.User
import com.pubtracker.model.Visit
import org.sqlite.SQLiteConfig
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager
import java.sql.ResultSet
import java.sql.SQLException
import java.sql.Statement
import java.time.LocalDate
import java.time.format.DateTimeParseException

internal class SqliteDatabase private constructor(private val connection: Connection) : AutoCloseable {
    fun pubs(accountId: Long): PubRepository {
        val store = SqliteRecordStore(
            connection, accountId, "pubs", listOf("name", "location"), Pub::id,
            read = { row -> Pub(row.getInt("id"), row.getString("name"), row.getString("location")) }
        ) { statement, pub ->
            statement.setString(1, pub.name)
            statement.setString(2, pub.location)
        }
        return PubRepository(store)
    }

    fun users(accountId: Long): UserRepository {
        val store = SqliteRecordStore(
            connection, accountId, "users", listOf("name"), User::id,
            read = { row -> User(row.getInt("id"), row.getString("name")) }
        ) { statement, user ->
            statement.setString(1, user.name)
        }
        return UserRepository(store)
    }

    fun visits(accountId: Long): VisitRepository {
        val store = SqliteRecordStore(
            connection, accountId, "visits", listOf("user_id", "pub_id", "visited_on", "rating"), Visit::id,
            read = ::readVisit
        ) { statement, visit ->
            statement.setInt(1, visit.userId)
            statement.setInt(2, visit.pubId)
            statement.setString(3, visit.date?.toString())
            statement.setObject(4, visit.rating)
        }
        return VisitRepository(store)
    }

    private fun readVisit(row: ResultSet): Visit {
        val date = try {
            row.getString("visited_on")?.let(LocalDate::parse)
        } catch (failure: DateTimeParseException) {
            throw SQLException("The visit has an invalid stored date.", failure)
        }
        val rating = row.getInt("rating").let { if (row.wasNull()) null else it }
        return Visit(row.getInt("id"), row.getInt("user_id"), row.getInt("pub_id"), date, rating)
    }

    override fun close() {
        connection.close()
    }

    companion object {
        fun open(path: Path): SqliteDatabase {
            val absolutePath = path.toAbsolutePath()
            try {
                absolutePath.parent?.let { Files.createDirectories(it) }
            } catch (failure: IOException) {
                throw SQLException("The database directory could not be opened.", failure)
            }

            val settings = SQLiteConfig().apply {
                enforceForeignKeys(true)
                setBusyTimeout(5000)
                setSynchronous(SQLiteConfig.SynchronousMode.FULL)
                setTransactionMode(SQLiteConfig.TransactionMode.IMMEDIATE)
            }
            val connection = DriverManager.getConnection("jdbc:sqlite:${absolutePath.toUri()}", settings.toProperties())
            try {
                initialize(connection)
                return SqliteDatabase(connection)
            } catch (failure: SQLException) {
                try {
                    connection.close()
                } catch (closeFailure: SQLException) {
                    failure.addSuppressed(closeFailure)
                }
                throw failure
            }
        }

        private fun initialize(connection: Connection) {
            connection.autoCommit = false
            try {
                connection.createStatement().use { statement ->
                    val version = statement.executeQuery("PRAGMA user_version").use { row ->
                        row.next()
                        row.getInt(1)
                    }
                    when (version) {
                        0 -> {
                            createRecordTables(statement)
                            statement.execute("PRAGMA user_version = 1")
                        }
                        1 -> Unit
                        else -> throw SQLException("Unsupported database version $version.")
                    }
                }
                connection.commit()
            } catch (failure: SQLException) {
                try {
                    connection.rollback()
                } catch (rollbackFailure: SQLException) {
                    failure.addSuppressed(rollbackFailure)
                }
                throw failure
            }
            connection.autoCommit = true
        }

        private fun createRecordTables(statement: Statement) {
            statement.execute("""
                CREATE TABLE pubs (
                    account_id INTEGER NOT NULL,
                    id INTEGER NOT NULL CHECK (id > 0),
                    name TEXT NOT NULL,
                    location TEXT NOT NULL,
                    PRIMARY KEY (account_id, id)
                )
            """.trimIndent())
            statement.execute("""
                CREATE TABLE users (
                    account_id INTEGER NOT NULL,
                    id INTEGER NOT NULL CHECK (id > 0),
                    name TEXT NOT NULL,
                    PRIMARY KEY (account_id, id)
                )
            """.trimIndent())
            statement.execute("""
                CREATE TABLE visits (
                    account_id INTEGER NOT NULL,
                    id INTEGER NOT NULL CHECK (id > 0),
                    user_id INTEGER NOT NULL,
                    pub_id INTEGER NOT NULL,
                    visited_on TEXT,
                    rating INTEGER CHECK (rating BETWEEN 1 AND 5),
                    PRIMARY KEY (account_id, id),
                    FOREIGN KEY (account_id, user_id) REFERENCES users (account_id, id) ON DELETE RESTRICT,
                    FOREIGN KEY (account_id, pub_id) REFERENCES pubs (account_id, id) ON DELETE RESTRICT
                )
            """.trimIndent())
        }
    }
}
