package com.willynajberg.secrethitler.net.packets;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class FascistList implements IPacket {
    public int[] fascists;
    public int secretHitler;

    @Override
    public void handle(SecretHitlerServer server, int cid) {}

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        if (fascists != null) {
            StringBuilder message = new StringBuilder(client.game.t("fellowFascists") + ": ");

            for (int i = 0; i < fascists.length; i++) {
                Player ply = client.game.getLogicHandler().getPlayers().get(fascists[i]);

                if (ply != null) {
                    ply.roleId = SecretHitler.ROLE_FASCIST;
                    message.append(ply.name).append((i != (fascists.length - 1)) ? ", " : ".");
                }
            }

            client.game.getScreenManager().gameScreen.addChatMessage(null, message.toString());
        }

        if (secretHitler != 0) {
            Player ply = client.game.getLogicHandler().getPlayers().get(secretHitler);

            if (ply != null) {
                ply.roleId = SecretHitler.ROLE_HITLER;
                client.game.getScreenManager().gameScreen.addChatMessage(
                        null, client.game.f("secretHitlerIs", ply.name));
            }
        }
    }
}
