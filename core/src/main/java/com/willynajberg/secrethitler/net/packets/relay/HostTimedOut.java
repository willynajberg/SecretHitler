package com.willynajberg.secrethitler.net.packets.relay;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class HostTimedOut implements IRelayPacket {
    @Override
    public void handle(SecretHitlerServer server, int cid) { }

    @Override
    public void handle(final SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> {
            client.game.setScreen(client.game.getScreenManager().statusScreen);
            client.game.getScreenManager().statusScreen.title.setText(client.game.tu("disconnected"));
            client.game.throwError("relayLostConnection");
        });
        connection.close();
    }
}
