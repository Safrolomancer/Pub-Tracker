import com.pubtracker.repository.PubRepository
import com.pubtracker.repository.SqliteDatabase
import com.pubtracker.repository.UserRepository
import com.pubtracker.repository.VisitRepository
import com.pubtracker.service.PubService
import com.pubtracker.service.UserService
import com.pubtracker.service.VisitService
import com.pubtracker.ui.Console
import com.pubtracker.ui.ConsoleUI
import java.nio.file.InvalidPathException
import java.nio.file.Path
import java.sql.SQLException

private const val LOCAL_PROFILE = 0L

fun main() {
    val console = Console()
    val databasePath = try {
        System.getenv("PUB_TRACKER_DB")?.takeIf(String::isNotBlank)?.let { Path.of(it) }
            ?: Path.of(System.getProperty("user.home"), ".pub-tracker", "pub-tracker.db")
    } catch (_: InvalidPathException) {
        console.printLine("PUB_TRACKER_DB must be a valid file path.")
        return
    }
    runPubTracker(databasePath, console)
}

internal fun runPubTracker(databasePath: Path, console: Console) {
    try {
        SqliteDatabase.open(databasePath).use { database ->
            createConsoleUI(
                console,
                database.pubs(LOCAL_PROFILE),
                database.users(LOCAL_PROFILE),
                database.visits(LOCAL_PROFILE)
            ).start()
        }
    } catch (failure: SQLException) {
        console.printLine("Could not use the Pub Tracker database at $databasePath. ${failure.message}")
    }
}

internal fun createConsoleUI(
    console: Console = Console(),
    pubRepository: PubRepository = PubRepository(),
    userRepository: UserRepository = UserRepository(),
    visitRepository: VisitRepository = VisitRepository()
): ConsoleUI {
    val pubService = PubService(pubRepository, visitRepository)
    val userService = UserService(userRepository, visitRepository)
    val visitService = VisitService(visitRepository, userService, pubService)
    return ConsoleUI(console, pubService, userService, visitService)
}
