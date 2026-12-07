package com.pubtracker.ui

import com.pubtracker.service.ChangeResult
import com.pubtracker.service.VisitService
import java.io.PrintWriter

internal class Console(
    private val readLine: () -> String? = ::readlnOrNull,
    private val output: PrintWriter = PrintWriter(System.out, true),
) {
    var inputClosed = false
        private set

    fun printLine(line: String) {
        output.println(line)
    }

    fun choose(menu: String): String? {
        printLine("\n$menu")
        return prompt("Choose an option: ")?.trim()
    }

    fun prompt(message: String): String? {
        output.print(message)
        output.flush()
        val line = readLine()
        inputClosed = line == null
        return line
    }

    fun readId(record: String): Int? {
        val input = prompt("$record ID: ") ?: return null
        val id = input.trim().toIntOrNull()
        if (id == null || id <= 0) {
            printLine(INVALID_ID_MESSAGE)
            return null
        }
        return id
    }

    fun readRating(message: String): Int? {
        val input = prompt(message) ?: return null
        val rating = input.trim().toIntOrNull()
        if (rating == null || rating !in VisitService.RATINGS) {
            printLine(INVALID_RATING_MESSAGE)
            return null
        }
        return rating
    }

    fun printChange(result: ChangeResult, record: String, id: Int, action: String) {
        val message = when (result) {
            ChangeResult.SUCCESS -> "$record $action successfully."
            ChangeResult.INVALID_ID -> INVALID_ID_MESSAGE
            ChangeResult.BLANK_NAME -> "$record name cannot be blank."
            ChangeResult.BLANK_LOCATION -> "Pub location cannot be blank."
            ChangeResult.DUPLICATE_ID -> "$record ID $id already exists."
            ChangeResult.NOT_FOUND -> "$record not found."
            ChangeResult.HAS_VISITS -> "$record has associated visits. Delete those visits first."
            ChangeResult.USER_NOT_FOUND -> "User not found. Enter the ID of an existing user."
            ChangeResult.PUB_NOT_FOUND -> "Pub not found. Enter the ID of an existing pub."
            ChangeResult.INVALID_RATING -> INVALID_RATING_MESSAGE
        }
        printLine(message)
    }

    private companion object {
        const val INVALID_ID_MESSAGE = "Invalid ID. Enter a positive whole number."
        const val INVALID_RATING_MESSAGE = "Rating must be a whole number from 1 to 5."
    }
}
