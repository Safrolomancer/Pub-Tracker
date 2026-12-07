package com.pubtracker.service

import com.pubtracker.model.User
import com.pubtracker.repository.UserRepository
import com.pubtracker.repository.VisitRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UserServiceTest {

    @Test
    fun createUserShouldSaveValidUser() {
        val service = UserService(UserRepository(), VisitRepository())

        val result = service.createUser(1, "Alice")

        assertEquals(ChangeResult.SUCCESS, result)
        assertEquals(
            User(1, "Alice"),
            service.getUserById(1),
        )
    }

    @Test
    fun createUserShouldTrimWhitespace() {
        val service = UserService(UserRepository(), VisitRepository())

        val result = service.createUser(1, "  Alice  ")

        assertEquals(ChangeResult.SUCCESS, result)
        assertEquals(
            User(1, "Alice"),
            service.getUserById(1),
        )
    }

    @Test
    fun createUserShouldRejectBlankName() {
        val service = UserService(UserRepository(), VisitRepository())

        val result = service.createUser(1, "   ")

        assertEquals(ChangeResult.BLANK_NAME, result)
        assertTrue(service.getAllUsers().isEmpty())
    }

    @Test
    fun createUserShouldRejectInvalidIds() {
        val service = UserService(UserRepository(), VisitRepository())

        assertEquals(ChangeResult.INVALID_ID, service.createUser(0, "Alice"))
        assertEquals(ChangeResult.INVALID_ID, service.createUser(-1, "Alice"))

        assertTrue(service.getAllUsers().isEmpty())
    }

    @Test
    fun createUserShouldRejectDuplicateId() {
        val service = UserService(UserRepository(), VisitRepository())

        service.createUser(1, "Alice")

        val result = service.createUser(1, "Bob")

        assertEquals(ChangeResult.DUPLICATE_ID, result)
        assertEquals(
            User(1, "Alice"),
            service.getUserById(1),
        )
    }

    @Test
    fun getUserByIdShouldReturnExistingUser() {
        val service = UserService(UserRepository(), VisitRepository())

        service.createUser(1, "Alice")

        assertEquals(
            User(1, "Alice"),
            service.getUserById(1),
        )
    }

    @Test
    fun getUserByIdShouldHandleMissingAndInvalidIds() {
        val service = UserService(UserRepository(), VisitRepository())

        assertNull(service.getUserById(99))
        assertNull(service.getUserById(0))
        assertNull(service.getUserById(-1))
    }

    @Test
    fun getAllUsersShouldReturnSavedUsers() {
        val service = UserService(UserRepository(), VisitRepository())

        service.createUser(1, "Alice")
        service.createUser(2, "Bob")

        val users = service.getAllUsers()

        assertEquals(2, users.size)
        assertEquals(
            setOf(
                User(1, "Alice"),
                User(2, "Bob"),
            ),
            users.toSet(),
        )
    }

    @Test
    fun updateUserShouldModifyExistingUser() {
        val service = UserService(UserRepository(), VisitRepository())

        service.createUser(1, "Alice")

        val result = service.updateUser(1, "  Alice Smith  ")

        assertEquals(ChangeResult.SUCCESS, result)
        assertEquals(
            User(1, "Alice Smith"),
            service.getUserById(1),
        )
    }

    @Test
    fun updateUserShouldRejectInvalidData() {
        val service = UserService(UserRepository(), VisitRepository())
        service.createUser(1, "Alice")

        assertEquals(ChangeResult.INVALID_ID, service.updateUser(0, "Bob"))
        assertEquals(ChangeResult.INVALID_ID, service.updateUser(-1, "Bob"))
        assertEquals(ChangeResult.BLANK_NAME, service.updateUser(1, "   "))

        assertEquals(
            User(1, "Alice"),
            service.getUserById(1),
        )
    }

    @Test
    fun updateUserShouldRejectMissingUser() {
        val service = UserService(UserRepository(), VisitRepository())

        val result = service.updateUser(99, "Bob")

        assertEquals(ChangeResult.NOT_FOUND, result)
        assertTrue(service.getAllUsers().isEmpty())
    }

    @Test
    fun deleteUserShouldRemoveExistingUser() {
        val service = UserService(UserRepository(), VisitRepository())

        service.createUser(1, "Alice")

        val result = service.deleteUser(1)

        assertEquals(ChangeResult.SUCCESS, result)
        assertNull(service.getUserById(1))
        assertTrue(service.getAllUsers().isEmpty())
    }

    @Test
    fun deleteUserShouldRejectInvalidOrMissingIds() {
        val service = UserService(UserRepository(), VisitRepository())

        assertEquals(ChangeResult.INVALID_ID, service.deleteUser(0))
        assertEquals(ChangeResult.INVALID_ID, service.deleteUser(-1))
        assertEquals(ChangeResult.NOT_FOUND, service.deleteUser(99))
    }
}
