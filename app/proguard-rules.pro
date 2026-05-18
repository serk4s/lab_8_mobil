# Proguard & R8 Optimization Rules for Release Build

# Room Database Retention
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep class * extends androidx.room.RoomDatabase
-keep class * implements androidx.room.migration.Migration
-dontwarn androidx.room.paging.**

# Koin Dependency Injection
-keep class org.koin.** { *; }
-dontwarn org.koin.**

# AppMetrica Analytics SDK
-keep class io.appmetrica.analytics.** { *; }
-keep interface io.appmetrica.analytics.** { *; }
-dontwarn io.appmetrica.analytics.**

# Firebase SDK
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Domain Models Obfuscation Retention (to prevent serialization issues)
-keep class edu.lab7.feature.profile.domain.model.** { *; }
-keep class edu.lab7.feature.tasks.domain.model.** { *; }
-keep class edu.lab7.feature.auth.domain.model.** { *; }
-keep class edu.lab7.feature.about.domain.model.** { *; }
