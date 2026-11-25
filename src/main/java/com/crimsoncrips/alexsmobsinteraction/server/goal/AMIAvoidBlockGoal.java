package com.crimsoncrips.alexsmobsinteraction.server.goal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.Optional;
import java.util.function.Predicate;

public class AMIAvoidBlockGoal extends Goal {
    private static final int SEARCH_CHANCE = 10;
    protected final PathfinderMob mob;
    private final double walkSpeedModifier;
    private final double sprintSpeedModifier;
    protected final float maxDist;
    @Nullable
    protected Path path;
    protected final PathNavigation pathNav;
    protected final Predicate<BlockPos> posFilter;

    @Nullable
    protected BlockPos toAvoid;

    public AMIAvoidBlockGoal(PathfinderMob pMob, float pMaxDistance, double pWalkSpeedModifier, double pSprintSpeedModifier, Predicate<BlockPos> posFilter) {
        this.mob = pMob;
        this.maxDist = pMaxDistance;
        this.walkSpeedModifier = pWalkSpeedModifier;
        this.sprintSpeedModifier = pSprintSpeedModifier;
        this.posFilter = posFilter;
        this.pathNav = pMob.getNavigation();
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    public boolean canUse() {
        if (this.mob.getRandom().nextInt(SEARCH_CHANCE) != 0)
            return false;
        Optional<BlockPos> blockPos = BlockPos.findClosestMatch(this.mob.blockPosition(), 8, 4, posFilter);
        if (blockPos.isPresent()) {
            Vec3 posAway = DefaultRandomPos.getPosAway(mob, 16, 7, blockPos.get().getCenter());
            if (posAway != null && this.mob.distanceToSqr(posAway.x, posAway.y, posAway.z) > this.mob.distanceToSqr(blockPos.get().getCenter())) {
                this.path = this.pathNav.createPath(posAway.x, posAway.y, posAway.z, 0);
                if (this.path != null) {
                    this.toAvoid = blockPos.get();
                    return true;
                }
            }
        }
        return false;
    }

    public boolean canContinueToUse() {
        return !this.pathNav.isDone();
    }

    public void start() {
        this.pathNav.moveTo(this.path, this.walkSpeedModifier);
    }

    public void stop() {
        this.toAvoid = null;
    }

    public void tick() {
        if (this.toAvoid == null) {
            return;
        }
        if (this.mob.distanceToSqr(this.toAvoid.getCenter()) < 49.0D) {
            this.mob.getNavigation().setSpeedModifier(this.sprintSpeedModifier);
        } else {
            this.mob.getNavigation().setSpeedModifier(this.walkSpeedModifier);
        }
    }
}