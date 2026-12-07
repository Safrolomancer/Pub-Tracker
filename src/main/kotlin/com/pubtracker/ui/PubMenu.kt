package com.pubtracker.ui

import com.pubtracker.service.PubService
import com.pubtracker.model.Pub

internal class PubMenu(
    private val console: Console,
    private val pubService: PubService
) {
    fun show() {
        val menu = """
            --- Manage Pubs ---
            1. Add pub
            2. List all pubs
            3. Find pub by ID
            4. Update pub
            5. Delete pub
            6. Search pubs by name
            7. Search pubs by location
            0. Back to main menu
        """.trimIndent()

        while (!console.inputClosed) {
            when (console.choose(menu)) {
                "1" -> createPub()
                "2" -> showPubs(pubService.getAllPubs(), "All Pubs")
                "3" -> viewPub()
                "4" -> updatePub()
                "5" -> deletePub()
                "6" -> searchPubs("Name", pubService::searchByName)
                "7" -> searchPubs("Location", pubService::searchByLocation)
                "0", null -> return
                else -> console.printLine("Invalid menu option.")
            }
        }
    }

    private fun createPub() {
        val id = console.readId("Pub") ?: return
        val name = console.prompt("Name: ") ?: return
        val location = console.prompt("Location: ") ?: return
        console.printChange(pubService.createPubResult(id, name, location), "Pub", id, "created")
    }

    private fun searchPubs(field: String, search: (String) -> List<Pub>) {
        val query = console.prompt("$field search: ") ?: return
        if (query.isBlank()) {
            console.printLine("Enter a search term.")
            return
        }
        showPubs(search(query), "Matching Pubs")
    }

    private fun showPubs(pubs: List<Pub>, heading: String) {
        if (pubs.isEmpty()) {
            console.printLine("No pubs found.")
            return
        }

        console.printLine("\n--- $heading ---")
        pubs.sortedBy { it.id }.forEach { pub ->
            console.printLine("${pub.id}. ${pub.name} - ${pub.location}")
        }
    }

    private fun viewPub() {
        val id = console.readId("Pub") ?: return
        val pub = pubService.getPubById(id)
        if (pub == null) {
            console.printLine("Pub not found.")
            return
        }

        console.printLine("\n--- Pub Details ---")
        console.printLine("ID: ${pub.id}")
        console.printLine("Name: ${pub.name}")
        console.printLine("Location: ${pub.location}")
    }

    private fun updatePub() {
        val id = console.readId("Pub") ?: return
        if (pubService.getPubById(id) == null) {
            console.printLine("Pub not found.")
            return
        }

        val name = console.prompt("New name: ") ?: return
        val location = console.prompt("New location: ") ?: return
        console.printChange(pubService.updatePubResult(id, name, location), "Pub", id, "updated")
    }

    private fun deletePub() {
        val id = console.readId("Pub") ?: return
        console.printChange(pubService.deletePubResult(id), "Pub", id, "deleted")
    }
}
