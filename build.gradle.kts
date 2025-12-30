// TaskBoard - Kotlin/Ktor Learning Project
// Build configuration file
//
// This file will be populated as you work through the LEARNING_GUIDE.md
// Start with Stage 1 to begin building this project!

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
    // Ktor Server Core
    implementation("io.ktor:ktor-server-core-jvm")
    implementation("io.ktor:ktor-server-netty-jvm")
    implementation("io.ktor:ktor-server-host-common-jvm")

    // Content Negotiation & Serialization
    implementation("io.ktor:ktor-server-content-negotiation-jvm")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm")

    // HTML Builder & Static Content
    implementation("io.ktor:ktor-server-html-builder-jvm")
    implementation("io.ktor:ktor-server-status-pages-jvm")

    // Logging
    implementation("ch.qos.logback:logback-classic:1.4.14")

    // Testing
    testImplementation("io.ktor:ktor-server-tests-jvm")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:1.9.22")
}

// Additional dependencies will be added as you progress through the stages:
//
// Stage 4 - Database:
// implementation("org.jetbrains.exposed:exposed-core:0.45.0")
// implementation("org.jetbrains.exposed:exposed-dao:0.45.0")
// implementation("org.jetbrains.exposed:exposed-jdbc:0.45.0")
// implementation("org.jetbrains.exposed:exposed-java-time:0.45.0")
// implementation("com.h2database:h2:2.2.224")
// implementation("com.zaxxer:HikariCP:5.1.0")
//
// Stage 5 - Authentication:
// implementation("io.ktor:ktor-server-auth-jvm")
// implementation("io.ktor:ktor-server-auth-jwt-jvm")
// implementation("io.ktor:ktor-server-sessions-jvm")
// implementation("at.favre.lib:bcrypt:0.10.2")
//
// Stage 8 - WebSockets:
// implementation("io.ktor:ktor-server-websockets-jvm")
//
// Stage 10 - Production:
// implementation("org.postgresql:postgresql:42.7.1")
