# Keep Kotlinx Serialization classes & serializers intact under R8 minification
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.cuya.daily.core.model.**$$serializer { *; }
-keepclassmembers class com.cuya.daily.core.model.** {
    *** Companion;
}

# Room entities & database classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
