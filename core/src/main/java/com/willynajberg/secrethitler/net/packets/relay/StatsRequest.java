package com.willynajberg.secrethitler.net.packets.relay;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class StatsRequest implements IRelayPacket {
    public int id;
    public int sendTo;
    public String token;

    public int plyGamesPlayed, plyGamesPlayedF, plyGamesPlayedH, plyGamesPlayedL, plyGamesWonF, plyGamesWonH, plyGamesWonL;
    public int globalGamesPlayed, globalGamesWonF, globalGamesWonL, globalUsers;

    @Override
    public void handle(SecretHitlerServer server, int cid) {}

    @Override
    public void handle(final SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> {
            if (client.game.getScreenManager().statsScreen != null &&
                    client.game.getScreen() == client.game.getScreenManager().statsScreen) {
                client.game.getScreenManager().statsScreen.setValues(plyGamesPlayed, plyGamesPlayedF,
                        plyGamesPlayedH, plyGamesPlayedL, plyGamesWonF, plyGamesWonH,
                        plyGamesWonL, globalGamesPlayed, globalGamesWonF, globalGamesWonL, globalUsers);
            } else if (client.game.getScreenManager().gameScreen != null &&
                    client.game.getScreen() == client.game.getScreenManager().gameScreen) {
                client.game.getScreenManager().gameScreen.parsePlayerStats(plyGamesPlayed,
                        plyGamesPlayedF, plyGamesPlayedH, plyGamesPlayedL, plyGamesWonF,
                        plyGamesWonH, plyGamesWonL);
            }
        });
    }
}
