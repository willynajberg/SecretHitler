package com.willynajberg.secrethitler.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.Timer;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.net.packets.GameEnded;
import com.willynajberg.secrethitler.net.packets.KickPlayer;
import com.willynajberg.secrethitler.net.packets.relay.UnbanRequest;
import com.willynajberg.secrethitler.utils.Ban;

import java.util.Date;
import java.util.LinkedHashMap;

public class LogicHandler {
    private final SecretHitler game;

    private final LinkedHashMap<Integer, Player> players;

    public int failedElections = 0, libPolicies = 0, fasPolicies = 0;

    public LogicHandler(final SecretHitler game) {
        this.game = game;
        players = new LinkedHashMap<>();
    }

    public void addPlayer(final Player player) {
        players.put(player.getId(), player);

        Gdx.app.postRunnable(() -> {
            game.getScreenManager().gameScreen.addPlayer(player);
            game.addChatMessage(null, game.f("playerConnected", player.name));

            if (game.getServer() != null && players.size() >= 5
                    && !game.getServer().getLogicHandler().isGameOngoing()) {
                game.getScreenManager().gameScreen.showStartButton();
            }
        });
    }

    public void removePlayer(final int id) {
        final Player player = players.get(id);
        players.remove(id);

        Gdx.app.postRunnable(() -> {
            game.getScreenManager().gameScreen.removePlayer(id);
            game.getScreenManager().gameScreen.addChatMessage(null, game.f("playerDisconnected", player.name));

            if (game.getServer() != null && players.size() <= 5) {
                game.getScreenManager().gameScreen.hideStartButton();
            }
        });
    }

    public void kickPlayer(Player player) {
        if (player == null) return;

        KickPlayer packet = new KickPlayer();
        packet.id = player.getId();
        game.getClient().sendTCP(packet);
    }

    public void banPlayer(Player player) {
        if (player == null) return;

        if (game.getServer() != null && !game.getServer().isLocal() && player != game.getLocalPlayer()) {
            Ban ban = new Ban();
            ban.name = player.name;
            ban.timestamp = new Date().toString();

            Json json = new Json();
            Ban[] bans = json.fromJson(Ban[].class, game.getPreferences().getString("bans", "[]"));

            if (bans == null) bans = new Ban[0];
            Ban[] newBans = new Ban[bans.length + 1];

            System.arraycopy(bans, 0, newBans, 0, bans.length);

            newBans[bans.length] = ban;

            game.getPreferences().putString("bans", json.toJson(newBans));
            game.getPreferences().flush();

            game.getServer().banPlayer(player);
            game.getServer().broadcastMessage("playerKicked", player.name);
        }
    }

