# Spec: Arena4 - Android Native Client for Arena.ai

## Objective

Build a feature-complete native Android application that mirrors the functionality of [arena.ai](https://arena.ai/), an AI model comparison and chat platform. The app will allow users to:

- Chat with various AI models (text, code, images, search)
- Compare models in Battle Mode (side-by-side)
- Use Agent Mode for autonomous task completion
- Browse leaderboards
- Manage conversations
- Upload images and files

## Tech Stack

- **Language:** Kotlin 1.9+
- **UI Framework:** Jetpack Compose (Material 3)
- **Architecture:** MVVM with Clean Architecture
- **Networking:** OkHttp + Retrofit (with SSE streaming support)
- **State Management:** StateFlow + ViewModel
- **DI:** Hilt
- **Navigation:** Jetpack Navigation Compose
- **Image Loading:** Coil
- **Build System:** Gradle with Kotlin DSL
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 34 (Android 14)

## Commands

```bash
Build: ./gradlew assembleDebug
Test: ./gradlew test
Lint: ./gradlew lint
Install: ./gradlew installDebug
```

## Project Structure

```
app/src/main/java/com/arena4/app/
├── ArenaApp.kt                 # Application class
├── MainActivity.kt             # Single activity
├── di/                         # Dependency injection modules
│   └── AppModule.kt
├── data/
│   ├── api/                    # Retrofit API interfaces
│   │   ├── ArenaApi.kt         # REST endpoints
│   │   └── StreamApi.kt        # SSE streaming
│   ├── model/                  # Data models
│   │   ├── ModelsResponse.kt
│   │   ├── ChatRequest.kt
│   │   ├── ChatResponse.kt
│   │   ├── Conversation.kt
│   │   └── AuthToken.kt
│   ├── repository/             # Repository implementations
│   │   ├── AuthRepository.kt
│   │   ├── ChatRepository.kt
│   │   └── ModelRepository.kt
│   └── local/                  # Local storage
│       ├── PreferencesManager.kt
│       └── Database.kt         # Room DB
├── domain/
│   ├── model/                  # Domain models
│   └── usecase/                # Use cases
├── ui/
│   ├── theme/                  # App theme
│   ├── navigation/             # Nav graph
│   ├── components/             # Shared composables
│   ├── screens/
│   │   ├── splash/
│   │   ├── login/
│   │   ├── home/
│   │   ├── chat/
│   │   ├── battle/
│   │   ├── agent/
│   │   ├── leaderboard/
│   │   └── settings/
│   └── viewmodel/              # ViewModels
└── util/                       # Utilities
```

## API Endpoints Analysis (from LMArenaBridge reverse engineering)

Based on extensive analysis of arena.ai and the LMArenaBridge project:

### Authentication
- `POST /nextjs-api/sign-up` - Anonymous signup with Turnstile token
- Cookie `arena-auth-prod-v1` - Auth session token (base64 encoded JWT)
- Supabase JWT refresh endpoints

### Chat / Model Interaction
- `POST /nextjs-api/stream/create-evaluation` - Create new chat evaluation (Battle Mode)
- `POST /nextjs-api/stream/post-to-evaluation/{sessionId}` - Continue conversation
- `PUT /nextjs-api/stream/retry-evaluation-session-message/{sessionId}/messages/{msgId}` - Retry message generation

### Model & Leaderboard Data
- Page HTML contains `initialModels` JSON array with all model data
- Model capabilities: `outputCapabilities.text`, `outputCapabilities.image`, `outputCapabilities.search`
- Leaderboards available at arena.ai/leaderboard

### Image Upload
- Uses Next.js Server Actions with `generateUploadUrl` and `getSignedUrl`
- Upload to Cloudflare R2 storage
- Format: `POST /` with `Next-Action` header

### Stream Format
- SSE-like streaming with custom prefixes:
  - `a0:"text_chunk"` - Text content
  - `ag:"reasoning_chunk"` - Reasoning/thinking content
  - `ac:{...}` - Citations (search models)
  - `a2:[...]` - Image generation results
  - `ad:{...}` - Metadata/finish reason
  - `a3:"error"` - Error messages

### reCAPTCHA
- Sitekey: `6Led_uYrAAAAAKjxDIF58fgFtX3t8loNAK85bW9I`
- Fallback V2 sitekey: `6Ld7ePYrAAAAAB34ovoFoDau1fqCJ6IyOjFEQaMn`

## Key Features to Implement

1. **Login/Authentication** - Anonymous signup, token management
2. **Direct Chat** - Single model chat with streaming responses
3. **Battle Mode** - Side-by-side model comparison with voting
4. **Agent Mode** - Autonomous task completion with tools
5. **Leaderboard Browse** - View model rankings
6. **Image Support** - Upload images, generate images
7. **Model Selection** - Browse and select from available models
8. **Conversation History** - Persistent chat history
9. **Settings** - Theme, model preferences, account management

## Success Criteria

- [ ] App compiles and runs on Android 8.0+
- [ ] User can sign in anonymously
- [ ] User can chat with text models with streaming responses
- [ ] User can use Battle Mode with two models
- [ ] User can use Agent Mode
- [ ] User can upload and view images
- [ ] User can browse leaderboards
- [ ] Conversations persist locally
- [ ] UI matches arena.ai functionality
- [ ] All states handled (loading, error, empty)

## Open Questions

- How to handle reCAPTCHA verification in native Android (WebView or native reCAPTCHA)?
- Should we use Supabase directly or go through arena.ai's own API?

## Boundaries

### Always Do
- Validate all user input at UI boundary
- Handle loading, error, and empty states in every screen
- Store auth tokens securely (EncryptedSharedPreferences)
- Use Material 3 design tokens consistently
- Test every screen with unit tests
- Handle streaming disconnections gracefully

### Ask First
- Add new dependencies (approve at code review)
- Change the API communication layer
- Modify the core architecture

### Never Do
- Hardcode API keys or secrets
- Store auth tokens in plain SharedPreferences
- Bypass error handling
- Use deprecated Android APIs
- Commit debug logs
