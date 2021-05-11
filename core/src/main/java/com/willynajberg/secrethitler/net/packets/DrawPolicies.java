package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class DrawPolicies implements IPacket {
    public byte[] policies;
    public boolean fromPresident;

    @Override
    public void handle(SecretHitlerServer server, int cid) {

    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> {
            if (client.game.getScreenManager().gameScreen == null ||
                    client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

            client.game.getScreenManager().gameScreen.addChatMessage(null, fromPresident ?
                    client.game.t("clickToEnact") :
                    client.game.t("clickToDiscard"));

            client.game.getScreenManager().gameScreen.showPolicies(policies, fromPresident ?
                    client.game.getLogicHandler().getPresident() : null);
        });
    }
}
