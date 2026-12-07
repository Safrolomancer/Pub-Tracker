# Pub Tracker

[![Kotlin CI](https://github.com/Safrolomancer/Pub-Tracker/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/Safrolomancer/Pub-Tracker/actions/workflows/build.yml)

Pub Tracker is a Kotlin console application for managing pubs, users, and visit activity. It was built for the Software Development Tools module using a layered architecture, an issue-based GitHub workflow, Gradle, and JUnit.

## Features

- Create, list, view, update, and delete pubs and users.
- Record, view, list, update, and delete visits. Filter visits by user or pub ID.
- Store a calendar date and a rating from 1 to 5 with each visit recorded in the console.
- Search pubs by name or location with case-insensitive partial matching.
- See the most visited pubs, the most active users, a selected user's visits, and the pubs they have yet to visit.

## Requirements

- JDK 21. Check your installation with `java -version`.
- Git to clone the repository.
- The included Gradle Wrapper downloads Gradle 8.14. Gradle resolves Kotlin 2.2.20 and the test dependencies. IntelliJ IDEA is optional.

## Installation and running

```bash
git clone https://github.com/Safrolomancer/Pub-Tracker.git
cd Pub-Tracker
./gradlew run
```

On Windows PowerShell, use `.\gradlew.bat run`. For IntelliJ IDEA, open the repository as a Gradle project and select JDK 21 as the Gradle JVM.

## Local database

Pub Tracker creates a SQLite database at `~/.pub-tracker/pub-tracker.db`, in the current OS user's home directory. Gradle downloads the SQLite driver. Pubs, users, and visits are saved when each change succeeds and are available the next time the app starts.

Set the optional `PUB_TRACKER_DB` environment variable to use a different file path. If an existing database cannot be opened, the application reports the error and keeps the file in place.

## Console guide

| Main menu | What you can do |
| --- | --- |
| 1. Manage Pubs | Add, list, find by ID, update, or delete pubs. Search by name with option 6 or by location with option 7. |
| 2. Manage Users | Add, list, find by ID, update, or delete users. |
| 3. Manage Visits | Add, list, find by ID, or delete visits. Filter by user or pub ID, or edit a visit with option 7. |
| 4. Reports | Rank pubs and users by visit count, list a user's visits, or find pubs they have yet to visit. |
| 0. Exit | End the session. In a submenu, option 0 returns to the main menu. |

Use positive whole numbers for IDs. Each ID must be unique within its record type. Pubs need a name and a location, and users need a name. When creating or editing a visit, enter an existing user ID, an existing pub ID, a date in `YYYY-MM-DD` format, and a whole-number rating from 1 to 5.

To try the main workflow, add pub `10` named The Reg in Waterford, then add user `20` named Alice. Search for `rEg` under Manage Pubs. Record visit `1` for user `20` at pub `10` on `2026-12-01` with a rating of `4`, and open Reports to find Alice's visits. Try deleting pub `10` before and after removing visit `1` to see the relationship rule in action.

## Build, test, and coverage

| Gradle command | Result |
| --- | --- |
| `./gradlew run` | Starts the console application. |
| `./gradlew test` | Runs the JUnit 5 suite, including repository, service, and console integration tests. |
| `./gradlew jacocoTestReport` | Runs the tests and generates HTML and XML coverage reports. |
| `./gradlew clean build` | Builds the distribution, runs the tests, and generates coverage. |

On Windows PowerShell, replace `./gradlew` with `.\gradlew.bat`.

- JUnit HTML report at `build/reports/tests/test/index.html`
- JaCoCo HTML report at `build/reports/jacoco/test/html/index.html`
- JaCoCo XML report at `build/reports/jacoco/test/jacocoTestReport.xml`

GitHub Actions runs the full build on pushes to `main` and pull requests targeting `main`. The `test-and-coverage-reports` artifact contains the JUnit and JaCoCo reports for the run.

## Architecture

| Layer | Responsibility |
| --- | --- |
| `model` | Data classes for `Pub`, `User`, and `Visit`. |
| `repository` | SQLite storage and lookup by ID, with in-memory stores for unit tests. |
| `service` | Validation, relationship rules, searches, and reporting. |
| `ui` | Menu navigation, input parsing, and console output. |
| `Main.kt` | Creates the shared repositories and services, then starts the console. |

A `Visit` connects one `User` and one `Pub` through their IDs. Each user can visit many pubs, and each pub can have many users. The same user can visit the same pub more than once by using a different visit ID. Delete associated visits before deleting their user or pub.

The ranking reports count each recorded visit, list the highest counts first, and order tied counts by ascending ID. Records with zero visits are excluded from the rankings.

## Known limitations

- IDs are entered manually.
- The database currently holds one local profile.
