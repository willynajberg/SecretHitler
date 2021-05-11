package com.willynajberg.secrethitler.net.packets;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class PlayerStatsRequest implements IPacket {
    public int id;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        Player req = server.getLogicHandler().getPlayerList().get(cid);

        if (req != null) {
            Player player = server.getLogicHandler().getPlayerById(id);

            if (player != null) {
                server.plyStatsRequest(cid, player);
            }
        }
    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {

    }
}
