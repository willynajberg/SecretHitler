package com.willynajberg.secrethitler.game;

import com.willynajberg.secrethitler.SecretHitler;
import com.willynajberg.secrethitler.net.Packets;

import java.util.Random;

public class Player {
    private int id;
    public String name;
    public Packets.Color color;
    public int textureId;
    public byte roleId;
    public boolean active = true, isDead = false, isPresident = false, isChancellor = false, wasPresident = false, wasChancellor = false,
            awaitingAction = false, hasVoted = false, isHost = false, vote;
    public byte[] drawnPolicies;

    public Player() {}

    public Player(int id, String name, Packets.Color color) {
        this.id = id;
        this.name = name;
        this.color = color;
        textureId = 1 + new Random().nextInt(5);
        roleId = SecretHitler.ROLE_LIBERAL;
    }

    public int getId() { return id; }
}
