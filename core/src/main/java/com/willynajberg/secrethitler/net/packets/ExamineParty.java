package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class ExamineParty implements IPacket {
    public int id;
    public byte roleId;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        Player pres = server.getLogicHandler().getPlayerList().get(cid);

        if (pres != null && pres.isPresident) {
            Player player = server.getLogicHandler().getPlayerById(id);

            if (player != null && player.active && player.getId() != pres.getId()) {
                server.broadcastMessage("presidentExamining", player.name);
                server.getLogicHandler().setPlayerAwaiting(pres, false);

                ExamineParty packet = new ExamineParty();
                packet.id = id;
                packet.roleId = player.roleId;
                server.sendTCP(cid, packet);

                server.getLogicHandler().doNextRound(null);
            }
        }
    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        final Player ply = client.game.getLogicHandler().getPlayers().get(id);

        if (ply != null) {
            Gdx.app.postRunnable(() -> {
                if (client.game.getScreenManager().gameScreen == null ||
                        client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

                client.game.getScreenManager().gameScreen.examineParty(ply, roleId);
                client.game.getScreenManager().gameScreen.clearPlayerTableListeners();
            });
        }
    }
}
