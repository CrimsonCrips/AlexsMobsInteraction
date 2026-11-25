package com.crimsoncrips.alexsmobsinteraction.mixins.misc.fishing;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.server.item.AMIDataComponents;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;


@Mixin(FishingRodItem.class)
public abstract class AMIFishingRodMixin  {

    @Unique
    private static final int MAGGOT_LUCK = 30;



    @WrapOperation(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean alexsMobsInteraction$addFreshEntity(Level instance, Entity entity, Operation<Boolean> original, @Local(argsOnly = true) Player player, @Local(argsOnly = true) InteractionHand hand) {
        ItemStack rod = player.getItemInHand(hand);
        if (AMIDataComponents.hasMaggotBait(rod) && AlexsMobsInteraction.COMMON_CONFIG.MAGGOT_FISHING_ENABLED.get()){
            int baits = AMIDataComponents.getMaggotBait(rod) - 1;
            if (baits > 0) {
                AMIDataComponents.setMaggotBait(rod, baits);
            } else {
                AMIDataComponents.removeMaggotBait(rod);
            }
            AMIUtils.awardAdvancement(player,"maggot_fishing","fish");
            int lure = EnchantmentHelper.getFishingSpeedBonus(rod);
            int luck = EnchantmentHelper.getFishingLuckBonus(rod) + MAGGOT_LUCK;
            return instance.addFreshEntity(new FishingHook(player, instance, luck, lure));
        } else {
            return original.call(instance,entity);
        }
    }


}
