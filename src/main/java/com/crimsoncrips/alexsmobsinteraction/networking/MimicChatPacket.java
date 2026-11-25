package com.crimsoncrips.alexsmobsinteraction.networking;

import com.crimsoncrips.alexsmobsinteraction.client.particle.MimicChatParticle;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record MimicChatPacket(int entityId, Component message) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeComponent(message);
    }

    public static MimicChatPacket decode(FriendlyByteBuf buf) {
        return new MimicChatPacket(buf.readVarInt(), buf.readComponent());
    }

    public static void handle(MimicChatPacket message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> MimicChatParticle.spawnAbove(message.entityId(), message.message()));
        context.get().setPacketHandled(true);
    }
}
