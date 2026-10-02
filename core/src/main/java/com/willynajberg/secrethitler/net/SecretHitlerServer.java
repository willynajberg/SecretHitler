package com.willynajberg.secrethitler.net;

import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Server;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.game.ServerLogicHandler;
import com.willynajberg.secrethitler.net.packets.SendTextMessage;
import com.willynajberg.secrethitler.net.packets.relay.BanRequest;
import com.willynajberg.secrethitler.net.packets.relay.CloseConnection;
import com.willynajberg.secrethitler.net.packets.relay.NewHost;
import com.willynajberg.secrethitler.net.packets.relay.PacketContainer;
import com.willynajberg.secrethitler.net.packets.relay.StatsRequest;
import com.willynajberg.secrethitler.net.packets.relay.UpdatePlayers;
import com.willynajberg.secrethitler.utils.Encoder;

import java.io.IOException;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.UUID;

public class SecretHitlerServer {
    public final SecretHitler game;
    private final ServerLogicHandler logicHandler;
    private final String discoveryId = UUID.randomUUID().toString();

    public String getDiscoveryId() {
        return discoveryId;
    }

    private Server server;
    private Client relayServer;

    boolean isRelayConnection(Connection connection) {
        return connection == relayServer;
    }

    private boolean isLocal;
    private String localAccessKey;

    private String name;
    private String password;
    private int maxPlayers;

    public int serverConnectionId;
    public int hostPlayerId;

    public SecretHitlerServer(final SecretHitler game, String name, String password, int numPlayers, boolean isLocal) {
        this.game = game;
        hostPlayerId = 0;
        this.logicHandler = new ServerLogicHandler(this);

        if (numPlayers >= 5 && numPlayers <= 10) {
            this.name = name;
            this.maxPlayers = numPlayers;
            this.password = password;
            this.isLocal = isLocal;

            if (isLocal) {
                server = new Server();

                Packets.registerPackets(server);
                server.addListener(new ServerListener(this));

                try {
                    server.bind(SecretHitler.NET_PORT_TCP, SecretHitler.NET_PORT_UDP);
                } catch (IOException e) {
                    game.setScreen(game.getScreenManager().statusScreen);
                    game.getScreenManager().statusScreen.throwError(game.t("failedToHostPorts"));
                }

                try {
                    try (DatagramSocket socket = new DatagramSocket()) {
                    socket.connect(InetAddress.getByName("8.8.8.8"), 10002);
                    localAccessKey = Encoder.encode(socket.getLocalAddress());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                server.start();
            } else {
                try {
                    relayServer = new Client();
                    Packets.registerPackets(relayServer);
                    relayServer.addListener(new RelayServerListener(this));
                    relayServer.start();
                    relayServer.connect(5000, SecretHitler.RELAY_HOST, SecretHitler.NET_PORT_TCP, SecretHitler.NET_PORT_UDP);

                    NewHost packet = new NewHost();
                    Packets.ServerInfo serverInfo = new Packets.ServerInfo();
                    serverInfo.name = name;
                    serverInfo.maxPlayers = numPlayers;
                    serverInfo.passworded = Packets.isValid(password);
                    packet.serverInfo = serverInfo;
                    packet.token = game.getRelayToken();

                    relayServer.sendTCP(packet);
                } catch (Exception e) {
                    game.setScreen(game.getScreenManager().statusScreen);
                    game.throwError("failedToHostRelay");
                }
            }
        }
    }

    public void sendTCP(int cid, Object o) {
        if (o == null) return;

        if (relayServer != null) {
            PacketContainer packet = new PacketContainer();
            packet.packet = o;

            if (cid > 0) {
                packet.dest = cid;
            }

            relayServer.sendTCP(packet);
        } else if (server != null) {
            if (cid > 0) {
                server.sendToTCP(cid, o);
            } else {
                server.sendToAllTCP(o);
            }
        }
    }

    public void broadcastMessage(String msg, String... params) {
        SendTextMessage message = new SendTextMessage();
        message.text = msg;
        if (params != null && params.length > 0) {
            message.params = params;
        }
        sendTCP(0, message);
    }

    public void closeConnection(int cid) {
        if (relayServer != null) {
            CloseConnection packet = new CloseConnection();
            packet.id = cid;
            relayServer.sendTCP(packet);
        } else if (server != null) {
            getConnectionById(cid).close();
        }
    }

    public void plyStatsRequest(int requester, Player player) {
        if (relayServer != null) {
            StatsRequest p = new StatsRequest();
            p.id = getLogicHandler().getPlayerConnectionId(player);
            p.sendTo = requester;
            p.token = game.getRelayToken();
            relayServer.sendTCP(p);
        }
    }

    public void banPlayer(Player player) {
        BanRequest packet = new BanRequest();
        packet.id = getLogicHandler().getPlayerConnectionId(player);
        packet.name = player.name;
        relayServer.sendTCP(packet);
    }

    public void updatePlayers() {
        if (relayServer != null) {
            UpdatePlayers packet = new UpdatePlayers();
            packet.players = logicHandler.getPlayerList().size();
            relayServer.sendTCP(packet);
        }
    }

    public Connection getConnectionById(int cid) {
        if (server != null) {
            for (Connection c : server.getConnections()) {
                if (c.getID() == cid) {
                    return c;
                }
            }
        }

        return null;
    }

    public void close() {
        logicHandler.dispose();
        try {
            if (relayServer != null) {
                relayServer.stop();
                relayServer.dispose();
            }
            if (server != null) {
                server.stop();
                server.dispose();
            }
        } catch (IOException e) {
            com.badlogic.gdx.Gdx.app.error("Network", "Could not dispose server", e);
        }
    }

    public Player getHost() {
        return logicHandler.getPlayerById(this.hostPlayerId);
    }

    public boolean isHostConnection(int connectionId) {
        return game.getClient() != null && game.getClient().getClient().isConnected()
                && game.getClient().getClient().getID() == connectionId;
    }

    public Client getRelayServer() {
        return relayServer;
    }

    public ServerLogicHandler getLogicHandler() {
        return logicHandler;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public boolean isLocal() {
        return isLocal;
    }

    public String getLocalAccessKey() {
        return localAccessKey;
    }
}
