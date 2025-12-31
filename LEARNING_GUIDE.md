# TaskBoard Learning Guide

Welcome to your Kotlin learning journey! This guide will take you from zero to a deployed full-stack application. Each stage builds on the previous one, introducing new concepts while reinforcing what you've learned.

**How to use this guide:**
- Work through stages in order
- Type the code yourself (don't just copy-paste)
- Experiment and break things - that's how you learn
- Use the glossary when you encounter unfamiliar terms
- Commit your code after each stage

---

## Table of Contents

1. [Stage 1: Project Setup & Hello Ktor](#stage-1-project-setup--hello-ktor)
2. [Stage 2: Templating & Static Files](#stage-2-templating--static-files)
3. [Stage 3: Data Models & In-Memory Storage](#stage-3-data-models--in-memory-storage)
4. [Stage 4: Database Integration with Exposed](#stage-4-database-integration-with-exposed)
5. [Stage 5: User Authentication](#stage-5-user-authentication)
6. [Stage 6: RESTful API Design](#stage-6-restful-api-design)
7. [Stage 7: Interactive Frontend](#stage-7-interactive-frontend)
8. [Stage 8: Real-Time Updates with WebSockets](#stage-8-real-time-updates-with-websockets)
9. [Stage 9: Testing & CI/CD](#stage-9-testing--cicd)
10. [Stage 10: Deployment to Google Cloud Platform](#stage-10-deployment-to-google-cloud-platform)

---

## Stage 1: Project Setup & Hello Ktor

### Learning Objectives
- Set up a Kotlin project with Gradle
- Understand Ktor's architecture
- Create your first HTTP endpoint
- Run a development server

### 1.1 Creating the Project in IntelliJ

Since you've forked this repository, the project structure is already set up! Let's understand what each file does as we build them out.

> **Note:** IntelliJ IDEA Ultimate has a Ktor project generator plugin, but it's not available in the free Community Edition. This guide uses manual setup, which works in both editions and teaches you more about how the project is structured.

**Open Your Forked Project:**

1. Open IntelliJ IDEA
2. Select **File → Open**
3. Navigate to your cloned `taskboard-kotlin` folder
4. Click **OK** and wait for Gradle to sync (you'll see progress in the bottom status bar)

Now let's understand the key configuration files:

#### settings.gradle.kts

```kotlin
rootProject.name = "taskboard"
```

**What's happening here?**
- This file tells Gradle the name of our project
- `rootProject.name` sets the artifact name used when building

#### build.gradle.kts

```kotlin
plugins {
    kotlin("jvm") version "1.9.22"
    kotlin("plugin.serialization") version "1.9.22"
    id("io.ktor.plugin") version "2.3.7"
}

group = "com.taskboard"
version = "0.0.1"

application {
    mainClass.set("com.taskboard.ApplicationKt")

    val isDevelopment: Boolean = project.ext.has("development")
    applicationDefaultJvmArgs = listOf("-Dio.ktor.development=$isDevelopment")
}

repositories {
    mavenCentral()
}

dependencies {
    // Ktor Server
    implementation("io.ktor:ktor-server-core-jvm")
    implementation("io.ktor:ktor-server-netty-jvm")
    implementation("io.ktor:ktor-server-host-common-jvm")

    // Content Negotiation & Serialization
    implementation("io.ktor:ktor-server-content-negotiation-jvm")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm")

    // Static Content & Templating
    implementation("io.ktor:ktor-server-html-builder-jvm")
    implementation("io.ktor:ktor-server-status-pages-jvm")

    // Logging
    implementation("ch.qos.logback:logback-classic:1.4.14")

    // Testing
    testImplementation("io.ktor:ktor-server-tests-jvm")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:1.9.22")
}
```

**Understanding the build file:**

| Section | Purpose |
|---------|---------|
| `plugins` | Kotlin compiler and Ktor build tools |
| `group` | Your organization/package name (like Java packages) |
| `application` | Tells Gradle where your `main()` function lives |
| `repositories` | Where to download dependencies from |
| `dependencies` | Libraries your project needs |

**Key Kotlin Concept: `version "1.9.22"`**
In Kotlin DSL, this is an infix function call. It's equivalent to `version("1.9.22")`. Kotlin allows dropping parentheses for single-parameter functions when they're used in this "infix" style.

### 1.2 The Application Entry Point

Create the file `src/main/kotlin/com/taskboard/Application.kt`:

```kotlin
package com.taskboard

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::configureRouting)
        .start(wait = true)
}

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello, TaskBoard!")
        }
    }
}
```

**Breaking this down:**

```kotlin
package com.taskboard
```
Packages organize code and prevent naming conflicts. By convention, they match your directory structure.

```kotlin
import io.ktor.server.application.*
```
The `*` imports everything from that package. In production, you might import specific classes, but for learning, wildcards are fine.

```kotlin
fun main() {
```
This is Kotlin's entry point - like Java's `public static void main(String[] args)` but much cleaner.

```kotlin
embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::configureRouting)
```
- `embeddedServer` creates a web server
- `Netty` is the engine (handles low-level HTTP)
- `port = 8080` - named parameters make code readable
- `Application::configureRouting` is a function reference (like passing a callback)

```kotlin
fun Application.configureRouting() {
```
This is an **extension function** - one of Kotlin's most powerful features. It adds a new function to the `Application` class without modifying it. Inside this function, `this` refers to the Application instance.

```kotlin
routing {
    get("/") {
        call.respondText("Hello, TaskBoard!")
    }
}
```
This is a **DSL (Domain-Specific Language)**. Ktor uses Kotlin's lambda syntax to create readable route definitions. The curly braces define a lambda (anonymous function) that configures the routing.

### 1.3 Configuration with HOCON

Create `src/main/resources/application.conf`:

```hocon
ktor {
    deployment {
        port = 8080
        port = ${?PORT}
    }
    application {
        modules = [ com.taskboard.ApplicationKt.module ]
    }
    development = true
}
```

**What's HOCON?**
HOCON (Human-Optimized Config Object Notation) is a configuration format. The `${?PORT}` syntax means "use the PORT environment variable if it exists, otherwise use the default."

Now update `Application.kt` to use the config:

```kotlin
package com.taskboard

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    configureRouting()
}

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello, TaskBoard!")
        }

        get("/health") {
            call.respondText("OK")
        }
    }
}
```

### 1.4 Running Your Application

**In IntelliJ:**
1. Open `Application.kt`
2. Click the green play button (▶) in the gutter next to `fun main()`
3. Open your browser to `http://localhost:8080`

**From Terminal:**
```bash
./gradlew run
```

**You should see:**
- Terminal: Log messages showing the server starting
- Browser: "Hello, TaskBoard!"

### 1.5 Understanding the Request/Response Cycle

When you visit `http://localhost:8080`:

1. Browser sends HTTP GET request to `/`
2. Netty receives the raw bytes
3. Ktor's routing finds a matching route (`get("/")`)
4. Your lambda executes: `call.respondText("Hello, TaskBoard!")`
5. Response travels back to browser

The `call` object represents the current request/response pair. It's how you access request data and send responses.

### 1.6 Adding More Routes

Let's expand our routing to understand patterns better:

```kotlin
fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondText("Hello, TaskBoard!")
        }

        get("/health") {
            call.respondText("OK")
        }

        // Route with path parameter
        get("/greet/{name}") {
            val name = call.parameters["name"] ?: "World"
            call.respondText("Hello, $name!")
        }

        // Route grouping
        route("/api") {
            get("/version") {
                call.respondText("1.0.0")
            }
        }
    }
}
```

**New concepts:**

`call.parameters["name"]` - Extracts the `{name}` from the URL path

`?: "World"` - The **Elvis operator**. If the left side is null, use the right side instead. Named after Elvis's hair in emoticon form: `?:`

`"Hello, $name!"` - **String interpolation**. The `$name` is replaced with the variable's value. For expressions, use `${expression}`.

`route("/api") { }` - Groups routes under a common prefix. The version endpoint is now at `/api/version`.

### 1.7 Checkpoint

Test your application:
- `http://localhost:8080/` → "Hello, TaskBoard!"
- `http://localhost:8080/health` → "OK"
- `http://localhost:8080/greet/Kotlin` → "Hello, Kotlin!"
- `http://localhost:8080/api/version` → "1.0.0"

**Commit your progress:**
```bash
git init
git add .
git commit -m "Stage 1: Basic Ktor setup with routing"
```

---

## Stage 2: Templating & Static Files

### Learning Objectives
- Serve HTML pages using kotlinx.html
- Serve static files (CSS, JavaScript, images)
- Understand type-safe HTML building
- Create a basic page layout

### 2.1 Setting Up Static File Serving

First, let's configure Ktor to serve static files. Update your module:

```kotlin
// In Application.kt
import io.ktor.server.http.content.*

fun Application.module() {
    configureRouting()
}

fun Application.configureRouting() {
    routing {
        // Serve static files from resources/static
        staticResources("/static", "static")

        get("/") {
            call.respondText("Hello, TaskBoard!")
        }

        // ... other routes
    }
}
```

**What's happening:**
`staticResources("/static", "static")` maps URL path `/static/*` to files in `resources/static/` directory.

### 2.2 Creating Your First Stylesheet

Create `src/main/resources/static/css/styles.css`:

```css
/* CSS Reset and Base Styles */
*, *::before, *::after {
    box-sizing: border-box;
    margin: 0;
    padding: 0;
}

:root {
    --primary-color: #6366f1;
    --primary-hover: #4f46e5;
    --background: #f8fafc;
    --surface: #ffffff;
    --text-primary: #1e293b;
    --text-secondary: #64748b;
    --border: #e2e8f0;
    --shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
    --radius: 8px;
}

body {
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
    background-color: var(--background);
    color: var(--text-primary);
    line-height: 1.6;
}

/* Layout */
.container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 1rem;
}

/* Header */
.header {
    background: var(--surface);
    border-bottom: 1px solid var(--border);
    padding: 1rem 0;
    position: sticky;
    top: 0;
    z-index: 100;
}

.header-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.logo {
    font-size: 1.5rem;
    font-weight: 700;
    color: var(--primary-color);
    text-decoration: none;
}

/* Board Styles */
.board {
    display: flex;
    gap: 1rem;
    padding: 1.5rem 0;
    overflow-x: auto;
    min-height: calc(100vh - 80px);
}

.column {
    background: var(--surface);
    border-radius: var(--radius);
    box-shadow: var(--shadow);
    min-width: 300px;
    max-width: 300px;
    display: flex;
    flex-direction: column;
}

.column-header {
    padding: 1rem;
    border-bottom: 1px solid var(--border);
    font-weight: 600;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.column-content {
    padding: 0.5rem;
    flex: 1;
    overflow-y: auto;
}

/* Task Card */
.task-card {
    background: var(--surface);
    border: 1px solid var(--border);
    border-radius: var(--radius);
    padding: 1rem;
    margin-bottom: 0.5rem;
    cursor: grab;
    transition: box-shadow 0.2s, transform 0.2s;
}

.task-card:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
}

.task-card.dragging {
    opacity: 0.5;
    cursor: grabbing;
}

.task-title {
    font-weight: 500;
    margin-bottom: 0.5rem;
}

.task-description {
    font-size: 0.875rem;
    color: var(--text-secondary);
}

/* Buttons */
.btn {
    display: inline-flex;
    align-items: center;
    gap: 0.5rem;
    padding: 0.5rem 1rem;
    border: none;
    border-radius: var(--radius);
    font-size: 0.875rem;
    font-weight: 500;
    cursor: pointer;
    transition: background-color 0.2s;
}

.btn-primary {
    background: var(--primary-color);
    color: white;
}

.btn-primary:hover {
    background: var(--primary-hover);
}

.btn-ghost {
    background: transparent;
    color: var(--text-secondary);
}

.btn-ghost:hover {
    background: var(--border);
}

/* Forms */
.form-group {
    margin-bottom: 1rem;
}

.form-label {
    display: block;
    margin-bottom: 0.5rem;
    font-weight: 500;
}

.form-input {
    width: 100%;
    padding: 0.75rem;
    border: 1px solid var(--border);
    border-radius: var(--radius);
    font-size: 1rem;
}

.form-input:focus {
    outline: none;
    border-color: var(--primary-color);
    box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.1);
}

/* Utility Classes */
.text-center { text-align: center; }
.mt-1 { margin-top: 0.5rem; }
.mt-2 { margin-top: 1rem; }
.mt-4 { margin-top: 2rem; }
```

### 2.3 Type-Safe HTML with kotlinx.html

Kotlin has a powerful library for building HTML in a type-safe way. Instead of string concatenation (error-prone), you write Kotlin code that generates HTML.

First, create a new file for your HTML templates. Create `src/main/kotlin/com/taskboard/plugins/Templating.kt`:

```kotlin
package com.taskboard.plugins

import io.ktor.server.application.*
import io.ktor.server.html.*
import io.ktor.server.routing.*
import kotlinx.html.*

fun Application.configureTemplating() {
    routing {
        get("/") {
            call.respondHtml {
                head {
                    title("TaskBoard - Kanban Project Management")
                    meta(charset = "UTF-8")
                    meta(name = "viewport", content = "width=device-width, initial-scale=1.0")
                    link(rel = "stylesheet", href = "/static/css/styles.css")
                }
                body {
                    header("header") {
                        div("container header-content") {
                            a(href = "/", classes = "logo") {
                                +"TaskBoard"
                            }
                            nav {
                                a(href = "/login", classes = "btn btn-ghost") { +"Login" }
                                a(href = "/register", classes = "btn btn-primary") { +"Sign Up" }
                            }
                        }
                    }

                    main("container") {
                        div("board") {
                            // To Do Column
                            boardColumn("To Do", "todo") {
                                taskCard("Learn Kotlin basics", "Understanding val, var, and data classes")
                                taskCard("Set up Ktor project", "Configure Gradle and dependencies")
                            }

                            // In Progress Column
                            boardColumn("In Progress", "in-progress") {
                                taskCard("Build first endpoint", "Create a simple GET route")
                            }

                            // Done Column
                            boardColumn("Done", "done") {
                                taskCard("Install IntelliJ", "Download and configure IDE")
                            }
                        }
                    }

                    script(src = "/static/js/app.js") {}
                }
            }
        }
    }
}

// Extension functions for reusable components
private fun FlowContent.boardColumn(title: String, id: String, content: DIV.() -> Unit) {
    div("column") {
        this.id = id
        div("column-header") {
            span { +title }
            button(classes = "btn btn-ghost") { +"+" }
        }
        div("column-content") {
            content()
        }
    }
}

private fun FlowContent.taskCard(title: String, description: String) {
    div("task-card") {
        attributes["draggable"] = "true"
        div("task-title") { +title }
        div("task-description") { +description }
    }
}
```

**Understanding kotlinx.html:**

```kotlin
call.respondHtml {
    head {
        title("TaskBoard")
    }
}
```

This is a **DSL (Domain-Specific Language)** built with Kotlin's lambda-with-receiver feature. Each HTML tag is a function that takes a lambda where you define its content.

`+title` - The `+` (unary plus) operator is overloaded to add text content to elements. It's equivalent to `text(title)`.

```kotlin
private fun FlowContent.boardColumn(title: String, id: String, content: DIV.() -> Unit)
```
This is an extension function on `FlowContent` (a type that represents HTML elements that can contain other elements). The `content: DIV.() -> Unit` parameter is a lambda with `DIV` as its receiver - meaning inside that lambda, `this` is a `DIV` element.

**Why type-safe HTML?**
- Compile-time error checking (no typos in tag names)
- IDE autocomplete
- Refactoring support
- Reusable components as functions

### 2.4 Update Application.kt

Modify your `Application.kt` to use the new templating:

```kotlin
package com.taskboard

import com.taskboard.plugins.configureTemplating
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.http.content.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    configureRouting()
    configureTemplating()
}

fun Application.configureRouting() {
    routing {
        staticResources("/static", "static")

        get("/health") {
            call.respondText("OK")
        }

        get("/api/version") {
            call.respondText("1.0.0")
        }
    }
}
```

### 2.5 Adding Basic JavaScript

Create `src/main/resources/static/js/app.js`:

```javascript
// TaskBoard - Main Application Script
document.addEventListener('DOMContentLoaded', function() {
    console.log('TaskBoard initialized');

    // Basic drag and drop setup (we'll enhance this later)
    const cards = document.querySelectorAll('.task-card');
    const columns = document.querySelectorAll('.column-content');

    cards.forEach(card => {
        card.addEventListener('dragstart', handleDragStart);
        card.addEventListener('dragend', handleDragEnd);
    });

    columns.forEach(column => {
        column.addEventListener('dragover', handleDragOver);
        column.addEventListener('drop', handleDrop);
        column.addEventListener('dragenter', handleDragEnter);
        column.addEventListener('dragleave', handleDragLeave);
    });
});

let draggedCard = null;

function handleDragStart(e) {
    draggedCard = this;
    this.classList.add('dragging');
    e.dataTransfer.effectAllowed = 'move';
}

function handleDragEnd(e) {
    this.classList.remove('dragging');
    document.querySelectorAll('.column-content').forEach(col => {
        col.classList.remove('drag-over');
    });
}

function handleDragOver(e) {
    e.preventDefault();
    e.dataTransfer.dropEffect = 'move';
}

function handleDragEnter(e) {
    this.classList.add('drag-over');
}

function handleDragLeave(e) {
    this.classList.remove('drag-over');
}

function handleDrop(e) {
    e.preventDefault();
    if (draggedCard) {
        this.appendChild(draggedCard);
        this.classList.remove('drag-over');
    }
}
```

Add this CSS for the drag-over effect to your `styles.css`:

```css
/* Add to existing styles.css */
.column-content.drag-over {
    background: rgba(99, 102, 241, 0.1);
    border: 2px dashed var(--primary-color);
    border-radius: var(--radius);
}
```

### 2.6 Checkpoint

Run your application and visit `http://localhost:8080`. You should see:
- A styled header with logo and navigation
- Three columns: To Do, In Progress, Done
- Task cards you can drag between columns
- Hover effects on cards

**Commit your progress:**
```bash
git add .
git commit -m "Stage 2: HTML templating and static file serving"
```

---

## Stage 3: Data Models & In-Memory Storage

### Learning Objectives
- Create Kotlin data classes
- Understand immutability and copy()
- Build a simple repository pattern
- Handle CRUD operations

### 3.1 Understanding Kotlin Data Classes

Data classes are one of Kotlin's best features. They automatically generate:
- `equals()` / `hashCode()`
- `toString()`
- `copy()`
- Component functions for destructuring

Create `src/main/kotlin/com/taskboard/models/Task.kt`:

```kotlin
package com.taskboard.models

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val status: TaskStatus = TaskStatus.TODO,
    val position: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
enum class TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE
}
```

**Breaking this down:**

```kotlin
@Serializable
```
This annotation (from kotlinx.serialization) enables converting the class to/from JSON.

```kotlin
data class Task(...)
```
The `data` keyword tells Kotlin to generate utility methods.

```kotlin
val id: String = UUID.randomUUID().toString()
```
- `val` means immutable (cannot be reassigned)
- Default parameter values let you create tasks without specifying every field

**Working with data classes:**

```kotlin
// Creating instances
val task1 = Task(title = "Learn Kotlin")
val task2 = Task(title = "Build API", description = "Create REST endpoints", status = TaskStatus.IN_PROGRESS)

// The generated toString()
println(task1) // Task(id=xxx, title=Learn Kotlin, description=, status=TODO, ...)

// Creating modified copies (immutability!)
val updatedTask = task1.copy(status = TaskStatus.DONE)
// task1 is unchanged, updatedTask is a new instance

// Destructuring
val (id, title, description) = task1
println("Task: $title")
```

### 3.2 Creating a Board Model

Create `src/main/kotlin/com/taskboard/models/Board.kt`:

```kotlin
package com.taskboard.models

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Board(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val ownerId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class Column(
    val id: String = UUID.randomUUID().toString(),
    val boardId: String,
    val name: String,
    val position: Int,
    val color: String = "#6366f1"
)
```

### 3.3 The Repository Pattern

Repositories abstract data access. They let you swap storage implementations (in-memory → database) without changing your business logic.

Create `src/main/kotlin/com/taskboard/repositories/TaskRepository.kt`:

```kotlin
package com.taskboard.repositories

import com.taskboard.models.Task
import com.taskboard.models.TaskStatus
import java.util.concurrent.ConcurrentHashMap

class TaskRepository {
    // ConcurrentHashMap is thread-safe for web applications
    private val tasks = ConcurrentHashMap<String, Task>()

    // Initialize with sample data
    init {
        val sampleTasks = listOf(
            Task(title = "Learn Kotlin basics", description = "Understanding val, var, and data classes", status = TaskStatus.TODO, position = 0),
            Task(title = "Set up Ktor project", description = "Configure Gradle and dependencies", status = TaskStatus.TODO, position = 1),
            Task(title = "Build first endpoint", description = "Create a simple GET route", status = TaskStatus.IN_PROGRESS, position = 0),
            Task(title = "Install IntelliJ", description = "Download and configure IDE", status = TaskStatus.DONE, position = 0)
        )
        sampleTasks.forEach { tasks[it.id] = it }
    }

    fun findAll(): List<Task> = tasks.values.toList()

    fun findById(id: String): Task? = tasks[id]

    fun findByStatus(status: TaskStatus): List<Task> =
        tasks.values.filter { it.status == status }.sortedBy { it.position }

    fun create(task: Task): Task {
        tasks[task.id] = task
        return task
    }

    fun update(id: String, task: Task): Task? {
        if (!tasks.containsKey(id)) return null
        val updated = task.copy(id = id, updatedAt = System.currentTimeMillis())
        tasks[id] = updated
        return updated
    }

    fun delete(id: String): Boolean = tasks.remove(id) != null

    fun updateStatus(id: String, status: TaskStatus): Task? {
        val task = tasks[id] ?: return null
        val updated = task.copy(status = status, updatedAt = System.currentTimeMillis())
        tasks[id] = updated
        return updated
    }
}
```

**New Kotlin concepts:**

```kotlin
private val tasks = ConcurrentHashMap<String, Task>()
```
`ConcurrentHashMap` is thread-safe. Web servers handle multiple requests simultaneously, so we need thread-safe collections.

```kotlin
fun findAll(): List<Task> = tasks.values.toList()
```
Single-expression functions can use `=` instead of `{ return ... }`. This is idiomatic Kotlin.

```kotlin
fun findById(id: String): Task? = tasks[id]
```
The `?` means this returns a **nullable type**. Kotlin's null safety forces you to handle the "not found" case.

```kotlin
tasks.values.filter { it.status == status }.sortedBy { it.position }
```
- `filter` keeps items matching the condition
- `it` is the default parameter name in single-parameter lambdas
- `sortedBy` creates a new sorted list

### 3.4 Creating a Task Service

Services contain business logic. Create `src/main/kotlin/com/taskboard/services/TaskService.kt`:

```kotlin
package com.taskboard.services

import com.taskboard.models.Task
import com.taskboard.models.TaskStatus
import com.taskboard.repositories.TaskRepository

class TaskService(private val repository: TaskRepository) {

    fun getAllTasks(): List<Task> = repository.findAll()

    fun getTaskById(id: String): Task? = repository.findById(id)

    fun getTasksByStatus(status: TaskStatus): List<Task> = repository.findByStatus(status)

    fun getTasksGroupedByStatus(): Map<TaskStatus, List<Task>> =
        repository.findAll().groupBy { it.status }

    fun createTask(title: String, description: String = ""): Task {
        require(title.isNotBlank()) { "Task title cannot be blank" }
        val task = Task(title = title.trim(), description = description.trim())
        return repository.create(task)
    }

    fun updateTask(id: String, title: String?, description: String?, status: TaskStatus?): Task? {
        val existing = repository.findById(id) ?: return null
        val updated = existing.copy(
            title = title?.trim() ?: existing.title,
            description = description?.trim() ?: existing.description,
            status = status ?: existing.status
        )
        return repository.update(id, updated)
    }

    fun moveTask(id: String, newStatus: TaskStatus): Task? =
        repository.updateStatus(id, newStatus)

    fun deleteTask(id: String): Boolean = repository.delete(id)
}
```

**New concepts:**

```kotlin
class TaskService(private val repository: TaskRepository)
```
This is a **primary constructor**. Kotlin lets you declare constructor parameters and properties in one place. `private val` makes it an immutable private property.

```kotlin
require(title.isNotBlank()) { "Task title cannot be blank" }
```
`require` throws `IllegalArgumentException` if the condition is false. It's for validating arguments.

```kotlin
title?.trim() ?: existing.title
```
- `title?` - null-safe access (if title is null, returns null)
- `.trim()` - only called if title isn't null
- `?: existing.title` - if result is null, use existing.title

### 3.5 Dependency Injection Setup

For now, we'll use simple manual dependency injection. Create `src/main/kotlin/com/taskboard/plugins/DependencyInjection.kt`:

```kotlin
package com.taskboard.plugins

import com.taskboard.repositories.TaskRepository
import com.taskboard.services.TaskService

object ServiceLocator {
    val taskRepository: TaskRepository by lazy { TaskRepository() }
    val taskService: TaskService by lazy { TaskService(taskRepository) }
}
```

**Why `object`?**
`object` declares a singleton - a class with exactly one instance. Perfect for our service locator.

**Why `by lazy`?**
`lazy` delays initialization until first access. This is useful when initialization is expensive or has dependencies.

### 3.6 Updating Routes to Use Real Data

Update `src/main/kotlin/com/taskboard/plugins/Templating.kt`:

```kotlin
package com.taskboard.plugins

import com.taskboard.models.TaskStatus
import com.taskboard.models.Task
import io.ktor.server.application.*
import io.ktor.server.html.*
import io.ktor.server.routing.*
import kotlinx.html.*

fun Application.configureTemplating() {
    routing {
        get("/") {
            val tasksByStatus = ServiceLocator.taskService.getTasksGroupedByStatus()

            call.respondHtml {
                head {
                    title("TaskBoard - Kanban Project Management")
                    meta(charset = "UTF-8")
                    meta(name = "viewport", content = "width=device-width, initial-scale=1.0")
                    link(rel = "stylesheet", href = "/static/css/styles.css")
                }
                body {
                    header("header") {
                        div("container header-content") {
                            a(href = "/", classes = "logo") { +"TaskBoard" }
                            nav {
                                a(href = "/login", classes = "btn btn-ghost") { +"Login" }
                                a(href = "/register", classes = "btn btn-primary") { +"Sign Up" }
                            }
                        }
                    }

                    main("container") {
                        div("board") {
                            boardColumn("To Do", "todo", TaskStatus.TODO, tasksByStatus)
                            boardColumn("In Progress", "in-progress", TaskStatus.IN_PROGRESS, tasksByStatus)
                            boardColumn("Done", "done", TaskStatus.DONE, tasksByStatus)
                        }
                    }

                    script(src = "/static/js/app.js") {}
                }
            }
        }
    }
}

private fun FlowContent.boardColumn(
    title: String,
    id: String,
    status: TaskStatus,
    tasksByStatus: Map<TaskStatus, List<Task>>
) {
    val tasks = tasksByStatus[status] ?: emptyList()

    div("column") {
        this.id = id
        attributes["data-status"] = status.name

        div("column-header") {
            span { +title }
            span("task-count") { +"(${tasks.size})" }
            button(classes = "btn btn-ghost add-task-btn") {
                attributes["data-status"] = status.name
                +"+"
            }
        }
        div("column-content") {
            tasks.forEach { task ->
                div("task-card") {
                    this.id = "task-${task.id}"
                    attributes["draggable"] = "true"
                    attributes["data-task-id"] = task.id

                    div("task-title") { +task.title }
                    if (task.description.isNotEmpty()) {
                        div("task-description") { +task.description }
                    }
                }
            }
        }
    }
}
```

### 3.7 Checkpoint

Run your application. The board should now display tasks from the repository. Dragging still works visually, but doesn't persist (that's next!).

**Commit:**
```bash
git add .
git commit -m "Stage 3: Data models and in-memory repository"
```

---

## Stage 4: Database Integration with Exposed

### Learning Objectives
- Set up Exposed ORM with Kotlin
- Create database tables and schemas
- Perform database CRUD operations
- Handle database migrations

### 4.1 Adding Database Dependencies

Update your `build.gradle.kts` to add Exposed and H2:

```kotlin
dependencies {
    // ... existing dependencies ...

    // Database
    implementation("org.jetbrains.exposed:exposed-core:0.45.0")
    implementation("org.jetbrains.exposed:exposed-dao:0.45.0")
    implementation("org.jetbrains.exposed:exposed-jdbc:0.45.0")
    implementation("org.jetbrains.exposed:exposed-java-time:0.45.0")

    // H2 Database (embedded, for development)
    implementation("com.h2database:h2:2.2.224")

    // HikariCP (connection pooling)
    implementation("com.zaxxer:HikariCP:5.1.0")

    // PostgreSQL (for production)
    implementation("org.postgresql:postgresql:42.7.1")
}
```

Sync Gradle after updating.

### 4.2 Understanding Exposed

Exposed is JetBrains' SQL library for Kotlin. It offers two APIs:
- **DSL** - Type-safe SQL builder (we'll use this)
- **DAO** - Object-relational mapping

Create `src/main/kotlin/com/taskboard/database/DatabaseSchema.kt`:

```kotlin
package com.taskboard.database

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant

// Users table
object Users : Table("users") {
    val id = varchar("id", 36)
    val email = varchar("email", 255).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val displayName = varchar("display_name", 100)
    val createdAt = timestamp("created_at").default(Instant.now())

    override val primaryKey = PrimaryKey(id)
}

// Boards table
object Boards : Table("boards") {
    val id = varchar("id", 36)
    val name = varchar("name", 100)
    val description = text("description").default("")
    val ownerId = varchar("owner_id", 36).references(Users.id)
    val createdAt = timestamp("created_at").default(Instant.now())

    override val primaryKey = PrimaryKey(id)
}

// Columns table
object Columns : Table("columns") {
    val id = varchar("id", 36)
    val boardId = varchar("board_id", 36).references(Boards.id)
    val name = varchar("name", 50)
    val position = integer("position")
    val color = varchar("color", 7).default("#6366f1")

    override val primaryKey = PrimaryKey(id)
}

// Tasks table
object Tasks : Table("tasks") {
    val id = varchar("id", 36)
    val title = varchar("title", 200)
    val description = text("description").default("")
    val status = varchar("status", 20).default("TODO")
    val position = integer("position").default(0)
    val columnId = varchar("column_id", 36).references(Columns.id).nullable()
    val createdAt = timestamp("created_at").default(Instant.now())
    val updatedAt = timestamp("updated_at").default(Instant.now())

    override val primaryKey = PrimaryKey(id)
}
```

**Understanding the schema definition:**

```kotlin
object Users : Table("users")
```
`object` creates a singleton that represents the database table. The string "users" is the actual table name.

```kotlin
val email = varchar("email", 255).uniqueIndex()
```
- `varchar("email", 255)` - column named "email", max 255 chars
- `.uniqueIndex()` - creates a unique index for fast lookups

```kotlin
val ownerId = varchar("owner_id", 36).references(Users.id)
```
Creates a foreign key relationship to the Users table.

### 4.3 Database Configuration

Create `src/main/kotlin/com/taskboard/database/DatabaseFactory.kt`:

```kotlin
package com.taskboard.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {

    fun init() {
        val driverClassName = System.getenv("DB_DRIVER") ?: "org.h2.Driver"
        val jdbcUrl = System.getenv("DATABASE_URL") ?: "jdbc:h2:mem:taskboard;DB_CLOSE_DELAY=-1"
        val dbUser = System.getenv("DB_USER") ?: "sa"
        val dbPassword = System.getenv("DB_PASSWORD") ?: ""

        val dataSource = createHikariDataSource(driverClassName, jdbcUrl, dbUser, dbPassword)
        Database.connect(dataSource)

        // Create tables
        transaction {
            SchemaUtils.create(Users, Boards, Columns, Tasks)
        }

        // Seed sample data if needed
        seedSampleData()
    }

    private fun createHikariDataSource(
        driverClassName: String,
        jdbcUrl: String,
        user: String,
        password: String
    ): HikariDataSource {
        val config = HikariConfig().apply {
            this.driverClassName = driverClassName
            this.jdbcURL = jdbcUrl
            this.username = user
            this.password = password
            maximumPoolSize = 10
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }
        return HikariDataSource(config)
    }

    private fun seedSampleData() {
        transaction {
            // Check if we already have data
            val existingTasks = Tasks.select(Tasks.id).count()
            if (existingTasks > 0) return@transaction

            // For now, create tasks without user association (we'll add auth later)
            val sampleTasks = listOf(
                Triple("Learn Kotlin basics", "Understanding val, var, and data classes", "TODO"),
                Triple("Set up Ktor project", "Configure Gradle and dependencies", "TODO"),
                Triple("Build first endpoint", "Create a simple GET route", "IN_PROGRESS"),
                Triple("Install IntelliJ", "Download and configure IDE", "DONE")
            )

            sampleTasks.forEachIndexed { index, (title, description, status) ->
                Tasks.insert {
                    it[id] = java.util.UUID.randomUUID().toString()
                    it[Tasks.title] = title
                    it[Tasks.description] = description
                    it[Tasks.status] = status
                    it[position] = index
                }
            }
        }
    }
}
```

**Key concepts:**

```kotlin
HikariConfig().apply { ... }
```
`apply` is a scope function. It executes the block with `this` as the receiver and returns `this`. Perfect for configuration objects.

```kotlin
transaction { ... }
```
All database operations must be inside a `transaction` block. This ensures atomicity.

### 4.4 Updating the Repository

Now let's update our TaskRepository to use the database. Update `src/main/kotlin/com/taskboard/repositories/TaskRepository.kt`:

```kotlin
package com.taskboard.repositories

import com.taskboard.database.Tasks
import com.taskboard.models.Task
import com.taskboard.models.TaskStatus
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant
import java.util.UUID

class TaskRepository {

    fun findAll(): List<Task> = transaction {
        Tasks.selectAll()
            .map { it.toTask() }
    }

    fun findById(id: String): Task? = transaction {
        Tasks.selectAll()
            .where { Tasks.id eq id }
            .map { it.toTask() }
            .singleOrNull()
    }

    fun findByStatus(status: TaskStatus): List<Task> = transaction {
        Tasks.selectAll()
            .where { Tasks.status eq status.name }
            .orderBy(Tasks.position)
            .map { it.toTask() }
    }

    fun create(task: Task): Task = transaction {
        Tasks.insert {
            it[id] = task.id
            it[title] = task.title
            it[description] = task.description
            it[status] = task.status.name
            it[position] = task.position
            it[createdAt] = Instant.ofEpochMilli(task.createdAt)
            it[updatedAt] = Instant.ofEpochMilli(task.updatedAt)
        }
        task
    }

    fun update(id: String, task: Task): Task? = transaction {
        val updated = Tasks.update({ Tasks.id eq id }) {
            it[title] = task.title
            it[description] = task.description
            it[status] = task.status.name
            it[position] = task.position
            it[updatedAt] = Instant.now()
        }
        if (updated > 0) findById(id) else null
    }

    fun delete(id: String): Boolean = transaction {
        Tasks.deleteWhere { Tasks.id eq id } > 0
    }

    fun updateStatus(id: String, status: TaskStatus): Task? = transaction {
        val updated = Tasks.update({ Tasks.id eq id }) {
            it[Tasks.status] = status.name
            it[updatedAt] = Instant.now()
        }
        if (updated > 0) findById(id) else null
    }

    // Extension function to convert ResultRow to Task
    private fun ResultRow.toTask(): Task = Task(
        id = this[Tasks.id],
        title = this[Tasks.title],
        description = this[Tasks.description],
        status = TaskStatus.valueOf(this[Tasks.status]),
        position = this[Tasks.position],
        createdAt = this[Tasks.createdAt].toEpochMilli(),
        updatedAt = this[Tasks.updatedAt].toEpochMilli()
    )
}
```

### 4.5 Initialize Database on Startup

Update `src/main/kotlin/com/taskboard/Application.kt`:

```kotlin
package com.taskboard

import com.taskboard.database.DatabaseFactory
import com.taskboard.plugins.configureTemplating
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.http.content.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // Initialize database
    DatabaseFactory.init()

    configureRouting()
    configureTemplating()
}

fun Application.configureRouting() {
    routing {
        staticResources("/static", "static")

        get("/health") {
            call.respondText("OK")
        }

        get("/api/version") {
            call.respondText("1.0.0")
        }
    }
}
```

### 4.6 Testing the Database

Run your application. The H2 in-memory database will:
1. Create all tables automatically
2. Seed sample data
3. Serve tasks from the database

The board should look the same, but now data comes from the database!

### 4.7 Checkpoint

**Commit:**
```bash
git add .
git commit -m "Stage 4: Database integration with Exposed ORM"
```

---

## Stage 5: User Authentication

### Learning Objectives
- Implement secure password hashing
- Create JWT tokens for authentication
- Set up session management
- Protect routes with authentication

### 5.1 Adding Authentication Dependencies

Update `build.gradle.kts`:

```kotlin
dependencies {
    // ... existing dependencies ...

    // Authentication
    implementation("io.ktor:ktor-server-auth-jvm")
    implementation("io.ktor:ktor-server-auth-jwt-jvm")
    implementation("io.ktor:ktor-server-sessions-jvm")

    // Password hashing
    implementation("at.favre.lib:bcrypt:0.10.2")
}
```

### 5.2 User Model and Repository

Create `src/main/kotlin/com/taskboard/models/User.kt`:

```kotlin
package com.taskboard.models

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val email: String,
    val displayName: String,
    val createdAt: Long = System.currentTimeMillis()
)

// Never serialize passwords!
data class UserCredentials(
    val id: String,
    val email: String,
    val passwordHash: String,
    val displayName: String
)
```

Create `src/main/kotlin/com/taskboard/repositories/UserRepository.kt`:

```kotlin
package com.taskboard.repositories

import com.taskboard.database.Users
import com.taskboard.models.User
import com.taskboard.models.UserCredentials
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.Instant
import java.util.UUID

class UserRepository {

    fun findById(id: String): User? = transaction {
        Users.selectAll()
            .where { Users.id eq id }
            .map { it.toUser() }
            .singleOrNull()
    }

    fun findByEmail(email: String): UserCredentials? = transaction {
        Users.selectAll()
            .where { Users.email eq email.lowercase() }
            .map { it.toUserCredentials() }
            .singleOrNull()
    }

    fun emailExists(email: String): Boolean = transaction {
        Users.selectAll()
            .where { Users.email eq email.lowercase() }
            .count() > 0
    }

    fun create(email: String, passwordHash: String, displayName: String): User = transaction {
        val userId = UUID.randomUUID().toString()
        val now = Instant.now()

        Users.insert {
            it[id] = userId
            it[Users.email] = email.lowercase()
            it[Users.passwordHash] = passwordHash
            it[Users.displayName] = displayName
            it[createdAt] = now
        }

        User(
            id = userId,
            email = email.lowercase(),
            displayName = displayName,
            createdAt = now.toEpochMilli()
        )
    }

    private fun ResultRow.toUser(): User = User(
        id = this[Users.id],
        email = this[Users.email],
        displayName = this[Users.displayName],
        createdAt = this[Users.createdAt].toEpochMilli()
    )

    private fun ResultRow.toUserCredentials(): UserCredentials = UserCredentials(
        id = this[Users.id],
        email = this[Users.email],
        passwordHash = this[Users.passwordHash],
        displayName = this[Users.displayName]
    )
}
```

### 5.3 Authentication Service

Create `src/main/kotlin/com/taskboard/services/AuthService.kt`:

```kotlin
package com.taskboard.services

import at.favre.lib.crypto.bcrypt.BCrypt
import com.taskboard.models.User
import com.taskboard.repositories.UserRepository

class AuthService(private val userRepository: UserRepository) {

    fun register(email: String, password: String, displayName: String): Result<User> {
        // Validation
        if (!isValidEmail(email)) {
            return Result.failure(IllegalArgumentException("Invalid email format"))
        }

        if (password.length < 8) {
            return Result.failure(IllegalArgumentException("Password must be at least 8 characters"))
        }

        if (userRepository.emailExists(email)) {
            return Result.failure(IllegalArgumentException("Email already registered"))
        }

        // Hash password with BCrypt
        val passwordHash = BCrypt.withDefaults().hashToString(12, password.toCharArray())

        val user = userRepository.create(
            email = email,
            passwordHash = passwordHash,
            displayName = displayName.ifBlank { email.substringBefore("@") }
        )

        return Result.success(user)
    }

    fun authenticate(email: String, password: String): User? {
        val credentials = userRepository.findByEmail(email) ?: return null

        val result = BCrypt.verifyer().verify(password.toCharArray(), credentials.passwordHash)
        if (!result.verified) return null

        return userRepository.findById(credentials.id)
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        return emailRegex.matches(email)
    }
}
```

**New concepts:**

```kotlin
fun register(...): Result<User>
```
`Result<T>` is Kotlin's way of representing success/failure without exceptions. Use it for operations that can fail in expected ways.

```kotlin
BCrypt.withDefaults().hashToString(12, password.toCharArray())
```
BCrypt is a secure password hashing algorithm. The `12` is the cost factor (2^12 iterations). Never store plain passwords!

### 5.4 JWT Configuration

Create `src/main/kotlin/com/taskboard/plugins/Authentication.kt`:

```kotlin
package com.taskboard.plugins

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.taskboard.models.User
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import io.ktor.server.sessions.*
import java.util.*

// Session data class
data class UserSession(val userId: String, val email: String) : Principal

object JwtConfig {
    private val secret = System.getenv("JWT_SECRET") ?: "development-secret-change-in-production"
    private val issuer = System.getenv("JWT_ISSUER") ?: "taskboard"
    private val audience = System.getenv("JWT_AUDIENCE") ?: "taskboard-users"
    private val validityInMs = 7 * 24 * 60 * 60 * 1000L // 7 days

    private val algorithm = Algorithm.HMAC256(secret)

    val verifier = JWT
        .require(algorithm)
        .withAudience(audience)
        .withIssuer(issuer)
        .build()

    fun generateToken(user: User): String = JWT.create()
        .withSubject(user.id)
        .withAudience(audience)
        .withIssuer(issuer)
        .withClaim("email", user.email)
        .withClaim("displayName", user.displayName)
        .withExpiresAt(Date(System.currentTimeMillis() + validityInMs))
        .sign(algorithm)
}

fun Application.configureAuthentication() {
    install(Sessions) {
        cookie<UserSession>("user_session") {
            cookie.path = "/"
            cookie.maxAgeInSeconds = 7 * 24 * 60 * 60 // 7 days
            cookie.httpOnly = true
            // Enable in production with HTTPS:
            // cookie.secure = true
        }
    }

    install(Authentication) {
        // JWT authentication for API
        jwt("auth-jwt") {
            realm = "TaskBoard"
            verifier(JwtConfig.verifier)
            validate { credential ->
                val userId = credential.payload.subject
                val email = credential.payload.getClaim("email").asString()
                if (userId != null && email != null) {
                    UserSession(userId, email)
                } else null
            }
            challenge { _, _ ->
                call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid or expired token"))
            }
        }

        // Session authentication for web pages
        session<UserSession>("auth-session") {
            validate { session ->
                session // Return the session as the principal if it exists
            }
            challenge {
                call.respondRedirect("/login")
            }
        }
    }
}
```

### 5.5 Authentication Routes

Create `src/main/kotlin/com/taskboard/routes/AuthRoutes.kt`:

```kotlin
package com.taskboard.routes

import com.taskboard.plugins.JwtConfig
import com.taskboard.plugins.ServiceLocator
import com.taskboard.plugins.UserSession
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.html.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.sessions.*
import kotlinx.html.*
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRequest(val email: String, val password: String, val displayName: String = "")

@Serializable
data class AuthResponse(val token: String, val user: UserResponse)

@Serializable
data class UserResponse(val id: String, val email: String, val displayName: String)

fun Route.authRoutes() {
    val authService = ServiceLocator.authService

    // Login page
    get("/login") {
        call.respondHtml {
            authPage("Login") {
                form(action = "/login", method = FormMethod.post, classes = "auth-form") {
                    div("form-group") {
                        label("form-label") {
                            htmlFor = "email"
                            +"Email"
                        }
                        input(type = InputType.email, name = "email", classes = "form-input") {
                            id = "email"
                            required = true
                            placeholder = "you@example.com"
                        }
                    }
                    div("form-group") {
                        label("form-label") {
                            htmlFor = "password"
                            +"Password"
                        }
                        input(type = InputType.password, name = "password", classes = "form-input") {
                            id = "password"
                            required = true
                            minLength = "8"
                        }
                    }
                    button(type = ButtonType.submit, classes = "btn btn-primary btn-full") {
                        +"Sign In"
                    }
                }
                p("auth-switch") {
                    +"Don't have an account? "
                    a(href = "/register") { +"Sign up" }
                }
            }
        }
    }

    // Register page
    get("/register") {
        call.respondHtml {
            authPage("Sign Up") {
                form(action = "/register", method = FormMethod.post, classes = "auth-form") {
                    div("form-group") {
                        label("form-label") {
                            htmlFor = "displayName"
                            +"Display Name"
                        }
                        input(type = InputType.text, name = "displayName", classes = "form-input") {
                            id = "displayName"
                            placeholder = "John Doe"
                        }
                    }
                    div("form-group") {
                        label("form-label") {
                            htmlFor = "email"
                            +"Email"
                        }
                        input(type = InputType.email, name = "email", classes = "form-input") {
                            id = "email"
                            required = true
                            placeholder = "you@example.com"
                        }
                    }
                    div("form-group") {
                        label("form-label") {
                            htmlFor = "password"
                            +"Password"
                        }
                        input(type = InputType.password, name = "password", classes = "form-input") {
                            id = "password"
                            required = true
                            minLength = "8"
                            placeholder = "At least 8 characters"
                        }
                    }
                    button(type = ButtonType.submit, classes = "btn btn-primary btn-full") {
                        +"Create Account"
                    }
                }
                p("auth-switch") {
                    +"Already have an account? "
                    a(href = "/login") { +"Sign in" }
                }
            }
        }
    }

    // Handle login form submission
    post("/login") {
        val params = call.receiveParameters()
        val email = params["email"] ?: return@post call.respondRedirect("/login?error=missing_email")
        val password = params["password"] ?: return@post call.respondRedirect("/login?error=missing_password")

        val user = authService.authenticate(email, password)
        if (user == null) {
            call.respondRedirect("/login?error=invalid_credentials")
            return@post
        }

        // Create session
        call.sessions.set(UserSession(user.id, user.email))
        call.respondRedirect("/")
    }

    // Handle register form submission
    post("/register") {
        val params = call.receiveParameters()
        val email = params["email"] ?: return@post call.respondRedirect("/register?error=missing_email")
        val password = params["password"] ?: return@post call.respondRedirect("/register?error=missing_password")
        val displayName = params["displayName"] ?: ""

        val result = authService.register(email, password, displayName)
        result.fold(
            onSuccess = { user ->
                call.sessions.set(UserSession(user.id, user.email))
                call.respondRedirect("/")
            },
            onFailure = { error ->
                call.respondRedirect("/register?error=${error.message}")
            }
        )
    }

    // Logout
    get("/logout") {
        call.sessions.clear<UserSession>()
        call.respondRedirect("/login")
    }

    // API endpoints for JWT authentication
    route("/api/auth") {
        post("/login") {
            val request = call.receive<LoginRequest>()
            val user = authService.authenticate(request.email, request.password)

            if (user == null) {
                call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid credentials"))
                return@post
            }

            val token = JwtConfig.generateToken(user)
            call.respond(AuthResponse(
                token = token,
                user = UserResponse(user.id, user.email, user.displayName)
            ))
        }

        post("/register") {
            val request = call.receive<RegisterRequest>()

            authService.register(request.email, request.password, request.displayName).fold(
                onSuccess = { user ->
                    val token = JwtConfig.generateToken(user)
                    call.respond(HttpStatusCode.Created, AuthResponse(
                        token = token,
                        user = UserResponse(user.id, user.email, user.displayName)
                    ))
                },
                onFailure = { error ->
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to error.message))
                }
            )
        }
    }
}

// Reusable auth page template
private fun HTML.authPage(title: String, content: DIV.() -> Unit) {
    head {
        title("$title - TaskBoard")
        meta(charset = "UTF-8")
        meta(name = "viewport", content = "width=device-width, initial-scale=1.0")
        link(rel = "stylesheet", href = "/static/css/styles.css")
        style {
            unsafe {
                +"""
                .auth-container {
                    min-height: 100vh;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    padding: 1rem;
                }
                .auth-card {
                    background: var(--surface);
                    border-radius: var(--radius);
                    box-shadow: var(--shadow);
                    padding: 2rem;
                    width: 100%;
                    max-width: 400px;
                }
                .auth-title {
                    text-align: center;
                    margin-bottom: 2rem;
                }
                .auth-form { margin-bottom: 1rem; }
                .btn-full { width: 100%; justify-content: center; }
                .auth-switch { text-align: center; color: var(--text-secondary); }
                .auth-switch a { color: var(--primary-color); }
                """.trimIndent()
            }
        }
    }
    body {
        div("auth-container") {
            div("auth-card") {
                h1("auth-title") { +title }
                content()
            }
        }
    }
}
```

### 5.6 Update Service Locator

Update `src/main/kotlin/com/taskboard/plugins/DependencyInjection.kt`:

```kotlin
package com.taskboard.plugins

import com.taskboard.repositories.TaskRepository
import com.taskboard.repositories.UserRepository
import com.taskboard.services.AuthService
import com.taskboard.services.TaskService

object ServiceLocator {
    val taskRepository: TaskRepository by lazy { TaskRepository() }
    val userRepository: UserRepository by lazy { UserRepository() }

    val taskService: TaskService by lazy { TaskService(taskRepository) }
    val authService: AuthService by lazy { AuthService(userRepository) }
}
```

### 5.7 Update Application

Update `src/main/kotlin/com/taskboard/Application.kt`:

```kotlin
package com.taskboard

import com.taskboard.database.DatabaseFactory
import com.taskboard.plugins.configureAuthentication
import com.taskboard.plugins.configureTemplating
import com.taskboard.routes.authRoutes
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.http.content.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // Initialize database
    DatabaseFactory.init()

    // Install plugins
    install(ContentNegotiation) {
        json()
    }

    configureAuthentication()
    configureRouting()
    configureTemplating()
}

fun Application.configureRouting() {
    routing {
        staticResources("/static", "static")

        get("/health") {
            call.respondText("OK")
        }

        get("/api/version") {
            call.respondText("1.0.0")
        }

        authRoutes()
    }
}
```

### 5.8 Checkpoint

Test authentication:
1. Visit `/register` and create an account
2. Visit `/login` and sign in
3. You should be redirected to the board

**Commit:**
```bash
git add .
git commit -m "Stage 5: User authentication with JWT and sessions"
```

---

## Stage 6: RESTful API Design

### Learning Objectives
- Design RESTful API endpoints
- Handle JSON serialization
- Implement proper HTTP status codes
- Secure API routes with authentication

### 6.1 API Design Principles

REST APIs should:
- Use nouns for resources (`/api/tasks`, not `/api/getTasks`)
- Use HTTP methods for actions (GET, POST, PUT, DELETE)
- Return appropriate status codes
- Be consistent and predictable

### 6.2 Task API Routes

Create `src/main/kotlin/com/taskboard/routes/TaskRoutes.kt`:

```kotlin
package com.taskboard.routes

import com.taskboard.models.TaskStatus
import com.taskboard.plugins.ServiceLocator
import com.taskboard.plugins.UserSession
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class CreateTaskRequest(
    val title: String,
    val description: String = ""
)

@Serializable
data class UpdateTaskRequest(
    val title: String? = null,
    val description: String? = null,
    val status: String? = null
)

@Serializable
data class MoveTaskRequest(
    val status: String
)

@Serializable
data class TaskResponse(
    val id: String,
    val title: String,
    val description: String,
    val status: String,
    val position: Int,
    val createdAt: Long,
    val updatedAt: Long
)

fun Route.taskRoutes() {
    val taskService = ServiceLocator.taskService

    route("/api/tasks") {
        // GET /api/tasks - List all tasks
        get {
            val tasks = taskService.getAllTasks()
            call.respond(tasks.map { it.toResponse() })
        }

        // GET /api/tasks/grouped - Get tasks grouped by status
        get("/grouped") {
            val grouped = taskService.getTasksGroupedByStatus()
            val response = grouped.mapKeys { it.key.name }.mapValues { entry ->
                entry.value.map { it.toResponse() }
            }
            call.respond(response)
        }

        // GET /api/tasks/{id} - Get single task
        get("/{id}") {
            val id = call.parameters["id"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing task ID"))

            val task = taskService.getTaskById(id)
                ?: return@get call.respond(HttpStatusCode.NotFound, mapOf("error" to "Task not found"))

            call.respond(task.toResponse())
        }

        // POST /api/tasks - Create new task
        post {
            val request = call.receive<CreateTaskRequest>()

            if (request.title.isBlank()) {
                return@post call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Title is required"))
            }

            val task = taskService.createTask(request.title, request.description)
            call.respond(HttpStatusCode.Created, task.toResponse())
        }

        // PUT /api/tasks/{id} - Update task
        put("/{id}") {
            val id = call.parameters["id"]
                ?: return@put call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing task ID"))

            val request = call.receive<UpdateTaskRequest>()
            val status = request.status?.let {
                try { TaskStatus.valueOf(it) } catch (e: Exception) { null }
            }

            val updated = taskService.updateTask(id, request.title, request.description, status)
                ?: return@put call.respond(HttpStatusCode.NotFound, mapOf("error" to "Task not found"))

            call.respond(updated.toResponse())
        }

        // PATCH /api/tasks/{id}/move - Move task to different status
        patch("/{id}/move") {
            val id = call.parameters["id"]
                ?: return@patch call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing task ID"))

            val request = call.receive<MoveTaskRequest>()
            val status = try {
                TaskStatus.valueOf(request.status)
            } catch (e: Exception) {
                return@patch call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid status"))
            }

            val updated = taskService.moveTask(id, status)
                ?: return@patch call.respond(HttpStatusCode.NotFound, mapOf("error" to "Task not found"))

            call.respond(updated.toResponse())
        }

        // DELETE /api/tasks/{id} - Delete task
        delete("/{id}") {
            val id = call.parameters["id"]
                ?: return@delete call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Missing task ID"))

            val deleted = taskService.deleteTask(id)
            if (deleted) {
                call.respond(HttpStatusCode.NoContent)
            } else {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Task not found"))
            }
        }
    }
}

// Extension function to convert Task to TaskResponse
private fun com.taskboard.models.Task.toResponse() = TaskResponse(
    id = id,
    title = title,
    description = description,
    status = status.name,
    position = position,
    createdAt = createdAt,
    updatedAt = updatedAt
)
```

### 6.3 Add Protected API Routes

For routes requiring authentication, wrap them with `authenticate`:

```kotlin
// In taskRoutes() - wrap POST, PUT, PATCH, DELETE with auth
authenticate("auth-jwt") {
    post {
        // ... create task
    }

    put("/{id}") {
        // ... update task
    }

    // etc.
}
```

### 6.4 Update Application Routes

Update `Application.kt` to include task routes:

```kotlin
fun Application.configureRouting() {
    routing {
        staticResources("/static", "static")

        get("/health") {
            call.respondText("OK")
        }

        authRoutes()
        taskRoutes()
    }
}
```

### 6.5 Testing Your API

Use curl or a tool like Postman:

```bash
# List all tasks
curl http://localhost:8080/api/tasks

# Get grouped tasks
curl http://localhost:8080/api/tasks/grouped

# Create a task
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "New Task", "description": "My description"}'

# Update a task
curl -X PUT http://localhost:8080/api/tasks/{id} \
  -H "Content-Type: application/json" \
  -d '{"title": "Updated Title"}'

# Move a task
curl -X PATCH http://localhost:8080/api/tasks/{id}/move \
  -H "Content-Type: application/json" \
  -d '{"status": "DONE"}'

# Delete a task
curl -X DELETE http://localhost:8080/api/tasks/{id}
```

### 6.6 Checkpoint

**Commit:**
```bash
git add .
git commit -m "Stage 6: RESTful API for tasks"
```

---

## Stage 7: Interactive Frontend

### Learning Objectives
- Make the board interactive with JavaScript
- Implement drag-and-drop with API persistence
- Add task creation and editing modals
- Handle errors gracefully

### 7.1 Enhanced JavaScript

Update `src/main/resources/static/js/app.js`:

```javascript
// TaskBoard - Enhanced Interactive Application
class TaskBoard {
    constructor() {
        this.draggedCard = null;
        this.init();
    }

    init() {
        this.setupDragAndDrop();
        this.setupTaskCreation();
        this.setupTaskEditing();
    }

    // Drag and Drop
    setupDragAndDrop() {
        document.querySelectorAll('.task-card').forEach(card => {
            card.addEventListener('dragstart', (e) => this.handleDragStart(e));
            card.addEventListener('dragend', (e) => this.handleDragEnd(e));
        });

        document.querySelectorAll('.column-content').forEach(column => {
            column.addEventListener('dragover', (e) => this.handleDragOver(e));
            column.addEventListener('drop', (e) => this.handleDrop(e));
            column.addEventListener('dragenter', (e) => this.handleDragEnter(e));
            column.addEventListener('dragleave', (e) => this.handleDragLeave(e));
        });
    }

    handleDragStart(e) {
        this.draggedCard = e.target.closest('.task-card');
        this.draggedCard.classList.add('dragging');
        e.dataTransfer.effectAllowed = 'move';
        e.dataTransfer.setData('text/plain', this.draggedCard.dataset.taskId);
    }

    handleDragEnd(e) {
        if (this.draggedCard) {
            this.draggedCard.classList.remove('dragging');
        }
        document.querySelectorAll('.column-content').forEach(col => {
            col.classList.remove('drag-over');
        });
    }

    handleDragOver(e) {
        e.preventDefault();
        e.dataTransfer.dropEffect = 'move';
    }

    handleDragEnter(e) {
        e.currentTarget.classList.add('drag-over');
    }

    handleDragLeave(e) {
        // Only remove if we're actually leaving the column
        if (!e.currentTarget.contains(e.relatedTarget)) {
            e.currentTarget.classList.remove('drag-over');
        }
    }

    async handleDrop(e) {
        e.preventDefault();
        const column = e.currentTarget;
        column.classList.remove('drag-over');

        if (!this.draggedCard) return;

        const taskId = this.draggedCard.dataset.taskId;
        const newStatus = column.closest('.column').dataset.status;

        // Optimistic update - move card immediately
        column.appendChild(this.draggedCard);

        // Persist to server
        try {
            const response = await fetch(`/api/tasks/${taskId}/move`, {
                method: 'PATCH',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ status: newStatus })
            });

            if (!response.ok) {
                throw new Error('Failed to move task');
            }

            this.updateColumnCounts();
        } catch (error) {
            console.error('Failed to move task:', error);
            this.showNotification('Failed to move task', 'error');
            // Refresh page to restore correct state
            window.location.reload();
        }
    }

    // Task Creation
    setupTaskCreation() {
        document.querySelectorAll('.add-task-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const status = e.target.dataset.status;
                this.showCreateModal(status);
            });
        });
    }

    showCreateModal(status) {
        const modal = this.createModal('Create Task', `
            <form id="create-task-form">
                <input type="hidden" name="status" value="${status}">
                <div class="form-group">
                    <label class="form-label" for="task-title">Title</label>
                    <input type="text" id="task-title" name="title" class="form-input" required autofocus>
                </div>
                <div class="form-group">
                    <label class="form-label" for="task-description">Description</label>
                    <textarea id="task-description" name="description" class="form-input" rows="3"></textarea>
                </div>
                <div class="modal-actions">
                    <button type="button" class="btn btn-ghost" onclick="taskBoard.closeModal()">Cancel</button>
                    <button type="submit" class="btn btn-primary">Create Task</button>
                </div>
            </form>
        `);

        modal.querySelector('#create-task-form').addEventListener('submit', async (e) => {
            e.preventDefault();
            await this.createTask(new FormData(e.target));
        });
    }

    async createTask(formData) {
        const title = formData.get('title');
        const description = formData.get('description');

        try {
            const response = await fetch('/api/tasks', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ title, description })
            });

            if (!response.ok) {
                throw new Error('Failed to create task');
            }

            this.closeModal();
            window.location.reload(); // Simple refresh for now
        } catch (error) {
            console.error('Failed to create task:', error);
            this.showNotification('Failed to create task', 'error');
        }
    }

    // Task Editing
    setupTaskEditing() {
        document.querySelectorAll('.task-card').forEach(card => {
            card.addEventListener('dblclick', (e) => {
                const taskId = card.dataset.taskId;
                this.showEditModal(taskId);
            });
        });
    }

    async showEditModal(taskId) {
        try {
            const response = await fetch(`/api/tasks/${taskId}`);
            if (!response.ok) throw new Error('Task not found');

            const task = await response.json();

            const modal = this.createModal('Edit Task', `
                <form id="edit-task-form">
                    <input type="hidden" name="id" value="${task.id}">
                    <div class="form-group">
                        <label class="form-label" for="task-title">Title</label>
                        <input type="text" id="task-title" name="title" class="form-input"
                               value="${this.escapeHtml(task.title)}" required>
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="task-description">Description</label>
                        <textarea id="task-description" name="description" class="form-input"
                                  rows="3">${this.escapeHtml(task.description)}</textarea>
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="task-status">Status</label>
                        <select id="task-status" name="status" class="form-input">
                            <option value="TODO" ${task.status === 'TODO' ? 'selected' : ''}>To Do</option>
                            <option value="IN_PROGRESS" ${task.status === 'IN_PROGRESS' ? 'selected' : ''}>In Progress</option>
                            <option value="DONE" ${task.status === 'DONE' ? 'selected' : ''}>Done</option>
                        </select>
                    </div>
                    <div class="modal-actions">
                        <button type="button" class="btn btn-ghost" style="color: #ef4444;"
                                onclick="taskBoard.deleteTask('${task.id}')">Delete</button>
                        <div>
                            <button type="button" class="btn btn-ghost" onclick="taskBoard.closeModal()">Cancel</button>
                            <button type="submit" class="btn btn-primary">Save</button>
                        </div>
                    </div>
                </form>
            `);

            modal.querySelector('#edit-task-form').addEventListener('submit', async (e) => {
                e.preventDefault();
                await this.updateTask(new FormData(e.target));
            });
        } catch (error) {
            this.showNotification('Failed to load task', 'error');
        }
    }

    async updateTask(formData) {
        const id = formData.get('id');
        const title = formData.get('title');
        const description = formData.get('description');
        const status = formData.get('status');

        try {
            const response = await fetch(`/api/tasks/${id}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ title, description, status })
            });

            if (!response.ok) throw new Error('Failed to update');

            this.closeModal();
            window.location.reload();
        } catch (error) {
            this.showNotification('Failed to update task', 'error');
        }
    }

    async deleteTask(id) {
        if (!confirm('Are you sure you want to delete this task?')) return;

        try {
            const response = await fetch(`/api/tasks/${id}`, { method: 'DELETE' });
            if (!response.ok) throw new Error('Failed to delete');

            this.closeModal();
            window.location.reload();
        } catch (error) {
            this.showNotification('Failed to delete task', 'error');
        }
    }

    // Modal helpers
    createModal(title, content) {
        this.closeModal(); // Close any existing modal

        const overlay = document.createElement('div');
        overlay.className = 'modal-overlay';
        overlay.innerHTML = `
            <div class="modal">
                <div class="modal-header">
                    <h2>${title}</h2>
                    <button class="btn btn-ghost modal-close" onclick="taskBoard.closeModal()">&times;</button>
                </div>
                <div class="modal-content">
                    ${content}
                </div>
            </div>
        `;

        overlay.addEventListener('click', (e) => {
            if (e.target === overlay) this.closeModal();
        });

        document.body.appendChild(overlay);
        document.body.classList.add('modal-open');

        // Focus first input
        const firstInput = overlay.querySelector('input, textarea');
        if (firstInput) setTimeout(() => firstInput.focus(), 100);

        return overlay;
    }

    closeModal() {
        const overlay = document.querySelector('.modal-overlay');
        if (overlay) {
            overlay.remove();
            document.body.classList.remove('modal-open');
        }
    }

    // Utilities
    updateColumnCounts() {
        document.querySelectorAll('.column').forEach(column => {
            const count = column.querySelectorAll('.task-card').length;
            const countEl = column.querySelector('.task-count');
            if (countEl) countEl.textContent = `(${count})`;
        });
    }

    showNotification(message, type = 'info') {
        const notification = document.createElement('div');
        notification.className = `notification notification-${type}`;
        notification.textContent = message;
        document.body.appendChild(notification);

        setTimeout(() => notification.classList.add('show'), 10);
        setTimeout(() => {
            notification.classList.remove('show');
            setTimeout(() => notification.remove(), 300);
        }, 3000);
    }

    escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }
}

// Initialize on page load
let taskBoard;
document.addEventListener('DOMContentLoaded', () => {
    taskBoard = new TaskBoard();
});
```

### 7.2 Add Modal Styles

Add to `styles.css`:

```css
/* Modal Styles */
.modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 1000;
    opacity: 0;
    animation: fadeIn 0.2s forwards;
}

@keyframes fadeIn {
    to { opacity: 1; }
}

.modal {
    background: var(--surface);
    border-radius: var(--radius);
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
    width: 100%;
    max-width: 500px;
    max-height: 90vh;
    overflow: auto;
    transform: translateY(-20px);
    animation: slideIn 0.2s forwards;
}

@keyframes slideIn {
    to { transform: translateY(0); }
}

.modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 1rem 1.5rem;
    border-bottom: 1px solid var(--border);
}

.modal-header h2 {
    margin: 0;
    font-size: 1.25rem;
}

.modal-close {
    font-size: 1.5rem;
    line-height: 1;
    padding: 0.25rem 0.5rem;
}

.modal-content {
    padding: 1.5rem;
}

.modal-actions {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 1.5rem;
    padding-top: 1rem;
    border-top: 1px solid var(--border);
}

.modal-actions > div {
    display: flex;
    gap: 0.5rem;
}

body.modal-open {
    overflow: hidden;
}

/* Notification Styles */
.notification {
    position: fixed;
    bottom: 1rem;
    right: 1rem;
    padding: 1rem 1.5rem;
    border-radius: var(--radius);
    background: var(--surface);
    box-shadow: var(--shadow);
    transform: translateX(100%);
    opacity: 0;
    transition: all 0.3s;
    z-index: 1001;
}

.notification.show {
    transform: translateX(0);
    opacity: 1;
}

.notification-error {
    background: #fef2f2;
    border: 1px solid #fecaca;
    color: #dc2626;
}

.notification-success {
    background: #f0fdf4;
    border: 1px solid #bbf7d0;
    color: #16a34a;
}

/* Task count badge */
.task-count {
    font-size: 0.875rem;
    color: var(--text-secondary);
    font-weight: normal;
    margin-left: 0.5rem;
}

/* Textarea styling */
textarea.form-input {
    resize: vertical;
    min-height: 80px;
}

/* Select styling */
select.form-input {
    appearance: none;
    background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%2364748b' d='M6 8L1 3h10z'/%3E%3C/svg%3E");
    background-repeat: no-repeat;
    background-position: right 0.75rem center;
    padding-right: 2.5rem;
}
```

### 7.3 Checkpoint

Test the interactive features:
- Click "+" to add tasks
- Double-click tasks to edit
- Drag tasks between columns
- Delete tasks from the edit modal

**Commit:**
```bash
git add .
git commit -m "Stage 7: Interactive frontend with CRUD operations"
```

---

## Stage 8: Real-Time Updates with WebSockets

### Learning Objectives
- Understand WebSocket communication
- Implement real-time updates
- Broadcast changes to connected clients
- Handle connection lifecycle

### 8.1 Adding WebSocket Dependencies

Update `build.gradle.kts`:

```kotlin
dependencies {
    // ... existing dependencies ...

    // WebSockets
    implementation("io.ktor:ktor-server-websockets-jvm")
}
```

### 8.2 WebSocket Configuration

Create `src/main/kotlin/com/taskboard/plugins/WebSockets.kt`:

```kotlin
package com.taskboard.plugins

import io.ktor.server.application.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap
import java.time.Duration

@Serializable
data class WebSocketMessage(
    val type: String,
    val payload: String
)

object WebSocketManager {
    private val connections = ConcurrentHashMap<String, WebSocketSession>()

    fun addConnection(id: String, session: WebSocketSession) {
        connections[id] = session
    }

    fun removeConnection(id: String) {
        connections.remove(id)
    }

    suspend fun broadcast(message: WebSocketMessage) {
        val json = Json.encodeToString(message)
        connections.values.forEach { session ->
            try {
                session.send(json)
            } catch (e: Exception) {
                // Connection might be closed
            }
        }
    }

    suspend fun broadcastTaskUpdate(action: String, taskId: String) {
        broadcast(WebSocketMessage(
            type = "TASK_UPDATE",
            payload = """{"action": "$action", "taskId": "$taskId"}"""
        ))
    }
}

fun Application.configureWebSockets() {
    install(WebSockets) {
        pingPeriod = Duration.ofSeconds(15)
        timeout = Duration.ofSeconds(15)
        maxFrameSize = Long.MAX_VALUE
        masking = false
    }

    routing {
        webSocket("/ws") {
            val connectionId = java.util.UUID.randomUUID().toString()
            WebSocketManager.addConnection(connectionId, this)

            try {
                // Send welcome message
                send(Json.encodeToString(WebSocketMessage("CONNECTED", connectionId)))

                // Handle incoming messages
                for (frame in incoming) {
                    when (frame) {
                        is Frame.Text -> {
                            val text = frame.readText()
                            // Handle client messages if needed
                            println("Received: $text")
                        }
                        else -> {}
                    }
                }
            } catch (e: ClosedReceiveChannelException) {
                // Client disconnected
            } finally {
                WebSocketManager.removeConnection(connectionId)
            }
        }
    }
}
```

### 8.3 Update Task Service to Broadcast

Update `TaskService.kt` to broadcast changes:

```kotlin
package com.taskboard.services

import com.taskboard.models.Task
import com.taskboard.models.TaskStatus
import com.taskboard.plugins.WebSocketManager
import com.taskboard.repositories.TaskRepository
import kotlinx.coroutines.runBlocking

class TaskService(private val repository: TaskRepository) {

    fun getAllTasks(): List<Task> = repository.findAll()

    fun getTaskById(id: String): Task? = repository.findById(id)

    fun getTasksByStatus(status: TaskStatus): List<Task> = repository.findByStatus(status)

    fun getTasksGroupedByStatus(): Map<TaskStatus, List<Task>> =
        repository.findAll().groupBy { it.status }

    fun createTask(title: String, description: String = ""): Task {
        require(title.isNotBlank()) { "Task title cannot be blank" }
        val task = Task(title = title.trim(), description = description.trim())
        val created = repository.create(task)

        // Broadcast creation
        runBlocking {
            WebSocketManager.broadcastTaskUpdate("CREATED", created.id)
        }

        return created
    }

    fun updateTask(id: String, title: String?, description: String?, status: TaskStatus?): Task? {
        val existing = repository.findById(id) ?: return null
        val updated = existing.copy(
            title = title?.trim() ?: existing.title,
            description = description?.trim() ?: existing.description,
            status = status ?: existing.status
        )
        val result = repository.update(id, updated)

        // Broadcast update
        if (result != null) {
            runBlocking {
                WebSocketManager.broadcastTaskUpdate("UPDATED", id)
            }
        }

        return result
    }

    fun moveTask(id: String, newStatus: TaskStatus): Task? {
        val result = repository.updateStatus(id, newStatus)

        // Broadcast move
        if (result != null) {
            runBlocking {
                WebSocketManager.broadcastTaskUpdate("MOVED", id)
            }
        }

        return result
    }

    fun deleteTask(id: String): Boolean {
        val deleted = repository.delete(id)

        // Broadcast deletion
        if (deleted) {
            runBlocking {
                WebSocketManager.broadcastTaskUpdate("DELETED", id)
            }
        }

        return deleted
    }
}
```

### 8.4 Update Frontend to Use WebSocket

Add to `app.js`:

```javascript
class TaskBoard {
    constructor() {
        this.draggedCard = null;
        this.ws = null;
        this.init();
    }

    init() {
        this.setupDragAndDrop();
        this.setupTaskCreation();
        this.setupTaskEditing();
        this.connectWebSocket();
    }

    connectWebSocket() {
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        this.ws = new WebSocket(`${protocol}//${window.location.host}/ws`);

        this.ws.onopen = () => {
            console.log('WebSocket connected');
        };

        this.ws.onmessage = (event) => {
            try {
                const message = JSON.parse(event.data);
                this.handleWebSocketMessage(message);
            } catch (e) {
                console.error('Failed to parse WebSocket message:', e);
            }
        };

        this.ws.onclose = () => {
            console.log('WebSocket disconnected, reconnecting...');
            setTimeout(() => this.connectWebSocket(), 3000);
        };

        this.ws.onerror = (error) => {
            console.error('WebSocket error:', error);
        };
    }

    handleWebSocketMessage(message) {
        if (message.type === 'TASK_UPDATE') {
            const payload = JSON.parse(message.payload);
            console.log('Task update:', payload);

            // Simple approach: refresh on any update
            // More advanced: update specific elements
            if (payload.action === 'CREATED' || payload.action === 'DELETED') {
                window.location.reload();
            } else if (payload.action === 'MOVED' || payload.action === 'UPDATED') {
                // Could update in place, but refresh is simpler
                window.location.reload();
            }
        }
    }

    // ... rest of the class
}
```

### 8.5 Update Application.kt

```kotlin
fun Application.module() {
    DatabaseFactory.init()

    install(ContentNegotiation) {
        json()
    }

    configureAuthentication()
    configureWebSockets()  // Add this
    configureRouting()
    configureTemplating()
}
```

### 8.6 Checkpoint

Test real-time updates:
1. Open the app in two browser windows
2. Create a task in one window
3. See it appear in the other window

**Commit:**
```bash
git add .
git commit -m "Stage 8: Real-time updates with WebSockets"
```

---

## Stage 9: Testing & CI/CD

### Learning Objectives
- Write unit tests for services
- Write integration tests for API endpoints
- Set up GitHub Actions for CI/CD
- Understand testing best practices

### 9.1 Testing Dependencies

Update `build.gradle.kts`:

```kotlin
dependencies {
    // ... existing dependencies ...

    // Testing
    testImplementation("io.ktor:ktor-server-test-host-jvm")
    testImplementation("io.ktor:ktor-client-content-negotiation-jvm")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:1.9.22")
    testImplementation("io.mockk:mockk:1.13.8")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
}
```

### 9.2 Unit Tests

Create `src/test/kotlin/com/taskboard/services/TaskServiceTest.kt`:

```kotlin
package com.taskboard.services

import com.taskboard.models.Task
import com.taskboard.models.TaskStatus
import com.taskboard.repositories.TaskRepository
import io.mockk.*
import kotlin.test.*

class TaskServiceTest {

    private lateinit var repository: TaskRepository
    private lateinit var service: TaskService

    @BeforeTest
    fun setup() {
        repository = mockk()
        service = TaskService(repository)

        // Mock WebSocket manager to avoid actual broadcasts
        mockkObject(com.taskboard.plugins.WebSocketManager)
        coEvery { com.taskboard.plugins.WebSocketManager.broadcastTaskUpdate(any(), any()) } just Runs
    }

    @AfterTest
    fun teardown() {
        unmockkAll()
    }

    @Test
    fun `createTask should create task with trimmed title`() {
        val task = Task(title = "Test Task")
        every { repository.create(any()) } returns task

        val result = service.createTask("  Test Task  ", "Description")

        verify { repository.create(match { it.title == "Test Task" }) }
        assertEquals("Test Task", result.title)
    }

    @Test
    fun `createTask should throw on blank title`() {
        assertFailsWith<IllegalArgumentException> {
            service.createTask("   ")
        }
    }

    @Test
    fun `getTasksGroupedByStatus should group correctly`() {
        val tasks = listOf(
            Task(title = "Task 1", status = TaskStatus.TODO),
            Task(title = "Task 2", status = TaskStatus.TODO),
            Task(title = "Task 3", status = TaskStatus.DONE)
        )
        every { repository.findAll() } returns tasks

        val grouped = service.getTasksGroupedByStatus()

        assertEquals(2, grouped[TaskStatus.TODO]?.size)
        assertEquals(1, grouped[TaskStatus.DONE]?.size)
        assertNull(grouped[TaskStatus.IN_PROGRESS])
    }

    @Test
    fun `moveTask should update status`() {
        val task = Task(id = "123", title = "Test", status = TaskStatus.TODO)
        val movedTask = task.copy(status = TaskStatus.DONE)

        every { repository.updateStatus("123", TaskStatus.DONE) } returns movedTask

        val result = service.moveTask("123", TaskStatus.DONE)

        assertNotNull(result)
        assertEquals(TaskStatus.DONE, result.status)
    }
}
```

### 9.3 Integration Tests

Create `src/test/kotlin/com/taskboard/routes/TaskRoutesTest.kt`:

```kotlin
package com.taskboard.routes

import com.taskboard.database.DatabaseFactory
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.testing.*
import kotlin.test.*
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation as ClientContentNegotiation

class TaskRoutesTest {

    @Test
    fun `GET tasks should return list`() = testApplication {
        application {
            DatabaseFactory.init()
            install(ContentNegotiation) { json() }
            configureRouting()
        }

        client.get("/api/tasks").apply {
            assertEquals(HttpStatusCode.OK, status)
            assertTrue(bodyAsText().contains("["))
        }
    }

    @Test
    fun `POST task should create new task`() = testApplication {
        application {
            DatabaseFactory.init()
            install(ContentNegotiation) { json() }
            configureRouting()
        }

        val client = createClient {
            install(ClientContentNegotiation) { json() }
        }

        client.post("/api/tasks") {
            contentType(ContentType.Application.Json)
            setBody("""{"title": "Integration Test Task", "description": "Test"}""")
        }.apply {
            assertEquals(HttpStatusCode.Created, status)
            assertTrue(bodyAsText().contains("Integration Test Task"))
        }
    }

    @Test
    fun `POST task with blank title should return bad request`() = testApplication {
        application {
            DatabaseFactory.init()
            install(ContentNegotiation) { json() }
            configureRouting()
        }

        val client = createClient {
            install(ClientContentNegotiation) { json() }
        }

        client.post("/api/tasks") {
            contentType(ContentType.Application.Json)
            setBody("""{"title": "", "description": ""}""")
        }.apply {
            assertEquals(HttpStatusCode.BadRequest, status)
        }
    }
}
```

### 9.4 GitHub Actions CI

Create `.github/workflows/ci.yml`:

```yaml
name: CI

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  test:
    runs-on: ubuntu-latest

    steps:
    - uses: actions/checkout@v4

    - name: Set up JDK 17
      uses: actions/setup-java@v4
      with:
        java-version: '17'
        distribution: 'temurin'
        cache: gradle

    - name: Grant execute permission for gradlew
      run: chmod +x gradlew

    - name: Run tests
      run: ./gradlew test

    - name: Build
      run: ./gradlew build

    - name: Upload test results
      uses: actions/upload-artifact@v4
      if: always()
      with:
        name: test-results
        path: build/reports/tests/

  build-docker:
    runs-on: ubuntu-latest
    needs: test
    if: github.ref == 'refs/heads/main'

    steps:
    - uses: actions/checkout@v4

    - name: Set up JDK 17
      uses: actions/setup-java@v4
      with:
        java-version: '17'
        distribution: 'temurin'
        cache: gradle

    - name: Build application
      run: ./gradlew buildFatJar

    - name: Build Docker image
      run: docker build -t taskboard:latest .
```

### 9.5 Checkpoint

Run tests:
```bash
./gradlew test
```

**Commit:**
```bash
git add .
git commit -m "Stage 9: Testing and CI/CD setup"
```

---

## Stage 10: Deployment to Google Cloud Platform

### Learning Objectives
- Package application for production
- Deploy to Google Cloud Run
- Configure production database
- Set up monitoring and logging

### 10.1 Production Configuration

Create `src/main/resources/application-prod.conf`:

```hocon
ktor {
    deployment {
        port = ${PORT}
    }
    application {
        modules = [ com.taskboard.ApplicationKt.module ]
    }
    development = false
}
```

### 10.2 Dockerfile

Create `Dockerfile`:

```dockerfile
FROM gradle:8-jdk17 AS build
COPY --chown=gradle:gradle . /home/gradle/src
WORKDIR /home/gradle/src
RUN gradle buildFatJar --no-daemon

FROM eclipse-temurin:17-jre-alpine
EXPOSE 8080
RUN mkdir /app
COPY --from=build /home/gradle/src/build/libs/*.jar /app/taskboard.jar
ENTRYPOINT ["java", "-jar", "/app/taskboard.jar"]
```

### 10.3 Add Fat JAR Plugin

Update `build.gradle.kts`:

```kotlin
plugins {
    // ... existing plugins ...
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

tasks {
    shadowJar {
        archiveBaseName.set("taskboard")
        archiveClassifier.set("")
        archiveVersion.set("")
        mergeServiceFiles()
        manifest {
            attributes["Main-Class"] = "com.taskboard.ApplicationKt"
        }
    }

    build {
        dependsOn(shadowJar)
    }
}
```

### 10.4 Deploy to Cloud Run

**Prerequisites:**
- Google Cloud account
- `gcloud` CLI installed
- Project created in GCP

**Steps:**

```bash
# 1. Authenticate
gcloud auth login
gcloud config set project YOUR_PROJECT_ID

# 2. Enable required services
gcloud services enable run.googleapis.com
gcloud services enable cloudbuild.googleapis.com
gcloud services enable sql-component.googleapis.com

# 3. Create Cloud SQL PostgreSQL instance (optional, for persistent data)
gcloud sql instances create taskboard-db \
    --database-version=POSTGRES_15 \
    --tier=db-f1-micro \
    --region=us-central1

# Create database
gcloud sql databases create taskboard --instance=taskboard-db

# Create user
gcloud sql users create taskboard-user \
    --instance=taskboard-db \
    --password=YOUR_SECURE_PASSWORD

# 4. Build and deploy to Cloud Run
gcloud builds submit --tag gcr.io/YOUR_PROJECT_ID/taskboard

gcloud run deploy taskboard \
    --image gcr.io/YOUR_PROJECT_ID/taskboard \
    --platform managed \
    --region us-central1 \
    --allow-unauthenticated \
    --set-env-vars="JWT_SECRET=your-production-secret" \
    --add-cloudsql-instances=YOUR_PROJECT_ID:us-central1:taskboard-db \
    --set-env-vars="DATABASE_URL=jdbc:postgresql://localhost/taskboard?cloudSqlInstance=YOUR_PROJECT_ID:us-central1:taskboard-db&socketFactory=com.google.cloud.sql.postgres.SocketFactory&user=taskboard-user&password=YOUR_SECURE_PASSWORD"
```

### 10.5 Environment Variables for Production

Set these in Cloud Run:
- `PORT` - Set automatically by Cloud Run
- `JWT_SECRET` - Strong random string
- `DATABASE_URL` - PostgreSQL connection string
- `DB_DRIVER` - `org.postgresql.Driver`

### 10.6 Production Checklist

Before going live:
- [ ] Change JWT_SECRET to a secure random value
- [ ] Enable HTTPS (automatic on Cloud Run)
- [ ] Set up Cloud SQL or managed PostgreSQL
- [ ] Configure session cookie as secure
- [ ] Set up monitoring in Cloud Console
- [ ] Configure custom domain (optional)

### 10.7 Checkpoint

Your app is now deployed! Access it at the Cloud Run URL.

**Commit:**
```bash
git add .
git commit -m "Stage 10: Production deployment configuration"
```

---

## Congratulations!

You've built a full-stack Kotlin application from scratch! Here's what you've learned:

| Stage | Skills Acquired |
|-------|-----------------|
| 1 | Gradle, Ktor basics, routing |
| 2 | Type-safe HTML, static files |
| 3 | Data classes, repositories |
| 4 | Exposed ORM, SQL |
| 5 | JWT, BCrypt, authentication |
| 6 | REST API design |
| 7 | JavaScript integration |
| 8 | WebSockets |
| 9 | Testing with mockk |
| 10 | Docker, Cloud Run |

## Next Steps

- Add board collaboration (multiple users)
- Implement task comments
- Add due dates and notifications
- Create mobile-responsive design
- Add task labels/tags
- Implement search functionality
- Add activity history

Keep building and learning!
