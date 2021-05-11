package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;
import com.willynajberg.secrethitler.ui.PolicyButton;

public class VetoRequestResponse implements IPacket {
    public boolean accepted;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        Player pres = server.getLogicHandler().getPlayerList().get(cid);

        if (pres != null && pres.isPresident && server.getLogicHandler().getFasEnacted() >= 5 &&
                server.getLogicHandler().isVetoRequested()) {
            server.getLogicHandler().setVetoRequested(false);

            VetoRequestResponse packet = new VetoRequestResponse();
            packet.accepted = accepted;
            server.sendTCP(0, packet);

            if (accepted) {
                server.getLogicHandler().policiesVetoed();
            }
        }
    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> {
            if (client.game.getScreenManager().gameScreen == null ||
                    client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

            client.game.getScreenManager().gameScreen.addChatMessage(null,
                    client.game.f("presidentResponseToVeto", (accepted) ?
                            client.game.t("accepted").toLowerCase() : client.game.t("denied").toLowerCase()));

            client.game.getLogicHandler().getPresident().awaitingAction = false;

            if (accepted) {
                client.game.getScreenManager().gameScreen.policyDiscarded();
                client.game.getScreenManager().gameScreen.policyDiscarded();

                if (client.game.getLocalPlayer().isChancellor) {
                    client.game.getScreenManager().gameScreen.rebuildBottomTable();
                    client.game.getScreenManager().gameScreen.vetoButton = null;

                    for (PolicyButton policybutton : client.game.getScreenManager().gameScreen.policyButtons) {
                        policybutton.movePolicyToSlot(client.game.getScreenManager().gameScreen.discardPile.getCardSlot());
                    }
                } else {
                    client.game.getScreenManager().gameScreen.playerDiscarded(client.game.getLogicHandler().getChancellor());
                }
            } else {
                client.game.getLogicHandler().getChancellor().awaitingAction = true;

                if (client.game.getLocalPlayer().isChancellor) {
                    client.game.getScreenManager().gameScreen.rebuildBottomTable();
                    client.game.getScreenManager().gameScreen.vetoButton = null;
                }
            }
        });
    }
}
