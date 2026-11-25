package com.crimsoncrips.alexsmobsinteraction.mixins.misc.mimicream;

import com.crimsoncrips.alexsmobsinteraction.server.item.AMIDataComponents;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public abstract class AMIItemStackMimicMixin {

    @ModifyReturnValue(method = "getMaxDamage", at = @At("RETURN"))
    private int alexsMobsInteraction$getMaxDamage(int original) {
        if (original > 0 && AMIDataComponents.isMimicked((ItemStack) (Object) this))
            return Math.max(1, original / 2);
        return original;
    }
}
