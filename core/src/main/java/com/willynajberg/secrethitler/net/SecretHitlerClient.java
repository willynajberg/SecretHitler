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
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class SecretHitlerClient {
    public final SecretHitler game;
    private final Client client;
    private volatile Discovery discovery;
    private boolean relay;
    private boolean disposed;
    private final ExecutorService connections = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "game-connections");
        thread.setDaemon(true);
        return thread;
    });

    public SecretHitlerClient(final SecretHitler game) {
        this.game = game;
        client = new Client();
        Packets.registerPackets(client);
        client.addListener(new ClientListener(this));
        client.start();
    }

    public void connect(String address) throws IOException {
        client.connect(5000, address, SecretHitler.NET_PORT_TCP, SecretHitler.NET_PORT_UDP);
    }

    public void connectRelay() throws IOException {
        client.connect(5000, SecretHitler.RELAY_HOST, SecretHitler.RELAY_PORT, SecretHitler.RELAY_PORT);
    }

    public void connect(String address, String name, String password) {
        game.setScreen(game.getScreenManager().statusScreen);
        if (address != null && address.length() == 5) {
            InetAddress decoded = Encoder.decodeToIP(address);
            if (decoded != null) address = decoded.getHostAddress();
        }
        final String destination = address;
        final String token = game.getRelayToken();
        connections.execute(() -> {
            if (destination != null && !destination.equals(SecretHitler.RELAY_HOST)) {
                try {
                    connect(destination);
                    Login login = new Login();
                    // Password challenges echo this destination for the next attempt.
                    login.address = destination;
                    login.name = name;
                    login.password = password;
                    client.sendTCP(login);
                    return;
                } catch (IOException e) {
                    client.close();
                }
            }
            connectRelayNow(destination, name, password, token);
        });
    }

    public void connectRelay(String address, String name, String password) {
        Gdx.app.postRunnable(() -> game.setScreen(game.getScreenManager().statusScreen));
        String token = game.getRelayToken();
        connections.execute(() -> connectRelayNow(address, name, password, token));
    }

    private void connectRelayNow(String address, String name, String password, String token) {
        try {
            connectRelay();
            ConnectionRequest request = new ConnectionRequest();
            request.address = address;
            request.name = name;
            request.password = password;
            request.token = token;
            client.sendTCP(request);
        } catch (SocketTimeoutException e) {
            game.throwError("connectionErrorUnreachable");
        } catch (UnknownHostException e) {
            game.throwError("connectionErrorHostUnknown");
        } catch (IOException e) {
            game.throwError("connectionErrorUnknown");
            Gdx.app.error("Network", "Could not connect to relay", e);
        }
    }

    public void sendTCP(Object packet) {
        if (relay) {
            PacketContainer container = new PacketContainer();
            container.packet = packet;
            client.sendTCP(container);
        } else {
            client.sendTCP(packet);
        }
    }

    public void startGameFinder() {
        if (disposed) return;
        stopGameFinder();
        Discovery search = new Discovery();
        discovery = search;
        search.endpoint.start();
        search.thread.start();
    }

    public void stopGameFinder() {
        Discovery search = discovery;
        discovery = null;
        if (search != null) search.cancel();
    }

    public void handleServerInfo(Packets.ServerInfo serverInfo) {
        handleServerInfo(serverInfo, null);
    }

    public void handleServerInfo(Packets.ServerInfo serverInfo, String serverId) {
        Discovery search = discovery;
        if (search != null && serverInfo != null) {
            search.servers.add(serverInfo, serverId);
            search.localResponse.countDown();
        }
    }

    public void gameFinderComplete() {
        Discovery search = discovery;
        if (search != null) search.relayResponse.countDown();
    }

    private final class Discovery implements Runnable {
        private final Client endpoint = new Client();
        private final DiscoveredServers servers = new DiscoveredServers();
        private final Thread thread = new Thread(this, "game-discovery");
        private volatile CountDownLatch localResponse = new CountDownLatch(1);
        private final CountDownLatch relayResponse = new CountDownLatch(1);
        private volatile boolean cancelled;

        private Discovery() {
            thread.setDaemon(true);
            Packets.registerPackets(endpoint);
            endpoint.addListener(new Listener() {
                @Override
                public void received(Connection connection, Object packet) {
                    if (cancelled || discovery != Discovery.this) return;
                    if (packet instanceof ServerInfoRequest) {
                        ((ServerInfoRequest) packet).handle(SecretHitlerClient.this, connection);
                    } else if (packet instanceof ServerListRequest) {
                        ((ServerListRequest) packet).handle(SecretHitlerClient.this, connection);
                    }
                }
            });
        }

        @Override
        public void run() {
            try {
                for (InetAddress address : new LinkedHashSet<>(endpoint.discoverHosts(SecretHitler.NET_PORT_UDP, 3000))) {
                    if (cancelled) return;
                    try {
                        endpoint.connect(5000, address.getHostAddress(), SecretHitler.NET_PORT_TCP, SecretHitler.NET_PORT_UDP);
                        localResponse = new CountDownLatch(1);
                        endpoint.sendTCP(new ServerInfoRequest());
                        localResponse.await(3, TimeUnit.SECONDS);
                    } catch (IOException e) {
                        Gdx.app.log("Discovery", "Local host unavailable: " + address.getHostAddress());
                    } finally {
                        endpoint.close();
                    }
                }
                if (!cancelled) {
                    endpoint.connect(5000, SecretHitler.RELAY_HOST, SecretHitler.RELAY_PORT, SecretHitler.RELAY_PORT);
                    endpoint.sendTCP(new ServerListRequest());
                    relayResponse.await(5, TimeUnit.SECONDS);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (IOException e) {
                Gdx.app.log("Discovery", "Relay unavailable; showing local hosts");
            } finally {
                endpoint.stop();
                disposeEndpoint(endpoint);
                Set<Packets.ServerInfo> results = servers.snapshot();
                Gdx.app.postRunnable(() -> {
                    // A cancelled search must not change a newly opened browser.
                    if (discovery != this || cancelled || disposed) return;
                    discovery = null;
                    if (game.getScreen() == game.getScreenManager().findGameScreen) {
                        game.getScreenManager().findGameScreen.gameFinderStopped();
                        game.getScreenManager().findGameScreen.retrieveServers(results);
                    }
                });
            }
        }

        private void cancel() {
            cancelled = true;
            thread.interrupt();
            endpoint.stop();
        }
    }

    public void sendChatMessage(String text) {
        SendTextMessage packet = new SendTextMessage();
        packet.text = text.trim();
        if (!packet.text.isEmpty()) sendTCP(packet);
    }

    public Client getClient() { return client; }
    public void setRelay(boolean relay) { this.relay = relay; }

    public void dispose() {
        disposed = true;
        stopGameFinder();
        connections.shutdownNow();
        client.stop();
        disposeEndpoint(client);
    }

    private static void disposeEndpoint(Client endpoint) {
        try {
            endpoint.dispose();
        } catch (IOException e) {
            Gdx.app.error("Network", "Could not dispose client", e);
        }
    }
}
