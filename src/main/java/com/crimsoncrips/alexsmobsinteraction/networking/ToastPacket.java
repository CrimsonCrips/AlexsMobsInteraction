package com.crimsoncrips.alexsmobsinteraction.networking;

import com.crimsoncrips.alexsmobsinteraction.client.renderer.AMIToastManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ToastPacket(Component message, long displayTimeMs) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeComponent(message);
        buf.writeVarLong(displayTimeMs);
    }

    public static ToastPacket decode(FriendlyByteBuf buf) {
        return new ToastPacket(buf.readComponent(), buf.readVarLong());
    }

    public static void handle(ToastPacket message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> AMIToastManager.addToast(message.message(), message.displayTimeMs()));
        context.get().setPacketHandled(true);
    }
}
