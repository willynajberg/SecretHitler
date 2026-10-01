package com.willynajberg.secrethitler.net.packets;

import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class LoginTest {
    @ParameterizedTest
    @NullAndEmptySource
    void invalidName(String name) {
        checkRejected(name, Login.ConnectionResult.NAME_INVALID);
    }

    @Test
    void longName() {
        checkRejected("x".repeat(33), Login.ConnectionResult.NAME_TOO_LONG);
    }

    private void checkRejected(String name, Login.ConnectionResult result) {
        RecordingServer server = new RecordingServer();
        try {
            login(server, 7, name);
            assertEquals(result, server.response.result);
            assertEquals(7, server.closedConnection);
            assertTrue(server.getLogicHandler().getPlayerList().isEmpty());
        } finally {
            server.close();
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 32})
    void validName(int length) {
        RecordingServer server = new RecordingServer();
        try {
            String name = "x".repeat(length);
            login(server, 7, name);
            assertEquals(Login.ConnectionResult.CONNECTION_SUCCESS, server.response.result);
            assertEquals(name, server.getLogicHandler().getPlayerList().get(7).name);
            assertEquals(0, server.closedConnection);
        } finally {
            server.close();
        }
    }

    @Test
    void duplicateName() {
        RecordingServer server = new RecordingServer();
        try {
            login(server, 7, "Guest");
            login(server, 8, "Guest");
            assertEquals(Login.ConnectionResult.NAME_EXISTS, server.response.result);
            assertEquals(8, server.closedConnection);
            assertEquals(1, server.getLogicHandler().getPlayerList().size());
        } finally {
            server.close();
        }
    }

    @Test
    void fullLobby() {
        RecordingServer server = new RecordingServer();
        try {
            for (int i = 1; i <= 10; i++)
                server.getLogicHandler().getPlayerList().put(i, new Player(i, "Player " + i, null));
            login(server, 11, "Guest");
            assertEquals(Login.ConnectionResult.SERVER_FULL, server.response.result);
            assertEquals(11, server.closedConnection);
            assertEquals(10, server.getLogicHandler().getPlayerList().size());
        } finally {
            server.close();
        }
    }

    @Test
    void passwordRetry() {
        RecordingServer server = new RecordingServer();
        server.password = "secret";
        try {
            Login request = new Login();
            request.address = "192.168.1.10";
            request.name = "Guest";
            request.password = "";
            request.handle(server, 7);
            assertEquals(Login.ConnectionResult.PASSWORD_NEEDED, server.response.result);
            assertEquals(request.address, server.response.address);
            assertEquals(request.name, server.response.name);
            assertTrue(server.getLogicHandler().getPlayerList().isEmpty());

            request.address = server.response.address;
            request.password = "wrong";
            request.handle(server, 8);
            assertEquals(Login.ConnectionResult.PASSWORD_INCORRECT, server.response.result);
            assertEquals("192.168.1.10", server.response.address);
            assertTrue(server.getLogicHandler().getPlayerList().isEmpty());

            request.address = server.response.address;
            request.password = "secret";
            request.handle(server, 9);
            assertEquals(Login.ConnectionResult.CONNECTION_SUCCESS, server.response.result);
            assertEquals(server.getLocalAccessKey(), server.response.address);
            assertEquals(1, server.getLogicHandler().getPlayerList().size());
        } finally {
            server.close();
        }
    }

    @Test
    void hostLogin() {
        RecordingServer server = new RecordingServer();
        try {
            assertTimeoutPreemptively(Duration.ofSeconds(2), () -> login(server, 42, "Host"));
            assertEquals(0, server.game.localPlayerId, "Client callback has not run yet");
            Player host = server.getLogicHandler().getPlayerList().get(42);
            assertNotNull(host);
            assertEquals(host.getId(), server.hostPlayerId);
            assertTrue(host.isHost);
            assertEquals(Login.ConnectionResult.CONNECTION_SUCCESS, server.response.result);
            assertEquals(host.getId(), server.response.localPlayerId);
            assertEquals(server.hostPlayerId, server.announcedPlayer.getId());
            assertTrue(server.announcedPlayer.isHost);
        } finally {
            server.close();
        }
    }

    @Test
    void guestFirst() {
        RecordingServer server = new RecordingServer();
        try {
            assertTimeoutPreemptively(Duration.ofSeconds(2), () -> login(server, 7, "Guest"));
            assertEquals(0, server.hostPlayerId);
            assertFalse(server.getLogicHandler().getPlayerList().get(7).isHost);
            assertTimeoutPreemptively(Duration.ofSeconds(2), () -> login(server, 42, "Host"));
            assertEquals(server.getLogicHandler().getPlayerList().get(42), server.getHost());
            assertTrue(server.getHost().isHost);
        } finally {
            server.close();
        }
    }

    private static void login(RecordingServer server, int connectionId, String name) {
        Login request = new Login();
        request.name = name;
        request.handle(server, connectionId);
    }

    private static final class RecordingServer extends SecretHitlerServer {
        private Login response;
        private Player announcedPlayer;
        private String password = "";
        private int closedConnection;

        private RecordingServer() {
            // Zero players skips socket startup; exercise the real login and game logic.
            super(new SecretHitler((listener, text, password) -> {}), "Test", "", 0, true);
        }

        @Override public int getMaxPlayers() { return 10; }
        @Override public String getPassword() { return password; }
        @Override public String getLocalAccessKey() { return "ABCDE"; }
        @Override public boolean isLocal() { return true; }
        @Override public boolean isHostConnection(int connectionId) { return connectionId == 42; }
        @Override public void closeConnection(int connectionId) { closedConnection = connectionId; }

        @Override
        public void sendTCP(int connectionId, Object packet) {
            if (packet instanceof Login login) response = login;
            if (packet instanceof AddPlayer addPlayer) announcedPlayer = addPlayer.player;
        }
    }
}
