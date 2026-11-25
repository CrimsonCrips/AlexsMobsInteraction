package com.crimsoncrips.alexsmobsinteraction.message;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record UrsaUpdateBossBarMessage(UUID bossBar, int renderType) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeUUID(bossBar);
        buf.writeInt(renderType);
    }

    public static UrsaUpdateBossBarMessage decode(FriendlyByteBuf buf) {
        return new UrsaUpdateBossBarMessage(buf.readUUID(), buf.readInt());
    }

    public static void handle(UrsaUpdateBossBarMessage message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            if (message.renderType == -1) {
                AlexsMobsInteraction.PROXY.removeBossBarRender(message.bossBar);
            } else {
                AlexsMobsInteraction.PROXY.setBossBarRender(message.bossBar, message.renderType);
            }
        });
        context.get().setPacketHandled(true);
    }
}
