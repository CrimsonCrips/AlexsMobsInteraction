package com.crimsoncrips.alexsmobsinteraction.networking;

import com.crimsoncrips.alexsmobsinteraction.client.particle.PotooForecastParticle;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record PotooForecastPacket(int entityId, int forecast) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeVarInt(forecast);
    }

    public static PotooForecastPacket decode(FriendlyByteBuf buf) {
        return new PotooForecastPacket(buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(PotooForecastPacket message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> PotooForecastParticle.spawnFromMouth(message.entityId(), message.forecast()));
        context.get().setPacketHandled(true);
    }
}
