package com.crimsoncrips.alexsmobsinteraction.mixins.misc.mimicream;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.server.item.AMIDataComponents;
import com.github.alexthe666.alexsmobs.misc.RecipeMimicreamRepair;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.CraftingContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RecipeMimicreamRepair.class)
public abstract class AMIMimicreamRepairMixin {

    @ModifyReturnValue(method = "matches(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/world/level/Level;)Z", at = @At("RETURN"), remap = false)
    private boolean alexsMobsInteraction$matches(boolean original, CraftingContainer input) {
        if (!original || !AlexsMobsInteraction.serverConfigsLoaded() || !AlexsMobsInteraction.COMMON_CONFIG.MIMICREAM_COPIES_ENABLED.get())
            return original;
        for (int i = 0; i < input.getContainerSize(); i++) {
            if (AMIDataComponents.isMimicked(input.getItem(i)))
                return false;
        }
        return true;
    }

    @ModifyReturnValue(method = "assemble(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"), remap = false)
    private ItemStack alexsMobsInteraction$assemble(ItemStack original) {
        if (!original.isEmpty() && AlexsMobsInteraction.serverConfigsLoaded() && AlexsMobsInteraction.COMMON_CONFIG.MIMICREAM_COPIES_ENABLED.get()) {
            AMIDataComponents.setMimicked(original);
            if (original.isDamageableItem()) {
                original.setDamageValue(0);
            }
        }
        return original;
    }
}
