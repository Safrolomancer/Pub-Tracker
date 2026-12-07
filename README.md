# Pub Tracker

[![Kotlin CI](https://github.com/Safrolomancer/Pub-Tracker/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/Safrolomancer/Pub-Tracker/actions/workflows/build.yml)
[![API docs](https://github.com/Safrolomancer/Pub-Tracker/actions/workflows/docs.yml/badge.svg?branch=main)](https://safrolomancer.github.io/Pub-Tracker/)

Pub Tracker is a Kotlin console application for managing pubs, users, and visit activity. It was built for the Software Development Tools module using a layered architecture, an issue-based GitHub workflow, Gradle, and JUnit.

## Features

- Create, list, view, update, and delete pubs and users.
- Record, view, list, update, and delete visits. Filter visits by user or pub ID.
- Store a calendar date and a rating from 1 to 5 with each visit recorded in the console.
- Search pubs by name or location with case-insensitive partial matching.
- See the most visited pubs, the most active users, a selected user's visits, and the pubs they have yet to visit.
- List the visits rated at or above a chosen minimum rating, highest rating first.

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

## Console guide

| Main menu | What you can do |
| --- | --- |
| 1. Manage Pubs | Add, list, find by ID, update, or delete pubs. Search by name with option 6 or by location with option 7. |
| 2. Manage Users | Add, list, find by ID, update, or delete users. |
| 3. Manage Visits | Add, list, find by ID, or delete visits. Filter by user or pub ID, or edit a visit with option 7. |
| 4. Reports | Rank pubs and users by visit count, list a user's visits, find pubs they have yet to visit, or list visits with a minimum rating (option 5). |
| 0. Exit | End the session. In a submenu, option 0 returns to the main menu. |

Use positive whole numbers for IDs. Each ID must be unique within its record type. Pubs need a name and a location, and users need a name. When creating or editing a visit, enter an existing user ID, an existing pub ID, a date in `YYYY-MM-DD` format, and a whole-number rating from 1 to 5.

Each session starts with five sample pubs, three users, and nine visits.

Search for `rEg` under Manage Pubs and open Reports to find the visits for Alice (user `1`). Record visit `10` for Alice at The Harbour Lantern (pub `5`) on `2026-12-07` with a rating of `4`. Try deleting pub `5` before and after removing visit `10` to see the relationship rule in action.

## Build, test, coverage, and docs

| Gradle command | Result |
| --- | --- |
| `./gradlew run` | Starts the console application. |
| `./gradlew test` | Runs the JUnit 5 suite, including repository, service, and console integration tests. |
| `./gradlew jacocoTestReport` | Runs the tests and generates HTML and XML coverage reports. |
| `./gradlew ktlintCheck` | Checks the code style with ktlint. `./gradlew ktlintFormat` fixes most issues automatically. |
| `./gradlew dokkaGenerate` | Generates HTML API docs from the KDoc comments in `build/dokka/html/`. |
| `./gradlew clean build` | Builds the distribution, checks the style, runs the tests, and generates coverage. |

On Windows PowerShell, replace `./gradlew` with `.\gradlew.bat`.

- JUnit HTML report at `build/reports/tests/test/index.html`
- JaCoCo HTML report at `build/reports/jacoco/test/html/index.html`
- JaCoCo XML report at `build/reports/jacoco/test/jacocoTestReport.xml`

## Tools and CI

| Tool | Purpose |
| --- | --- |
| JUnit 5 (`kotlin("test")`) | Unit and console integration tests. |
| JaCoCo | Test coverage reports. |
| ktlint (`org.jlleitschuh.gradle.ktlint`) | Code style check, configured in `.editorconfig` (IntelliJ IDEA style). |
| Dokka (`org.jetbrains.dokka`) | HTML API documentation from KDoc. |

GitHub Actions workflows:

- `build.yml` (pushes to `main` and pull requests): ktlint check, full build with tests and coverage, Dokka docs. Uploads the `test-and-coverage-reports` and `api-docs` artifacts.
- `docs.yml` (pushes to `main`): publishes the Dokka docs to GitHub Pages at <https://safrolomancer.github.io/Pub-Tracker/>.

## Architecture

| Layer | Responsibility |
| --- | --- |
| `model` | Data classes for `Pub`, `User`, and `Visit`. |
| `repository` | In-memory storage and lookup by ID. |
| `service` | Validation, relationship rules, searches, and reporting. |
| `ui` | Menu navigation, input parsing, and console output. |
| `Main.kt` | Creates the shared repositories and services, then starts the console. |

A `Visit` connects one `User` and one `Pub` through their IDs. Each user can visit many pubs, and each pub can have many users. The same user can visit the same pub more than once by using a different visit ID. Delete associated visits before deleting their user or pub.

The ranking reports count each recorded visit, list the highest counts first, and order tied counts by ascending ID. Records with zero visits are excluded from the rankings. The minimum rating report accepts 1 to 5 and leaves out visits recorded without a rating.

## Known limitations

- Records live in memory and are cleared when the application exits.
- IDs are entered manually.
- The application supports a single console session and has no authentication.
