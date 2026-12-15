# Bues App — reglas de ofuscación/reducción (release)
# Moshi usa reflexión (KotlinJsonAdapterFactory) sobre DTOs y entidades;
# Room/Firebase/Compose referencian clases por nombre en varios puntos.
-keep class com.galibu.core.data.remote.** { *; }
-keep class com.galibu.core.data.model.** { *; }
-keep class com.galibu.core.data.local.** { *; }
-keep class com.galibu.core.data.firebase.** { *; }
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**
-keep class androidx.room.** { *; }
-keep class kotlinx.coroutines.** { *; }
-keep class kotlin.Metadata { *; }
-keepattributes Signature,InnerClasses,EnclosingMethod
-dontwarn org.slf4j.**
-dontwarn com.google.errorprone.**
-dontwarn com.google.j2objc.**
