# SecretHitler
An adaptation of the [Secret Hitler](https://www.secrethitler.com/) board game using [libGDX](https://libgdx.badlogicgames.com/).

The game supports online and local multiplayer and works in a lobby like basis. Any player can act as a host of a new game, set a name for the game, a password and
the maximum number of players, and wait for the required players to join them. A created game will be listed in the game's server browser, whether the host decided to
host it locally or online, and it will have an access key assigned to it for easier connections with peers. The online connections are handled by a process running on 
an external server, in a way that each connection has to go through this server, acting as an intermediary. This effectively avoids having to open ports when you want 
to host an online game on your device.

The game runs on Desktop (Windows, Linux, Mac OS X) and Android. iOS support will come in future.

## Building

Use JDK 25 LTS to build both repositories. The game compiles to Java 17 bytecode;
the relay requires Java 25. Set `JAVA_HOME` to your JDK installation. Gradle 9.8.0
is supplied by the wrapper.

#### Desktop

```
git clone https://github.com/willynajberg/SecretHitler.git
cd SecretHitler
gradlew.bat -PskipAndroid=true lwjgl3:jar
```

The generated JAR is `lwjgl3/build/libs/SecretHitler-1.0.1.jar`.
Run it with `java -jar lwjgl3/build/libs/SecretHitler-1.0.1.jar`, or launch from
Gradle with `gradlew.bat -PskipAndroid=true lwjgl3:run`. On macOS, a direct Java
launch also needs `-XstartOnFirstThread`. On Linux/macOS use `./gradlew` instead
of `gradlew.bat`.

#### Android

Install Android SDK platform 37 (`platforms;android-37.0`) and build tools 36.0.0.
Point `ANDROID_HOME` or `sdk.dir` in an untracked `local.properties` file at your SDK.

```
gradlew.bat android:assembleDebug android:lintDebug
```

The debug APK is `android/build/outputs/apk/debug/android-debug.apk`.
The minimum supported Android version is now Android 5.0 (API 21).

#### Verification and relay compatibility

Keep `SecretHitlerRelay` beside this checkout and run:

```
gradlew.bat -PskipAndroid=true core:test
```

These tests serialize all 51 registered packet types between the game and relay
in both directions, including nested players, policy arrays, and packet containers.
Use `-PrelayDir=path/to/SecretHitlerRelay` for a different location. The compatibility
tests are skipped if relay sources are absent. In the relay repository, run
`gradlew.bat build` to build its JAR and run worker lifecycle tests.

Upgrade the client and relay together: four relay packet definitions were corrected
to match the game, and both projects now use Kryo 5.6.2 and KryoNet 2.22.9.
Compatibility with previously deployed binaries is not guaranteed.

See [MODERNIZATION.md](MODERNIZATION.md) for the upgrade details and remaining work.



## Credits and license

Secret Hitler was created by Max Temkin, Mike Boxleiter, Tommy Maranges, and Mac Schubert.
Secret Hitler is licensed under a [Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License](https://creativecommons.org/licenses/by-nc-sa/4.0/).

Credits to badlogicgames for the framework [libGDX](https://libgdx.badlogicgames.com/) and EsotericSoftware for [kryonet](https://github.com/EsotericSoftware/kryonet).
