# Secure Login App (Android)

A **Secure Login application** built with **Android (Kotlin + Jetpack Compose)** following **MVVM architecture**, with a strong focus on **state management, testability, deterministic async behavior, and clean code**.

This project was developed as part of a mobile engineering assignment to demonstrate **login validation, lockout handling, offline handling, remember-me persistence, and comprehensive testing**.

---

## ✨ Features

### Core Functionality
- Username & password validation
- Input sanitization (allowed characters + length limits)
- Login failure tracking
- Account lockout after **3 consecutive failures**
- Time-based lockout that expires automatically (1 minute block)
- Lockout state persisted across app restarts
- Offline login prevention
- “Remember Me” token persistence
- Session restoration on app launch
- Clear and user-friendly error handling
- Navigation to welcome screen on successful login

### UX States
- Disabled login button for invalid input
- Loading indicator during authentication
- Inline validation errors
- Global error messages (network, lockout, invalid credentials)

---

## 🏗 Architecture

The app follows **MVVM (Model–View–ViewModel)**:

```
View (Compose UI)
   ↓
ViewModel (UI state + business logic)
   ↓
Repository / Observers (injected dependencies)
```

### Key Principles
- Single source of truth for UI state via `StateFlow`
- Immutable UI state model (`AuthUiState`)
- One-shot navigation events delivered via a `Channel`
- Dependency injection through the constructor (`AuthRepository`, `ConnectivityObserver`)
- Deterministic coroutine testing using a test dispatcher rule

---

## 📁 Project Structure

```
app/src/main/java/com/test/authloginappui/
├── MainActivity.kt
├── data/
│   └── AuthRepository.kt          # Simulated login + SharedPreferences persistence
├── network/
│   └── ConnectivityObserver.kt    # Network connectivity check
├── state/
│   └── AuthUiState.kt             # Immutable UI state model
├── ui/
│   ├── screen/
│   │   ├── AuthScreen.kt          # Login screen (Compose)
│   │   └── WelcomeScreen.kt       # Post-login screen
│   └── theme/                     # Compose theme (Color, Theme, Type)
├── util/
│   └── LoginErrorMessages.kt      # Centralized error strings
└── viewmodel/
    ├── AuthViewModel.kt           # State + login/lockout logic
    └── AuthViewModelFactory.kt    # Supplies dependencies to the ViewModel

app/src/test/java/com/test/authloginappui/
├── AuthViewModelTest.kt           # ViewModel unit tests
└── MainDispatcherRule.kt          # Swaps Main dispatcher for deterministic tests

app/src/androidTest/java/com/test/authloginappui/
└── AuthUiTest.kt                  # Compose UI test
```

---

## 🔐 Authentication & Persistence

- Login is **simulated** in `AuthRepository` against hardcoded demo credentials (no backend call).
- The auth token and lockout timestamp are stored in **app-private `SharedPreferences`** (`MODE_PRIVATE`).
- The token is only persisted when **“Remember Me”** is enabled.
- On launch, a saved token restores the session and a still-active lockout timestamp re-applies the block.

### Demo Credentials

| Field    | Value      |
|----------|------------|
| Username | `cbanka`   |
| Password | `banka123` |

> Any other combination is treated as an invalid login and counts toward the lockout threshold.

---

## 🧪 Testing Strategy

### Unit Tests (`AuthViewModelTest`)
- Input validation (empty username / password / both)
- Successful login and navigation event emission
- Failed-login handling and failure-count increment
- Account lockout after 3 consecutive failures
- Lockout message and expiry behavior
- Offline handling (login blocked when disconnected)
- Remember-me persistence and session restoration

Dependencies are mocked so the ViewModel logic is tested in isolation.

#### Deterministic Coroutines
- `MainDispatcherRule` swaps the Main dispatcher for a `StandardTestDispatcher`.
- Tests advance the scheduler explicitly, avoiding flaky async behavior.

### UI Test (`AuthUiTest`)
- Compose UI test covering the core login interaction.

---

## 🧩 Dependency Isolation

External dependencies are injected via the constructor and mocked in tests:
- Authentication / persistence (`AuthRepository`)
- Network connectivity (`ConnectivityObserver`)

This keeps the ViewModel pure, easy to mock, and well-covered by tests.

---

## 🚀 How to Run

1. Open the project in **Android Studio**
2. Let **Gradle sync** finish
3. Run the app on an emulator or device
4. Sign in with the demo credentials above
5. Run the unit tests from `app/src/test` (or `./gradlew test`)

---
