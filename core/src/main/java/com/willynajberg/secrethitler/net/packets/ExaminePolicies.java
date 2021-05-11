package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Timer;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class ExaminePolicies implements IPacket {
    public byte[] policies;

    @Override
    public void handle(SecretHitlerServer server, int cid) {

    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> {
            if (client.game.getScreenManager().gameScreen == null ||
                    client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

            if (policies != null) {
                client.game.getScreenManager().gameScreen.examinePolicies(policies);
            } else {
                client.game.getLogicHandler().getPresident().awaitingAction = true;

                if (!client.game.getLocalPlayer().isPresident) {
                    client.game.getScreenManager().gameScreen.drawCardTo(client.game.getLogicHandler().getPresident());

                    Timer.schedule(new Timer.Task() {
                        @Override
                        public void run() {
                            client.game.getLogicHandler().getPresident().awaitingAction = false;
                            client.game.getScreenManager().gameScreen.policiesGivenBack();
                        }
                    }, 6f);
                }
            }
        });
    }
}
