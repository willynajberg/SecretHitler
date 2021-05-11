package com.willynajberg.secrethitler.net.packets.relay;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public interface IRelayPacket {
    void handle(SecretHitlerServer server, int cid);
    void handle(SecretHitlerClient client, Connection connection);
}
