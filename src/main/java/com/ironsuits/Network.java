package com.ironsuits;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public class Network {
    private static final String VER = "1";
    public static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(IronMod.MODID, "main"), () -> VER, VER::equals, VER::equals);

    public static void init() {
        CH.registerMessage(0, AbilityPacket.class, AbilityPacket::encode, AbilityPacket::decode, AbilityPacket::handle);
    }

    /** id 0 = репульсор, id 1 = спец-способность костюма */
    public static class AbilityPacket {
        public final int id;
        public AbilityPacket(int id) { this.id = id; }

        public static void encode(AbilityPacket m, FriendlyByteBuf b) { b.writeVarInt(m.id); }
        public static AbilityPacket decode(FriendlyByteBuf b) { return new AbilityPacket(b.readVarInt()); }

        public static void handle(AbilityPacket m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer p = ctx.get().getSender();
                if (p != null) Abilities.use(p, m.id);
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
