package com.willynajberg.secrethitler.net.packets;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public interface IPacket {
    void handle(SecretHitlerServer server, int cid);
    void handle(SecretHitlerClient client, Connection connection);
}
