package com.crimsoncrips.alexsmobsinteraction.mixins.misc.tendon;

import com.crimsoncrips.alexsmobsinteraction.server.AMITendonGrab;
import com.github.alexthe666.alexsmobs.entity.EntityTendonSegment;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = EntityTendonSegment.class, remap = false)
public abstract class AMITendonSegmentMixin extends Entity {

    @Shadow private List<Entity> previouslyTouched;
    @Shadow private boolean hasChained;

    @Shadow public abstract Entity getCreatorEntity();
    @Shadow public abstract Entity getToEntity();
    @Shadow
    private void createChain(Entity closestValid) {
    }

    protected AMITendonSegmentMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"), remap = true)
    private boolean alexsMobsInteraction$tick(Entity target, DamageSource source, float amount, Operation<Boolean> original) {
        return !AMITendonGrab.isGrabbable(target) && original.call(target, source, amount);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/alexsmobs/entity/EntityTendonSegment;setRetracting(Z)V", ordinal = 2, remap = false), remap = true)
    private void alexsMobsInteraction$tick1(EntityTendonSegment instance, boolean retract, Operation<Void> original) {
        List<Entity> excluded = new ArrayList<>(this.previouslyTouched);
        Entity current = this.getToEntity();
        if (current != null)
            excluded.add(current);
        Entity item = AMITendonGrab.findItemTarget(this, this.getCreatorEntity(), AMITendonGrab.CHAIN_RANGE, excluded);
        if (item == null) {
            original.call(instance, retract);
            return;
        }
        this.createChain(item);
        this.hasChained = true;
    }
}
