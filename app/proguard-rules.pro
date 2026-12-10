# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in C:\Users\joaco\AppData\Local\Android\Sdk\tools\proguard\proguard-android.txt
# You can edit the include line and well defined rules in this file.

# Room & WorkManager
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class androidx.work.impl.WorkDatabase_Impl { *; }
-keep class * extends androidx.work.Worker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-dontwarn androidx.room.paging.**

# AndroidX App Startup Initializers
-keep class * implements androidx.startup.Initializer { *; }
-keep class androidx.startup.InitializationProvider { *; }

# DataStore & Serialization
-keep class androidx.datastore.** { *; }
-keepclassmembers class * {
    @org.jetbrains.annotations.NotNull *** Companion;
}

# Firebase & Google Play Services
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
