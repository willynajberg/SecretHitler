package com.willynajberg.secrethitler.net.packets.relay;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;
import com.willynajberg.secrethitler.net.packets.GameEnded;

public class GameFinished implements IRelayPacket {
    public GameEnded.GameResult result;

    public int[] activePlayers;
    public int[] playerRoles;

    @Override
    public void handle(SecretHitlerServer server, int cid) {}

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {}
}
