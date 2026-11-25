package com.crimsoncrips.alexsmobsinteraction.networking;

import com.crimsoncrips.alexsmobsinteraction.client.renderer.AMIRendering;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record StabilizedPacket() {

    public void encode(FriendlyByteBuf buf) {
    }

    public static StabilizedPacket decode(FriendlyByteBuf buf) {
        return new StabilizedPacket();
    }

    public static void handle(StabilizedPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(AMIRendering::flashStabilizedVignette);
        context.get().setPacketHandled(true);
    }
}
