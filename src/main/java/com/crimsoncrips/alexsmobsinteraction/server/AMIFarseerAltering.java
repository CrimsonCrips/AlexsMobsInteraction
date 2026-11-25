package com.crimsoncrips.alexsmobsinteraction.server;

import com.crimsoncrips.alexsmobsinteraction.networking.AMIPacketHandler;
import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.mixins.mobs.farseer.AMIFarseerAccessor;
import com.crimsoncrips.alexsmobsinteraction.networking.AlterPacket;
import com.crimsoncrips.alexsmobsinteraction.networking.StabilizedPacket;
import com.crimsoncrips.alexsmobsinteraction.server.enchantment.AMIEnchantmentRegistry;
import com.github.alexthe666.alexsmobs.entity.EntityFarseer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.PacketDistributor;

public class AMIFarseerAltering {

    public static final float MAX_STALK = 1.0F;
    private static final int STALK_BUILD_TICKS = AMIUtils.seconds(15);
    private static final int STALK_GRACE = AMIUtils.seconds(5);
    private static final int STALK_DECAY_TICKS = AMIUtils.seconds(7.5F);
    private static final int ALTER_DURATION = AMIUtils.seconds(5);
    private static final int ALTER_COOLDOWN = AMIUtils.seconds(25);
    private static final int ALTER_RECOVERY_TICKS = AMIUtils.seconds(1.5F);
    private static final int ALTER_BLINDNESS = AMIUtils.seconds(3);
    private static final int SHUFFLE_INTERVAL = AMIUtils.seconds(1);
    private static final int HOTBAR_SIZE = Inventory.getSelectionSize();

    public static boolean enabled() {
        return AlexsMobsInteraction.COMMON_CONFIG.FARSEER_ALTERING_ENABLED.get();
    }

    public static boolean isStabilized(Player player) {
        return AMIEnchantmentRegistry.getLevel(player.level(), player.getItemBySlot(EquipmentSlot.HEAD), AMIEnchantmentRegistry.STABILIZER) > 0;
    }

    public static void tickFarseer(EntityFarseer farseer) {
        if (farseer.level().isClientSide || !(farseer.getTarget() instanceof ServerPlayer player) || !((AMIFarseerAccessor) farseer).alexsMobsInteraction$canUseLaser())
            return;
        if (isStabilized(player)) {
            AMIUtils.awardAdvancement(player, "repel", "repel");
            return;
        }
        if (!enabled() || AMIAttachments.getData(player, AMIAttachments.ALTER_COOLDOWN) > 0)
            return;
        float stalk = AMIAttachments.getData(player, AMIAttachments.STALK_TIME);
        AMIAttachments.setIfChanged(player, AMIAttachments.STALK_TIME, Math.min(MAX_STALK, stalk + MAX_STALK / STALK_BUILD_TICKS));
        AMIAttachments.setIfChanged(player, AMIAttachments.STALK_DELAY, STALK_GRACE);
    }

    public static void tickPlayer(ServerPlayer player) {
        if (!enabled()) {
            clear(player);
            return;
        }
        int alter = AMIAttachments.getData(player, AMIAttachments.ALTER_TIME);
        int cooldown = AMIAttachments.getData(player, AMIAttachments.ALTER_COOLDOWN);
        int grace = Math.max(0, AMIAttachments.getData(player, AMIAttachments.STALK_DELAY));
        float stalk = Math.min(MAX_STALK, AMIAttachments.getData(player, AMIAttachments.STALK_TIME));
        boolean stabilized = isStabilized(player);

        if (alter > 0) {
            if (stabilized) {
                alter = 0;
                AMIPacketHandler.sendToPlayer(player, new StabilizedPacket());
            } else {
                alter--;
                if (player.getRandom().nextInt(SHUFFLE_INTERVAL) == 0)
                    shuffleHotbar(player);
            }
        } else if (stalk >= MAX_STALK && cooldown <= 0 && !stabilized) {
            alter = ALTER_DURATION;
            cooldown = ALTER_COOLDOWN;
            grace = 0;
            AMIPacketHandler.sendToPlayer(player, new AlterPacket());
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, ALTER_BLINDNESS, 0));
            AMIUtils.awardAdvancement(player, "altered", "alter");
        }

        if (cooldown > 0)
            cooldown--;
        if (alter <= 0) {
            if (cooldown > 0) {
                stalk -= MAX_STALK / ALTER_RECOVERY_TICKS;
            } else if (grace > 0) {
                grace--;
            } else {
                stalk -= MAX_STALK / STALK_DECAY_TICKS;
            }
        }

        AMIAttachments.setIfChanged(player, AMIAttachments.ALTER_TIME, alter);
        AMIAttachments.setIfChanged(player, AMIAttachments.ALTER_COOLDOWN, cooldown);
        AMIAttachments.setIfChanged(player, AMIAttachments.STALK_DELAY, grace);
        AMIAttachments.setIfChanged(player, AMIAttachments.STALK_TIME, Math.max(0.0F, stalk));
    }

    private static void clear(ServerPlayer player) {
        AMIAttachments.setIfChanged(player, AMIAttachments.ALTER_TIME, 0);
        AMIAttachments.setIfChanged(player, AMIAttachments.ALTER_COOLDOWN, 0);
        AMIAttachments.setIfChanged(player, AMIAttachments.STALK_DELAY, 0);
        AMIAttachments.setIfChanged(player, AMIAttachments.STALK_TIME, 0.0F);
    }

    private static void shuffleHotbar(Player player) {
        //Thanks ItemmStack for the help
        Inventory inventory = player.getInventory();
        for (int i = HOTBAR_SIZE - 1; i > 0; i--) {
            int j = player.getRandom().nextInt(i + 1);
            ItemStack stack = inventory.getItem(i);
            inventory.setItem(i, inventory.getItem(j));
            inventory.setItem(j, stack);
        }
    }
}