    public void unbanPlayer(int index) {
        try {
            Json json = new Json();
            Ban[] bans = json.fromJson(Ban[].class, game.getPreferences().getString("bans", "[]"));

            if (bans != null && bans[index] != null) {
                game.getClient().connect(SecretHitler.RELAY_IP);
                UnbanRequest packet = new UnbanRequest();
                packet.token = game.getPreferences().getString("clientToken", null);
                packet.name = bans[index].name;
                packet.id = index;
                game.getClient().sendTCP(packet);

                Ban[] newBans = new Ban[bans.length - 1];

                int j = 0;

                for (int i = 0; i < bans.length; i++){
                    if (i != index) {
                        newBans[j] = bans[i];
                        j++;
                    }
                }

                game.getPreferences().putString("bans", json.toJson(newBans));
                game.getPreferences().flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void shuffleCards() {
        if (game.getScreenManager().gameScreen == null ||
                game.getScreen() != game.getScreenManager().gameScreen) return;

        game.getScreenManager().gameScreen.addChatMessage(null, game.t("policiesShuffled"));

        game.getScreenManager().gameScreen.drawPile.setNumber(17 - (libPolicies + fasPolicies));
        game.getScreenManager().gameScreen.discardPile.setNumber(0);
    }

    public void newPresident(Player ply, boolean electionFailed) {
        for (Player player : players.values()) {
            if (player.wasPresident && !electionFailed) {
                player.wasPresident = false;
            }

            if (player.isPresident) {
                player.isPresident = false;

                if (!electionFailed) {
                    player.wasPresident = true;
                }
            }

            if (player.wasChancellor && !electionFailed) {
                player.wasChancellor = false;
            }

            if (player.isChancellor) {
                player.isChancellor = false;

                if (!electionFailed) {
                    player.wasChancellor = true;
                }
            }
        }

        ply.isPresident = true;

        game.getAssets().manager.get("sounds/ding2.mp3", Sound.class).play(0.15f);

        game.addChatMessage(null, game.f("newPresidentCandidate", ply.name));
        ply.awaitingAction = true;

        if (game.localPlayerId != 0 && game.localPlayerId == ply.getId()) {
            game.addChatMessage(null, game.f("selectChancellor"));
            game.getScreenManager().gameScreen.requestChancellor();
        }
    }

    public void newChancellor(final Player ply) {
        ply.isChancellor = true;

        Gdx.app.postRunnable(() -> {
            game.getScreenManager().gameScreen.addChatMessage(null,
                    game.f("presidentNominated", ply.name));

            if (!game.getLocalPlayer().isDead && game.getLocalPlayer().active)
                game.getScreenManager().gameScreen.requestVote();
            if (game.getLocalPlayer().isPresident) {
                game.getScreenManager().gameScreen.clearPlayerTableListeners();
            }
        });

        for (Player player : players.values()) {
            player.awaitingAction = true;
        }
    }

    public void electionFailed() {
        failedElections++;
        game.getScreenManager().gameScreen.failedElection();

        if (failedElections >= 3) {
            game.getScreenManager().gameScreen.failedElection();

            for (Player ply : players.values()) {
                if (ply.wasChancellor) {
                    ply.wasChancellor = false;
                }

                if (ply.wasPresident) {
                    ply.wasPresident = false;
                }
            }

            game.getScreenManager().gameScreen.addChatMessage(null, game.t("threeElectionsFailed"));

            Timer.schedule(new Timer.Task() {
                @Override
                public void run() {
                    failedElections = 0;
                    game.getScreenManager().gameScreen.clearFailedElections();
                }
            }, 1f);
        }
    }

    public void policyEnacted(byte id, boolean fromFailedElection) {
        if (id == 0) {
            libPolicies++;
        } else if (id == 1) {
            fasPolicies++;
        }

        if (!fromFailedElection) {
            if (!game.getLocalPlayer().isChancellor) {
                game.getScreenManager().gameScreen.policyEnacted(id, false);
            }
        }
        else {
            game.getScreenManager().gameScreen.policyEnacted(id, true);
            game.getScreenManager().gameScreen.drawPile.setNumber(
                    game.getScreenManager().gameScreen.drawPile.getNumber() - 1);
        }

        game.getScreenManager().gameScreen.addChatMessage(null, game.f("policyEnacted",
                (id == SecretHitler.LIBERAL_POLICY) ? game.t("liberal").toLowerCase() :
                        game.t("fascistAdj").toLowerCase()));
    }

    public void endGame(GameEnded.GameResult gameResult) {
        game.getScreenManager().gameScreen.endGame(gameResult);

        libPolicies = 0; fasPolicies = 0;

        Timer.schedule(new Timer.Task() {
            @Override
            public void run() {
                for(Player player : players.values()) {
                    player.active = true;
                    player.isPresident = false;
                    player.awaitingAction = false;
                    player.wasPresident = false;
                    player.isChancellor = false;
                    player.wasChancellor = false;
                    player.isDead = false;
                    player.roleId = 0;
                    failedElections = 0;
                }

                if (game.getServer() != null && players.size() >= 5 && !game.getServer().getLogicHandler().isGameOngoing()) {
                    game.getScreenManager().gameScreen.showStartButton();
                }
            }
        }, 3);
    }

    public Player getPresident() {
        Player pres = null;

        for (Player player : players.values()){
            if (player.isPresident)
                pres = player;
        }

        return pres;
    }

    public Player getChancellor() {
        Player chanc = null;

        for (Player player : players.values()){
            if (player.isChancellor)
                chanc = player;
        }

        return chanc;
    }

    public void reset() {
        failedElections = 0;
        libPolicies = 0;
        fasPolicies = 0;
        players.clear();
    }

    public LinkedHashMap<Integer, Player> getPlayers() {
        return players;
    }
}
