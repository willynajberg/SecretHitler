package com.willynajberg.secrethitler.net;

import com.badlogic.gdx.Preferences;
import java.util.Locale;

/** Tokens belong to a configured endpoint, not its current DNS IP address. */
public final class RelayTokens {
    private final Preferences preferences;

    public RelayTokens(Preferences preferences) { this.preferences = preferences; }

    public synchronized String get(String host, int port) {
        return preferences.getString(key(host, port), null);
    }

    public synchronized void save(String host, int port, String token) {
        if (token == null || token.isEmpty()) return;
        preferences.putString(key(host, port), token);
        preferences.flush();
    }

    private static String key(String host, int port) {
        String name = host.trim().toLowerCase(Locale.ROOT);
        if (name.endsWith(".")) name = name.substring(0, name.length() - 1);
        return "relayToken:" + name + ":" + port;
    }
}
