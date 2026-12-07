package com.pubtracker.service

import com.pubtracker.model.Visit
import com.pubtracker.repository.PubRepository
import com.pubtracker.repository.UserRepository
import com.pubtracker.repository.VisitRepository
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VisitServiceTest {

    private data class TestSetup(
        val visits: VisitService,
        val users: UserService,
        val pubs: PubService,
    )

    private fun createSetup(): TestSetup {
        val visitRepository = VisitRepository()

        val userService = UserService(
            UserRepository(),
            visitRepository,
        )

        val pubService = PubService(
            PubRepository(),
            visitRepository,
        )

        val visitService = VisitService(
            visitRepository,
            userService,
            pubService,
        )

        return TestSetup(
            visitService,
            userService,
            pubService,
        )
    }

    @Test
    fun createVisitShouldSaveValidVisit() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")

        val result = setup.visits.createVisit(Visit(1, 1, 3))

        assertEquals(ChangeResult.SUCCESS, result)
        assertEquals(
            Visit(1, 1, 3),
            setup.visits.getVisitById(1),
        )
    }

    @Test
    fun visitDetailsAcceptBothRatingBoundariesAndRejectOutOfRangeRatings() {
        val setup = createSetup()
        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")
        val low = Visit(1, 1, 3, LocalDate.of(2026, 12, 1), 1)
        val high = low.copy(id = 2, rating = 5)

        assertEquals(ChangeResult.SUCCESS, setup.visits.createVisit(low))
        assertEquals(ChangeResult.SUCCESS, setup.visits.createVisit(high))
        assertEquals(ChangeResult.INVALID_RATING, setup.visits.createVisit(low.copy(id = 3, rating = 0)))
        assertEquals(ChangeResult.INVALID_RATING, setup.visits.createVisit(low.copy(id = 3, rating = 6)))
        assertEquals(listOf(low, high), setup.visits.getAllVisits())
    }

    @Test
    fun updatingVisitValidatesTheNewDetailsBeforeReplacingTheRecord() {
        val setup = createSetup()
        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")
        setup.pubs.createPub(4, "Tully's", "Waterford")
        setup.visits.createVisit(Visit(1, 1, 3))

        val edited = Visit(1, 1, 4, LocalDate.of(2026, 12, 1), 5)
        assertEquals(ChangeResult.SUCCESS, setup.visits.updateVisit(edited))
        assertEquals(ChangeResult.USER_NOT_FOUND, setup.visits.updateVisit(edited.copy(userId = 99)))
        assertEquals(ChangeResult.PUB_NOT_FOUND, setup.visits.updateVisit(edited.copy(pubId = 99)))
        assertEquals(ChangeResult.INVALID_RATING, setup.visits.updateVisit(edited.copy(rating = 0)))
        assertEquals(ChangeResult.INVALID_RATING, setup.visits.updateVisit(edited.copy(rating = 6)))
        assertEquals(ChangeResult.NOT_FOUND, setup.visits.updateVisit(edited.copy(id = 99)))
        assertEquals(edited, setup.visits.getVisitById(1))
        assertTrue(setup.visits.getVisitsByPubId(3).isEmpty())
        assertEquals(listOf(edited), setup.visits.getVisitsByPubId(4))
    }

    @Test
    fun createVisitShouldRejectInvalidIds() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")

        assertEquals(ChangeResult.INVALID_ID, setup.visits.createVisit(Visit(0, 1, 3)))
        assertEquals(ChangeResult.INVALID_ID, setup.visits.createVisit(Visit(-1, 1, 3)))
        assertEquals(ChangeResult.INVALID_ID, setup.visits.createVisit(Visit(1, 0, 3)))
        assertEquals(ChangeResult.INVALID_ID, setup.visits.createVisit(Visit(1, 1, -3)))

        assertTrue(setup.visits.getAllVisits().isEmpty())
    }

    @Test
    fun createVisitShouldRejectMissingUser() {
        val setup = createSetup()

        setup.pubs.createPub(3, "The Reg", "Waterford")

        val result = setup.visits.createVisit(Visit(1, 99, 3))

        assertEquals(ChangeResult.USER_NOT_FOUND, result)
        assertTrue(setup.visits.getAllVisits().isEmpty())
    }

    @Test
    fun createVisitShouldRejectMissingPub() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")

        val result = setup.visits.createVisit(Visit(1, 1, 99))

        assertEquals(ChangeResult.PUB_NOT_FOUND, result)
        assertTrue(setup.visits.getAllVisits().isEmpty())
    }

    @Test
    fun createVisitShouldRejectDuplicateId() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")

        assertEquals(ChangeResult.SUCCESS, setup.visits.createVisit(Visit(1, 1, 3)))

        val result = setup.visits.createVisit(Visit(1, 1, 3))

        assertEquals(ChangeResult.DUPLICATE_ID, result)
        assertEquals(1, setup.visits.getAllVisits().size)
    }

    @Test
    fun createVisitShouldAllowRepeatedVisits() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")

        assertEquals(ChangeResult.SUCCESS, setup.visits.createVisit(Visit(1, 1, 3)))
        assertEquals(ChangeResult.SUCCESS, setup.visits.createVisit(Visit(2, 1, 3)))

        assertEquals(2, setup.visits.getAllVisits().size)
    }

    @Test
    fun getVisitByIdShouldHandleMissingAndInvalidIds() {
        val setup = createSetup()

        assertNull(setup.visits.getVisitById(99))
        assertNull(setup.visits.getVisitById(0))
        assertNull(setup.visits.getVisitById(-1))
    }

    @Test
    fun getAllVisitsShouldReturnSavedVisits() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")
        setup.pubs.createPub(4, "Tullys Bar", "Waterford")

        setup.visits.createVisit(Visit(1, 1, 3))
        setup.visits.createVisit(Visit(2, 1, 4))

        assertEquals(
            setOf(Visit(1, 1, 3), Visit(2, 1, 4)),
            setup.visits.getAllVisits().toSet(),
        )
    }

    @Test
    fun getVisitsByUserIdShouldFilterVisits() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")
        setup.users.createUser(2, "Bob")
        setup.pubs.createPub(3, "The Reg", "Waterford")

        setup.visits.createVisit(Visit(1, 1, 3))
        setup.visits.createVisit(Visit(2, 2, 3))

        assertEquals(
            listOf(Visit(1, 1, 3)),
            setup.visits.getVisitsByUserId(1),
        )
    }

    @Test
    fun getVisitsByPubIdShouldFilterVisits() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")
        setup.pubs.createPub(4, "Tullys Bar", "Waterford")

        setup.visits.createVisit(Visit(1, 1, 3))
        setup.visits.createVisit(Visit(2, 1, 4))

        assertEquals(
            listOf(Visit(2, 1, 4)),
            setup.visits.getVisitsByPubId(4),
        )
    }

    @Test
    fun filteringShouldHandleInvalidAndMissingIds() {
        val setup = createSetup()

        assertTrue(setup.visits.getVisitsByUserId(0).isEmpty())
        assertTrue(setup.visits.getVisitsByUserId(99).isEmpty())
        assertTrue(setup.visits.getVisitsByPubId(-1).isEmpty())
        assertTrue(setup.visits.getVisitsByPubId(99).isEmpty())
    }

    @Test
    fun deleteVisitShouldRemoveExistingVisit() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")
        setup.visits.createVisit(Visit(1, 1, 3))

        val result = setup.visits.deleteVisit(1)

        assertTrue(result)
        assertNull(setup.visits.getVisitById(1))
        assertTrue(setup.visits.getAllVisits().isEmpty())
    }

    @Test
    fun deleteVisitShouldRejectMissingOrInvalidIds() {
        val setup = createSetup()

        assertFalse(setup.visits.deleteVisit(0))
        assertFalse(setup.visits.deleteVisit(-1))
        assertFalse(setup.visits.deleteVisit(99))
    }

    @Test
    fun deleteUserShouldSucceedAfterVisitsRemoved() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")
        setup.visits.createVisit(Visit(1, 1, 3))

        assertTrue(setup.visits.deleteVisit(1))
        assertEquals(ChangeResult.SUCCESS, setup.users.deleteUser(1))
        assertNull(setup.users.getUserById(1))
    }

    @Test
    fun deletePubShouldSucceedAfterVisitsRemoved() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")
        setup.visits.createVisit(Visit(1, 1, 3))

        assertTrue(setup.visits.deleteVisit(1))
        assertEquals(ChangeResult.SUCCESS, setup.pubs.deletePub(3))
        assertNull(setup.pubs.getPubById(3))
    }

    @Test
    fun getUnvisitedPubsShouldListPubsTheUserHasNotVisited() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")
        setup.users.createUser(2, "Bob")
        setup.pubs.createPub(3, "The Reg", "Waterford")
        setup.pubs.createPub(4, "Tully's", "Waterford")
        setup.visits.createVisit(Visit(1, 1, 3))

        assertEquals(listOf(4), setup.visits.getUnvisitedPubs(1).map { it.id })
        assertEquals(listOf(3, 4), setup.visits.getUnvisitedPubs(2).map { it.id })
        setup.visits.createVisit(Visit(2, 1, 4))
        assertTrue(setup.visits.getUnvisitedPubs(1).isEmpty())
    }

    @Test
    fun getVisitsWithMinRatingShouldFilterAndSortByRating() {
        val setup = createSetup()
        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")
        val day = LocalDate.of(2026, 12, 1)
        val one = Visit(1, 1, 3, day, 1)
        val fiveA = Visit(2, 1, 3, day, 5)
        val three = Visit(3, 1, 3, day, 3)
        val fiveB = Visit(4, 1, 3, day, 5)
        val unrated = Visit(5, 1, 3)
        listOf(one, fiveA, three, fiveB, unrated).forEach { setup.visits.createVisit(it) }

        assertEquals(listOf(fiveA, fiveB, three, one), setup.visits.getVisitsWithMinRating(1))
        assertEquals(listOf(fiveA, fiveB, three), setup.visits.getVisitsWithMinRating(3))
        assertEquals(listOf(fiveA, fiveB), setup.visits.getVisitsWithMinRating(5))
    }

    @Test
    fun getVisitsWithMinRatingShouldReturnEmptyListWhenNothingMatches() {
        val setup = createSetup()
        assertTrue(setup.visits.getVisitsWithMinRating(1).isEmpty())

        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")
        setup.visits.createVisit(Visit(1, 1, 3, LocalDate.of(2026, 12, 1), 4))
        setup.visits.createVisit(Visit(2, 1, 3))

        assertTrue(setup.visits.getVisitsWithMinRating(5).isEmpty())
    }

    @Test
    fun getVisitsWithMinRatingShouldRejectRatingsOutsideOneToFive() {
        val setup = createSetup()

        assertFailsWith<IllegalArgumentException> { setup.visits.getVisitsWithMinRating(0) }
        assertFailsWith<IllegalArgumentException> { setup.visits.getVisitsWithMinRating(6) }
    }

    @Test
    fun deletingPubDirectlyShouldNotLeaveOrphanVisit() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")
        setup.visits.createVisit(Visit(1, 1, 3))

        val result = setup.pubs.deletePub(3)

        assertEquals(ChangeResult.HAS_VISITS, result)
        assertEquals(
            "The Reg",
            setup.pubs.getPubById(3)?.name,
        )
        assertEquals(
            Visit(1, 1, 3),
            setup.visits.getVisitById(1),
        )
    }

    @Test
    fun deletingUserDirectlyShouldNotLeaveOrphanVisit() {
        val setup = createSetup()

        setup.users.createUser(1, "Alice")
        setup.pubs.createPub(3, "The Reg", "Waterford")
        setup.visits.createVisit(Visit(1, 1, 3))

        val result = setup.users.deleteUser(1)

        assertEquals(ChangeResult.HAS_VISITS, result)
        assertEquals(
            "Alice",
            setup.users.getUserById(1)?.name,
        )
        assertEquals(
            Visit(1, 1, 3),
            setup.visits.getVisitById(1),
        )
    }
}
