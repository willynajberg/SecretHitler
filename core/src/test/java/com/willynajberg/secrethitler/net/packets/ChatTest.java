package com.willynajberg.secrethitler.net.packets;

import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.SecretHitlerServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChatTest {
    private final RecordingServer server = new RecordingServer();
    private final Player sender = new Player(1, "Guest", null);

    @AfterEach
    void close() { server.close(); }

    private void send(String text) {
        server.getLogicHandler().getPlayerList().put(7, sender);
        SendTextMessage message = new SendTextMessage();
        message.player = new Player(2, "Impersonated", null);
        message.text = text;
        message.handle(server, 7);
    }

    @Test
    void senderIdentity() {
        send("Hello");
        assertSame(sender, server.message.player);
        assertEquals("Hello", server.message.text);
        assertEquals(0, server.destination);
    }

    @Test
    void lengthLimit() {
        send("x".repeat(256));
        assertEquals(256, server.message.text.length());
        assertEquals(0, server.destination);
        send("x".repeat(257));
        assertEquals("messageTooLong", server.message.text);
        assertEquals(7, server.destination);
        assertNull(server.message.player);
    }

    @Test
    void emptyMessage() {
        send("");
        assertNull(server.message);
    }

    @Test
    void spectatorMessage() {
        sender.active = false;
        send("Hello");
        assertNull(server.message);
    }

    private static class RecordingServer extends SecretHitlerServer {
        private SendTextMessage message;
        private int destination;

        RecordingServer() {
            super(new SecretHitler((listener, text, password) -> {}), "Test", "", 0, true);
        }

        @Override
        public void sendTCP(int destination, Object packet) {
            this.destination = destination;
            message = (SendTextMessage) packet;
        }
    }
}
