package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class SyncGame implements IPacket {
    public int fasEnacted, libEnacted, drawPile, failedElections;

    @Override
    public void handle(SecretHitlerServer server, int cid) {

    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> {
            if (client.game.getScreenManager().gameScreen == null ||
                    client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

            client.game.getScreenManager().gameScreen.discardPile
                    .setNumber(17 - drawPile - fasEnacted - libEnacted);
            client.game.getScreenManager().gameScreen.drawPile.setNumber(drawPile);

            for (int i = 0; i < fasEnacted; i++) {
                client.game.getScreenManager().gameScreen.fasBoard.addPolicy();
            }

            for (int i = 0; i < libEnacted; i++) {
                client.game.getScreenManager().gameScreen.libBoard.addPolicy();
            }

            for (int i = 0; i < failedElections; i++) {
                client.game.getScreenManager().gameScreen.failedElection();
            }
        });
    }
}
