package com.willynajberg.secrethitler.net.packets;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.utils.GameDialogs;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class VetoRequest implements IPacket {
    @Override
    public void handle(SecretHitlerServer server, int cid) {
        Player chanc = server.getLogicHandler().getPlayerList().get(cid);

        if (chanc != null && chanc.isChancellor && server.getLogicHandler().getFasEnacted() >= 5) {
            server.getLogicHandler().setVetoRequested(true);
            server.sendTCP(0, new VetoRequest());
        }
    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        client.game.runOnRenderThread(() -> {
            if (client.game.getScreenManager().gameScreen == null ||
                    client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

            client.game.getScreenManager().gameScreen.addChatMessage(null, client.game.t("requestingVeto"));
            client.game.getLogicHandler().getChancellor().awaitingAction = false;
            client.game.getLogicHandler().getPresident().awaitingAction = true;

            if (client.game.getLocalPlayer().isPresident) {
                final VetoRequestResponse packet = new VetoRequestResponse();

                GameDialogs.showConfirmDialog(client.game, client.game.getScreenManager().gameScreen.stage,
                        client.game.t("vetoRequest"),
                        client.game.t("vetoRequestMsg"),
                        new String[]{client.game.t("accept"), client.game.t("deny")},
                        new Integer[]{0, 1},
                        result -> {
                            if (result == 0) {
                                packet.accepted = true;
                                client.sendTCP(packet);
                            } else if (result == 1) {
                                packet.accepted = false;
                                client.sendTCP(packet);
                            }
                        });
            }
        });
    }
}
