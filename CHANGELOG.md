# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## Versioning Scheme

- **MAJOR** version: Significant restructuring or breaking changes to learning stages
- **MINOR** version: New stages, features, or substantial content additions
- **PATCH** version: Bug fixes, typo corrections, clarifications, and minor updates

---

## [1.0.3] - 2026-01-05

### Fixed
- Stage 4 DatabaseFactory.kt: Added wildcard import `org.jetbrains.exposed.sql.*` for Exposed SQL functions
- Stage 4 DatabaseFactory.kt: Fixed HikariConfig property typo `jdbcURL` → `jdbcUrl`
- Stage 4 DatabaseFactory.kt: Fixed `Tasks.select(Tasks.id).count()` → `Tasks.selectAll().count()` for Exposed 0.45.0 compatibility
- Stage 4 TaskRepository.kt: Changed `Tasks.selectAll().where { }` to `Tasks.select { }` for Exposed 0.45.0 compatibility
- Stage 4 TaskRepository.kt: Changed implicit `it` to explicit `row` parameter in lambdas for clarity

---

## [1.0.2] - 2025-12-30

### Changed
- Removed Ktor Plugin instructions (only available in IntelliJ Ultimate)
- Updated Stage 1 to use manual setup that works with Community Edition
- Clarified that IntelliJ IDEA Community Edition (free) is recommended
- Updated Stage 3 to fix incorrectly imported class

---

## [1.0.1] - 2025-12-30

### Changed
- Updated JDK download link to official Oracle site (oracle.com/java/technologies/downloads)

---

## [1.0.0] - 2025-12-30

### Added
- Initial release of TaskBoard learning project
- Complete 10-stage learning guide covering:
  - Stage 1: Project Setup & Hello Ktor
  - Stage 2: Templating & Static Files
  - Stage 3: Data Models & In-Memory Storage
  - Stage 4: Database Integration with Exposed
  - Stage 5: User Authentication
  - Stage 6: RESTful API Design
  - Stage 7: Interactive Frontend
  - Stage 8: Real-Time Updates with WebSockets
  - Stage 9: Testing & CI/CD
  - Stage 10: Deployment to Google Cloud Platform
- Comprehensive glossary with Kotlin/Ktor terminology
- Project structure with placeholder files
- Gradle build configuration with Kotlin DSL
- README with getting started instructions

---

## How to Update Version

When making changes to this project:

1. Update the version in `README.md` (both the badge and the text)
2. Add an entry to this changelog under a new version heading
3. Follow semantic versioning:
   - Fix a typo? → Increment PATCH (e.g., 1.0.0 → 1.0.1)
   - Add new content to a stage? → Increment PATCH
   - Add a new stage or major feature? → Increment MINOR (e.g., 1.0.1 → 1.1.0)
   - Restructure the entire guide? → Increment MAJOR (e.g., 1.1.0 → 2.0.0)
