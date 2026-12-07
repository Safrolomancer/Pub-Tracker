import com.pubtracker.repository.PubRepository
import com.pubtracker.repository.UserRepository
import com.pubtracker.repository.VisitRepository
import com.pubtracker.service.PubService
import com.pubtracker.service.UserService
import com.pubtracker.service.VisitService
import com.pubtracker.ui.Console
import com.pubtracker.ui.ConsoleUI

fun main() {
    createConsoleUI().start()
}

internal fun createConsoleUI(console: Console = Console()): ConsoleUI {
    val visitRepository = VisitRepository()
    val pubService = PubService(PubRepository(), visitRepository)
    val userService = UserService(UserRepository(), visitRepository)
    val visitService = VisitService(visitRepository, userService, pubService)
    return ConsoleUI(console, pubService, userService, visitService)
}
