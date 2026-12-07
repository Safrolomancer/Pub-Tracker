package com.pubtracker.service

import com.pubtracker.model.Pub
import com.pubtracker.repository.PubRepository
import com.pubtracker.repository.VisitRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PubServiceTest {

    @Test
    fun createPubShouldSaveValidPub() {
        val service = PubService(PubRepository(), VisitRepository())

        val result = service.createPub(
            1,
            "The Reg",
            "Waterford",
        )

        assertEquals(ChangeResult.SUCCESS, result)
        assertEquals(
            Pub(1, "The Reg", "Waterford"),
            service.getPubById(1),
        )
    }

    @Test
    fun createPubShouldTrimWhitespace() {
        val service = PubService(PubRepository(), VisitRepository())

        service.createPub(
            1,
            "  The Reg  ",
            "  Waterford  ",
        )

        assertEquals(
            Pub(1, "The Reg", "Waterford"),
            service.getPubById(1),
        )
    }

    @Test
    fun createPubShouldRejectBlankName() {
        val service = PubService(PubRepository(), VisitRepository())

        val result = service.createPub(
            1,
            "   ",
            "Waterford",
        )

        assertEquals(ChangeResult.BLANK_NAME, result)
        assertTrue(service.getAllPubs().isEmpty())
    }

    @Test
    fun createPubShouldRejectBlankLocation() {
        val service = PubService(PubRepository(), VisitRepository())

        val result = service.createPub(
            1,
            "The Reg",
            "",
        )

        assertEquals(ChangeResult.BLANK_LOCATION, result)
        assertTrue(service.getAllPubs().isEmpty())
    }

    @Test
    fun createPubShouldRejectInvalidIds() {
        val service = PubService(PubRepository(), VisitRepository())

        assertEquals(ChangeResult.INVALID_ID, service.createPub(0, "The Reg", "Waterford"))

        assertEquals(ChangeResult.INVALID_ID, service.createPub(-1, "The Reg", "Waterford"))

        assertTrue(service.getAllPubs().isEmpty())
    }

    @Test
    fun createPubShouldRejectDuplicateId() {
        val service = PubService(PubRepository(), VisitRepository())

        service.createPub(1, "The Reg", "Waterford")

        val result = service.createPub(
            1,
            "Geoff's",
            "Waterford",
        )

        assertEquals(ChangeResult.DUPLICATE_ID, result)
        assertEquals(
            Pub(1, "The Reg", "Waterford"),
            service.getPubById(1),
        )
    }

    @Test
    fun getPubByIdShouldHandleMissingAndInvalidIds() {
        val service = PubService(PubRepository(), VisitRepository())

        assertNull(service.getPubById(99))
        assertNull(service.getPubById(0))
        assertNull(service.getPubById(-1))
    }

    @Test
    fun getAllPubsShouldReturnSavedPubs() {
        val service = PubService(PubRepository(), VisitRepository())

        service.createPub(1, "The Reg", "Waterford")
        service.createPub(2, "Geoff's", "Waterford")

        val pubs = service.getAllPubs()

        assertEquals(2, pubs.size)
        assertEquals(
            setOf(
                Pub(1, "The Reg", "Waterford"),
                Pub(2, "Geoff's", "Waterford"),
            ),
            pubs.toSet(),
        )
    }

    @Test
    fun searchesMatchPartialNamesAndLocationsRegardlessOfCase() {
        val service = PubService(PubRepository(), VisitRepository())
        val reg = Pub(1, "The Reg", "Waterford")
        val geoffs = Pub(2, "Geoff's", "Waterford")
        service.createPub(reg.id, reg.name, reg.location)
        service.createPub(geoffs.id, geoffs.name, geoffs.location)
        service.createPub(3, "The Long Hall", "Dublin")

        assertEquals(listOf(reg), service.searchByName("  e rEG  "))
        assertEquals(listOf(reg, geoffs), service.searchByLocation(" wAtEr "))
        assertTrue(service.searchByName("water").isEmpty())
        assertTrue(service.searchByLocation("the reg").isEmpty())
        assertTrue(service.searchByName("   ").isEmpty())
        assertTrue(service.searchByLocation(" ").isEmpty())
    }

    @Test
    fun updatePubShouldModifyExistingPub() {
        val service = PubService(PubRepository(), VisitRepository())

        service.createPub(1, "Old Name", "Waterford")

        val result = service.updatePub(
            1,
            "  New Name  ",
            "  Dublin  ",
        )

        assertEquals(ChangeResult.SUCCESS, result)
        assertEquals(
            Pub(1, "New Name", "Dublin"),
            service.getPubById(1),
        )
    }

    @Test
    fun updatePubShouldRejectInvalidData() {
        val service = PubService(PubRepository(), VisitRepository())

        service.createPub(1, "The Reg", "Waterford")

        assertEquals(ChangeResult.INVALID_ID, service.updatePub(0, "New Name", "Dublin"))

        assertEquals(ChangeResult.BLANK_NAME, service.updatePub(1, "   ", "Dublin"))

        assertEquals(ChangeResult.BLANK_LOCATION, service.updatePub(1, "New Name", "   "))

        assertEquals(
            Pub(1, "The Reg", "Waterford"),
            service.getPubById(1),
        )
    }

    @Test
    fun updatePubShouldRejectMissingPub() {
        val service = PubService(PubRepository(), VisitRepository())

        val result = service.updatePub(
            99,
            "Unknown Pub",
            "Waterford",
        )

        assertEquals(ChangeResult.NOT_FOUND, result)
        assertTrue(service.getAllPubs().isEmpty())
    }

    @Test
    fun deletePubShouldRemoveExistingPub() {
        val service = PubService(PubRepository(), VisitRepository())

        service.createPub(1, "The Reg", "Waterford")

        val result = service.deletePub(1)

        assertEquals(ChangeResult.SUCCESS, result)
        assertNull(service.getPubById(1))
        assertTrue(service.getAllPubs().isEmpty())
    }

    @Test
    fun deletePubShouldRejectInvalidOrMissingIds() {
        val service = PubService(PubRepository(), VisitRepository())

        assertEquals(ChangeResult.INVALID_ID, service.deletePub(0))
        assertEquals(ChangeResult.INVALID_ID, service.deletePub(-1))
        assertEquals(ChangeResult.NOT_FOUND, service.deletePub(99))
    }
}
