# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.example.servmanager.data.remote.dto.**$$serializer { *; }
-keepclassmembers class com.example.servmanager.data.remote.dto.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.servmanager.data.remote.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Retrofit & OkHttp
-keepattributes Signature, Exceptions
-keep interface com.example.servmanager.data.remote.servmanagerapi.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**