package com.crimsoncrips.alexsmobsinteraction.mixins.mobs.leafcutter;

import com.crimsoncrips.alexsmobsinteraction.server.AMIAttachments;
import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.github.alexthe666.alexsmobs.entity.EntityLeafcutterAnt;
import net.minecraft.world.DifficultyInstance;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(EntityLeafcutterAnt.class)
public abstract class AMILeafcutterAntMixin extends Animal {

    protected AMILeafcutterAntMixin(EntityType<? extends Animal> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }







    @Inject(method = "finalizeSpawn", at = @At("HEAD"))
    private void alexsMobsInteraction$finalizeSpawn(ServerLevelAccessor worldIn, DifficultyInstance difficultyIn, MobSpawnType reason, SpawnGroupData spawnDataIn, CompoundTag dataTag, CallbackInfoReturnable<SpawnGroupData> cir) {
        if (AlexsMobsInteraction.COMMON_CONFIG.ANT_WAR_ENABLED.get()) {
            AMIAttachments.setData(this, AMIAttachments.VARIANT, random.nextBoolean() ? 1 : 2);
        } else AMIAttachments.setData(this, AMIAttachments.VARIANT, 1);
    }

    @WrapOperation(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean alexsMobsInteraction$mobInteract(Level level, Entity entity, Operation<Boolean> original) {
        if (entity instanceof EntityLeafcutterAnt baby) {
            AMIAttachments.setData(baby, AMIAttachments.VARIANT, AMIAttachments.getData(this, AMIAttachments.VARIANT));
        }
        return original.call(level, entity);
    }


}
