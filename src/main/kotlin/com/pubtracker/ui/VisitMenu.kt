package com.pubtracker.ui

import com.pubtracker.model.Visit
import com.pubtracker.service.PubService
import com.pubtracker.service.UserService
import com.pubtracker.service.VisitService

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
                "0", null -> return
                else -> console.printLine("Invalid menu option.")
            }
        }
    }

    private fun createVisit() {
        val id = console.readId("Visit") ?: return
        val userId = console.readId("User") ?: return
        val pubId = console.readId("Pub") ?: return
        val result = visitService.createVisitResult(id, userId, pubId)
        console.printChange(result, "Visit", id, "created")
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
