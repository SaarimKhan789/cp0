#############################################
# VAUTLY PASSWORD MANAGER - PROGUARD RULES
#############################################
# This file contains ProGuard/R8 rules to:
# 1. Obfuscate code (make reverse engineering harder)
# 2. Shrink APK size (remove unused code)
# 3. Optimize performance
# 4. Protect sensitive security logic

#############################################
# DEBUGGING & STACK TRACES
#############################################
# Keep line numbers for debugging crash reports
-keepattributes SourceFile,LineNumberTable

# Rename source file to make reverse engineering harder
-renamesourcefileattribute SourceFile

# Keep exception stack traces readable
-keepattributes Exceptions

#############################################
# KOTLIN
#############################################
# Keep Kotlin metadata
-keep class kotlin.Metadata { *; }

# Keep Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Keep Kotlin serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-dontnote kotlinx.serialization.SerializationKt

# Keep companion objects
-keepclassmembers class **$Companion {
    <fields>;
}

#############################################
# ROOM DATABASE
#############################################
# Keep Room entities (data classes)
-keep @androidx.room.Entity class * { *; }
-keep class com.example.vautly.data.User { *; }
-keep class com.example.vautly.data.VaultEntry { *; }
-keep class com.example.vautly.data.PasswordEntry { *; }
-keep class com.example.vautly.data.CreditCardEntry { *; }
-keep class com.example.vautly.data.IdDocumentEntry { *; }

# Keep Room DAOs (interfaces)
-keep interface com.example.vautly.data.UserDao { *; }
-keep interface com.example.vautly.data.VaultEntryDao { *; }

# Keep Room database class
-keep class com.example.vautly.data.AppDatabase { *; }

# Keep Room-generated classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Database class *
-dontwarn androidx.room.paging.**

# Keep Room TypeConverters
-keep class com.example.vautly.data.Converters { *; }

#############################################
# JETPACK COMPOSE
#############################################
# Keep Composable functions
-keep @androidx.compose.runtime.Composable public class * { *; }
-keepclassmembers @androidx.compose.runtime.Stable class * { *; }

# Keep Compose runtime
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }
-keep class androidx.compose.foundation.** { *; }
-keep class androidx.compose.material3.** { *; }

# Keep Compose navigation
-keep class androidx.navigation.** { *; }

#############################################
# VIEWMODEL & LIFECYCLE
#############################################
# Keep ViewModels
-keep class * extends androidx.lifecycle.ViewModel {
    <init>();
}
-keep class * extends androidx.lifecycle.AndroidViewModel {
    <init>(android.app.Application);
}

# Keep ViewModel constructors
-keepclassmembers class com.example.vautly.viewmodel.** {
    <init>(...);
}

#############################################
# SECURITY - ENCRYPTION (CRITICAL!)
#############################################
# Keep public API of EncryptionManager but obfuscate internals
-keep public class com.example.vautly.util.EncryptionManager {
    public <methods>;
}

# Keep all crypto classes (needed for encryption to work)
-keep class javax.crypto.** { *; }
-keep class javax.crypto.spec.** { *; }
-keep class java.security.** { *; }
-keep class org.bouncycastle.** { *; }

# Keep Spring Security Crypto (for BCrypt)
-keep class org.springframework.security.crypto.** { *; }

# Keep security providers
-keep class * extends java.security.Provider

#############################################
# DATA CLASSES & ENUMS
#############################################
# Keep data class structure
-keepclassmembers class com.example.vautly.data.** {
    <fields>;
    <init>(...);
}

# Keep enums
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep EntryType enum
-keep class com.example.vautly.data.EntryType { *; }

#############################################
# ANDROID COMPONENTS
#############################################
# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep Activity constructors
-keepclassmembers class * extends android.app.Activity {
    public void *(android.view.View);
}

# Keep view constructors
-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

# Keep Parcelables
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# Keep Serializable
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

#############################################
# GSON (if using for JSON parsing)
#############################################
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**

-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Keep generic signature for Gson
-keepattributes Signature

# Keep JsonConverter class (if you have one)
-keep class com.example.vautly.util.JsonConverter { *; }

#############################################
# REMOVE DEBUG LOGS IN RELEASE
#############################################
# Remove all Log.d, Log.v, Log.i calls (but keep Log.e, Log.w for crashes)
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Remove println statements
-assumenosideeffects class java.io.PrintStream {
    public void println(%);
    public void println(**);
}

# Remove printStackTrace() in release
-assumenosideeffects class java.lang.Throwable {
    public void printStackTrace();
}

#############################################
# BACKUP & RESTORE
#############################################
# Keep BackupManager classes
-keep class com.example.vautly.data.BackupManager { *; }
-keep class com.example.vautly.util.BackupHelper { *; }

#############################################
# REPOSITORIES
#############################################
# Keep repository classes (might be accessed via reflection)
-keep class com.example.vautly.data.*Repository { *; }

#############################################
# OPTIMIZATION
#############################################
# Enable aggressive optimization
-optimizations !code/simplification/arithmetic,!code/simplification/cast,!field/*,!class/merging/*
-optimizationpasses 5
-allowaccessmodification

# Merge classes
-repackageclasses ''

# Remove unnecessary metadata
-dontwarn javax.annotation.**
-dontwarn javax.inject.**

#############################################
# SUPPRESS WARNINGS
#############################################
# Ignore warnings from third-party libraries
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn org.slf4j.**
-dontwarn okhttp3.**
-dontwarn okio.**

# Ignore warnings from Kotlin
-dontwarn kotlin.reflect.jvm.internal.**

# Ignore warnings from AndroidX
-dontwarn androidx.window.extensions.**
-dontwarn androidx.window.sidecar.**

#############################################
# KEEP ANNOTATIONS
#############################################
# Keep annotations for runtime
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeInvisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations
-keepattributes RuntimeInvisibleParameterAnnotations
-keepattributes AnnotationDefault

#############################################
# ADDITIONAL SECURITY
#############################################
# Obfuscate string constants (makes reverse engineering harder)
-adaptclassstrings

# Rename packages to make code harder to understand
-flattenpackagehierarchy

# Remove unused code
-dontshrink

#############################################
# CRASH REPORTING (OPTIONAL)
#############################################
# If using Firebase Crashlytics, uncomment:
# -keepattributes *Annotation*
# -keepattributes SourceFile,LineNumberTable
# -keep public class * extends java.lang.Exception
# -keep class com.google.firebase.** { *; }
# -dontwarn com.google.firebase.**

#############################################
# END OF VAUTLY PROGUARD RULES
#############################################