package com.willynajberg.secrethitler.net;

import com.badlogic.gdx.Preferences;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class RelayTokensTest {
    private final MemoryPreferences preferences = new MemoryPreferences();
    private final RelayTokens tokens = new RelayTokens(preferences);

    @Test
    void separateRelays() {
        tokens.save("127.0.0.1", 46730, "local");
        tokens.save("relay.example.com", 46730, "online");
        assertEquals("local", tokens.get("127.0.0.1", 46730));
        assertEquals("online", tokens.get("relay.example.com", 46730));
        assertNull(tokens.get("new.example.com", 46730));
    }

    @Test
    void hostname() {
        // This name need not resolve: token storage must never depend on DNS.
        tokens.save("Relay.Example.Invalid.", 46730, "online");
        assertEquals("online", tokens.get(" relay.example.invalid ", 46730));
    }

    @Test
    void separatePorts() {
        tokens.save("localhost", 46730, "first");
        tokens.save("localhost", 46731, "second");
        assertEquals("first", tokens.get("localhost", 46730));
        assertEquals("second", tokens.get("localhost", 46731));
    }

    @Test
    void savedToken() {
        tokens.save("relay.example.com", 46730, "online");
        assertEquals(1, preferences.flushes);
        assertEquals("online", new RelayTokens(preferences).get("relay.example.com", 46730));
    }

    @Test
    void emptyToken() {
        tokens.save("localhost", 46730, "local");
        tokens.save("localhost", 46730, null);
        tokens.save("localhost", 46730, "");
        assertEquals("local", tokens.get("localhost", 46730));
        assertEquals(1, preferences.flushes);
    }

    @Test
    void legacyToken() {
        preferences.putString("clientToken", "old");
        assertNull(tokens.get("127.0.0.1", 46730));
        assertNull(tokens.get("52.31.149.175", 46730));
        tokens.save("127.0.0.1", 46730, "local");
        assertEquals("old", preferences.getString("clientToken"));
    }

    private static class MemoryPreferences implements Preferences {
        private final Map<String, Object> values = new HashMap<>();
        private int flushes;

        public Preferences putString(String key, String value) { values.put(key, value); return this; }
        public String getString(String key) { return getString(key, ""); }
        public String getString(String key, String fallback) { return (String) values.getOrDefault(key, fallback); }
        public void flush() { flushes++; }
        public Map<String, ?> get() { return values; }
        public boolean contains(String key) { return values.containsKey(key); }
        public void clear() { values.clear(); }
        public void remove(String key) { values.remove(key); }
        public Preferences put(Map<String, ?> entries) { values.putAll(entries); return this; }
        public Preferences putBoolean(String key, boolean value) { throw new UnsupportedOperationException(); }
        public Preferences putInteger(String key, int value) { throw new UnsupportedOperationException(); }
        public Preferences putLong(String key, long value) { throw new UnsupportedOperationException(); }
        public Preferences putFloat(String key, float value) { throw new UnsupportedOperationException(); }
        public boolean getBoolean(String key) { throw new UnsupportedOperationException(); }
        public boolean getBoolean(String key, boolean fallback) { throw new UnsupportedOperationException(); }
        public int getInteger(String key) { throw new UnsupportedOperationException(); }
        public int getInteger(String key, int fallback) { throw new UnsupportedOperationException(); }
        public long getLong(String key) { throw new UnsupportedOperationException(); }
        public long getLong(String key, long fallback) { throw new UnsupportedOperationException(); }
        public float getFloat(String key) { throw new UnsupportedOperationException(); }
        public float getFloat(String key, float fallback) { throw new UnsupportedOperationException(); }
    }
}
