import com.pubtracker.model.Visit
import com.pubtracker.repository.PubRepository
import com.pubtracker.repository.UserRepository
import com.pubtracker.repository.VisitRepository
import com.pubtracker.service.PubService
import com.pubtracker.service.UserService
import com.pubtracker.service.VisitService
import com.pubtracker.ui.Console
import com.pubtracker.ui.ConsoleUI
import java.time.LocalDate

fun main() {
    createConsoleUI(withSampleData = true).start()
}

internal fun createConsoleUI(
    console: Console = Console(),
    withSampleData: Boolean = false
): ConsoleUI {
    val visitRepository = VisitRepository()
    val pubService = PubService(PubRepository(), visitRepository)
    val userService = UserService(UserRepository(), visitRepository)
    val visitService = VisitService(visitRepository, userService, pubService)
    if (withSampleData) {
        seedSampleData(pubService, userService, visitService)
    }
    return ConsoleUI(console, pubService, userService, visitService)
}

private fun seedSampleData(pubService: PubService, userService: UserService, visitService: VisitService) {
    pubService.createPub(1, "The Reg", "Waterford")
    pubService.createPub(2, "Geoff's", "Waterford")
    pubService.createPub(3, "The Long Hall", "Dublin")
    pubService.createPub(4, "The Copper Kettle", "Kilkenny")
    pubService.createPub(5, "The Harbour Lantern", "Cork")

    userService.createUser(1, "Alice")
    userService.createUser(2, "Bob")
    userService.createUser(3, "Cara")

    val friday = LocalDate.of(2026, 12, 4)
    val saturday = friday.plusDays(1)
    val sunday = friday.plusDays(2)
    listOf(
        Visit(1, 1, 1, friday, 5),
        Visit(2, 2, 1, friday, 4),
        Visit(3, 1, 2, friday, 4),
        Visit(4, 3, 3, saturday, 5),
        Visit(5, 2, 2, saturday, 4),
        Visit(6, 1, 1, sunday, 5),
        Visit(7, 3, 4, sunday, 3),
        Visit(8, 2, 3, sunday, 5),
        Visit(9, 1, 4, sunday, 4)
    ).forEach { visitService.createVisitResult(it) }
}
