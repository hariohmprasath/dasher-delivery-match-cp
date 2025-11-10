plugins {
    kotlin("jvm") version "1.9.21"
    application
}

group = "com.doordash"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    // Google OR-Tools for constraint programming
    implementation("com.google.ortools:ortools-java:9.8.3296")
    
    // Kotlin standard library
    implementation(kotlin("stdlib"))
    
    // Logging (fallback for missing DoorDash libs)
    implementation("org.slf4j:slf4j-api:2.0.9")
    implementation("org.slf4j:slf4j-simple:2.0.9")
}

application {
    mainClass.set("com.doordash.dasher_delivery_solver.Main")
}

tasks {
    named<JavaExec>("run") {
        standardInput = System.`in`
    }
}

kotlin {
    jvmToolchain(11)
}

