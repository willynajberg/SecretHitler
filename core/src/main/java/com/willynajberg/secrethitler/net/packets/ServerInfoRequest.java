package com.willynajberg.secrethitler.net.packets;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.Packets;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class ServerInfoRequest implements IPacket {
    Packets.ServerInfo serverInfo;
    String serverId;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        ServerInfoRequest packet = new ServerInfoRequest();
        packet.serverId = server.getDiscoveryId();
        packet.serverInfo = new Packets.ServerInfo();
        packet.serverInfo.name = server.getName();
        packet.serverInfo.maxPlayers = server.getMaxPlayers();
        packet.serverInfo.players = server.getLogicHandler().getPlayerList().size();
        packet.serverInfo.passworded = Packets.isValid(server.getPassword());
        server.sendTCP(cid, packet);
    }

    @Override
    public void handle(SecretHitlerClient client, Connection connection) {
        if (serverInfo == null) return;
        serverInfo.address = connection.getRemoteAddressTCP().getAddress().getHostAddress();
        client.handleServerInfo(this.serverInfo, serverId);
    }
}
