package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class StartGame implements IPacket {
    public int startingPlayers;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        if (server.getLogicHandler().getPlayerList().get(cid) == server.getHost()
                && !server.getLogicHandler().isGameOngoing()
                && server.getLogicHandler().getPlayerList().size() >= 5) {
            server.getLogicHandler().startGame();
        }
    }

    @Override
    public void handle(final SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> {
            if (client.game.getScreenManager().gameScreen == null ||
                    client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

            client.game.getScreenManager().gameScreen.hideStartButton();
            client.game.getScreenManager().gameScreen.addChatMessage(null, client.game.t("newGameStarting"));
            client.game.getScreenManager().gameScreen.fasBoard.loadTex(startingPlayers, client.game.getAssets());
        });
    }
}
