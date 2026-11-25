package com.crimsoncrips.alexsmobsinteraction.server.goal;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.EnumSet;
import java.util.function.Predicate;

public class AMIFollowNearestGoal<T extends LivingEntity> extends Goal {
    protected final PathfinderMob mob;
    final Predicate<LivingEntity> followPredicate;
    protected Class<T> targetType;
    public final double speedModifier;
    private final float areaSize;
    public final PathNavigation navigation;

    public int timeToRecalcPath;

    public AMIFollowNearestGoal(PathfinderMob mob, Class<T> targetType, float areaSize, double speedModifier) {
        this(mob, targetType, areaSize, speedModifier, LivingEntity::isAlive);
    }

    public AMIFollowNearestGoal(PathfinderMob mob, Class<T> targetType, float areaSize, double speedModifier, @Nullable Predicate<LivingEntity> followPredicate) {
        this.mob = mob;
        this.targetType = targetType;
        this.followPredicate = followPredicate;
        this.speedModifier = speedModifier;
        this.areaSize = areaSize;
        this.navigation = mob.getNavigation();
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }


    @Override
    public boolean canUse() {
        return getTarget() != null;
    }

    public void tick() {
        var target = getTarget();
        if (target != null && !mob.isLeashed()) {
            mob.getLookControl().setLookAt(target, 10.0F, (float) this.mob.getMaxHeadXRot());
            if (--timeToRecalcPath <= 0) {
                timeToRecalcPath = adjustedTickDelay(10);
                navigation.moveTo(target, speedModifier);
            }
        } else {
            timeToRecalcPath = adjustedTickDelay(10);
            navigation.stop();
        }
    }

    @Nullable
    public LivingEntity getTarget() {
        var level = this.mob.level();
        LivingEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (LivingEntity candidate : level.getEntitiesOfClass(targetType, mob.getBoundingBox().inflate(areaSize), followPredicate)) {
            if (candidate == mob)
                continue;
            double distance = mob.distanceToSqr(candidate);
            if (distance < nearestDistance) {
                nearest = candidate;
                nearestDistance = distance;
            }
        }
        return nearest;
    }
}