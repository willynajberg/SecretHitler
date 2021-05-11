package com.willynajberg.secrethitler.net.packets;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class CastVote implements IPacket {
    public boolean vote;
    public int voterID;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        if (!server.getLogicHandler().isVoteOngoing()) return;

        Player player = server.getLogicHandler().getPlayerList().get(cid);

        if (player != null && !player.hasVoted && !player.isDead && player.active) {
            server.getLogicHandler().registerVote(player, vote);
        }
    }

    @Override
    public void handle(final SecretHitlerClient client, Connection connection) {
        if (client.game.getScreenManager().gameScreen == null ||
                client.game.getScreen() != client.game.getScreenManager().gameScreen) return;

        Player voter = client.game.getLogicHandler().getPlayers().get(voterID);

        if (voter != null) {
            voter.awaitingAction = false;
            voter.hasVoted = true;
            voter.vote = vote;

            Gdx.app.postRunnable(() -> {
                if (voterID == client.game.localPlayerId) {
                    client.game.getScreenManager().gameScreen.hideVotes(vote);
                }
            });
        }
    }
}