# Task List: Arena4 Android App

## Phase 1: Foundation

### Task 1: Set up Android project structure
**Description:** Create the Android project with Gradle Kotlin DSL, configure dependencies, and set up the basic project structure.

**Acceptance criteria:**
- [ ] Project compiles with `./gradlew assembleDebug`
- [ ] All dependencies declared in build.gradle.kts
- [ ] Application class and MainActivity created
- [ ] Package structure follows clean architecture

**Verification:**
- [ ] `./gradlew assembleDebug` succeeds
- [ ] App launches on emulator

**Files likely touched:**
- `build.gradle.kts` (root + app)
- `settings.gradle.kts`
- `gradle.properties`
- `app/src/main/.../ArenaApp.kt`
- `app/src/main/.../MainActivity.kt`

### Task 2: Create data models
**Description:** Define all data models for API responses, domain models, and Room entities.

**Acceptance criteria:**
- [ ] All API response models defined
- [ ] Domain models separate from data models
- [ ] Room entities defined
- [ ] JSON serialization annotations added

**Verification:**
- [ ] Models compile without errors

### Task 3: Implement API service interfaces
**Description:** Create Retrofit interfaces and OkHttp client configuration with SSE streaming support.

**Acceptance criteria:**
- [ ] ArenaApi interface with all endpoints
- [ ] Streaming support for chat completions
- [ ] Interceptor for auth token injection
- [ ] Error handling with proper exceptions

**Verification:**
- [ ] API module compiles

### Task 4: Implement local storage
**Description:** Set up Room database and DataStore for preferences.

**Acceptance criteria:**
- [ ] Room database with DAOs
- [ ] EncryptedSharedPreferences for auth tokens
- [ ] DataStore for user preferences

**Verification:**
- [ ] Database migrations work

### Task 5: Set up DI with Hilt
**Description:** Configure Hilt for dependency injection across the app.

**Acceptance criteria:**
- [ ] Hilt modules for network, database, repository
- [ ] ViewModel injection works

### Task 6: Create UI theme
**Description:** Define Material 3 theme, typography, colors, and reusable composables.

**Acceptance criteria:**
- [ ] Material 3 theme defined
- [ ] Color scheme matches arena.ai (dark blue/purple)
- [ ] Reusable composable components created

## Phase 2: Core Features

### Task 7: Implement Auth flow
**Description:** Anonymous sign-up with token management.

**Acceptance criteria:**
- [ ] Anonymous user sign-up on first launch
- [ ] Auth token securely stored
- [ ] Token refresh logic
- [ ] Login state persisted

### Task 8: Build Home screen
**Description:** Home screen with mode selection (Chat, Battle, Agent, Leaderboard).

**Acceptance criteria:**
- [ ] Four mode cards displayed
- [ ] Navigation to each mode
- [ ] Attractive Material 3 design

### Task 9: Implement Direct Chat
**Description:** Single model chat with streaming responses.

**Acceptance criteria:**
- [ ] Message list with user/assistant bubbles
- [ ] Streaming text display
- [ ] Reasoning/thinking display
- [ ] Chat input with send button
- [ ] Model name displayed

### Task 10: Model Selection
**Description:** Dialog to browse and select from available models.

**Acceptance criteria:**
- [ ] Model list fetched from API
- [ ] Filter by text/image/search capability
- [ ] Category tabs
- [ ] Search functionality

### Task 11: Conversation History
**Description:** List and manage conversations.

**Acceptance criteria:**
- [ ] Conversation list screen
- [ ] Delete conversations
- [ ] Resume previous conversation

### Task 12: Battle Mode
**Description:** Side-by-side comparison of two models.

**Acceptance criteria:**
- [ ] Two model selection
- [ ] Split view showing both responses
- [ ] Streaming for both simultaneously
- [ ] Vote mechanism

### Task 13: Agent Mode
**Description:** Autonomous task completion.

**Acceptance criteria:**
- [ ] Agent chat interface
- [ ] Tool usage visualization
- [ ] Workspace/file display
- [ ] Task progress indicator

### Task 14: Leaderboard
**Description:** View model rankings.

**Acceptance criteria:**
- [ ] Leaderboard tabs (Text, Code, Image, Agent)
- [ ] Model ranking with scores
- [ ] Top models highlighted

## Phase 3: Advanced Features

### Task 15: Image Support
**Description:** Upload images and view generated images.

**Acceptance criteria:**
- [ ] Image picker from gallery/camera
- [ ] Image upload with progress
- [ ] Display generated images
- [ ] Image preview

### Task 16: Settings
**Description:** App settings screen.

**Acceptance criteria:**
- [ ] Theme toggle (light/dark)
- [ ] Default model selection
- [ ] Clear data option
- [ ] About section

### Task 17: Error Handling
**Description:** Comprehensive error handling and retry logic.

**Acceptance criteria:**
- [ ] Network errors handled gracefully
- [ ] Retry mechanism for failed requests
- [ ] Offline state indicator
- [ ] Error toast/dialog consistently

### Task 18: Network Handling
**Description:** Network connectivity monitoring.

**Acceptance criteria:**
- [ ] Connectivity observer
- [ ] Offline banner
- [ ] Automatic reconnection

## Testing

### Task 19: Unit Tests
**Description:** Test repositories, viewmodels, and use cases.

### Task 20: UI Tests
**Description:** Compose UI tests for critical flows.
