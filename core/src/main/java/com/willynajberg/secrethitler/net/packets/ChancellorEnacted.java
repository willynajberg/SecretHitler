package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class ChancellorEnacted implements IPacket {
    public int id;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        Player ply = server.getLogicHandler().getPlayerList().get(cid);

        if (ply != null && ply.isChancellor) {
            if ((id == 1 || id == 0) && ply.drawnPolicies != null) {
                byte enacted = ply.drawnPolicies[id];

                ply.drawnPolicies = null;

                ChancellorEnacted packet = new ChancellorEnacted();
                server.sendTCP(0, packet);

                server.getLogicHandler().enactPolicy(enacted);
            }
        }
    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> {
            if (client.game.getScreenManager().gameScreen == null ||
                    client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

            client.game.getLogicHandler().getChancellor().awaitingAction = false;
            client.game.getScreenManager().gameScreen.policyDiscarded();

            if (!client.game.getLocalPlayer().isChancellor) {
                client.game.getScreenManager().gameScreen.playerDiscarded(client.game.getLogicHandler().getChancellor());
            }
        });
    }
}
