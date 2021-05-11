package com.willynajberg.secrethitler.net.packets;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class RevealPlayerRole implements IPacket {
    public int id;
    public byte roleId;

    @Override
    public void handle(SecretHitlerServer server, int cid) {

    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        Player ply = client.game.getLogicHandler().getPlayers().get(id);

        if (ply != null) {
            ply.roleId = roleId;
        }
    }
}
