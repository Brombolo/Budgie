# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep Room entities and backup models for Moshi reflection (KotlinJsonAdapterFactory)
-keep class com.example.data.** { *; }
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keep class kotlin.Metadata { *; }

# Moshi
-keepclassmembers class kotlin.jvm.internal.DefaultConstructorMarker { *; }
-keep class com.squareup.moshi.** { *; }
