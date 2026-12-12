# Agent Instructions for Rooted

## Project Overview

Rooted is a private, offline-first Android application for personal growth, Catholic faith, sobriety accountability, fitness, and simple nutrition tracking.

**Philosophy: "Fall. Rise. Keep growing."**

## Critical Rules

### Build Configuration
- DO NOT change AGP version (9.5.3)
- DO NOT change Kotlin version (2.2.10)
- DO NOT change Gradle wrapper version (9.6.0)
- DO NOT change JDK version (11)
- DO NOT introduce Java toolchain download requirements
- DO NOT replace existing Compose setup
- DO NOT add dependencies unless genuinely needed

### Architecture
- Package: com.rooted.app
- MVVM with Repository pattern
- Feature-based modules: home, faith, fitness, nutrition, journal, settings
- Core: design, navigation
- Domain layer for business logic
- Data layer for repositories

### Design System
**All UI work must follow DESIGN.md.**

- Forest Green: #172E29 (primary light, background dark)
- Deep Green: #29453A (secondary, surface dark)
- Sage: #6D9879 (primary container, primary dark)
- Muted Gold: #D7B982 (tertiary)
- Warm Ivory: #F5F1E7 (background light)
- Neutral: #E8E5DC (surface variant light)
- White: #FFFFFF (surface light)

### Product Rules
- No guilt, no shame messaging
- Privacy first: all data local, no analytics
- Sobriety tracking with dignity
- Simplicity over features
- Catholic identity in Faith feature
- Visual restraint: no gradients, decorative lines
- Accessibility: dynamic type, TalkBack, contrast AA

### Faith content database
- Any change to faith_content.db must bump FaithDatabase version AND the asset's PRAGMA user_version to the same number.
- FaithDatabase is replaced on every bump. Never store user data in it (highlights, streaks, etc. belong in RootedDatabase).

## Development Commands

```bash
# Build debug APK
./gradlew.bat assembleDebug

# Run unit tests
./gradlew.bat test

# Run instrumented tests
./gradlew.bat connectedAndroidTest

# Lint
./gradlew.bat lint
```

## File Conventions

- Composables: PascalCase, stateless preferred
- ViewModels: FeatureNameViewModel
- Use Cases: VerbNounUseCase
- Repositories: FeatureNameRepository (interface in domain, impl in data)
- Previews: Every screen + major component

## Navigation

- 5 bottom nav destinations: Home, Faith, Fitness, Nutrition, Journal
- Settings accessible from Home only
- NavHost in MainActivity with Scaffold bottomBar

## Testing

- Unit tests for ViewModels, Use Cases, Repositories
- UI tests for navigation and screen rendering
- No Robolectric for pure Kotlin layers
- Target >80% domain coverage