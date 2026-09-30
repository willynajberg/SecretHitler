package com.willynajberg.secrethitler.net;

import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.net.packets.IPacket;
import com.willynajberg.secrethitler.net.packets.relay.IRelayPacket;
import com.willynajberg.secrethitler.net.packets.relay.NewHost;
import com.willynajberg.secrethitler.net.packets.relay.PacketContainer;

public class RelayServerListener implements Listener {
    private final SecretHitlerServer server;

    public RelayServerListener(SecretHitlerServer server) {
        this.server = server;
    }

    public void connected(Connection c) {
    }

    public void disconnected(Connection c) {
    }

    public void received (Connection connection, Object o) {
        server.game.runOnRenderThread(() -> {
        if (connection.getRemoteAddressTCP().getAddress().getHostAddress().equals(SecretHitler.RELAY_IP)) {
            if (o instanceof PacketContainer) {
                PacketContainer container = (PacketContainer) o;

                if (container.packet != null) {
                    if (container.packet instanceof IPacket) {
                        ((IPacket) container.packet).handle(server, container.origin);
                    } else if (container.packet instanceof IRelayPacket) {
                        ((IRelayPacket) container.packet).handle(server, container.origin);
                    }
                }
            } else if (o instanceof NewHost) {
                ((NewHost) o).handle(server, 0);
            }
        }
        });
    }
}
