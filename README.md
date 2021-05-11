# SecretHitler
An adaptation of the [Secret Hitler](https://www.secrethitler.com/) board game using [libGDX](https://libgdx.badlogicgames.com/).

The game supports online and local multiplayer and works in a lobby like basis. Any player can act as a host of a new game, set a name for the game, a password and
the maximum number of players, and wait for the required players to join them. A created game will be listed in the game's server browser, whether the host decided to
host it locally or online, and it will have an access key assigned to it for easier connections with peers. The online connections are handled by a process running on 
an external server, in a way that each connection has to go through this server, acting as an intermediary. This effectively avoids having to open ports when you want 
to host an online game on your device.

The game runs on Desktop (Windows, Linux, Mac OS X) and Android. iOS support will come in future.

## Building

If you are interested in downloading the source code and compiling it yourself, run the following commands:

#### Desktop

```
git clone https://github.com/willynajberg/SecretHitler.git
cd SecretHitler
gradlew desktop:dist
```

The generated JAR file will be under SecretHitler/desktop/build/libs



## Credits and license

Secret Hitler was created by Max Temkin, Mike Boxleiter, Tommy Maranges, and Mac Schubert.
Secret Hitler is licensed under a [Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License](https://creativecommons.org/licenses/by-nc-sa/4.0/).

Credits to badlogicgames for the framework [libGDX](https://libgdx.badlogicgames.com/) and EsotericSoftware for [kryonet](https://github.com/EsotericSoftware/kryonet).
