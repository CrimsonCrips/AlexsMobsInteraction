package com.crimsoncrips.alexsmobsinteraction.server;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.github.alexthe666.alexsmobs.entity.EntityElephant;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.github.alexthe666.alexsmobs.misc.AMSoundRegistry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class AMIElephantAlert {

    public static final double LINGER_RANGE = 20.0D;
    private static final double FORGET_RANGE = 48.0D;
    private static final int FILL_TICKS = AMIUtils.seconds(10);
    private static final int DRAIN_TICKS = AMIUtils.seconds(2.5F);

    public static boolean enabled() {
        return AlexsMobsInteraction.COMMON_CONFIG.TUSKED_TERRITORIAL_ENABLED.get();
    }

    public static boolean isTerritorial(EntityElephant elephant) {
        return elephant.isTusked() && !elephant.isTame() && !elephant.isBaby();
    }

    public static float getAlert(Entity elephant) {
        return AMIAttachments.getData(elephant, AMIAttachments.ELEPHANT_ALERT);
    }

    public static int getAlertTarget(Entity elephant) {
        return AMIAttachments.getData(elephant, AMIAttachments.ELEPHANT_ALERT_TARGET);
    }

    public static void tick(EntityElephant elephant) {
        if (elephant.level().isClientSide)
            return;
        float alert = getAlert(elephant);
        if (!enabled() || !isTerritorial(elephant) || elephant.level().getDifficulty() == Difficulty.PEACEFUL) {
            if (alert > 0.0F) {
                if (alert >= 1.0F && elephant.getTarget() != null && elephant.getTarget().getId() == getAlertTarget(elephant))
                    elephant.setTarget(null);
                set(elephant, 0.0F, -1);
            }
            return;
        }
        Entity tracked = elephant.level().getEntity(getAlertTarget(elephant));
        if (alert >= 1.0F && tracked instanceof Player player && player.isAlive() && elephant.getTarget() == player && elephant.distanceTo(player) < FORGET_RANGE) {
            return;
        }
        Player lingering = elephant.level().getNearestPlayer(elephant.getX(), elephant.getY(), elephant.getZ(), LINGER_RANGE, candidate -> isProvoking(elephant, candidate));
        if (lingering != null) {
            alert = Math.min(1.0F, alert + 1.0F / FILL_TICKS);
            set(elephant, alert, lingering.getId());
            if (alert >= 1.0F) {
                elephant.setTarget(lingering);
                elephant.playSound(AMSoundRegistry.ELEPHANT_TRUMPET.get(), 2.0F, 1.0F);
            }
        } else {
            alert = Math.max(0.0F, alert - 1.0F / DRAIN_TICKS);
            set(elephant, alert, alert > 0.0F ? getAlertTarget(elephant) : -1);
        }
    }

    private static boolean isProvoking(EntityElephant elephant, Entity candidate) {
        return candidate instanceof Player player && !player.isCreative() && !player.isSpectator() && !player.isHolding(AMItemRegistry.ACACIA_BLOSSOM.get()) && elephant.hasLineOfSight(player);
    }

    private static void set(EntityElephant elephant, float alert, int targetId) {
        AMIAttachments.setIfChanged(elephant, AMIAttachments.ELEPHANT_ALERT, alert);
        AMIAttachments.setIfChanged(elephant, AMIAttachments.ELEPHANT_ALERT_TARGET, targetId);
    }
}
