package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class NewCandidateRequest implements IPacket {
    public int id;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        Player pres = server.getLogicHandler().getPlayerList().get(cid);

        if (pres != null && pres.isPresident) {
            Player player = server.getLogicHandler().getPlayerById(id);

            if (player != null && player.active && !player.isDead && player.getId() != pres.getId()) {
                server.broadcastMessage("presidentAppointing", player.name);
                server.getLogicHandler().setPlayerAwaiting(pres, false);

                NewCandidateRequest packet = new NewCandidateRequest();
                packet.id = id;
                server.sendTCP(cid, packet);

                server.getLogicHandler().doNextRound(player);
            }
        }
    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> {
            if (client.game.getScreenManager().gameScreen == null ||
                    client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

            if (id == 0) {
                client.game.getScreenManager().gameScreen.addChatMessage(null, client.game.t("clickToAppoint"));
                client.game.getScreenManager().gameScreen.requestNewCandidate();
            } else {
                client.game.getScreenManager().gameScreen.clearPlayerTableListeners();
            }
        });
    }
}
