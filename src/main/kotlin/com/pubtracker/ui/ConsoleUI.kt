package com.pubtracker.ui

import com.pubtracker.service.PubService
import com.pubtracker.service.UserService
import com.pubtracker.service.VisitService

internal class ConsoleUI(
    private val console: Console,
    pubService: PubService,
    userService: UserService,
    visitService: VisitService,
) {
    private val pubMenu = PubMenu(console, pubService)
    private val userMenu = UserMenu(console, userService)
    private val visitMenu = VisitMenu(console, visitService, userService, pubService)
    private val reportsMenu = ReportsMenu(console, visitService, userService, visitMenu::listByUser)

    fun start() {
        console.printLine("Welcome to Pub Tracker!")
        val menu = """
            ========== PUB TRACKER ==========
            1. Manage Pubs
            2. Manage Users
            3. Manage Visits
            4. Reports
            0. Exit
        """.trimIndent()

        while (!console.inputClosed) {
            when (console.choose(menu)) {
                "1" -> pubMenu.show()
                "2" -> userMenu.show()
                "3" -> visitMenu.show()
                "4" -> reportsMenu.show()
                "0" -> {
                    console.printLine("Goodbye!")
                    return
                }
                null -> break
                else -> console.printLine("Invalid menu option.")
            }
        }
        console.printLine("Input closed.")
    }
}
