package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class GameEnded implements IPacket {
    public enum GameResult {
        FAS_WIN_POLICIES, FAS_WIN_ELECTED, LIB_WIN_POLICIES, LIB_WIN_KILLED, PLAYER_LEFT
    }

    public GameResult gameResult;

    @Override
    public void handle(SecretHitlerServer server, int cid) {

    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        Gdx.app.postRunnable(() -> client.game.getLogicHandler().endGame(gameResult));
    }
}
