# Rooted

A private, offline-first Android application for personal growth, Catholic faith, sobriety accountability, fitness, and simple nutrition tracking.

## Philosophy

**" Fall. Rise. Keep growing.\**

Rooted is a calm, private space where someone can grow in faith, discipline, and personal wellbeing.

### Core Principles

- Encourage consistency without creating guilt -- No shame for missed days or broken streaks
- Treat sobriety tracking with dignity and privacy -- Your journey, your pace
- Avoid unnecessary tracking and complicated statistics -- Simple awareness over obsession
- Work entirely offline -- No mandatory accounts, cloud services, or backend
- Store personal information locally -- You own your data completely

## Features

### Home
Future overview of sobriety progress, daily readings, workouts, meals, and prayer reminders.

### Faith
Catholic readings, scripture, Rosary, Divine Mercy Chaplet, and prayer library.

### Fitness
Home workout rotation covering chest, arms, and legs.

### Nutrition
Simple meal counter and protein encouragement. No calorie tracking.

### Journal
Private reflections, gratitude, and prayer journal.

## Technology Stack

- Language: Kotlin
- UI: Jetpack Compose with Material 3
- Architecture: MVVM with Repository pattern
- Async: Kotlin Coroutines and Flow
- Navigation: Jetpack Navigation Compose
- Min SDK: 24 (Android 7.0)
- Target SDK: 37 (Android 14)

## Design System

### Color Palette

| Color | Hex | Usage |
|-------|-----|-------|
| Forest Green | #172E29 | Primary (light), Background (dark) |
| Deep Green | #29453A | Secondary, Surface (dark) |
| Sage | #6D9879 | Primary Container, Primary (dark) |
| Muted Gold | #D7B982 | Tertiary, Accents |
| Warm Ivory | #F5F1E7 | Background (light) |
| Neutral | #E8E5DC | Surface Variant (light) |
| White | #FFFFFF | Surface (light) |

## Getting Started

### Prerequisites

- Android Studio Koala or later
- JDK 11 or later
- Android SDK 37

### Building

\\\ash
./gradlew.bat assembleDebug
\\\

### Running Tests

\\\ash
./gradlew.bat test
./gradlew.bat connectedAndroidTest
\\\

## Project Structure

\\\
com.rooted.app
|-- core
| |-- design # Theme, colors, typography
| |-- navigation # Navigation setup, bottom bar
|-- data # Repositories, data sources
|-- domain # Use cases, business logic
|-- feature
| |-- home # Home screen & overview
| |-- faith # Catholic faith features
| |-- fitness # Workout tracking
| |-- nutrition # Meal & protein tracking
| |-- journal # Private journaling
| |-- settings # App preferences
\\\

## License

Private project. Not for distribution.
