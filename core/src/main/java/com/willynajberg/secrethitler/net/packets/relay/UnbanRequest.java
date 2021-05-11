package com.willynajberg.secrethitler.net.packets.relay;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class UnbanRequest implements IRelayPacket {
    public String token;
    public String name;
    public int id;

    @Override
    public void handle(SecretHitlerServer server, int cid) {}

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {}
}
