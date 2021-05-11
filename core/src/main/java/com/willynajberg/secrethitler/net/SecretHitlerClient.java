package com.willynajberg.secrethitler.net;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.net.packets.Login;
import com.willynajberg.secrethitler.net.packets.SendTextMessage;
import com.willynajberg.secrethitler.net.packets.ServerInfoRequest;
import com.willynajberg.secrethitler.net.packets.relay.ConnectionRequest;
import com.willynajberg.secrethitler.net.packets.relay.PacketContainer;
import com.willynajberg.secrethitler.net.packets.relay.ServerListRequest;
import com.willynajberg.secrethitler.utils.Encoder;

import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.HashSet;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class SecretHitlerClient {
    public final SecretHitler game;
    private final Client client;

    private List<InetAddress> addressList;
    private final HashSet<Packets.ServerInfo> servers;
    private Thread gameFinder;
    private final Client gameFinderClient;
    private boolean relay;
    private boolean stopGameFinder;

    public SecretHitlerClient(final SecretHitler game) {
        this.game = game;
        relay = false;

        client = new Client();
        client.start();
        Packets.registerPackets(client);
        client.addListener(new ClientListener(this));

        gameFinderClient = new Client();
        gameFinderClient.start();
        Packets.registerPackets(gameFinderClient);

        gameFinderClient.addListener(new Listener() {
            @Override
            public void received(Connection c, Object o) {
                if (o instanceof ServerInfoRequest) {
                    ((ServerInfoRequest) o).handle(game.getClient(), c);
                } else if (o instanceof ServerListRequest) {
                    ((ServerListRequest) o).handle(game.getClient(), c);
                }
            }
        });

        servers = new HashSet<>();
        stopGameFinder = false;
    }

    public void connect(String address) throws IOException {
        client.connect(5000, address, SecretHitler.NET_PORT_TCP, SecretHitler.NET_PORT_UDP);
    }

    public void connect(String address, final String name, final String password) {
        game.setScreen(game.getScreenManager().statusScreen);

        if (address.length() == 5 && Encoder.decodeToIP(address) != null) {
            InetAddress decoded = Encoder.decodeToIP(address);

            if (decoded != null) {
                address = decoded.getHostAddress();
            }
        }

        Timer t = new Timer();

        if (address != null && !address.equals(SecretHitler.RELAY_IP)) {
            final String finalAddress = address;
            t.schedule(new TimerTask() {
                @Override
                public void run() {
                    try {
                        connect(finalAddress);
                    } catch (Exception e) {
                        connectRelay(finalAddress, name, password);
                        return;
                    }

                    Login login = new Login();
                    login.name = name;
                    login.password = password;
                    client.sendTCP(login);
                }
            }, 100);
        } else {
            connectRelay(address, name, password);
        }
    }

    public void connectRelay(final String address, final String name, final String password) {
        Gdx.app.postRunnable(() -> game.setScreen(game.getScreenManager().statusScreen));

        Timer t = new Timer();
        t.schedule(new TimerTask() {
            @Override
            public void run() {
                try {
                    connect(SecretHitler.RELAY_IP);

                    ConnectionRequest relayConnection = new ConnectionRequest();
                    relayConnection.address = address;
                    relayConnection.name = name;
                    relayConnection.password = password;
                    relayConnection.token = game.getPreferences().getString("clientToken", null);
                    client.sendTCP(relayConnection);
                } catch (SocketTimeoutException e) {
                    game.throwError("connectionErrorUnreachable");
                } catch (UnknownHostException e) {
                    game.throwError("connectionErrorHostUnknown");
                } catch (Exception e) {
                    game.throwError("connectionErrorUnknown");
                    e.printStackTrace();
                }
            }
        }, 100);
    }

    public void sendTCP(Object o) {
        if (relay) {
            PacketContainer packet = new PacketContainer();
            packet.packet = o;
            client.sendTCP(packet);
        } else {
            client.sendTCP(o);
        }
    }

    public void startGameFinder() {
        gameFinder = new Thread(() -> {
            addressList = gameFinderClient.discoverHosts(SecretHitler.NET_PORT_UDP, 3000);

            if (addressList.size() > 0 && !stopGameFinder) {
                for (final InetAddress address : addressList) {
                    if (stopGameFinder) break;

                    try {
                        gameFinderClient.connect(5000, address.getHostAddress(), SecretHitler.NET_PORT_TCP, SecretHitler.NET_PORT_UDP);

                        ServerInfoRequest packet = new ServerInfoRequest();
                        gameFinderClient.sendTCP(packet);

                        synchronized (servers) {
                            servers.wait();
                        }
                    } catch (IOException | InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }

            if (!stopGameFinder) {
                try {
                    gameFinderClient.connect(5000, SecretHitler.RELAY_IP, SecretHitler.NET_PORT_TCP, SecretHitler.NET_PORT_UDP);
                    gameFinderClient.sendTCP(new ServerListRequest());
                } catch (IOException e) {
                    Gdx.app.postRunnable(new Runnable() {
                        @Override
                        public void run() {
                            stopGameFinder();
                        }
                    });
                }
            }
        });

        stopGameFinder = false;
        gameFinder.start();
    }

    public void stopGameFinder() {
        stopGameFinder = true;
        gameFinder.interrupt();

        if (game.getScreen() == game.getScreenManager().findGameScreen) {
            game.getScreenManager().findGameScreen.gameFinderStopped();
            game.getScreenManager().findGameScreen.retrieveServers(servers);
        }

        servers.clear();
    }

    public void handleServerInfo(Packets.ServerInfo serverInfo) {
        if (!stopGameFinder) {
            servers.add(serverInfo);

            synchronized (servers) {
                servers.notify();
            }
        }
    }

    public void sendChatMessage(String text) {
        SendTextMessage packet = new SendTextMessage();
        packet.text = text.trim();
        sendTCP(packet);
    }

    public Client getClient() {
        return client;
    }

    public void setRelay(boolean relay) {
        this.relay = relay;
    }
}
