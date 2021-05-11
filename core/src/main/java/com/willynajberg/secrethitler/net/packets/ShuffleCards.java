package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class ShuffleCards implements IPacket {
    @Override
    public void handle(SecretHitlerServer server, int cid) {

    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                client.game.getLogicHandler().shuffleCards();
            }
        });
    }
}
