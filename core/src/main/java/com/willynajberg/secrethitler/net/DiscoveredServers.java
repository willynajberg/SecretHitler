package com.willynajberg.secrethitler.net;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

final class DiscoveredServers {
    private final Map<String, Packets.ServerInfo> servers = new LinkedHashMap<>();

    synchronized void add(Packets.ServerInfo server) {
        add(server, null);
    }

    synchronized void add(Packets.ServerInfo server, String serverId) {
        String key = server.accessKey != null
                ? "relay:" + server.accessKey
                : serverId != null ? "host:" + serverId : "local:" + server.address;
        Packets.ServerInfo previous = servers.get(key);
        if (previous != null && server.accessKey == null) {
            // Retain the first address that successfully answered the TCP query.
            server.address = previous.address;
        }
        servers.put(key, server);
    }

    synchronized Set<Packets.ServerInfo> snapshot() {
        return new LinkedHashSet<>(servers.values());
    }
}
