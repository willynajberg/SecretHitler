package com.willynajberg.secrethitler.net;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.willynajberg.secrethitler.net.packets.IPacket;
import com.willynajberg.secrethitler.net.packets.relay.IRelayPacket;

public class ClientListener implements Listener {
    private final SecretHitlerClient client;

    public ClientListener(SecretHitlerClient client) {
        this.client = client;
    }

    public void connected(Connection c) {}

    public void disconnected(Connection connection) {
        Gdx.app.postRunnable(() -> {
            client.setRelay(false);
            client.game.localPlayerId = 0;
            client.game.getLogicHandler().reset();
            if (client.game.getScreen() == client.game.getScreenManager().gameScreen) {
                client.game.setScreen(client.game.getScreenManager().statusScreen);
                client.game.getScreenManager().statusScreen.title.setText(client.game.tu("disconnected"));
                client.game.throwError("lostConnection");
            }
        });
    }

    public void received(Connection connection, Object o) {
        Gdx.app.postRunnable(() -> {
            if (o instanceof IRelayPacket) {
                ((IRelayPacket) o).handle(client, connection);
            } else if (o instanceof IPacket) {
                ((IPacket) o).handle(client, connection);
            }
        });
    }
}
