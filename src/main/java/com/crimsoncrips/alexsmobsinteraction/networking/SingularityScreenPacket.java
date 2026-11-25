package com.crimsoncrips.alexsmobsinteraction.networking;

import com.crimsoncrips.alexsmobsinteraction.client.renderer.AMISingularityScreenEffect;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SingularityScreenPacket() {

    public void encode(FriendlyByteBuf buf) {
    }

    public static SingularityScreenPacket decode(FriendlyByteBuf buf) {
        return new SingularityScreenPacket();
    }

    public static void handle(SingularityScreenPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(AMISingularityScreenEffect::begin);
        context.get().setPacketHandled(true);
    }
}
