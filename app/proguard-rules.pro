# R8 rules for Moronto Music / Mornica release builds.
# Media3, Compose, AndroidX and coroutines ship their own consumer keep rules in their AARs.
# The app uses no reflection, Gson/Moshi or serialization: persisted data is read and written with
# org.json by hand, and the manifest keeps MornicaApplication, MainActivity and MornicaPlaybackService.
# So no blanket keep of com.shadowspark.morontomornica.** is needed (it would defeat shrinking).

# Readable stack traces from release builds (map with the mapping.txt R8 writes).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Belt and braces: strip verbose/debug/info logging from release builds (warnings that remain are
# written through MornicaLog, which logs only static text plus the exception class).
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
