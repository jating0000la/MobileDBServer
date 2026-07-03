# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Keep Room entities
-keep class com.muxrotechnologies.muxrodatabase.data.model.** { *; }

# Keep domain models
-keep class com.muxrotechnologies.muxrodatabase.domain.model.** { *; }

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Kotlin Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# DataStore
-keep class androidx.datastore.** { *; }

# Navigation
-keepnames class * extends android.os.Parcelable
-keepnames class * extends java.io.Serializable

# Compose
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }

# Material3
-keep class com.google.android.material.** { *; }

# Biometric
-keep class androidx.biometric.** { *; }

# Security Crypto
-keep class androidx.security.crypto.** { *; }

# ZXing QR Code
-keep class com.google.zxing.** { *; }
-keep class com.journeyapps.barcodescanner.** { *; }

# Keep application class
-keep class com.muxrotechnologies.muxrodatabase.MobileDBServerApplication { *; }

# Keep activities
-keep class com.muxrotechnologies.muxrodatabase.MainActivity { *; }

# Keep services
-keep class com.muxrotechnologies.muxrodatabase.service.** { *; }

# Keep workers
-keep class com.muxrotechnologies.muxrodatabase.worker.** { *; }

# Keep util classes
-keep class com.muxrotechnologies.muxrodatabase.util.** { *; }
