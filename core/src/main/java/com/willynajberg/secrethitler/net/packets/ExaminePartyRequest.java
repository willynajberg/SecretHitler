package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class ExaminePartyRequest implements IPacket {
    @Override
    public void handle(SecretHitlerServer server, int cid) {

    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> {
            if (client.game.getScreenManager().gameScreen == null ||
                    client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

            client.game.getScreenManager().gameScreen.addChatMessage(null, client.game.t("clickToExamine"));
            client.game.getScreenManager().gameScreen.requestExamineParty();
        });
    }
}
