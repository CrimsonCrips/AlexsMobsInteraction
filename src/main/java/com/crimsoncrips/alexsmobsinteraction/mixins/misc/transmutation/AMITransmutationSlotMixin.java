package com.crimsoncrips.alexsmobsinteraction.mixins.misc.transmutation;

import com.crimsoncrips.alexsmobsinteraction.server.AMISingularity;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.github.alexthe666.alexsmobs.inventory.MenuTransmutationTable$2")
public abstract class AMITransmutationSlotMixin {

    @ModifyReturnValue(method = "mayPlace", at = @At("RETURN"))
    private boolean alexsMobsInteraction$mayPlace(boolean original, ItemStack stack) {
        return original || AMISingularity.enabled() && AMISingularity.isAscender(stack);
    }
}
