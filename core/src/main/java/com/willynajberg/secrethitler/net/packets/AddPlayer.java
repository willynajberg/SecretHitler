package com.willynajberg.secrethitler.net.packets;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class AddPlayer implements IPacket {
    public Player player;

    @Override
    public void handle(SecretHitlerServer server, int cid) {}

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        client.game.getLogicHandler().addPlayer(player);
        System.out.println(player.name + " connected!" + (!player.active ? " (Observing)" : ""));
    }
}