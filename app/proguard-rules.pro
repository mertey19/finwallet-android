-keepattributes Signature
-keepattributes *Annotation*
-keep class kotlin.Metadata { *; }
-dontwarn org.jetbrains.annotations.**

-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.** { *; }

-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

-keepnames class kotlinx.serialization.** { *; }
