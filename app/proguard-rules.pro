# Shizuku — wajib keep karena newProcess diakses via reflection
-keep class rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }
-keep class dev.rikka.** { *; }

# Jangan obfuscate nama method newProcess
-keepclassmembers class rikka.shizuku.Shizuku {
    private static ** newProcess(...);
}

# Compose — keep basic
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**
