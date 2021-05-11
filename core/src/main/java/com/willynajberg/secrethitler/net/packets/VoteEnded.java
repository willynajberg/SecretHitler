package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class VoteEnded implements IPacket {
    public boolean success;
    @Override
    public void handle(SecretHitlerServer server, int cid) {}

    @Override
    public void handle(final SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> {
            if (client.game.getScreenManager().gameScreen == null ||
                    client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

            client.game.getScreenManager().gameScreen.revealVotes();

            if (success) {
                client.game.getScreenManager().gameScreen.addChatMessage(null,
                        client.game.t("electionSuccess"));

                if (!client.game.getLocalPlayer().isPresident) {
                    client.game.getScreenManager().gameScreen.drawCardTo(client.game.getLogicHandler().getPresident());
                }

                client.game.getScreenManager().gameScreen.policiesDrawn();
                client.game.getLogicHandler().getPresident().awaitingAction = true;
                client.game.getLogicHandler().failedElections = 0;
                client.game.getScreenManager().gameScreen.clearFailedElections();
            } else {
                client.game.getScreenManager().gameScreen.addChatMessage(null,
                        client.game.t("electionFailed"));
                client.game.getLogicHandler().electionFailed();
            }
        });

    }
}
