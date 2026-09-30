package com.willynajberg.secrethitler.net;

import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.willynajberg.secrethitler.net.packets.IPacket;

public class ServerListener implements Listener {
    private final SecretHitlerServer server;

    public ServerListener(SecretHitlerServer server) {
        this.server = server;
    }

    public void connected(Connection connection) {
    }

    public void disconnected(Connection connection) {
        server.game.runOnRenderThread(() -> server.getLogicHandler().removePlayer(connection.getID()));
    }

    public void received(Connection connection, Object o) {
        server.game.runOnRenderThread(() -> {
        if (o instanceof IPacket) {
            ((IPacket) o).handle(server, connection.getID());
        }
        });
    }
}
