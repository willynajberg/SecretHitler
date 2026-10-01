package com.willynajberg.secrethitler.net;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DiscoveredServersTest {
    @Test
    void multipleInterfaces() {
        DiscoveredServers servers = new DiscoveredServers();
        String[] addresses = {"192.168.1.10", "10.0.0.1", "172.16.0.1", "192.168.56.1"};
        for (int i = 0; i < addresses.length; i++) {
            Packets.ServerInfo reply = server(addresses[i], null);
            reply.players = i + 1;
            servers.add(reply, "same-host");
        }
        assertEquals(1, servers.snapshot().size());
        Packets.ServerInfo result = servers.snapshot().iterator().next();
        assertEquals(addresses[0], result.address);
        assertEquals(4, result.players);
    }

    @Test
    void sameName() {
        DiscoveredServers servers = new DiscoveredServers();
        servers.add(server("192.168.1.10", null), "first-host");
        servers.add(server("192.168.1.11", null), "second-host");
        assertEquals(2, servers.snapshot().size());
    }

    @Test
    void repeatedReply() {
        DiscoveredServers servers = new DiscoveredServers();
        for (int players = 1; players <= 4; players++) {
            Packets.ServerInfo reply = server("192.168.1.10", null);
            reply.players = players;
            servers.add(reply);
        }
        assertEquals(1, servers.snapshot().size());
        assertEquals(4, servers.snapshot().iterator().next().players);
    }

    @Test
    void separateLobbies() {
        DiscoveredServers servers = new DiscoveredServers();
        servers.add(server("192.168.1.10", null));
        servers.add(server("192.168.1.11", null));
        servers.add(server("192.168.1.10", "lobby-a"));
        servers.add(server("192.168.1.10", "lobby-b"));
        servers.add(server("192.168.1.10", "lobby-a"));
        assertEquals(4, servers.snapshot().size());
    }

    private static Packets.ServerInfo server(String address, String accessKey) {
        Packets.ServerInfo server = new Packets.ServerInfo();
        server.name = "Same name";
        server.address = address;
        server.accessKey = accessKey;
        return server;
    }
}
