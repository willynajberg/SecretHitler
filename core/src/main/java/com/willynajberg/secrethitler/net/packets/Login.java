package com.willynajberg.secrethitler.net.packets;

import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.Packets;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;

public class Login implements IPacket {
    public enum ConnectionResult {
        CONNECTION_SUCCESS, NAME_TOO_LONG, NAME_EXISTS, NAME_INVALID, PASSWORD_NEEDED, PASSWORD_INCORRECT,
        SERVER_FULL
    }

    public String address;
    public String name;
    public String password;
    public int numPlayers, localPlayerId;
    public ConnectionResult result;

    @Override
    public void handle(SecretHitlerServer server, int cid) {
        Login returnPacket = new Login();

        if (Packets.isValid(this.name)) {
            if (name.length() > 32) {
                returnPacket.result = ConnectionResult.NAME_TOO_LONG;
                server.sendTCP(cid, returnPacket);
                server.closeConnection(cid);
                return;
            }

            for (Player other : server.getLogicHandler().getPlayerList().values()) {
                if (other.name.equals(this.name)) {
                    returnPacket.result = ConnectionResult.NAME_EXISTS;
                    server.sendTCP(cid, returnPacket);
                    server.closeConnection(cid);
                    return;
                }
            }

            if (Packets.isValid(server.getPassword())) {
                if (Packets.isValid(password)) {
                    if (!server.getPassword().equals(password)) {
                        returnPacket.result = ConnectionResult.PASSWORD_INCORRECT;
                        returnPacket.address = address;
                        returnPacket.name = this.name;
                        server.sendTCP(cid, returnPacket);
                        server.closeConnection(cid);

                        return;
                    }
                } else {
                    returnPacket.result = ConnectionResult.PASSWORD_NEEDED;
                    returnPacket.address = address;
                    returnPacket.name = this.name;
                    server.sendTCP(cid, returnPacket);
                    server.closeConnection(cid);
                    return;
                }
            }

            if (server.getLogicHandler().getPlayerList().size() < server.getMaxPlayers()) {
                returnPacket.result = ConnectionResult.CONNECTION_SUCCESS;
                if (address == null && server.isLocal()) address = server.getLocalAccessKey();
                returnPacket.address = address;
                returnPacket.numPlayers = server.getMaxPlayers();
                returnPacket.localPlayerId = server.getLogicHandler().getNextPlayerId();
                server.sendTCP(cid, returnPacket);

                // will put the server on hold before the host's client thread receives the localplayerid

                while (server.hostPlayerId == 0) {
                    synchronized (this) {
                        if (server.game.localPlayerId != 0) {
                            server.hostPlayerId = server.game.localPlayerId;
                            break;
                        }
                    }
                }

                server.getLogicHandler().addPlayer(this.name, cid);
            } else {
                returnPacket.result = ConnectionResult.SERVER_FULL;
                server.sendTCP(cid, returnPacket);
                server.closeConnection(cid);
            }
        } else {
            returnPacket.result = ConnectionResult.NAME_INVALID;
            server.sendTCP(cid, returnPacket);
            server.closeConnection(cid);
        }
    }

    @Override
    public void handle(final SecretHitlerClient client, final Connection connection) {
        switch(result) {
            case CONNECTION_SUCCESS:
                client.game.runOnRenderThread(() -> {
                    if (localPlayerId != 0)
                        client.game.localPlayerId = localPlayerId;
                    client.game.getScreenManager().gameScreen.accessKey = address;
                    client.game.getScreenManager().gameScreen.playerNum = numPlayers;
                    client.game.setScreen(client.game.getScreenManager().gameScreen);
                });
                break;
            case NAME_TOO_LONG:
                client.game.runOnRenderThread(() -> client.game.throwError("connectionRejectedNameTooLong"));
                break;
            case NAME_EXISTS:
                client.game.runOnRenderThread(() -> client.game.throwError("connectionRejectedNameExists"));
                break;
            case NAME_INVALID:
                client.game.runOnRenderThread(() -> client.game.throwError("connectionRejectedNameInvalid"));
                break;
            case PASSWORD_NEEDED:
                client.game.runOnRenderThread(() -> {
                    client.game.getScreenManager().statusScreen.showPasswordInput(address, name);
                    client.game.throwError("connectionRejectedPasswordNeeded");
                });
                break;
            case PASSWORD_INCORRECT:
                client.game.runOnRenderThread(() -> {
                    client.game.getScreenManager().statusScreen.showPasswordInput(address, name);
                    client.game.throwError("connectionRejectedPasswordIncorrect");
                });
                break;
            case SERVER_FULL:
                client.game.runOnRenderThread(() -> client.game.throwError("connectionRejectedServerFull"));
                break;
            default:
                break;
        }
    }
}
