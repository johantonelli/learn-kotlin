# TaskBoard - A Kotlin/Ktor Learning Project

![Version](https://img.shields.io/badge/version-1.0.2-blue.svg)

A full-stack Kanban-style task management application built with Kotlin and Ktor. This project serves as a comprehensive learning journey for developers new to Kotlin who want to build modern web applications.

> **Version:** 1.0.2
> See [CHANGELOG.md](./CHANGELOG.md) for version history.

## What You'll Build

A fully functional task board application where users can:
- Create, organize, and track tasks across customizable columns
- Drag and drop tasks between stages (To Do → In Progress → Done)
- User authentication and personal boards
- Real-time updates using WebSockets
- RESTful API with a modern frontend

## What You'll Learn

| Stage | Skills |
|-------|--------|
| **Stage 1** | Kotlin basics, Ktor setup, routing, first endpoints |
| **Stage 2** | HTML templating, serving static files, basic frontend |
| **Stage 3** | Data models, in-memory storage, CRUD operations |
| **Stage 4** | Database integration with Exposed ORM, migrations |
| **Stage 5** | User authentication, sessions, security |
| **Stage 6** | RESTful API design, JSON serialization |
| **Stage 7** | Interactive frontend with HTMX or vanilla JS |
| **Stage 8** | WebSockets for real-time updates |
| **Stage 9** | Testing strategies, CI/CD basics |
| **Stage 10** | Deployment to Google Cloud Platform |

## Tech Stack

- **Language:** Kotlin 1.9+
- **Framework:** Ktor 2.x (server-side)
- **Database:** H2 (development) / PostgreSQL (production)
- **ORM:** Exposed (JetBrains' Kotlin SQL library)
- **Templating:** Kotlinx.html / Thymeleaf
- **Build Tool:** Gradle with Kotlin DSL
- **IDE:** IntelliJ IDEA (Community Edition works great)

## Prerequisites

Before starting, ensure you have:

- [ ] **JDK 17+** installed ([Download from Oracle](https://www.oracle.com/java/technologies/downloads/))
- [ ] **IntelliJ IDEA Community Edition** (free) ([Download](https://www.jetbrains.com/idea/download/))
- [ ] **Git** for version control
- [ ] Basic programming knowledge (any language)

## Getting Started

### 1. Fork This Repository

1. Click the **Fork** button at the top right of this page
2. Name your fork **`taskboard-kotlin`** (this will be your portfolio project)
3. Clone your fork:

```bash
git clone https://github.com/YOUR_USERNAME/taskboard-kotlin.git
cd taskboard-kotlin
```

### 2. Open in IntelliJ IDEA

1. Open IntelliJ IDEA
2. Select **File → Open**
3. Navigate to your cloned `taskboard-kotlin` folder
4. Click **OK** and wait for Gradle sync to complete

### 3. Start Learning

1. Open **[LEARNING_GUIDE.md](./LEARNING_GUIDE.md)**
2. Begin with **Stage 1: Project Setup & Hello Ktor**
3. Work through each stage, committing your progress as you go

### Quick Run (after completing Stage 1)

```bash
# Run the application
./gradlew run

# Visit http://localhost:8080
```

## Project Structure

```
taskboard-kotlin/
├── src/
│   ├── main/
│   │   ├── kotlin/
│   │   │   └── com/taskboard/
│   │   │       ├── Application.kt      # Entry point
│   │   │       ├── plugins/            # Ktor plugins (routing, serialization, etc.)
│   │   │       ├── routes/             # HTTP route handlers
│   │   │       ├── models/             # Data classes and entities
│   │   │       ├── repositories/       # Data access layer
│   │   │       └── services/           # Business logic
│   │   └── resources/
│   │       ├── application.conf        # Configuration
│   │       ├── static/                 # CSS, JS, images
│   │       └── templates/              # HTML templates
│   └── test/
│       └── kotlin/                     # Test files
├── build.gradle.kts                    # Build configuration
├── settings.gradle.kts                 # Project settings
├── LEARNING_GUIDE.md                   # Step-by-step tutorial
├── GLOSSARY.md                         # Terminology and resources
└── README.md                           # This file
```

## Documentation

- **[LEARNING_GUIDE.md](./LEARNING_GUIDE.md)** - Complete step-by-step tutorial with explanations
- **[GLOSSARY.md](./GLOSSARY.md)** - Kotlin/Ktor terminology and useful links

## Running Locally

### Using Gradle

```bash
# Development mode with auto-reload
./gradlew run

# Build a JAR file
./gradlew build

# Run tests
./gradlew test
```

### Using IntelliJ IDEA

1. Open the project folder in IntelliJ
2. Wait for Gradle sync to complete
3. Navigate to `Application.kt`
4. Click the green play button next to `fun main()`

## Environment Configuration

Create a `.env` file for local development (not committed to git):

```env
DATABASE_URL=jdbc:h2:mem:taskboard;DB_CLOSE_DELAY=-1
JWT_SECRET=your-development-secret-key
PORT=8080
```

## Deployment

See [Stage 10 in the Learning Guide](./LEARNING_GUIDE.md#stage-10-deployment-to-google-cloud-platform) for detailed deployment instructions to Google Cloud Platform (Cloud Run).

## Contributing

This is a learning project! Feel free to:
- Report issues or suggest improvements
- Add additional learning stages
- Improve explanations for clarity

## License

MIT License - feel free to use this for your own learning and portfolio.

---

**Ready to start?** Open [LEARNING_GUIDE.md](./LEARNING_GUIDE.md) and begin your Kotlin journey!
