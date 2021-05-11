package com.willynajberg.secrethitler.game;

import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.net.Packets;
import com.willynajberg.secrethitler.net.SecretHitlerServer;
import com.willynajberg.secrethitler.net.packets.AddPlayer;
import com.willynajberg.secrethitler.net.packets.AssignedRole;
import com.willynajberg.secrethitler.net.packets.CastVote;
import com.willynajberg.secrethitler.net.packets.DrawPolicies;
import com.willynajberg.secrethitler.net.packets.ExaminePartyRequest;
import com.willynajberg.secrethitler.net.packets.ExaminePolicies;
import com.willynajberg.secrethitler.net.packets.ExecutePlayer;
import com.willynajberg.secrethitler.net.packets.ExecutionRequest;
import com.willynajberg.secrethitler.net.packets.FascistList;
import com.willynajberg.secrethitler.net.packets.GameEnded;
import com.willynajberg.secrethitler.net.packets.NewCandidateRequest;
import com.willynajberg.secrethitler.net.packets.NewPresident;
import com.willynajberg.secrethitler.net.packets.PolicyEnacted;
import com.willynajberg.secrethitler.net.packets.RemovePlayer;
import com.willynajberg.secrethitler.net.packets.RevealPlayerRole;
import com.willynajberg.secrethitler.net.packets.SetPlayerAwaiting;
import com.willynajberg.secrethitler.net.packets.ShuffleCards;
import com.willynajberg.secrethitler.net.packets.StartGame;
import com.willynajberg.secrethitler.net.packets.SyncGame;
import com.willynajberg.secrethitler.net.packets.VoteEnded;
import com.willynajberg.secrethitler.net.packets.relay.GameFinished;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class ServerLogicHandler {
    private static int ID_CUMULATOR = 0;

    private final SecretHitlerServer server;
    private final Timer t;

    private final LinkedHashMap<Integer, Player> playerList;
    private ArrayList<Packets.Color> colors;

    private int startingPlayers = 0;
    private byte[] policies;
    private int policyCount = 0;
    private boolean gameOngoing = false, voteOngoing = false, vetoRequested = false;
    private int failedElections = 0;
    private int libEnacted = 0, fasEnacted = 0;
    private int specialElectionPrevPres = 0;

    private TimerTask forceVoteTask;

    public ServerLogicHandler(final SecretHitlerServer server) {
        this.server = server;
        this.t = new Timer();
        this.playerList = new LinkedHashMap<>();
        initColors();
    }

    public void addPlayer(String name, int cid) {
        Packets.Color pickedColor = colors.get(new Random().nextInt(colors.size()));
        final Player player = new Player(++ID_CUMULATOR, name, pickedColor);

        if (player.getId() == server.hostPlayerId) {
            player.isHost = true;
        }

        if (gameOngoing) {
            player.active = false;
            SyncGame packet = new SyncGame();
            packet.fasEnacted = fasEnacted;
            packet.libEnacted = libEnacted;
            packet.failedElections = failedElections;
            packet.drawPile = policyCount;
            server.sendTCP(cid, packet);
        }

        colors.remove(pickedColor);

        for (Player other : playerList.values()) {
            AddPlayer packet = new AddPlayer();
            packet.player = other;
            server.sendTCP(cid, packet);
        }

        playerList.put(cid, player);

        AddPlayer packet = new AddPlayer();
        packet.player = player;
        server.sendTCP(0, packet);

        server.updatePlayers();

        if (playerList.size() == server.getMaxPlayers() && !gameOngoing)
            startGame();
    }

    public void removePlayer(int cid) {
        Player player = playerList.get(cid);

        if (player != null) {
            colors.add(player.color);
            playerList.remove(cid);
            RemovePlayer packet = new RemovePlayer();
            packet.id = player.getId();
            server.sendTCP(0, packet);

            server.updatePlayers();

            if (!player.isDead && player.active && gameOngoing)
                endGame(GameEnded.GameResult.PLAYER_LEFT);
        }
    }

    public void startGame() {
        /*if (gameRepeatTask2 != null)
            gameRepeatTask2.cancel();
        if (gameRepeatTask != null)
            gameRepeatTask.cancel();*/

        libEnacted = 0;
        fasEnacted = 0;
        gameOngoing = true;

        startingPlayers = playerList.size();

        StartGame packet = new StartGame();
        packet.startingPlayers = startingPlayers;
        server.sendTCP(0, packet);

        final int numFascists = ((startingPlayers == 10 || startingPlayers == 9) ? 3 :
                ((startingPlayers == 8 || startingPlayers == 7) ? 2 :
                ((startingPlayers == 6 || startingPlayers == 5) ? 1 : 0)));

        t.schedule(new TimerTask() {
            @Override
            public void run() {
                if (getActivePlayers().size() < startingPlayers) return;

                server.broadcastMessage("choosingPlayerRoles",
                        Integer.toString(numFascists), "fascist" + (numFascists > 1 ? "s" : ""));

                Random r = new Random();
                int[] fascists = new int[numFascists];
                int secretHitler = 0;

                for (int i = 0; i < numFascists; i++) {
                    boolean selected = false;

                    while (!selected) {
                        int cid = (int)playerList.keySet().toArray()[r.nextInt(playerList.size())];
                        Player ply = playerList.get(cid);

                        if (ply.roleId == SecretHitler.ROLE_LIBERAL && ply.active){
                            ply.roleId = SecretHitler.ROLE_FASCIST;
                            selected = true;
                            fascists[i] = ply.getId();
                        }
                    }
                }

                boolean shSelected = false;

                while (!shSelected) {
                    int cid = (int)playerList.keySet().toArray()[r.nextInt(playerList.size())];
                    Player ply = playerList.get(cid);

                    if (ply.roleId == SecretHitler.ROLE_LIBERAL && ply.active){
                        ply.roleId = SecretHitler.ROLE_HITLER;
                        shSelected = true;
                        secretHitler = ply.getId();
                    }
                }

                for (int cid : playerList.keySet()) {
                    Player ply = playerList.get(cid);
                    if (!ply.active) continue;

                    AssignedRole packet = new AssignedRole();
                    packet.roleId = ply.roleId;
                    server.sendTCP(cid, packet);

                    if (ply.roleId == SecretHitler.ROLE_FASCIST) {
                        FascistList packet2 = new FascistList();

                        if (fascists.length > 1) {
                            int[] sendList = new int[fascists.length - 1];
                            int j = 0;
                            for (int i : fascists) {
                                if (i != ply.getId()) {
                                    sendList[j] = i;
                                    j++;
                                }
                            }
                            packet2.fascists = sendList;
                        }

                        packet2.secretHitler = secretHitler;
                        server.sendTCP(cid, packet2);
                    } else if (ply.roleId == SecretHitler.ROLE_HITLER) {
                        if (startingPlayers == 5 || startingPlayers == 6) {
                            FascistList packet2 = new FascistList();
                            packet2.fascists = fascists;
                            server.sendTCP(cid, packet2);
                        }
                    }
                }
            }
        }, 5000);

        t.schedule(new TimerTask() {
            @Override
            public void run() {
                if (getActivePlayers().size() < startingPlayers) return;

                server.broadcastMessage("fascistsChosen",
                        (startingPlayers < 7) ? "secretHitlerKnows" : "secretHitlerDoesntKnow");
                shuffleCards();
            }
        }, 6000);

        t.schedule(new TimerTask() {
            @Override
            public void run() {
                if (getActivePlayers().size() < startingPlayers) return;

                Random r = new Random();
                Player president = (Player)playerList.values().toArray()[r.nextInt(playerList.size())];

                while(president == null || !president.active) {
                    president = (Player)playerList.values().toArray()[r.nextInt(playerList.size())];
                }

                president.isPresident = true;
                NewPresident packet = new NewPresident();
                packet.id = president.getId();
                server.sendTCP(0, packet);
            }
        }, 7000);
    }

    public void shuffleCards() {
        Random r = new Random();
        policyCount = 17 - (fasEnacted + libEnacted);
        policies = new byte[policyCount];
        Arrays.fill(policies, SecretHitler.FASCIST_POLICY);

        for (int i = 0; i < (6 - libEnacted); i++) {
            boolean inserted = false;

            while (!inserted) {
                int rand = r.nextInt(policies.length);
                byte val = policies[rand];

                if (val != SecretHitler.LIBERAL_POLICY) {
                    policies[rand] = SecretHitler.LIBERAL_POLICY;
                    inserted = true;
                }
            }
        }

        server.sendTCP(0, new ShuffleCards());
    }

    public void nextPresident(boolean electionFailed, Player selectedCandidate) {
        int curPresidentId = 0;

        if (specialElectionPrevPres != 0) {
            curPresidentId = specialElectionPrevPres;
            specialElectionPrevPres = 0;
        }

        for (Player ply : playerList.values()) {
            if (ply.wasPresident && !electionFailed) {
                ply.wasPresident = false;
            }

            if (ply.wasChancellor && !electionFailed) {
                ply.wasChancellor = false;
            }

            if (ply.isPresident) {
                if (curPresidentId == 0) {
                    curPresidentId = ply.getId();
                }

                ply.isPresident = false;

                if (!electionFailed) {
                    ply.wasPresident = true;
                }
            }

            if (ply.isChancellor) {
                ply.isChancellor = false;

                if (!electionFailed) {
                    ply.wasChancellor = true;
                }
            }
        }

        if (curPresidentId != 0) {
            Player nextPresident = null;
            boolean next = false;

            if (selectedCandidate == null) {
                for (Player player : playerList.values()) {
                    if (next && !player.isDead && player.active) {
                        next = false;
                        nextPresident = player;
                    }

                    if (player.getId() == curPresidentId) {
                        next = true;
                    }
                }

                if (next && nextPresident == null) {
                    Object[] arr = playerList.values().toArray();

                    for (int i = 0; i < arr.length; i++) {
                        if (!((Player)arr[i]).isDead && ((Player)arr[i]).active) {
                            nextPresident = (Player)arr[i];
                            break;
                        }
                    }
                }
            } else {
                nextPresident = selectedCandidate;
                specialElectionPrevPres = curPresidentId;
            }

            if (nextPresident != null) {
                nextPresident.isPresident = true;
                NewPresident packet = new NewPresident();
                packet.id = nextPresident.getId();
                packet.lastElectionFailed = electionFailed;
                server.sendTCP(0, packet);
            }
        }
    }

    public void beginVote() {
        voteOngoing = true;

        for (Player player : playerList.values()) {
            if (!player.isDead && player.active) {
                player.hasVoted = false;
                player.awaitingAction = true;
            }
        }

        forceVoteTask = new TimerTask() {
            @Override
            public void run() {
                for (Player player : playerList.values()) {
                    if (!player.isDead && !player.hasVoted && player.active) {
                        server.broadcastMessage("didntVote", player.name);
                        registerVote(player, true);
                    }
                }
            }
        };

        t.schedule(forceVoteTask, 120000);
    }

    public void registerVote(Player player, boolean vote) {
        player.hasVoted = true;
        player.vote = vote;
        player.awaitingAction = false;

        CastVote packet = new CastVote();
        packet.vote = vote;
        packet.voterID = player.getId();
        server.sendTCP(0, packet);

        boolean allVoted = true;

        for (Player ply : playerList.values()) {
            if (!player.isDead && !ply.hasVoted && ply.active) {
                allVoted = false;
                break;
            }
        }

        if (allVoted) {
            endVote();
        }
    }

    public void endVote() {
        voteOngoing = false;
        forceVoteTask.cancel();

        int forVotes = 0, againstVotes = 0;

        for (Player ply : playerList.values()) {
            if (ply.hasVoted && !ply.isDead && ply.active) {
                if (ply.vote) {
                    forVotes++;
                } else {
                    againstVotes++;
                }
            }
        }

        VoteEnded packet = new VoteEnded();
        packet.success = (forVotes > againstVotes);
        server.sendTCP(0, packet);

        if (!packet.success) {
            electionFailed();
        } else {
            if (getChancellor().roleId == SecretHitler.ROLE_HITLER && fasEnacted > 3) {
                t.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        endGame(GameEnded.GameResult.FAS_WIN_ELECTED);
                    }
                }, 3000);
            } else {
                drawPolicies();
            }

            failedElections = 0;
        }
    }

    public void electionFailed() {
        nextPresident(true, null);

        if (++failedElections >= 3) {
            for (Player ply : playerList.values()) {
                if (ply.wasChancellor)
                    ply.wasChancellor = false;
                if (ply.wasPresident)
                    ply.wasPresident = false;
            }

            PolicyEnacted p = new PolicyEnacted();
            p.id = policies[policyCount - 1];
            p.fromFailedElection = true;
            server.sendTCP(0, p);

            if (p.id == SecretHitler.LIBERAL_POLICY) {
                libEnacted++;
            } else {
                fasEnacted++;
            }

            policyCount--;
            failedElections = 0;
        }
    }

    public void drawPolicies() {
        Player player = getPresident();

        if (player != null) {
            byte[] drawnPolicies = new byte[]{policies[policyCount - 1], policies[policyCount - 2],
                    policies[policyCount - 3]};

            DrawPolicies packet = new DrawPolicies();
            packet.policies = drawnPolicies;
            server.sendTCP(getPlayerConnectionId(player), packet);

            player.drawnPolicies = drawnPolicies;

            policyCount -= 3;
        }
    }

    public void enactPolicy(byte id) {
        if (id < SecretHitler.LIBERAL_POLICY || id > SecretHitler.FASCIST_POLICY) return;

        if (id == SecretHitler.LIBERAL_POLICY) {
            libEnacted++;
        } else {
            fasEnacted++;
        }

        PolicyEnacted p = new PolicyEnacted();
        p.id = id;
        p.fromFailedElection = false;
        server.sendTCP(0, p);

        if (libEnacted < 5 && fasEnacted < 6) {
            if (id == SecretHitler.FASCIST_POLICY) {
                if (startingPlayers == 5 || startingPlayers == 6) {
                    if (fasEnacted == 3) {
                        server.broadcastMessage("presidentWillExamine");

                        if (policyCount < 3) {
                            shuffleCards();
                        }

                        ExaminePolicies p2 = new ExaminePolicies();
                        server.sendTCP(0, p2);

                        p2.policies = new byte[]{policies[policyCount - 1], policies[policyCount - 2],
                                policies[policyCount - 3]};
                        server.sendTCP(getPlayerConnectionId(getPresident()), p2);
                    }
                } else if (startingPlayers == 7 || startingPlayers == 8) {
                    if (fasEnacted == 2) {
                        server.broadcastMessage("presidentWillExamineParty", "2");
                        setPlayerAwaiting(getPresident(), true);
                        server.sendTCP(getPlayerConnectionId(getPresident()), new ExaminePartyRequest());

                        return;
                    } else if (fasEnacted == 3) {
                        server.broadcastMessage("presidentWillPickSuccessor");
                        setPlayerAwaiting(getPresident(), true);
                        server.sendTCP(getPlayerConnectionId(getPresident()), new NewCandidateRequest());

                        return;
                    }
                } else if (startingPlayers == 9 || startingPlayers == 10) {
                    if (fasEnacted == 1 || fasEnacted == 2) {
                        server.broadcastMessage("presidentWillExamineParty", Integer.toString(fasEnacted));
                        setPlayerAwaiting(getPresident(), true);
                        server.sendTCP(getPlayerConnectionId(getPresident()), new ExaminePartyRequest());

                        return;
                    } else if (fasEnacted == 3) {
                        server.broadcastMessage("presidentWillPickSuccessor");
                        setPlayerAwaiting(getPresident(), true);
                        server.sendTCP(getPlayerConnectionId(getPresident()), new NewCandidateRequest());

                        return;
                    }
                }

                if (fasEnacted == 4) {
                    server.broadcastMessage("fourEnacted");
                    setPlayerAwaiting(getPresident(), true);
                    server.sendTCP(getPlayerConnectionId(getPresident()), new ExecutionRequest());

                    return;
                } else if (fasEnacted == 5) {
                    server.broadcastMessage("fiveEnacted");
                    setPlayerAwaiting(getPresident(), true);
                    server.sendTCP(getPlayerConnectionId(getPresident()), new ExecutionRequest());

                    return;
                }
            }

            doNextRound(null);
        } else if (libEnacted == 5) {
            endGame(GameEnded.GameResult.LIB_WIN_POLICIES);
        } else if (fasEnacted == 6) {
            endGame(GameEnded.GameResult.FAS_WIN_POLICIES);
        }
    }

    public void policiesVetoed() {
        policyCount -= 2;
        doNextRound(null);
    }

    public void endGame(GameEnded.GameResult gameResult) {
        gameOngoing = false;

        if (server.getRelayServer() != null) {
            int[] activePlayers = new int[getActivePlayers().size()];
            int[] playerRoles = new int[activePlayers.length];

            int i = 0;

            for (int cid : playerList.keySet()) {
                Player pl = playerList.get(cid);

                if (pl != null && pl.active) {
                    activePlayers[i] = cid;
                    playerRoles[i] = pl.roleId;
                    i++;
                }
            }

            GameFinished p = new GameFinished();
            p.result = gameResult;
            p.activePlayers = activePlayers;
            p.playerRoles = playerRoles;
            server.getRelayServer().sendTCP(p);
        }

        for (Player player : playerList.values()) {
            RevealPlayerRole packet = new RevealPlayerRole();
            packet.id = player.getId();
            packet.roleId = player.roleId;
            server.sendTCP(0, packet);

            player.active = true;
            player.isPresident = false;
            player.wasPresident = false;
            player.isChancellor = false;
            player.wasChancellor = false;
            player.isDead = false;
            player.roleId = 0;
            failedElections = 0;
        }

        /*if (gameResult != GameEnded.GameResult.PLAYER_LEFT) {
            gameRepeatTask = new TimerTask() {
                @Override
                public void run() {
                    if (playerList.size() == maxPlayers) {
                        startGame();
                    }
                }
            };

            gameRepeatTask2 = new TimerTask() {
                @Override
                public void run() {
                    broadcastMessage("gameEndNewGame");

                    t.schedule(gameRepeatTask, 30000);
                }
            };

            t.schedule(gameRepeatTask2, 10000);
        }*/

        GameEnded p2 = new GameEnded();
        p2.gameResult = gameResult;
        server.sendTCP(0, p2);
    }

    public void doNextRound(final Player selectedCandidate) {
        server.broadcastMessage("placardToNextCandidate", (specialElectionPrevPres != 0) ? "lastElectionSpecial" : "");

        t.schedule(new TimerTask() {
            @Override
            public void run() {
                if (policyCount < 3) {
                    shuffleCards();
                }

                nextPresident(false, selectedCandidate);
            }
        }, 15000);
    }

    public void executePlayer(Player ply) {
        ply.isDead = true;

        ExecutePlayer packet = new ExecutePlayer();
        packet.id = ply.getId();
        server.sendTCP(0, packet);

        if (ply.roleId == SecretHitler.ROLE_HITLER) {
            endGame(GameEnded.GameResult.LIB_WIN_KILLED);
        } else {
            doNextRound(null);
        }
    }

    public void setPlayerAwaiting(Player ply, boolean active) {
        SetPlayerAwaiting packet = new SetPlayerAwaiting();
        packet.id = ply.getId();
        packet.awaiting = active;
        server.sendTCP(0, packet);
    }

    private void initColors() {
        colors = new ArrayList<>();
        colors.add(new Packets.Color(0f, 0f, 0f));
        colors.add(new Packets.Color(0.91f, 0.06f, 0.14f));
        colors.add(new Packets.Color(0f, 0.62f, 0.29f));
        colors.add(new Packets.Color(1f, 0.95f, 0f));
        colors.add(new Packets.Color(1f, 0.55f, 0f));
        colors.add(new Packets.Color(0f, 0.1f, 0.6f));
        colors.add(new Packets.Color(0.92f, 0f, 0.55f));
        colors.add(new Packets.Color(0.41f, 0.13f, 0.48f));
        colors.add(new Packets.Color(1f, 1f, 1f));
        colors.add(new Packets.Color(0.47f, 0.33f, 0.28f));
    }

    public boolean isGameOngoing() {
        return gameOngoing;
    }

    public boolean isVoteOngoing() {
        return voteOngoing;
    }

    public boolean isVetoRequested() {
        return vetoRequested;
    }

    public void setVetoRequested(boolean vetoRequested) {
        this.vetoRequested = vetoRequested;
    }

    public int getFasEnacted() {
        return fasEnacted;
    }

    public LinkedHashMap<Integer, Player> getPlayerList() {
        return playerList;
    }

    public boolean isChancellorChosen() {
        for (Player player : playerList.values()) {
            if (player.isChancellor) {
                return true;
            }
        }

        return false;
    }

    public ArrayList<Player> getActivePlayers() {
        ArrayList<Player> active = new ArrayList<>();

        for (Player player : playerList.values()) {
            if (player.active)
                active.add(player);
        }

        return active;
    }

    public int getAlivePlayers() {
        int c = 0;

        for (Player player : playerList.values()) {
            if (!player.isDead)
                c++;
        }

        return c;
    }

    public int getNextPlayerId() {
        return ID_CUMULATOR + 1;
    }

    public Player getPlayerById(int id) {
        for (Player player : playerList.values()) {
            if (player.getId() == id) {
                return player;
            }
        }

        return null;
    }

    public Player getChancellor() {
        for (Player player : playerList.values()) {
            if (player.isChancellor) {
                return player;
            }
        }

        return null;
    }

    public Player getPresident() {
        for (Player player : playerList.values()) {
            if (player.isPresident) {
                return player;
            }
        }

        return null;
    }

    public int getPlayerConnectionId(Player ply) {
        for (int cid : playerList.keySet()) {
            Player player = playerList.get(cid);

            if (player.getId() == ply.getId()) {
                return cid;
            }
        }

        return -1;
    }
}
