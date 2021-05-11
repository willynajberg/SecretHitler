package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class ExecutePlayer implements IPacket {
    public int id;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        Player pres = server.getLogicHandler().getPlayerList().get(cid);

        if (pres != null && pres.isPresident) {
            Player ply = server.getLogicHandler().getPlayerById(id);

            if (ply != null && ply.active && !ply.isDead && ply.getId() != pres.getId()) {
                server.getLogicHandler().executePlayer(ply);
            }
        }
    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> {
            if (client.game.getScreenManager().gameScreen == null ||
                    client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

            if (id != 0) {
                Player ply = client.game.getLogicHandler().getPlayers().get(id);

                if (ply != null) {
                    client.game.getLogicHandler().getPresident().awaitingAction = false;
                    ply.isDead = true;
                    client.game.getScreenManager().gameScreen.addChatMessage(
                            null, client.game.f("presidentExecuted", ply.name));

                    if (client.game.getLocalPlayer().getId() == id) {
                        client.game.getScreenManager().gameScreen.addChatMessage(
                                null, client.game.t("presidentExecutedYou"));
                    }

                    if (client.game.getLocalPlayer().isPresident) {
                        client.game.getScreenManager().gameScreen.clearPlayerTableListeners();
                    }
                }
            }
        });
    }
}
