package com.pubtracker.ui

import com.pubtracker.model.Visit
import com.pubtracker.service.PubService
import com.pubtracker.service.UserService
import com.pubtracker.service.VisitService
import java.time.LocalDate
import java.time.format.DateTimeParseException

internal class VisitMenu(
    private val console: Console,
    private val visitService: VisitService,
    private val userService: UserService,
    private val pubService: PubService
) {
    fun show() {
        val menu = """
            --- Manage Visits ---
            1. Add visit
            2. List all visits
            3. Find visit by ID
            4. Delete visit
            5. List visits by user ID
            6. List visits by pub ID
            7. Update visit
            0. Back to main menu
        """.trimIndent()

        while (!console.inputClosed) {
            when (console.choose(menu)) {
                "1" -> createVisit()
                "2" -> showVisits(visitService.getAllVisits(), "All Visits")
                "3" -> viewVisit()
                "4" -> deleteVisit()
                "5" -> listByUser()
                "6" -> listByPub()
                "7" -> updateVisit()
                "0", null -> return
                else -> console.printLine("Invalid menu option.")
            }
        }
    }

    private fun createVisit() {
        val id = console.readId("Visit") ?: return
        val visit = readVisit(id) ?: return
        console.printChange(visitService.createVisitResult(visit), "Visit", id, "created")
    }

    private fun updateVisit() {
        val id = console.readId("Visit") ?: return
        if (visitService.getVisitById(id) == null) {
            console.printLine("Visit not found.")
            return
        }

        val visit = readVisit(id) ?: return
        console.printChange(visitService.updateVisitResult(visit), "Visit", id, "updated")
    }

    private fun readVisit(id: Int): Visit? {
        val userId = console.readId("User") ?: return null
        val pubId = console.readId("Pub") ?: return null
        val dateText = console.prompt("Date (YYYY-MM-DD): ") ?: return null
        val date = try {
            LocalDate.parse(dateText.trim())
        } catch (_: DateTimeParseException) {
            console.printLine("Enter a valid calendar date in YYYY-MM-DD format.")
            return null
        }

        val ratingText = console.prompt("Rating (1–5): ") ?: return null
        val rating = ratingText.trim().toIntOrNull()
        if (rating == null) {
            console.printLine("Rating must be a whole number from 1 to 5.")
            return null
        }

        return Visit(id, userId, pubId, date, rating)
    }

    private fun showVisits(visits: List<Visit>, heading: String) {
        console.printLine("\n--- $heading ---")
        if (visits.isEmpty()) {
            console.printLine("No visits found.")
            return
        }

        visits.sortedBy { it.id }.forEach { visit ->
            console.printLine("${visit.id}. User ID: ${visit.userId}, Pub ID: ${visit.pubId}")
        }
    }

    private fun viewVisit() {
        val id = console.readId("Visit") ?: return
        val visit = visitService.getVisitById(id)
        if (visit == null) {
            console.printLine("Visit not found.")
            return
        }

        console.printLine("\n--- Visit Details ---")
        console.printLine("ID: ${visit.id}")
        console.printLine("User ID: ${visit.userId}")
        console.printLine("Pub ID: ${visit.pubId}")
        console.printLine("Date: ${visit.date ?: "unknown"}")
        console.printLine("Rating: ${visit.rating ?: "unrated"}")
    }

    private fun deleteVisit() {
        val id = console.readId("Visit") ?: return
        val message = if (visitService.deleteVisit(id)) "Visit deleted successfully." else "Visit not found."
        console.printLine(message)
    }

    private fun listByUser() {
        val userId = console.readId("User") ?: return
        if (userService.getUserById(userId) == null) {
            console.printLine("User not found.")
            return
        }
        showVisits(visitService.getVisitsByUserId(userId), "Visits for user $userId")
    }

    private fun listByPub() {
        val pubId = console.readId("Pub") ?: return
        if (pubService.getPubById(pubId) == null) {
            console.printLine("Pub not found.")
            return
        }
        showVisits(visitService.getVisitsByPubId(pubId), "Visits for pub $pubId")
    }
}
