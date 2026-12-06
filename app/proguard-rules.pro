# AKHOR Release ProGuard / R8 Rules
# Protects BuildConfig fields, Retrofit service interfaces, Moshi DTOs, and Firebase/Credential APIs
# whenever isMinifyEnabled = true is enabled for Play Store / release builds.

-keep class com.ashadujjaman.akhor.BuildConfig { *; }

# Keep Retrofit service methods and DTO / domain models serialized by Moshi
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keep class com.ashadujjaman.akhor.data.remote.** { *; }
-keep class com.ashadujjaman.akhor.domain.model.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Moshi & generated JsonAdapters
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}
-keep class com.squareup.moshi.** { *; }
-keep class * extends com.squareup.moshi.JsonAdapter { *; }

# OkHttp / Okio
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Google Play Services / Credential Manager / Firebase Auth
-keepnames class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn com.google.errorprone.annotations.**
