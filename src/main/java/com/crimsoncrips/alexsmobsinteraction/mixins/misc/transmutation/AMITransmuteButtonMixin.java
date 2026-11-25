package com.crimsoncrips.alexsmobsinteraction.mixins.misc.transmutation;

import com.crimsoncrips.alexsmobsinteraction.server.AMISingularity;
import com.github.alexthe666.alexsmobs.client.gui.ButtonTransmute;
import com.github.alexthe666.alexsmobs.inventory.MenuTransmutationTable;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ButtonTransmute.class)
public abstract class AMITransmuteButtonMixin {

    @ModifyReturnValue(method = "canBeTransmuted", at = @At("RETURN"), remap = false)
    private boolean alexsMobsInteraction$canBeTransmuted(boolean original) {
        if (original || !AMISingularity.enabled())
            return original;
        return Minecraft.getInstance().player != null && Minecraft.getInstance().player.containerMenu instanceof MenuTransmutationTable menu && AMISingularity.isAscender(menu.getSlot(0).getItem());
    }
}
