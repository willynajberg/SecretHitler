package com.willynajberg.secrethitler.net.packets;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class RemovePlayer implements IPacket {
    public int id;

    @Override
    public void handle(SecretHitlerServer server, int cid) {}

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        client.game.getLogicHandler().removePlayer(id);
    }
}
