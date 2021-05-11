package com.willynajberg.secrethitler.net;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryonet.EndPoint;
import com.willynajberg.secrethitler.game.Player;
import com.willynajberg.secrethitler.net.packets.*;
import com.willynajberg.secrethitler.net.packets.relay.*;

public class Packets {
    public static void registerPackets(EndPoint endPoint) {
        Kryo kryo = endPoint.getKryo();
        kryo.register(Login.class, 14);
        kryo.register(AddPlayer.class, 15);
        kryo.register(RemovePlayer.class, 16);
        kryo.register(Player.class, 17);
        kryo.register(ServerInfoRequest.class, 18);
        kryo.register(SendTextMessage.class, 19);
        kryo.register(Login.ConnectionResult.class, 20);
        kryo.register(NewHost.class, 21);
        kryo.register(ServerInfo.class, 22);
        kryo.register(ConnectionRequest.class, 23);
        kryo.register(PacketContainer.class, 24);
        kryo.register(StartGame.class, 25);
        kryo.register(HostTimedOut.class, 26);
        kryo.register(PlayerDisconnected.class, 27);
        kryo.register(CloseConnection.class, 28);
        kryo.register(UpdatePlayers.class, 29);
        kryo.register(ServerListRequest.class, 30);
        kryo.register(Color.class, 31);
        kryo.register(AssignedRole.class, 32);
        kryo.register(FascistList.class, 33);
        kryo.register(int[].class, 34);
        kryo.register(ShuffleCards.class, 35);
        kryo.register(NewPresident.class, 36);
        kryo.register(NewChancellor.class, 37);
        kryo.register(CastVote.class, 38);
        kryo.register(VoteEnded.class, 39);
        kryo.register(DrawPolicies.class, 40);
        kryo.register(PresidentDiscarded.class, 41);
        kryo.register(ChancellorEnacted.class, 42);
        kryo.register(PolicyEnacted.class, 43);
        kryo.register(ExaminePolicies.class, 44);
        kryo.register(ExaminePartyRequest.class, 45);
        kryo.register(ExamineParty.class, 46);
        kryo.register(NewCandidateRequest.class, 47);
        kryo.register(SetPlayerAwaiting.class, 48);
        kryo.register(ExecutionRequest.class, 49);
        kryo.register(ExecutePlayer.class, 50);
        kryo.register(VetoRequest.class, 51);
        kryo.register(VetoRequestResponse.class, 52);
        kryo.register(GameEnded.class, 53);
        kryo.register(GameEnded.GameResult.class, 54);
        kryo.register(RevealPlayerRole.class, 55);
        kryo.register(String[].class, 56);
        kryo.register(SyncGame.class, 57);
        kryo.register(KickPlayer.class, 58);
        kryo.register(BanRequest.class, 59);
        kryo.register(GameFinished.class, 60);
        kryo.register(StatsRequest.class, 61);
        kryo.register(PlayerStatsRequest.class, 62);
        kryo.register(UnbanRequest.class, 63);
        kryo.register(byte[].class, 64);
    }

    public static boolean isValid (String value) {
        if (value == null) return false;

        value = value.trim();
        return value.length() != 0;
    }

    public static class Color {
        public float r, g, b;

        public Color() {}

        public Color(float r, float g, float b) {
            this.r = r; this.g = g; this.b = b;
        }
    }

    public static class ServerInfo {
        public String name, address, accessKey;
        public int players, maxPlayers;
        public boolean passworded;
    }
}
