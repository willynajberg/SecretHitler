package com.willynajberg.secrethitler.net.packets.relay;

import com.badlogic.gdx.Gdx;
import com.esotericsoftware.kryonet.Connection;
import com.willynajberg.secrethitler.net.SecretHitlerClient;
import com.willynajberg.secrethitler.net.SecretHitlerServer;
import com.willynajberg.secrethitler.net.packets.Login;

public class ConnectionRequest implements IRelayPacket {
    public String address, name, password, token;
    public boolean res;

    @Override
    public void handle(SecretHitlerServer server, int cid) {}

    @Override
    public void handle(final SecretHitlerClient client, Connection connection) {
        if (res) {
            if (client.game.getPreferences().getString("clientToken", null) == null && token != null) {
                client.game.getPreferences().putString("clientToken", token);
                client.game.getPreferences().flush();
            }

            client.setRelay(true);
            Login login = new Login();
            login.address = address;
            login.name = name;
            login.password = password;
            client.sendTCP(login);
        } else {
            Gdx.app.postRunnable(() -> client.game.throwError("relayConnectionFailed"));
        }
    }
}
