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

Builds use `localhost:46730` for the relay by default. To use another relay, add `-PrelayHost=relay.example.com -PrelayPort=50000` to the Gradle command. These settings are bundled into both desktop and Android builds. The relay port must be reachable over both TCP and UDP; LAN games continue to use port `46730`.

### Android

Install the Android SDK platform specified by `androidCompileSdk` in `gradle.properties`. Set `ANDROID_HOME` or `sdk.dir` in `local.properties` to the SDK location, then build:

```text
gradlew.bat android:assembleDebug
```

Install the APK from `android/build/outputs/apk/debug/android-debug.apk`.

## Releases

Set the GitHub Actions repository variable `RELAY_HOST` to your relay hostname or IP address, and optionally `RELAY_PORT` to its public port (default `46730`). Pushes to `master` publish a desktop JAR and an Android release APK using `appVersion` from `gradle.properties`, with a matching `v` tag. Bump `appVersion` before each release; existing tags are skipped. The workflow can also be run manually. APK filenames follow the same `SecretHitler-<version>` convention as the JAR.

To sign official releases, configure the Actions secrets `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD`. Omitting all four publishes an unsigned APK, which must be signed before installation. Providing only some of them fails the build. Keep the release keystore and passwords backed up; future updates must use the same key. PR APKs use a debug key for testing and may require uninstalling an existing installation signed with another key.

Pull requests run the same tests, Android lint, and release builds before publication. Configure branch protection for `master` to require **Tests and release builds** before merging.

If SecretHitlerRelay is private, add a repository secret named `RELAY_REPO_TOKEN` containing a fine-grained GitHub token with **Contents: Read-only** access to that repository. Fork pull requests cannot access this secret, so they cannot run the private relay compatibility checks.

## Credits and license

Secret Hitler was created by Max Temkin, Mike Boxleiter, Tommy Maranges, and Mac Schubert. It is licensed under a [Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License](https://creativecommons.org/licenses/by-nc-sa/4.0/).

Credits to badlogicgames for [libGDX](https://libgdx.com/) and EsotericSoftware for [KryoNet](https://github.com/EsotericSoftware/kryonet).
