package com.pubtracker.ui

import createConsoleUI
import java.io.PrintWriter
import java.io.StringWriter
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ConsoleUITest {
    @Test
    fun pubAndUserMenusSupportCrudAndReturnToMainMenu() {
        val output = runConsole(
            "1",
            "1\n10\n  The Reg  \n  Waterford  ",
            "2",
            "3\n10",
            "4\n10\nTully's\nDublin",
            "3\n10",
            "5\n10",
            "2",
            "0",
            "2",
            "1\n20\n  Alice  ",
            "2",
            "3\n20",
            "4\n20\nAlice Smith",
            "3\n20",
            "5\n20",
            "2",
            "0",
            "0",
        )

        assertInOrder(
            output,
            "Pub created successfully.",
            "10. The Reg - Waterford",
            "Name: The Reg\nLocation: Waterford",
            "Pub updated successfully.",
            "Name: Tully's\nLocation: Dublin",
            "Pub deleted successfully.",
            "No pubs found.",
            "User created successfully.",
            "20. Alice",
            "Name: Alice\n",
            "User updated successfully.",
            "Name: Alice Smith",
            "User deleted successfully.",
            "No users found.",
            "Goodbye!",
        )
    }

    @Test
    fun pubMenuSearchesByNameAndLocation() {
        val output = runConsole(
            "1",
            "1\n30\nGeoff's\nWaterford",
            "1\n10\nThe Reg\nWaterford",
            "1\n20\nThe Long Hall\nDublin",
            "6\n  e rEG ",
            "7\nWATER",
            "6\n  ",
            "7\nGalway",
            "0",
            "0",
        )

        assertContains(output, "--- Matching Pubs ---\n10. The Reg - Waterford\n\n--- Manage Pubs ---")
        assertContains(output, "--- Matching Pubs ---\n10. The Reg - Waterford\n30. Geoff's - Waterford\n\n--- Manage Pubs ---")
        assertInOrder(output, "Name search: Enter a search term.", "Location search: No pubs found.", "Goodbye!")
    }

    @Test
    fun visitMenuListsFindsAndFiltersVisits() {
        val output = runConsole(
            "1", "1\n10\nThe Reg\nWaterford", "1\n11\nTully's\nDublin", "0",
            "2", "1\n20\nAlice", "1\n21\nBob", "0",
            "3",
            "2",
            addVisit(3, 20, 11),
            addVisit(1, 20, 10),
            addVisit(2, 21, 10),
            "2",
            "3\n2",
            "5\n20",
            "6\n10",
            "4\n2",
            "3\n2",
            "0",
            "0",
        )

        val first = "1. User ID: 20, Pub ID: 10"
        val second = "2. User ID: 21, Pub ID: 10"
        val third = "3. User ID: 20, Pub ID: 11"
        assertInOrder(output, "No visits found.", "Visit created successfully.", "--- All Visits ---\n$first\n$second\n$third")
        assertContains(output, "--- Visit Details ---\nID: 2\nUser ID: 21\nPub ID: 10")
        assertContains(output, "--- Visits for user 20 ---\n$first\n$third\n\n--- Manage Visits ---")
        assertContains(output, "--- Visits for pub 10 ---\n$first\n$second\n\n--- Manage Visits ---")
        assertInOrder(output, "Visit deleted successfully.", "Visit not found.", "Goodbye!")
    }

    @Test
    fun visitBlocksRelatedDeletionsUntilRemoved() {
        val output = runConsole(
            "1", "1\n10\nThe Reg\nWaterford", "0",
            "2", "1\n20\nAlice", "0",
            "3", addVisit(1, 20, 10), "0",
            "1", "5\n10", "3\n10", "0",
            "2", "5\n20", "3\n20", "0",
            "3", "3\n1", "4\n1", "0",
            "1", "5\n10", "0",
            "2", "5\n20", "0",
            "0",
        )

        assertInOrder(
            output,
            "Pub has associated visits. Delete those visits first.",
            "Name: The Reg",
            "User has associated visits. Delete those visits first.",
            "Name: Alice",
            "--- Visit Details ---\nID: 1\nUser ID: 20\nPub ID: 10",
            "Visit deleted successfully.",
            "Pub deleted successfully.",
            "User deleted successfully.",
        )
    }

    @Test
    fun malformedInputAndRejectedChangesDisplaySpecificMessages() {
        val output = runConsole(
            "oops",
            "1",
            "invalid",
            "3\nabc",
            "3\n-1",
            "3\n2147483648",
            "1\n10\n \nWaterford",
            "1\n10\nThe Reg\n ",
            "1\n10\nThe Reg\nWaterford",
            "1\n10\nOther Pub\nWaterford",
            "4\n99",
            "0",
            "2",
            "1\n20\n ",
            "1\n20\nAlice",
            "1\n20\nBob",
            "4\n20\n ",
            "0",
            "3",
            addVisit(1, 99, 10),
            addVisit(1, 20, 99),
            "5\n99",
            "6\n99",
            "5\n20",
            "6\n10",
            addVisit(1, 20, 10),
            addVisit(1, 20, 10),
            "0",
            "0",
        )

        assertInOrder(
            output,
            "Invalid menu option.",
            "Invalid menu option.",
            "Invalid ID. Enter a positive whole number.",
            "Invalid ID. Enter a positive whole number.",
            "Invalid ID. Enter a positive whole number.",
            "Pub name cannot be blank.",
            "Pub location cannot be blank.",
            "Pub ID 10 already exists.",
            "Pub not found.",
            "User name cannot be blank.",
            "User ID 20 already exists.",
            "User name cannot be blank.",
            "User not found. Enter the ID of an existing user.",
            "Pub not found. Enter the ID of an existing pub.",
            "User ID: User not found.",
            "Pub ID: Pub not found.",
            "--- Visits for user 20 ---\nNo visits found.",
            "--- Visits for pub 10 ---\nNo visits found.",
            "Visit created successfully.",
            "Visit ID 1 already exists.",
            "Goodbye!",
        )
    }

    @Test
    fun reportsRankVisitsAndReuseTheUserFilter() {
        val output = runConsole(
            "1", "1\n30\nTully's\nDublin", "1\n10\nThe Reg\nWaterford", "1\n20\nGeoff's\nWaterford", "0",
            "2", "1\n3\nRory", "1\n2\nBob", "1\n1\nAlice", "0",
            "3",
            addVisit(1, 2, 20),
            addVisit(2, 2, 20),
            addVisit(3, 1, 30),
            addVisit(4, 1, 30),
            addVisit(5, 3, 10),
            "0",
            "4", "1", "2", "3\n1", "4\n1", "0", "0",
        )

        assertInOrder(
            output,
            "--- Most Visited Pubs ---\n20. Geoff's - Visits: 2\n30. Tully's - Visits: 2\n10. The Reg - Visits: 1",
            "--- Most Active Users ---\n1. Alice - Visits: 2\n2. Bob - Visits: 2\n3. Rory - Visits: 1",
            "--- Visits for user 1 ---\n3. User ID: 1, Pub ID: 30\n4. User ID: 1, Pub ID: 30",
            "--- Pubs user 1 has not visited ---\n10. The Reg - Waterford\n20. Geoff's - Waterford\n\n--- Reports ---",
            "Goodbye!",
        )
    }

    @Test
    fun reportsHandleNoVisitsUnknownUsersAndNoUnvisitedPubs() {
        val output = runConsole(
            "1", "1\n10\nThe Reg\nWaterford", "0",
            "2", "1\n1\nAlice", "0",
            "4", "1", "2", "3\n99", "4\n99", "3\n1", "4\n1", "0",
            "3", addVisit(1, 1, 10), "0",
            "4", "4\n1", "0", "0",
        )

        assertInOrder(
            output,
            "--- Most Visited Pubs ---\nNo visits found.",
            "--- Most Active Users ---\nNo visits found.",
            "User not found.",
            "User not found.",
            "--- Visits for user 1 ---\nNo visits found.",
            "--- Pubs user 1 has not visited ---\n10. The Reg - Waterford",
            "--- Pubs user 1 has not visited ---\nNo unvisited pubs found.",
            "Goodbye!",
        )
    }

    @Test
    fun minimumRatingReportValidatesInputAndListsMatchingVisits() {
        val output = runConsole(
            "4", "5\n1", "0",
            "1", "1\n10\nThe Reg\nWaterford", "0",
            "2", "1\n1\nAlice", "0",
            "3", "1\n1\n1\n10\n2026-12-01\n5", addVisit(2, 1, 10), "1\n3\n1\n10\n2026-12-02\n6", "0",
            "4", "5\nabc", "5\n0", "5\n6", "5\n4", "5\n5", "0", "0",
        )

        assertInOrder(
            output,
            "--- Visits rated 1 or higher ---\nNo visits found.",
            "Rating must be a whole number from 1 to 5.",
            "Rating must be a whole number from 1 to 5.",
            "Rating must be a whole number from 1 to 5.",
            "Rating must be a whole number from 1 to 5.",
            "--- Visits rated 4 or higher ---\n1. User ID: 1, Pub ID: 10, Rating: 5\n2. User ID: 1, Pub ID: 10, Rating: 4",
            "--- Visits rated 5 or higher ---\n1. User ID: 1, Pub ID: 10, Rating: 5\n\n--- Reports ---",
            "Goodbye!",
        )
    }

    @Test
    fun endOfInputExitsEvenDuringAnOperation() {
        for (output in listOf(runConsole(), runConsole("2"), runConsole("1", "1\n10\nThe Reg"))) {
            assertEquals(1, output.split("Input closed.").size - 1)
            assertFalse(output.contains("created successfully."))
            assertTrue(output.trimEnd().endsWith("Input closed."))
        }
    }

    @Test
    fun visitMenuEditsDetailsAndKeepsTheLastValidVisit() {
        val output = runConsole(
            "1", "1\n10\nThe Reg\nWaterford", "1\n11\nThe Long Hall\nDublin", "0",
            "2", "1\n20\nAlice", "0",
            "3",
            "1\n1\n20\n10\n2026-02-29",
            "1\n1\n20\n10\n2026-12-01\nabc",
            "1\n1\n20\n10\n2026-12-01\n0",
            "1\n1\n20\n10\n2026-12-01\n1",
            "3\n1",
            "7\n1\n20\n11\n2026-12-03\n5",
            "7\n1\n20\n10\n2026-12-04\n6",
            "3\n1",
            "7\n404",
            "0",
            "0",
        )

        assertInOrder(
            output,
            "Enter a valid calendar date in YYYY-MM-DD format.",
            "Rating must be a whole number from 1 to 5.",
            "Rating must be a whole number from 1 to 5.",
            "Visit created successfully.",
            "ID: 1\nUser ID: 20\nPub ID: 10\nDate: 2026-12-01\nRating: 1",
            "Visit updated successfully.",
            "Rating must be a whole number from 1 to 5.",
            "ID: 1\nUser ID: 20\nPub ID: 11\nDate: 2026-12-03\nRating: 5",
            "Visit not found.",
        )
    }

    private fun addVisit(id: Int, userId: Int, pubId: Int): String = "1\n$id\n$userId\n$pubId\n2026-12-01\n4"

    private fun runConsole(vararg commands: String): String {
        val input = commands.joinToString("\n").reader().buffered()
        val output = StringWriter()
        createConsoleUI(Console(input::readLine, PrintWriter(output))).start()
        return output.toString().replace("\r\n", "\n")
    }

    private fun assertInOrder(output: String, vararg messages: String) {
        var offset = 0
        for (message in messages) {
            val index = output.indexOf(message, offset)
            assertTrue(index >= 0, "Expected '$message' after position $offset in:\n$output")
            offset = index + message.length
        }
    }
}
