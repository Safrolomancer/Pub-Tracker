package com.pubtracker.ui

import com.pubtracker.service.UserService

internal class UserMenu(
    private val console: Console,
    private val userService: UserService
) {
    fun show() {
        val menu = """
            --- Manage Users ---
            1. Add user
            2. List all users
            3. Find user by ID
            4. Update user
            5. Delete user
            0. Back to main menu
        """.trimIndent()

        while (!console.inputClosed) {
            when (console.choose(menu)) {
                "1" -> createUser()
                "2" -> listUsers()
                "3" -> viewUser()
                "4" -> updateUser()
                "5" -> deleteUser()
                "0", null -> return
                else -> console.printLine("Invalid menu option.")
            }
        }
    }

    private fun createUser() {
        val id = console.readId("User") ?: return
        val name = console.prompt("Name: ") ?: return
        console.printChange(userService.createUserResult(id, name), "User", id, "created")
    }

    private fun listUsers() {
        val users = userService.getAllUsers()
        if (users.isEmpty()) {
            console.printLine("No users found.")
            return
        }

        console.printLine("\n--- All Users ---")
        users.sortedBy { it.id }.forEach { user ->
            console.printLine("${user.id}. ${user.name}")
        }
    }

    private fun viewUser() {
        val id = console.readId("User") ?: return
        val user = userService.getUserById(id)
        if (user == null) {
            console.printLine("User not found.")
            return
        }

        console.printLine("\n--- User Details ---")
        console.printLine("ID: ${user.id}")
        console.printLine("Name: ${user.name}")
    }

    private fun updateUser() {
        val id = console.readId("User") ?: return
        if (userService.getUserById(id) == null) {
            console.printLine("User not found.")
            return
        }

        val name = console.prompt("New name: ") ?: return
        console.printChange(userService.updateUserResult(id, name), "User", id, "updated")
    }

    private fun deleteUser() {
        val id = console.readId("User") ?: return
        console.printChange(userService.deleteUserResult(id), "User", id, "deleted")
    }
}
