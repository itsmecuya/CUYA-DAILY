# CUYA DAILY — R8 / ProGuard Keep Rules (v1.4.0)
# Preserves kotlinx.serialization reflection/companions, Compose/DataStore contracts,
# Credential Manager Google ID types, and Java ECDSA P-256 / AES-GCM crypto entrypoints.

# --- Kotlin & kotlinx.serialization ---
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Preserve all @Serializable models and their Companion serializer() across domain, identity, sync, updates, and intelligence
-if @kotlinx.serialization.Serializable class com.example.**
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class com.example.**
-keep class <1>$$serializer { *; }
-keep class com.example.model.** { *; }
-keep class com.example.core.contracts.** { *; }
-keep class com.example.identity.** { *; }
-keep class com.example.intelligence.** { *; }
-keep class com.example.updates.** { *; }
-keep class com.example.integrations.** { *; }
-keep class com.example.sync.** { *; }
-keep class com.example.expansion.** { *; }
-keep class com.example.knowledge.** { *; }

# Keep enum values & names used for serialization and navigation restoration
-keepclassmembers enum com.example.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# --- Kotlin Coroutines ---
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.flow.**

# --- Jetpack Credential Manager & Google Identity ---
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep class com.google.android.gms.auth.api.identity.** { *; }
-keep class com.google.android.gms.common.api.Scope { *; }
-keep class com.google.android.gms.common.api.ApiException { *; }
-dontwarn androidx.credentials.**
-dontwarn com.google.android.gms.**

# --- Java Security / ECDSA P-256 / Android Keystore AES-GCM ---
-keep class java.security.** { *; }
-keep class javax.crypto.** { *; }
-dontwarn java.lang.invoke.StringConcatFactory
