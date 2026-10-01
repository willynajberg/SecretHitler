package com.willynajberg.secrethitler.net.packets;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class SetPlayerAwaiting implements IPacket {
    public int id;
    public boolean awaiting;

    @Override
    public void handle(SecretHitlerServer server, int cid) {

    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        client.game.runOnRenderThread(() -> {
            Player ply = client.game.getLogicHandler().getPlayers().get(id);

            if (ply != null) {
                ply.awaitingAction = awaiting;
            }
        });
    }
}
