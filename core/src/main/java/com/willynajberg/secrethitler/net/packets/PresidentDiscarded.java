package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class PresidentDiscarded implements IPacket {
    public int id;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        Player ply = server.getLogicHandler().getPlayerList().get(cid);
        Player chancellor = server.getLogicHandler().getChancellor();

        if (chancellor == null) return;

        if (ply != null && ply.isPresident) {
            if (id <= 2 && id >= 0 && ply.drawnPolicies != null) {
                byte[] newPolicies = new byte[2];
                int cnt = 0;

                for (int i = 0; i < ply.drawnPolicies.length; i++) {
                    if (i != id) {
                        newPolicies[cnt] = ply.drawnPolicies[i];
                        cnt++;
                    }
                }

                ply.drawnPolicies = null;
                chancellor.drawnPolicies = newPolicies;

                PresidentDiscarded p2 = new PresidentDiscarded();
                server.sendTCP(0, p2);

                DrawPolicies packet = new DrawPolicies();
                packet.policies = newPolicies;
                packet.fromPresident = true;
                server.sendTCP(server.getLogicHandler().getPlayerConnectionId(chancellor), packet);
            }
        }
    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> {
            if (client.game.getScreenManager().gameScreen == null ||
                    client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

            client.game.getLogicHandler().getPresident().awaitingAction = false;
            client.game.getLogicHandler().getChancellor().awaitingAction = true;
            client.game.getScreenManager().gameScreen.policyDiscarded();
            client.game.getScreenManager().gameScreen.addChatMessage(null, client.game.t("presidentDiscarded"));

            if (!client.game.getLocalPlayer().isPresident && !client.game.getLocalPlayer().isChancellor) {
                client.game.getScreenManager().gameScreen.playerDiscarded(client.game.getLogicHandler().getPresident());
            }
        });
    }
}
