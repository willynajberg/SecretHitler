package com.willynajberg.secrethitler.net.packets.relay;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class PacketContainer implements IRelayPacket {
    public int dest, origin;
    public Object packet;

    @Override
    public void handle(SecretHitlerServer server, int cid) {}

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {}
}
