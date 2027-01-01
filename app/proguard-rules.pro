# Room: keep entities, DAOs and database implementations (reflection on field names)
-keep class com.fastingtracker.data.local.entity.** { *; }
-keep class com.fastingtracker.data.local.dao.** { *; }
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
    @androidx.room.* <fields>;
}

# Gson: keep reflection models, TypeAdapters and serialized fields
-keep class com.google.gson.** { *; }
-keep class * extends com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep,allowobfuscation @com.google.gson.annotations.SerializedName class *

# Domain models, Backup DTOs, and Type-Safe Navigation routes (kotlinx.serialization)
-keep class com.fastingtracker.domain.model.** { *; }
-keep class com.fastingtracker.data.backup.** { *; }
-keep class com.fastingtracker.navigation.** { *; }
-keep @kotlinx.serialization.Serializable class * { *; }
-keepattributes *Annotation*, EnclosingMethod, InnerClasses, Signature, RuntimeVisibleAnnotations, AnnotationDefault, Exceptions
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.fastingtracker.**$$serializer { *; }
-keepclassmembers class com.fastingtracker.** {
    *** Companion;
}
-keepclasseswithmembers class com.fastingtracker.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Hilt, WorkManager & Glance Widget EntryPoints
-keep class dagger.hilt.** { *; }
-keep class dagger.hilt.internal.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.* { *; }
-keep @dagger.hilt.android.HiltAndroidApp class *
-keep @dagger.hilt.android.AndroidEntryPoint class *
-keep @dagger.hilt.EntryPoint class * { *; }
-keep @dagger.hilt.InstallIn class * { *; }
-keep class dagger.hilt.internal.aggregatedroot.codegen.** { *; }
-keep class com.fastingtracker.di.** { *; }
-keep class com.fastingtracker.widget.** { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }
-keep class androidx.glance.** { *; }
-keep class * extends androidx.work.ListenableWorker { *; }
-keep class com.fastingtracker.notification.LiveUpdateRefreshWorker { *; }

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Kotlin metadata for reflection
-keep class kotlin.Metadata { *; }

# Crash reports: keep line numbers
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Parcelable CREATOR fields and enum reflection helpers
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Strip verbose/debug/info/warn logging from release builds (zero-telemetry + smaller/faster code)
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}
