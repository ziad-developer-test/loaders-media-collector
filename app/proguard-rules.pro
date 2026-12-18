# Production R8 / ProGuard rules for LOADERS

# Keep line numbers for crash diagnostics while hiding original file names
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Strip debug/verbose/info logs in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Kotlinx Serialization
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.SerializationKt
-keep,includedescriptorclasses class com.example.**$$serializer { *; }
-keepclassmembers class com.example.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
-dontwarn androidx.room.paging.**

# youtubedl-android / FFmpeg / Aria2c native & reflection wrappers
-keep class com.yausername.** { *; }
-dontwarn com.yausername.**

# OkHttp / Okio / Conscrypt
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**

# AndroidX WebKit
-keep class androidx.webkit.** { *; }
-dontwarn androidx.webkit.**

# JNI native methods required by bundled binaries (youtubedl-android / FFmpeg / Python)
-keepclasseswithmembers,includedescriptorclasses class * {
    native <methods>;
}

# App Links & Core models kept for serialization/reflection safety
-keep class com.example.ui.navigation.LoadersRoute** { *; }
-keep class com.example.domain.model.** { *; }
