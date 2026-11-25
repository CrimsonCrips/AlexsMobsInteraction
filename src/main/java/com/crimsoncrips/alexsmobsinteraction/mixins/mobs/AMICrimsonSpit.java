package com.crimsoncrips.alexsmobsinteraction.mixins.mobs;

import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.server.effect.AMIEffects;
import com.github.alexthe666.alexsmobs.entity.EntityCrimsonMosquito;
import com.github.alexthe666.alexsmobs.entity.EntityFly;
import com.github.alexthe666.alexsmobs.entity.EntityMosquitoSpit;
import com.github.alexthe666.alexsmobs.entity.EntityWarpedMosco;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(EntityMosquitoSpit.class)
public abstract class AMICrimsonSpit extends Entity {

    @Unique
    private static final float REDUCED_DAMAGE = 2.0F;



    public AMICrimsonSpit(EntityType<?> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }


    @Inject(method = "onEntityHit", at = @At("HEAD"),remap = false)
    protected void alexsMobsInteraction$onEntityHit(EntityHitResult hitResult, CallbackInfo ci) {
        if (AlexsMobsInteraction.COMMON_CONFIG.HEMOGENICISM_ENABLED.get() && hitResult.getEntity() instanceof LivingEntity livingHitEntity && !(livingHitEntity instanceof EntityCrimsonMosquito || livingHitEntity instanceof EntityWarpedMosco)) {
            livingHitEntity.addEffect(new MobEffectInstance(AMIEffects.BLOODED.get(), AMIUtils.seconds(12), 0));
        }
    }

    @ModifyArg(method = "onEntityHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z", remap = true), index = 1, remap = false)
    private float alexsMobsInteraction$onEntityHit1(float damage) {
        Entity owner = ((EntityMosquitoSpit) (Object) this).getOwner();
        if (AlexsMobsInteraction.COMMON_CONFIG.HEMOGENICISM_ENABLED.get() && !(owner instanceof EntityCrimsonMosquito || owner instanceof EntityWarpedMosco))
            return REDUCED_DAMAGE;
        return damage;
    }
}
