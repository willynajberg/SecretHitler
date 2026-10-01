# SecretHitler

An adaptation of the [Secret Hitler](https://www.secrethitler.com/) board game using [libGDX](https://libgdx.com/), available for desktop (Windows, Linux, macOS) and Android.

The game supports online and LAN multiplayer. Players can host a lobby, choose its name, password, and player limit, and join games through the server browser or an access key. Online games use [SecretHitlerRelay](https://github.com/willynajberg/SecretHitlerRelay) to connect players without requiring hosts to forward ports.

## Building and running

Install JDK 25 and set `JAVA_HOME`. Use the included Gradle wrapper; on Linux/macOS, replace `gradlew.bat` with `./gradlew`.

### Desktop

```text
git clone https://github.com/willynajberg/SecretHitler.git
cd SecretHitler
gradlew.bat -PskipAndroid=true lwjgl3:run
```

To build an executable JAR:

```text
gradlew.bat -PskipAndroid=true lwjgl3:jar
```

The JAR is in `lwjgl3/build/libs/`. Run it with `java -jar <path-to-jar>`; on macOS, use `java -XstartOnFirstThread -jar <path-to-jar>`.

### Android

Install the Android SDK platform specified by `androidCompileSdk` in `gradle.properties`. Set `ANDROID_HOME` or `sdk.dir` in `local.properties` to the SDK location, then build:

```text
gradlew.bat android:assembleDebug
```

Install the APK from `android/build/outputs/apk/debug/android-debug.apk`.

## Credits and license

Secret Hitler was created by Max Temkin, Mike Boxleiter, Tommy Maranges, and Mac Schubert. It is licensed under a [Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License](https://creativecommons.org/licenses/by-nc-sa/4.0/).

Credits to badlogicgames for [libGDX](https://libgdx.com/) and EsotericSoftware for [KryoNet](https://github.com/EsotericSoftware/kryonet).
