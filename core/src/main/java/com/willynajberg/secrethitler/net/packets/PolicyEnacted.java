package com.willynajberg.secrethitler.net.packets;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class PolicyEnacted implements IPacket {
    public byte id;
    public boolean fromFailedElection;

    @Override
    public void handle(SecretHitlerServer server, int cid) {

    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        client.game.runOnRenderThread(() -> client.game.getLogicHandler().policyEnacted(id, fromFailedElection));
    }
}
