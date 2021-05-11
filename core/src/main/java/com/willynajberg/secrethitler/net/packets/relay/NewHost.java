package com.willynajberg.secrethitler.net.packets.relay;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.Packets;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class NewHost implements IRelayPacket {
    public Packets.ServerInfo serverInfo;
    public int serverConnectionID;
    public String token;

    @Override
    public void handle(final SecretHitlerServer server, int cid) {
        if (serverConnectionID != 0 && serverInfo.accessKey != null) {
            server.serverConnectionId = serverConnectionID;
            server.game.getClient().connectRelay(serverInfo.accessKey,
                    server.game.getScreenManager().hostGameScreen.playerNameT.getText(),
                    server.game.getScreenManager().hostGameScreen.passwordT.getText());

            if (server.game.getPreferences().getString("clientToken", null) == null && token != null) {
                server.game.getPreferences().putString("clientToken", token);
                server.game.getPreferences().flush();
            }
        } else {
            Gdx.app.postRunnable(() -> {
                server.game.setScreen(server.game.getScreenManager().statusScreen);
                server.game.throwError("failedToHost");
            });
        }
    }

    @Override
    public void handle(SecretHitlerClient gc, Connection c) {}
}
