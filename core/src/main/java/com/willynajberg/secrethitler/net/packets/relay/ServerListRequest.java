package com.willynajberg.secrethitler.net.packets.relay;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.Packets;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class ServerListRequest implements IRelayPacket {
    Packets.ServerInfo serverInfo;
    boolean last = false;

    @Override
    public void handle(SecretHitlerServer server, int cid) {}

    @Override
    public void handle(final SecretHitlerClient client, Connection connection) {
        if (serverInfo != null) {
            client.handleServerInfo(serverInfo);
        }

        if (last) {
            client.gameFinderComplete();
        }
    }
}
