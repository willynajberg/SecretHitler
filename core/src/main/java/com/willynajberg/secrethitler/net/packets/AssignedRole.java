package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class AssignedRole implements IPacket {
    public byte roleId;

    @Override
    public void handle(SecretHitlerServer gs, int cid) {}

    @Override
    public void handle(final SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(new Runnable() {
            @Override
            public void run() {
                if (client.game.getScreenManager().gameScreen == null ||
                        client.game.getScreen() != client.game.getScreenManager().gameScreen) return;
                client.game.getScreenManager().gameScreen.showSecretRole(roleId);
                client.game.getScreenManager().gameScreen.showParty(roleId > 0 ? (byte)1 : (byte)0);
            }
        });
    }
}
