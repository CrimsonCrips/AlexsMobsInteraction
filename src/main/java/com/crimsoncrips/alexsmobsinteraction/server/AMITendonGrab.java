package com.crimsoncrips.alexsmobsinteraction.server;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.server.enchantment.AMIEnchantmentRegistry;
import com.github.alexthe666.alexsmobs.entity.EntityTendonSegment;
import com.github.alexthe666.alexsmobs.entity.util.TendonWhipUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class AMITendonGrab {

    private static final double GRAB_RADIUS = 1.5D;
    public static final double LAUNCH_RANGE = 12.0D;
    public static final double CHAIN_RANGE = 8.0D;

    public static Vec3 getTip(EntityTendonSegment segment) {
        Entity from = segment.getFromEntity();
        if (from == null)
            return segment.position();
        Vec3 start = from instanceof EntityTendonSegment ? from.position() : from.getEyePosition().subtract(0.0D, 0.4D, 0.0D);
        float progress = Mth.clamp(segment.getProgress() / EntityTendonSegment.MAX_EXTEND_TIME, 0.0F, 1.0F);
        return start.add(segment.position().subtract(start).scale(progress));
    }

    public static boolean canGrab(Entity creator) {
        return AlexsMobsInteraction.COMMON_CONFIG.TENDON_GRAB_ENABLED.get() && creator instanceof Player player
                && AMIEnchantmentRegistry.getLevel(player.level(), player.getMainHandItem(), AMIEnchantmentRegistry.STRETCHY_ACCUMULATION) > 0;
    }

    public static Entity findItemTarget(Entity searcher, Entity creator, double range, List<Entity> excluded) {
        if (!canGrab(creator))
            return null;
        Entity closest = null;
        for (Entity entity : searcher.level().getEntitiesOfClass(Entity.class, searcher.getBoundingBox().inflate(range), AMITendonGrab::isGrabbable)) {
            if (!entity.isAlive() || AMIAttachments.getHolder(entity) >= 0 || excluded.contains(entity) || !hasLineOfSight(searcher, entity))
                continue;
            if (closest == null || searcher.distanceToSqr(entity) < searcher.distanceToSqr(closest))
                closest = entity;
        }
        return closest;
    }

    private static boolean hasLineOfSight(Entity searcher, Entity target) {
        Vec3 from = searcher instanceof LivingEntity living ? living.getEyePosition() : searcher.position();
        Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D);
        return searcher.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, searcher)).getType() == HitResult.Type.MISS;
    }

    public static void tickSegment(EntityTendonSegment segment) {
        if (segment.level().isClientSide || !canGrab(segment.getCreatorEntity()))
            return;
        Player player = (Player) segment.getCreatorEntity();
        Vec3 tip = getTip(segment);
        for (Entity entity : segment.level().getEntitiesOfClass(Entity.class, new AABB(tip, tip).inflate(GRAB_RADIUS), AMITendonGrab::isGrabbable)) {
            if (AMIAttachments.getHolder(entity) >= 0)
                continue;
            AMIAttachments.setData(entity, AMIAttachments.TENDON_HOLDER, player.getId());
            AMIAttachments.setData(entity, AMIAttachments.SUSPENDED, true);
            entity.setNoGravity(true);
            entity.setDeltaMovement(Vec3.ZERO);
            AMIUtils.awardAdvancement(player, "stretchy_accumulation", "stretch");
        }
    }

    public static void tickCarried(Entity entity) {
        int holderId = AMIAttachments.getHolder(entity);
        if (holderId < 0) {
            if (!entity.level().isClientSide && AMIAttachments.hasData(entity, AMIAttachments.SUSPENDED)) {
                AMIAttachments.removeData(entity, AMIAttachments.SUSPENDED);
                entity.setNoGravity(false);
            }
            return;
        }
        Entity holder = entity.level().getEntity(holderId);
        EntityTendonSegment head = holder instanceof Player player ? TendonWhipUtil.getLastTendon(player) : null;
        if (head != null && head.isAlive()) {
            Vec3 tip = getTip(head);
            entity.setPos(tip.x, tip.y - entity.getBbHeight() * 0.5D, tip.z);
            entity.setDeltaMovement(Vec3.ZERO);
            return;
        }
        if (entity.level().isClientSide)
            return;
        AMIAttachments.setData(entity, AMIAttachments.TENDON_HOLDER, -1);
        AMIAttachments.removeData(entity, AMIAttachments.SUSPENDED);
        entity.setNoGravity(false);
        if (holder instanceof Player player) {
            entity.setPos(player.getX(), player.getY(), player.getZ());
            if (entity instanceof ItemEntity item)
                item.setPickUpDelay(0);
        }
    }

    public static boolean isGrabbable(Entity entity) {
        return entity instanceof ItemEntity || entity instanceof ExperienceOrb;
    }
}
