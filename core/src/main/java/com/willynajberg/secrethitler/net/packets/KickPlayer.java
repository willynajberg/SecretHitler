package com.willynajberg.secrethitler.net.packets;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class KickPlayer implements IPacket {
    public int id;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        Player host = server.getLogicHandler().getPlayerList().get(cid);

        if (server.getHost() == host && host.isHost) {
            Player ply = server.getLogicHandler().getPlayerById(id);

            if (ply != null && ply != host) {
                server.closeConnection(server.getLogicHandler().getPlayerConnectionId(ply));
                server.broadcastMessage("playerKicked", ply.name);
            }
        }
    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {

    }
}
