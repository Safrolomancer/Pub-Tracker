package com.pubtracker.repository

import com.pubtracker.model.Pub
import com.pubtracker.model.User
import com.pubtracker.model.Visit
import com.pubtracker.ui.Console
import org.junit.jupiter.api.io.TempDir
import runPubTracker
import java.io.PrintWriter
import java.io.StringWriter
import java.nio.file.Files
import java.nio.file.Path
import java.sql.SQLException
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SqlitePersistenceTest {
    @Test
    fun recordsAndChangesSurviveReopening(@TempDir directory: Path) {
        val file = directory.resolve("local data").resolve("pub tracker.db")
        val pub = Pub(10, "The Reg", "Waterford")
        val user = User(20, "Alice")
        val visit = Visit(1, 20, 10, LocalDate.of(2026, 12, 4), 5)
        val olderVisit = Visit(2, 20, 10)

        SqliteDatabase.open(file).use { db ->
            assertTrue(db.pubs(0).add(pub))
            assertTrue(db.users(0).add(user))
            assertTrue(db.visits(0).add(visit))
            assertTrue(db.visits(0).add(olderVisit))
        }

        val updatedPub = pub.copy(location = "Kilkenny")
        val updatedUser = user.copy(name = "Alice Smith")
        val updatedVisit = visit.copy(date = LocalDate.of(2026, 12, 5), rating = 4)
        SqliteDatabase.open(file).use { db ->
            assertEquals(listOf(pub), db.pubs(0).findAll())
            assertEquals(user, db.users(0).findById(user.id))
            assertEquals(listOf(visit, olderVisit), db.visits(0).findByUserId(user.id))
            assertFalse(db.pubs(0).add(pub.copy(name = "Duplicate")))
            assertFalse(db.visits(0).update(visit.copy(id = 99)))
            assertTrue(db.pubs(0).update(updatedPub))
            assertTrue(db.users(0).update(updatedUser))
            assertTrue(db.visits(0).update(updatedVisit))
            assertTrue(db.visits(0).delete(olderVisit.id))
        }

        SqliteDatabase.open(file).use { db ->
            assertEquals(updatedPub, db.pubs(0).findById(pub.id))
            assertEquals(updatedUser, db.users(0).findById(user.id))
            assertEquals(listOf(updatedVisit), db.visits(0).findByPubId(pub.id))
            assertTrue(db.visits(0).delete(visit.id))
            assertTrue(db.pubs(0).delete(pub.id))
            assertTrue(db.users(0).delete(user.id))
        }
        SqliteDatabase.open(file).use { db ->
            assertNull(db.visits(0).findById(visit.id))
            assertNull(db.pubs(0).findById(pub.id))
            assertNull(db.users(0).findById(user.id))
        }
    }

    @Test
    fun foreignKeysBlockOrphansAndCrossProfileVisits(@TempDir directory: Path) {
        SqliteDatabase.open(directory.resolve("tracker.db")).use { db ->
            val pub = Pub(1, "The Reg", "Waterford")
            val user = User(1, "Alice")
            val visit = Visit(1, 1, 1)

            assertTrue(db.pubs(0).add(pub))
            assertTrue(db.users(0).add(user))
            assertTrue(db.users(1).add(user))
            assertFailsWith<SQLException> { db.visits(1).add(visit) }
            assertTrue(db.visits(0).add(visit))
            assertFailsWith<SQLException> { db.pubs(0).delete(pub.id) }
            assertFailsWith<SQLException> { db.users(0).delete(user.id) }
            assertFailsWith<SQLException> { db.visits(0).update(visit.copy(userId = 99)) }
            assertEquals(visit, db.visits(0).findById(visit.id))
            assertTrue(db.visits(1).findAll().isEmpty())
        }
    }

    @Test
    fun normalConsoleCreatesAndReadsRecordsAcrossRuns(@TempDir directory: Path) {
        val file = directory.resolve("tracker.db")
        val firstRun = runConsole(
            file, "1", "1", "10", "The Reg", "Waterford", "0",
            "2", "1", "20", "Alice", "0",
            "3", "1", "1", "20", "10", "2026-12-04", "5", "0", "0"
        )
        val secondRun = runConsole(file, "3", "3", "1", "0", "1", "5", "10", "0", "0")

        assertContains(firstRun, "Visit created successfully.")
        assertContains(secondRun, "User ID: 20\nPub ID: 10\nDate: 2026-12-04\nRating: 5")
        assertContains(secondRun, "Pub has associated visits. Delete those visits first.")
    }

    @Test
    fun unreadableDatabaseIsReportedAndPreserved(@TempDir directory: Path) {
        val path = directory.resolve("tracker.db")
        val original = "This is an existing file, not a SQLite database."
        Files.writeString(path, original)

        val output = runConsole(path, "0")

        assertContains(output, "Could not use the Pub Tracker database")
        assertFalse(output.contains("Welcome to Pub Tracker!"))
        assertEquals(original, Files.readString(path))
    }

    private fun runConsole(path: Path, vararg commands: String): String {
        val input = commands.joinToString("\n").reader().buffered()
        val output = StringWriter()
        runPubTracker(path, Console(input::readLine, PrintWriter(output)))
        return output.toString().replace("\r\n", "\n")
    }
}
