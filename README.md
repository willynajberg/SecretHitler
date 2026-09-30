# SecretHitler
An adaptation of the [Secret Hitler](https://www.secrethitler.com/) board game using [libGDX](https://libgdx.badlogicgames.com/).

The game supports online and local multiplayer and works in a lobby like basis. Any player can act as a host of a new game, set a name for the game, a password and
the maximum number of players, and wait for the required players to join them. A created game will be listed in the game's server browser, whether the host decided to
host it locally or online, and it will have an access key assigned to it for easier connections with peers. The online connections are handled by a process running on 
an external server, in a way that each connection has to go through this server, acting as an intermediary. This effectively avoids having to open ports when you want 
to host an online game on your device.

The game runs on Desktop (Windows, Linux, Mac OS X) and Android. iOS support will come in future.

## Building

Set `JAVA_HOME` to a JDK supported by the bundled Gradle wrapper and the Android
build plugin. Use the wrapper commands below instead of installing Gradle separately.
The game's Java target and dependency versions are configured in
[gradle.properties](gradle.properties). When building the relay or running protocol
compatibility tests, also meet the Java requirements in the relay's `build.gradle`.

#### Desktop

```
git clone https://github.com/willynajberg/SecretHitler.git
cd SecretHitler
gradlew.bat -PskipAndroid=true lwjgl3:jar
```

The generated JAR is in `lwjgl3/build/libs/`; its filename includes the version
configured by `appVersion` in `gradle.properties`. Run it with `java -jar <path-to-generated-jar>`,
replacing the placeholder with that file's path, or launch from
Gradle with `gradlew.bat -PskipAndroid=true lwjgl3:run`. On macOS, a direct Java
launch also needs `-XstartOnFirstThread`. On Linux/macOS use `./gradlew` instead
of `gradlew.bat`.

#### Android

Install the Android SDK platform selected by `androidCompileSdk` in
`gradle.properties` and the build tools required by the Android build plugin.
Point `ANDROID_HOME` or `sdk.dir` in an untracked `local.properties` file at your SDK.

```
gradlew.bat android:assembleDebug android:lintDebug
```

The debug APK is `android/build/outputs/apk/debug/android-debug.apk`.
The minimum supported Android API level is configured in `android/build.gradle`.

#### Release version

Update only `appVersion` in `gradle.properties` using `major.minor.patch` (each
component between 0 and 999). Gradle uses it for artifact names, the displayed
game version, and Android's version name. Android's version code is derived as
`major * 1000000 + minor * 1000 + patch`, so increasing the release version also
increases the version code. Gradle fills in `version.txt`, which the game reads
at startup; run the Gradle build after changing the version.

#### Verification and relay compatibility

Keep `SecretHitlerRelay` beside this checkout and run:

```
gradlew.bat -PskipAndroid=true core:test
```

These tests serialize registered packet types between the game and relay
in both directions, including nested players, policy arrays, and packet containers.
Use `-PrelayDir=path/to/SecretHitlerRelay` for a different location. The compatibility
tests are skipped if relay sources are absent. In the relay repository, run
`gradlew.bat build` to build its JAR and run its tests. The game tests also cover
login validation, LAN discovery, and chat handling; relay tests cover packet routing,
player-count validation, and worker lifecycle behavior.

When changing the network protocol or serialization dependencies, verify compatibility
between the client and relay and deploy both together if the change requires it.
Compatibility with older binaries is not guaranteed by the current-source tests.

See [MODERNIZATION.md](MODERNIZATION.md) for the upgrade details and remaining work.



## Credits and license

Secret Hitler was created by Max Temkin, Mike Boxleiter, Tommy Maranges, and Mac Schubert.
Secret Hitler is licensed under a [Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License](https://creativecommons.org/licenses/by-nc-sa/4.0/).

Credits to badlogicgames for the framework [libGDX](https://libgdx.badlogicgames.com/) and EsotericSoftware for [kryonet](https://github.com/EsotericSoftware/kryonet).
