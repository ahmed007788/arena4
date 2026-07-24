# Spec: Arena4 Android App

## Objective
Build a native Android application that mirrors the full functionality of arena.ai - a community-powered AI model evaluation platform where users can chat, compare, and vote for the world's best AI models.

## Tech Stack
- **Language:** Kotlin 1.9+
- **UI Framework:** Jetpack Compose with Material3 Design
- **Architecture:** MVVM (Model-View-ViewModel)
- **DI:** Dagger Hilt
- **Networking:** Retrofit + OkHttp + WebSockets (OkHttp)
- **Local Storage:** Room Database
- **WebView:** Android WebView with JavaScript Bridge
- **Auth:** OAuth 2.0 / WebView-based session management
- **Image Loading:** Coil
- **Navigation:** Jetpack Navigation Compose
- **Minimum SDK:** Android 8.0 (API 26)
- **Target SDK:** Android 34

## Commands
- **Build:** ./gradlew assembleDebug
- **Test:** ./gradlew test
- **Run:** ./gradlew installDebug

## Project Structure
```
app/
├── src/main/java/com/arena4/
│   ├── ArenaApp.kt                  # Application class
│   ├── MainActivity.kt              # Main entry point
│   ├── di/                           # Dependency Injection
│   │   ├── AppModule.kt
│   │   ├── NetworkModule.kt
│   │   └── DatabaseModule.kt
│   ├── data/
│   │   ├── local/                    # Room DB, DataStore
│   │   │   ├── AppDatabase.kt
│   │   │   ├── dao/
│   │   │   └── entity/
│   │   ├── remote/                   # API services
│   │   │   ├── ArenaApiService.kt
│   │   │   ├── LeaderboardApi.kt
│   │   │   └── WebSocketService.kt
│   │   ├── repository/
│   │   └── model/
│   ├── domain/
│   │   ├── model/                    # Domain models
│   │   └── usecase/
│   ├── ui/
│   │   ├── navigation/
│   │   ├── theme/
│   │   ├── components/               # Shared UI components
│   │   ├── auth/
│   │   ├── home/
│   │   ├── battle/
│   │   ├── chat/
│   │   ├── sidebyside/
│   │   ├── codearena/
│   │   ├── agent/
│   │   ├── leaderboard/
│   │   └── settings/
│   └── util/
└── src/main/res/
    ├── values/
    ├── drawable/
    └── raw/
```

## Features (In Priority Order)

### Phase 1: Foundation
1. Project setup with Gradle, Compose, Hilt
2. Navigation framework with all routes
3. Theme system matching arena.ai design (dark/light)
4. WebView-based authentication system

### Phase 2: Core Features
5. Home screen with mode selection
6. Leaderboard (native, using public API)
7. Battle Mode (WebView-based)
8. Direct Chat Mode (WebView-based)

### Phase 3: Advanced Features
9. Side by Side Mode
10. Code Arena
11. Agent Mode
12. Settings & Profile

## UI Design (Arena.ai Style)
- **Colors:** Dark theme with purple/blue accents
- **Sidebar:** Left sidebar navigation with icons
- **Typography:** Clean, modern sans-serif
- **Components:** Cards, chips, rounded buttons
- **Logo:** Arena AI brand mark

## Data Sources
1. **Leaderboard Data:** GitHub API (oolong-tea/arena-ai-leaderboards) - public JSON
2. **Chat/Battle:** WebView with arena.ai website - authenticated session
3. **HuggingFace Dataset:** lmarena-ai/leaderboard-dataset for historical data

## Success Criteria
- [ ] User can log in with arena.ai credentials
- [ ] User can view leaderboard rankings
- [ ] User can use Battle Mode
- [ ] User can chat directly with models
- [ ] User can use Side by Side Mode
- [ ] User can access Code Arena
- [ ] User can use Agent Mode
- [ ] App matches arena.ai design
- [ ] App is stable and responsive
