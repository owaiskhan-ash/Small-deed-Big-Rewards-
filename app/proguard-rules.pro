# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Keep DailyHadithWorker class name and constructor so persisted WorkManager
# jobs continue working cleanly across app updates.
-keep class com.example.worker.DailyHadithWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Preserve line numbers for Play Console crash deobfuscation without exposing source filenames
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
