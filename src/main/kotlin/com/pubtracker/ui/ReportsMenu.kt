package com.pubtracker.ui

import com.pubtracker.service.UserService
import com.pubtracker.service.VisitService

internal class ReportsMenu(
    private val console: Console,
    private val visitService: VisitService,
    private val userService: UserService,
    private val listVisitsByUser: () -> Unit,
) {
    fun show() {
        val menu = """
            --- Reports ---
            1. Most visited pubs
            2. Most active users
            3. Visits for a user
            4. Pubs a user has not visited
            5. Visits with minimum rating
            0. Back to main menu
        """.trimIndent()

        while (!console.inputClosed) {
            when (console.choose(menu)) {
                "1" -> showMostVisitedPubs()
                "2" -> showMostActiveUsers()
                "3" -> listVisitsByUser()
                "4" -> showUnvisitedPubs()
                "5" -> showVisitsWithMinRating()
                "0", null -> return
                else -> console.printLine("Invalid menu option.")
            }
        }
    }

    private fun showMostVisitedPubs() {
        val pubs = visitService.getMostVisitedPubs()
        console.printLine("\n--- Most Visited Pubs ---")
        if (pubs.isEmpty()) {
            console.printLine("No visits found.")
            return
        }
        pubs.forEach { (pub, count) ->
            console.printLine("${pub.id}. ${pub.name} - Visits: $count")
        }
    }

    private fun showMostActiveUsers() {
        val users = visitService.getMostActiveUsers()
        console.printLine("\n--- Most Active Users ---")
        if (users.isEmpty()) {
            console.printLine("No visits found.")
            return
        }
        users.forEach { (user, count) ->
            console.printLine("${user.id}. ${user.name} - Visits: $count")
        }
    }

    private fun showUnvisitedPubs() {
        val userId = console.readId("User") ?: return
        if (userService.getUserById(userId) == null) {
            console.printLine("User not found.")
            return
        }

        val pubs = visitService.getUnvisitedPubs(userId)
        console.printLine("\n--- Pubs user $userId has not visited ---")
        if (pubs.isEmpty()) {
            console.printLine("No unvisited pubs found.")
            return
        }
        pubs.forEach { pub ->
            console.printLine("${pub.id}. ${pub.name} - ${pub.location}")
        }
    }

    private fun showVisitsWithMinRating() {
        val minRating = console.readRating("Minimum rating (1–5): ") ?: return
        val visits = visitService.getVisitsWithMinRating(minRating)
        console.printLine("\n--- Visits rated $minRating or higher ---")
        if (visits.isEmpty()) {
            console.printLine("No visits found.")
            return
        }
        visits.forEach { visit ->
            console.printLine("${visit.id}. User ID: ${visit.userId}, Pub ID: ${visit.pubId}, Rating: ${visit.rating}")
        }
    }
}
