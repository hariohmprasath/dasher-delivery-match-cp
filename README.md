# Dasher-Delivery Matching Solver

A constraint programming solver for optimal dasher-delivery matching using Google OR-Tools CP-SAT.

## Requirements

- Java 11 or higher
- Gradle (included via wrapper)

## Running the Project

```bash
./gradlew run
```

## Building the Project

```bash
./gradlew build
```

## Project Structure

- `src/main/kotlin/com/doordash/dasher_delivery_solver/` - Main source code
  - `models/` - Data models (Dasher, Delivery, etc.)
  - `constraints/` - Hard and soft constraints
  - `solver/` - CP-SAT solver implementation
  - `utils/` - Utility functions
  - `Main.kt` - Entry point with sample data

## Dependencies

- Google OR-Tools 9.8.3296
- Kotlin 1.9.21

