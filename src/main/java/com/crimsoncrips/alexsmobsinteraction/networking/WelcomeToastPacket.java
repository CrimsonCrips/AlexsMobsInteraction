package com.crimsoncrips.alexsmobsinteraction.networking;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.client.renderer.AMIToastManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record WelcomeToastPacket() {

    public void encode(FriendlyByteBuf buf) {
    }

    public static WelcomeToastPacket decode(FriendlyByteBuf buf) {
        return new WelcomeToastPacket();
    }

    public static void handle(WelcomeToastPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            int seconds = AlexsMobsInteraction.CLIENT_CONFIG.WELCOME_TOAST_SECONDS.get();
            if (seconds >= 1) {
                AMIToastManager.addToast(Component.translatable("misc.alexsmobsinteraction.welcome_toast_message"), seconds * 1000L);
            }
            if (AlexsMobsInteraction.CLIENT_CONFIG.WARNING_ENABLED.get() && !AlexsMobsInteraction.CLIENT_CONFIG.PHOTOSENSITIVITY_ENABLED.get()) {
                AMIToastManager.addToast(Component.translatable("misc.alexsmobsinteraction.warning_message"), 5 * 1000L);
            }
        });
        context.get().setPacketHandled(true);
    }
}
