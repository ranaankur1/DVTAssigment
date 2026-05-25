# Consultant Assessment — Submission

This repository contains two deliverables for the assessment:

| Module | Stack | Description |
|--------|-------|-------------|
| [`backend/`](backend/README.md) | Java 17, Vert.x 4.x, Maven | Loyalty Points Quote Service — a reactive HTTP API that calculates loyalty points with FX conversion, tier bonuses, promotional rules, validation, and resilience handling. |
| [`android/`](android/Readme.md) | Kotlin, Jetpack Compose, MVVM | Secure Login app — login validation, account lockout, offline handling, and remember-me persistence, with deterministic unit tests. |

Each module has its own README with full details, business rules, and run instructions.

---

## Quick Start

### Backend
```bash
cd backend
mvn clean test          # run the component test suite
# coverage report: target/site/jacoco/index.html
```

### Android
```bash
cd android
# Open in Android Studio, let Gradle sync, then run the app or:
./gradlew test          # run the unit test suite
```

---

## Repository Layout

```
.
├── backend/    # Vert.x loyalty points service (see backend/README.md)
├── android/    # Android secure login app (see android/Readme.md)
└── README.md   # this file
```
