package com.willynajberg.secrethitler.net.packets.relay;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class PlayerDisconnected implements IRelayPacket {
    @Override
    public void handle(SecretHitlerServer server, int cid) {
        server.getLogicHandler().removePlayer(cid);
    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {}
}
