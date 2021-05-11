package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.Packets;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class SendTextMessage implements IPacket {
    public Player player;
    public String text;
    public String[] params;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        Player player = server.getLogicHandler().getPlayerList().get(cid);
        if (player.active) {
            if (Packets.isValid(text) && text.length() <= 256) {
                SendTextMessage packet = new SendTextMessage();
                packet.player = player;
                packet.text = text;
                server.sendTCP(0, packet);
            } else if (text.length() > 256) {
                SendTextMessage packet = new SendTextMessage();
                packet.text = "messageTooLong";
                server.sendTCP(cid, packet);
            }
        }
    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        if (player == null) {
            try {
                if (params != null && params.length > 0) {
                    String[] translatedParams = new String[params.length];

                    for (int i = 0; i < params.length; i++) {
                        try {
                            translatedParams[i] = client.game.t(params[i]);
                        } catch(Exception e) {
                            translatedParams[i] = params[i];
                        }
                    }

                    text = client.game.f(text, (Object[]) translatedParams);
                } else {
                    text = client.game.t(text);
                }
            } catch (Exception e) {
                client.game.addChatMessage(player, text);

                return;
            }
        }

        client.game.addChatMessage(player, text);
    }
}
