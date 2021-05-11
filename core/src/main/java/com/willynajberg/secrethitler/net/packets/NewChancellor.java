package com.willynajberg.secrethitler.net.packets;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class NewChancellor implements IPacket {
    public int id;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        Player pres = server.getLogicHandler().getPlayerList().get(cid);

        if (pres != null && pres.isPresident && !server.getLogicHandler().isChancellorChosen()) {
            Player chanc = server.getLogicHandler().getPlayerById(id);

            if (!chanc.isDead && chanc.active && !chanc.wasChancellor &&
                    !chanc.isChancellor && chanc.getId() != pres.getId()) {
                if (server.getLogicHandler().getAlivePlayers() > 5 && chanc.wasPresident) return;

                chanc.isChancellor = true;
                NewChancellor p = new NewChancellor();
                p.id = id;
                server.sendTCP(0, p);
                server.getLogicHandler().beginVote();
            }
        }
    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        final Player ply = client.game.getLogicHandler().getPlayers().get(id);

        if (ply != null) {
            client.game.getLogicHandler().newChancellor(ply);
        }
    }
}
