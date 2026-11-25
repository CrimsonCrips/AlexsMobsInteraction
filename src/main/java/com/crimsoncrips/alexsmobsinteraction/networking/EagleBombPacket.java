package com.crimsoncrips.alexsmobsinteraction.networking;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.misc.FalconBombing;
import com.github.alexthe666.alexsmobs.entity.EntityBaldEagle;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record EagleBombPacket(int eagleId) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(eagleId);
    }

    public static EagleBombPacket decode(FriendlyByteBuf buf) {
        return new EagleBombPacket(buf.readVarInt());
    }

    public static void handle(EagleBombPacket packet, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player != null && AlexsMobsInteraction.COMMON_CONFIG.BIRD_BOMBING_ENABLED.get() && player.level().getEntity(packet.eagleId()) instanceof EntityBaldEagle eagle && eagle.isOwnedBy(player) && eagle.isLaunched()) {
                FalconBombing.dropBomb(eagle, player);
            }
        });
        context.get().setPacketHandled(true);
    }
}
