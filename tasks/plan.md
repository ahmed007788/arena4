# Implementation Plan: Arena4 Android App

## Overview

Build a complete native Android application that replicates arena.ai's functionality: model chat, battle mode, agent mode, leaderboards, and image support.

## Architecture Decisions

1. **MVVM + Clean Architecture** - Separates concerns for testability
2. **Jetpack Compose** - Modern declarative UI
3. **SSE Streaming with OkHttp** - For real-time chat responses
4. **Room Database** - Local conversation persistence
5. **Hilt** - Dependency injection
6. **WebView for reCAPTCHA** - Since arena.ai uses reCAPTCHA v3/v2, we'll use a WebView-based approach for initial auth

## Task List

### Phase 1: Foundation
- [ ] Task 1: Set up Android project structure with Gradle
- [ ] Task 2: Create data models (API models, domain models, Room entities)
- [ ] Task 3: Implement API service interfaces (Retrofit + OkHttp)
- [ ] Task 4: Implement local storage (Room + DataStore)
- [ ] Task 5: Set up DI with Hilt
- [ ] Task 6: Create UI theme and design system

### Checkpoint: Foundation
- [ ] Project compiles successfully
- [ ] All models defined
- [ ] API stubs in place

### Phase 2: Core Features
- [ ] Task 7: Implement Auth flow (anonymous sign-up, token storage)
- [ ] Task 8: Build Home screen with mode selection
- [ ] Task 9: Implement Direct Chat with streaming
- [ ] Task 10: Implement Model selection dialog
- [ ] Task 11: Build Conversation list and history
- [ ] Task 12: Implement Battle Mode (side-by-side comparison)
- [ ] Task 13: Implement Agent Mode
- [ ] Task 14: Implement Leaderboard screen

### Checkpoint: Core Features
- [ ] User can chat with models
- [ ] Battle mode works
- [ ] Agent mode works
- [ ] Conversations are saved

### Phase 3: Advanced Features
- [ ] Task 15: Image upload and generation support
- [ ] Task 16: Settings screen
- [ ] Task 17: Error handling and retry logic
- [ ] Task 18: Network connectivity handling

### Phase 4: Polish
- [ ] Task 19: Animations and transitions
- [ ] Task 20: Accessibility
- [ ] Task 21: Performance optimization
- [ ] Task 22: Testing (unit + UI)

## Risks and Mitigations

| Risk | Impact | Mitigation |
|------|--------|------------|
| reCAPTCHA blocks automated access | High | WebView-based auth with manual intervention fallback |
| API changes without notice | High | Abstract API layer, monitor for changes |
| SSE format differs | Medium | Flexible stream parser with fallback |
| Android fragmentation | Medium | Test on API 26+, use compatible libraries |
| Large model list | Low | Pagination, local caching |

## Open Questions

- Should we use arena.ai's own auth or Supabase directly?
- How to handle the Turnstile/Cloudflare challenge in native app?
