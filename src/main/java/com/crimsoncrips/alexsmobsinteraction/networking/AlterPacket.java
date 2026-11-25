package com.crimsoncrips.alexsmobsinteraction.networking;

import com.crimsoncrips.alexsmobsinteraction.client.renderer.AMIRendering;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record AlterPacket() {

    public void encode(FriendlyByteBuf buf) {
    }

    public static AlterPacket decode(FriendlyByteBuf buf) {
        return new AlterPacket();
    }

    public static void handle(AlterPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> AMIRendering.ALTER_PROGRESS = 1.0F);
        context.get().setPacketHandled(true);
    }
}
