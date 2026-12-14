# R8 rules for Moronto Music / Mornica release builds.
# Media3, Compose, AndroidX and coroutines ship their own consumer keep rules in their AARs.
# The app uses no reflection, Gson/Moshi or serialization: persisted data is read and written with
# org.json by hand, and the manifest keeps MornicaApplication, MainActivity and MornicaPlaybackService.
# So no blanket keep of com.shadowspark.morontomornica.** is needed (it would defeat shrinking).

# Readable stack traces from release builds (map with the mapping.txt R8 writes).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
