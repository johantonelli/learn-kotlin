# TaskBoard Glossary

A comprehensive reference of terms, concepts, and resources for your Kotlin learning journey.

---

## Table of Contents

1. [Kotlin Language Concepts](#kotlin-language-concepts)
2. [Ktor Framework](#ktor-framework)
3. [Web Development Terms](#web-development-terms)
4. [Database Terms](#database-terms)
5. [Authentication & Security](#authentication--security)
6. [DevOps & Deployment](#devops--deployment)
7. [Useful Links & Resources](#useful-links--resources)

---

## Kotlin Language Concepts

### val vs var
- **val** - Immutable variable (like `final` in Java). Cannot be reassigned after initialization.
- **var** - Mutable variable. Can be reassigned.

```kotlin
val name = "Alice"  // Cannot change
var count = 0       // Can change
count = 1           // OK
// name = "Bob"     // Compile error!
```

**Best practice:** Prefer `val` unless you specifically need mutability.

---

### Data Class
A class designed to hold data. Kotlin automatically generates:
- `equals()` and `hashCode()`
- `toString()` with all properties
- `copy()` for creating modified copies
- Component functions for destructuring

```kotlin
data class User(val id: String, val name: String, val email: String)

val user = User("1", "Alice", "alice@example.com")
val updated = user.copy(name = "Alice Smith")  // Only name changes
```

---

### Null Safety
Kotlin's type system distinguishes between nullable and non-nullable types:

- `String` - Never null
- `String?` - May be null

```kotlin
val name: String = "Alice"     // Never null
val nickname: String? = null   // May be null

// Safe call operator
nickname?.length  // Returns null if nickname is null

// Elvis operator
nickname ?: "No nickname"  // Returns "No nickname" if null

// Not-null assertion (use sparingly!)
nickname!!.length  // Throws NPE if null
```

---

### Extension Functions
Add new functions to existing classes without modifying them:

```kotlin
fun String.addExcitement(): String = "$this!"

val greeting = "Hello".addExcitement()  // "Hello!"
```

Extension functions are resolved statically (at compile time), not dynamically.

---

### Lambda Expressions
Anonymous functions that can be passed as arguments:

```kotlin
// Full syntax
val sum: (Int, Int) -> Int = { a, b -> a + b }

// Shorthand with 'it'
val numbers = listOf(1, 2, 3, 4, 5)
val doubled = numbers.map { it * 2 }  // [2, 4, 6, 8, 10]

// Trailing lambda - when lambda is last parameter
numbers.filter { it > 2 }  // [3, 4, 5]
```

---

### Scope Functions
Functions that execute a block of code in the context of an object:

| Function | Object Reference | Return Value | Use Case |
|----------|-----------------|--------------|----------|
| `let` | `it` | Lambda result | Null checks, scoping |
| `run` | `this` | Lambda result | Object configuration & computing |
| `with` | `this` | Lambda result | Calling multiple methods |
| `apply` | `this` | Context object | Object configuration |
| `also` | `it` | Context object | Side effects |

```kotlin
// let - null checking
user?.let { println(it.name) }

// apply - configure object
val task = Task().apply {
    title = "New Task"
    description = "Details"
}

// also - side effects
val numbers = mutableListOf(1, 2, 3).also { println("Initial: $it") }
```

---

### object Keyword
- **Object declaration** - Creates a singleton:
  ```kotlin
  object DatabaseConfig {
      val url = "jdbc:h2:mem:test"
  }
  ```

- **Companion object** - Static-like members in a class:
  ```kotlin
  class User(val name: String) {
      companion object {
          fun create(name: String) = User(name)
      }
  }
  val user = User.create("Alice")
  ```

- **Object expression** - Anonymous object:
  ```kotlin
  val comparator = object : Comparator<String> {
      override fun compare(a: String, b: String) = a.length - b.length
  }
  ```

---

### sealed class
A class that can only be subclassed within the same file/module. Enables exhaustive `when` expressions:

```kotlin
sealed class Result {
    data class Success(val data: String) : Result()
    data class Error(val message: String) : Result()
    object Loading : Result()
}

fun handle(result: Result) = when (result) {
    is Result.Success -> println(result.data)
    is Result.Error -> println("Error: ${result.message}")
    Result.Loading -> println("Loading...")
    // No 'else' needed - compiler knows all cases
}
```

---

### inline Functions
Functions where the compiler copies the function body to call sites, avoiding function call overhead:

```kotlin
inline fun measureTime(block: () -> Unit): Long {
    val start = System.currentTimeMillis()
    block()
    return System.currentTimeMillis() - start
}
```

Useful for higher-order functions (functions taking lambdas).

---

### Coroutines
Kotlin's way of handling asynchronous code. Key concepts:

- **suspend** - Marks a function that can be paused and resumed
- **CoroutineScope** - Defines the lifecycle of coroutines
- **Dispatcher** - Determines which thread(s) run the coroutine

```kotlin
suspend fun fetchUser(): User {
    delay(1000)  // Non-blocking wait
    return User("Alice")
}

// Launch coroutine
GlobalScope.launch {
    val user = fetchUser()
    println(user.name)
}
```

---

## Ktor Framework

### Ktor
An asynchronous web framework for Kotlin created by JetBrains. Features:
- Lightweight and unopinionated
- Fully asynchronous (coroutine-based)
- Modular plugin architecture
- Type-safe routing and HTML

---

### Application
The main entry point for a Ktor server. Contains configuration and installed plugins.

```kotlin
fun Application.module() {
    // Configure your application here
}
```

---

### Routing
Defines how HTTP requests map to handlers:

```kotlin
routing {
    get("/users") { /* handle GET /users */ }
    post("/users") { /* handle POST /users */ }
    route("/api") {
        get("/tasks") { /* GET /api/tasks */ }
    }
}
```

---

### Plugin (formerly Feature)
Modular components that add functionality to Ktor:

```kotlin
install(ContentNegotiation) {
    json()
}

install(Authentication) {
    jwt("auth-jwt") { /* configure */ }
}
```

Common plugins: ContentNegotiation, Authentication, Sessions, WebSockets, CORS

---

### ApplicationCall
Represents a single HTTP request/response pair:

```kotlin
get("/hello") {
    val name = call.parameters["name"]  // Get query/path param
    call.respondText("Hello, $name!")   // Send response
}
```

Key methods:
- `call.receive<T>()` - Deserialize request body
- `call.respond(obj)` - Serialize and send response
- `call.respondHtml { }` - Send HTML response
- `call.parameters["key"]` - Access route parameters

---

### Netty
A high-performance async network application framework. Ktor uses it as its default server engine. Other options: Jetty, CIO, Tomcat.

---

## Web Development Terms

### REST (Representational State Transfer)
An architectural style for APIs:
- Uses HTTP methods (GET, POST, PUT, DELETE)
- Stateless - each request contains all needed info
- Resources identified by URLs
- Standard response formats (usually JSON)

| Method | Purpose | Idempotent |
|--------|---------|------------|
| GET | Retrieve resource | Yes |
| POST | Create resource | No |
| PUT | Replace resource | Yes |
| PATCH | Partial update | No |
| DELETE | Remove resource | Yes |

---

### HTTP Status Codes
Indicate the result of an HTTP request:

| Code | Meaning |
|------|---------|
| 200 | OK - Success |
| 201 | Created - Resource created |
| 204 | No Content - Success, no body |
| 400 | Bad Request - Client error |
| 401 | Unauthorized - Auth required |
| 403 | Forbidden - Not allowed |
| 404 | Not Found |
| 500 | Internal Server Error |

---

### JSON (JavaScript Object Notation)
A lightweight data interchange format:

```json
{
  "id": "123",
  "title": "Learn Kotlin",
  "completed": false,
  "tags": ["kotlin", "learning"]
}
```

---

### WebSocket
A protocol for full-duplex communication over a single TCP connection. Unlike HTTP:
- Persistent connection
- Server can push messages to client
- Real-time updates

---

### CORS (Cross-Origin Resource Sharing)
Security mechanism controlling which domains can make requests to your API. Configure in Ktor:

```kotlin
install(CORS) {
    allowHost("example.com")
    allowMethod(HttpMethod.Post)
}
```

---

### DSL (Domain-Specific Language)
A specialized language for a particular domain. Kotlin's syntax enables internal DSLs:

```kotlin
// Ktor routing DSL
routing {
    get("/") { call.respondText("Hello") }
}

// kotlinx.html DSL
div("container") {
    h1 { +"Welcome" }
}
```

---

## Database Terms

### ORM (Object-Relational Mapping)
Technique to convert between database rows and programming objects. Exposed is Kotlin's ORM.

---

### Exposed
JetBrains' SQL library for Kotlin. Two APIs:
- **DSL** - Type-safe SQL builder
- **DAO** - Object-relational mapping

```kotlin
// Table definition
object Users : Table("users") {
    val id = varchar("id", 36)
    val email = varchar("email", 255)
}

// Query with DSL
Users.select { Users.email eq "alice@example.com" }
```

---

### Transaction
A unit of work that either completes entirely or is rolled back:

```kotlin
transaction {
    // All operations here succeed or fail together
    Users.insert { it[email] = "alice@example.com" }
    Profiles.insert { it[userId] = newUserId }
}
```

---

### Migration
A change to the database schema (add table, modify column, etc.). Tracks schema versions over time.

---

### Connection Pool
A cache of database connections for reuse. HikariCP is a popular, high-performance pool.

---

### H2 Database
A lightweight, embeddable Java database. Great for development:
- In-memory mode: `jdbc:h2:mem:dbname`
- File mode: `jdbc:h2:./data/dbname`

---

### PostgreSQL
A powerful, production-ready open-source relational database. Used in production deployments.

---

## Authentication & Security

### JWT (JSON Web Token)
A compact, URL-safe token format for transmitting claims:

```
header.payload.signature

eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.dozjgNryP4J3jVmNHl0w5N_XgL0n3I9PlFUP0THsR8U
```

Parts:
- **Header** - Algorithm and token type
- **Payload** - Claims (user data)
- **Signature** - Verification hash

---

### BCrypt
A password hashing function designed to be slow (intentionally) to resist brute-force attacks:

```kotlin
val hash = BCrypt.withDefaults().hashToString(12, password.toCharArray())
val verified = BCrypt.verifyer().verify(password.toCharArray(), hash)
```

The "12" is the cost factor (2^12 iterations).

---

### Session
Server-side storage of user state between requests. Typically stored in a cookie:

```kotlin
install(Sessions) {
    cookie<UserSession>("session") {
        cookie.httpOnly = true
        cookie.secure = true  // HTTPS only
    }
}
```

---

### Authentication vs Authorization
- **Authentication** - Verifying who you are (login)
- **Authorization** - Verifying what you can do (permissions)

---

### HTTPS (SSL/TLS)
Encrypted HTTP. Always use in production:
- Protects data in transit
- Required for secure cookies
- Prevents man-in-the-middle attacks

---

## DevOps & Deployment

### Docker
Platform for building, shipping, and running applications in containers:

```dockerfile
FROM eclipse-temurin:17-jre-alpine
COPY build/libs/app.jar /app/app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
```

---

### Container
A lightweight, standalone package containing code and dependencies. More efficient than virtual machines.

---

### Google Cloud Run
Fully managed compute platform that runs containers:
- Automatic scaling (including to zero)
- Pay per use
- HTTPS by default
- Easy deployment

---

### Cloud SQL
Google's managed database service. Supports PostgreSQL, MySQL, SQL Server.

---

### CI/CD (Continuous Integration/Continuous Deployment)
Automated processes for building, testing, and deploying code:
- **CI** - Automatically build and test on each commit
- **CD** - Automatically deploy successful builds

---

### GitHub Actions
GitHub's built-in CI/CD platform:

```yaml
name: CI
on: [push]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - run: ./gradlew test
```

---

### Environment Variables
Configuration values set outside the code:

```kotlin
val secret = System.getenv("JWT_SECRET") ?: "default"
```

Never commit secrets to version control!

---

### Gradle
Build automation tool for JVM projects:
- `./gradlew build` - Compile and package
- `./gradlew run` - Run the application
- `./gradlew test` - Run tests

---

### Fat JAR (Shadow JAR)
A JAR file containing your code AND all dependencies. Can be run standalone:

```bash
java -jar taskboard.jar
```

---

## Useful Links & Resources

### Official Documentation

| Resource | URL |
|----------|-----|
| Kotlin Language | https://kotlinlang.org/docs/home.html |
| Kotlin Koans (Interactive Tutorial) | https://play.kotlinlang.org/koans |
| Ktor Documentation | https://ktor.io/docs/ |
| Exposed Wiki | https://github.com/JetBrains/Exposed/wiki |
| kotlinx.serialization | https://github.com/Kotlin/kotlinx.serialization |
| kotlinx.html | https://github.com/Kotlin/kotlinx.html |

### Learning Resources

| Resource | Description |
|----------|-------------|
| [Kotlin by Example](https://play.kotlinlang.org/byExample) | Short, focused Kotlin examples |
| [Ktor Get Started](https://ktor.io/docs/intellij-idea.html) | Official Ktor tutorial |
| [Baeldung Kotlin](https://www.baeldung.com/kotlin/) | In-depth Kotlin tutorials |
| [Kotlin Hands-On](https://play.kotlinlang.org/hands-on/) | Interactive projects |

### Tools

| Tool | Purpose | URL |
|------|---------|-----|
| IntelliJ IDEA | IDE | https://www.jetbrains.com/idea/ |
| Postman | API testing | https://www.postman.com/ |
| DBeaver | Database GUI | https://dbeaver.io/ |
| Docker Desktop | Container platform | https://www.docker.com/products/docker-desktop |

### Google Cloud

| Resource | URL |
|----------|-----|
| Cloud Run | https://cloud.google.com/run |
| Cloud SQL | https://cloud.google.com/sql |
| Getting Started | https://cloud.google.com/docs |

### Community

| Platform | Link |
|----------|------|
| Kotlin Slack | https://kotlinlang.slack.com |
| Reddit r/Kotlin | https://www.reddit.com/r/Kotlin/ |
| Stack Overflow | https://stackoverflow.com/questions/tagged/kotlin |
| Kotlin Blog | https://blog.jetbrains.com/kotlin/ |

### Recommended Books

- **Kotlin in Action** - Dmitry Jemerov & Svetlana Isakova (JetBrains authors)
- **Atomic Kotlin** - Bruce Eckel & Svetlana Isakova
- **Head First Kotlin** - Dawn Griffiths & David Griffiths

---

## Quick Reference Cheat Sheet

### Kotlin Syntax

```kotlin
// Variables
val immutable = "can't change"
var mutable = "can change"

// Functions
fun greet(name: String): String = "Hello, $name"

// Null safety
val maybeNull: String? = null
val length = maybeNull?.length ?: 0

// Collections
val list = listOf(1, 2, 3)
val mutableList = mutableListOf(1, 2, 3)
val map = mapOf("a" to 1, "b" to 2)

// Lambdas
list.filter { it > 1 }.map { it * 2 }

// Data classes
data class User(val name: String, val email: String)

// Extension functions
fun String.shout() = this.uppercase() + "!"
```

### Ktor Patterns

```kotlin
// Basic route
get("/hello") {
    call.respondText("Hello!")
}

// Path parameters
get("/users/{id}") {
    val id = call.parameters["id"]
}

// Request body
post("/users") {
    val user = call.receive<User>()
}

// JSON response
call.respond(HttpStatusCode.OK, user)

// HTML response
call.respondHtml {
    head { title("Page") }
    body { h1 { +"Hello" } }
}
```

### Exposed Patterns

```kotlin
// Select
Users.selectAll().where { Users.email eq email }

// Insert
Users.insert {
    it[email] = "alice@example.com"
}

// Update
Users.update({ Users.id eq id }) {
    it[name] = "New Name"
}

// Delete
Users.deleteWhere { Users.id eq id }
```

---

*Last updated: December 2024*
