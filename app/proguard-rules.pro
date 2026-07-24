# Arena4 ProGuard Rules

# Keep Retrofit interfaces
-keep,allowobfuscation interface com.arena4.app.data.api.ArenaApi

# Keep Gson serialization
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.arena4.app.data.model.** { *; }
-keep class com.google.gson.** { *; }

# Keep Room entities
-keep class com.arena4.app.data.model.ConversationEntity { *; }
-keep class com.arena4.app.data.model.MessageEntity { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
