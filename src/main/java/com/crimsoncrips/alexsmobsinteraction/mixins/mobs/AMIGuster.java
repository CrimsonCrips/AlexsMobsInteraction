package com.crimsoncrips.alexsmobsinteraction.mixins.mobs;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.server.effect.AMIEffects;
import com.crimsoncrips.alexsmobsinteraction.server.enchantment.AMIEnchantmentRegistry;
import com.github.alexthe666.alexsmobs.client.particle.AMParticleRegistry;
import com.github.alexthe666.alexsmobs.entity.*;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;


@Mixin(EntityGuster.class)
public class AMIGuster extends Mob {

    @Unique
    private static final float BASE_LIFT = 0.1F;
    @Unique
    private static final float LIFT_REDUCTION_PER_ARMOR = 0.025F;
    @Unique
    private static final float MIN_LIFT_FRACTION = 0.25F;

    protected AMIGuster(EntityType<? extends Mob> p_21368_, Level p_21369_) {
        super(p_21368_, p_21369_);
    }

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(DDD)V"))
    private void alexsMobsInteraction$aiStep(Entity instance, double pX, double pY, double pZ, Operation<Void> original, @Local Entity lifted,@Local(ordinal = 1) float resist,@Local(ordinal = 2) double d0,@Local(ordinal = 3) double d1) {
        if (lifted instanceof LivingEntity living && AlexsMobsInteraction.COMMON_CONFIG.GUSTING_ENABLED.get() && living.hasEffect(AMIEffects.GUSTING.get())) {
            AMIUtils.awardAdvancement(living,"sand_weaver","weave");
        } else if (lifted instanceof Player player && AlexsMobsInteraction.COMMON_CONFIG.GUSTING_ENABLED.get()) {
            boolean lightweight = AMIEnchantmentRegistry.getLevel(player.level(), player.getItemBySlot(EquipmentSlot.CHEST), AMIEnchantmentRegistry.LIGHTWEIGHT) > 0;
            lifted(lightweight ? 0 : player.getArmorValue(), player, d0, d1, resist);
        } else {
            original.call(instance,pX,pY,pZ);
        }
    }

    public void lifted(int armor,Player lifted, double d0,double d1,float resist){
        float multiplier = BASE_LIFT * Math.max(MIN_LIFT_FRACTION, 1.0F - armor * LIFT_REDUCTION_PER_ARMOR);
        lifted.setDeltaMovement(d0, multiplier * resist, d1);
        if (armor >= 20){
            AMIUtils.awardAdvancement(lifted,"weight_lifting","lift");
        }
    }

}
