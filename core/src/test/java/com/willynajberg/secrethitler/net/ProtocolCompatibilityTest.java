package com.willynajberg.secrethitler.net;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.EndPoint;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.IntStream;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class ProtocolCompatibilityTest {
    static IntStream registrations() { return IntStream.rangeClosed(14, 64); }

    @ParameterizedTest(name = "registration {0}")
    @MethodSource("registrations")
    void packetRoundTrip(int id) throws Exception {
        Class<?> relayPackets;
        try {
            relayPackets = Class.forName("com.willynajberg.secrethitlerrelay.net.Packets");
        } catch (ClassNotFoundException e) {
            assumeTrue(false, "Place SecretHitlerRelay beside this checkout or set -PrelayDir");
            return;
        }
        Client client = new Client();
        Client relay = new Client();
        try {
            Packets.registerPackets(client);
            relayPackets.getMethod("registerPackets", EndPoint.class).invoke(null, relay);
            Class<?> clientType = client.getKryo().getRegistration(id).getType();
            Class<?> relayType = relay.getKryo().getRegistration(id).getType();
            assertEquals(clientType.getSimpleName(), relayType.getSimpleName(), "Registration " + id);
            assertRoundTrip(client.getKryo(), relay.getKryo(), clientType, relayType);
            assertRoundTrip(relay.getKryo(), client.getKryo(), relayType, clientType);
        } finally {
            client.dispose();
            relay.dispose();
        }
    }

    private static void assertRoundTrip(Kryo writer, Kryo reader, Class<?> source, Class<?> destination)
            throws Exception {
        byte[] encoded = encode(writer, sample(writer, source));
        Object decoded;
        try (Input input = new Input(encoded)) {
            decoded = reader.readClassAndObject(input);
            assertEquals(encoded.length, input.position(), source.getSimpleName() + " left unread bytes");
        }
        assertEquals(destination, decoded.getClass());
        assertArrayEquals(encoded, encode(reader, decoded), source.getSimpleName() + " changed on relay");
    }

    private static byte[] encode(Kryo kryo, Object value) {
        try (Output output = new Output(4096, -1)) {
            kryo.writeClassAndObject(output, value);
            return output.toBytes();
        }
    }

    private static Object sample(Kryo kryo, Class<?> type) throws Exception {
        if (type == String.class) return "Zażółć • sample";
        if (type == boolean.class) return true;
        if (type == byte.class) return (byte) 2;
        if (type == short.class) return (short) 13;
        if (type == int.class) return 12345;
        if (type == long.class) return 9876543210L;
        if (type == float.class) return 0.375f;
        if (type == double.class) return 0.625;
        if (type.isEnum()) return type.getEnumConstants()[type.getEnumConstants().length - 1];
        if (type.isArray()) {
            Object values = Array.newInstance(type.getComponentType(), 2);
            for (int i = 0; i < 2; i++) Array.set(values, i, sample(kryo, type.getComponentType()));
            return values;
        }
        // PacketContainer carries a registered game packet.
        if (type == Object.class) return sample(kryo, kryo.getRegistration(19).getType());
        var constructor = type.getDeclaredConstructor();
        constructor.setAccessible(true);
        Object value = constructor.newInstance();
        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || Modifier.isTransient(field.getModifiers())) continue;
            field.setAccessible(true);
            field.set(value, sample(kryo, field.getType()));
        }
        return value;
    }
}
