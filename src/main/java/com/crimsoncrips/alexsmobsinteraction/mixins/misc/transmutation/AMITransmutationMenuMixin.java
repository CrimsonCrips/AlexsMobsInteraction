package com.crimsoncrips.alexsmobsinteraction.mixins.misc.transmutation;

import com.crimsoncrips.alexsmobsinteraction.server.AMISingularity;
import com.github.alexthe666.alexsmobs.inventory.MenuTransmutationTable;
import com.github.alexthe666.alexsmobs.tileentity.TileEntityTransmutationTable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MenuTransmutationTable.class)
public abstract class AMITransmutationMenuMixin {

    @Shadow(remap = false)
    @Final
    private Slot transmuteSlot;

    @Shadow(remap = false)
    private TileEntityTransmutationTable table;

    @Inject(method = "transmute", at = @At("HEAD"), cancellable = true, remap = false)
    private void alexsMobsInteraction$transmute(Player player, int buttonId, CallbackInfo ci) {
        if (!AMISingularity.enabled() || !AMISingularity.isAscender(transmuteSlot.getItem()))
            return;
        transmuteSlot.set(ItemStack.EMPTY);
        ci.cancel();
        if (player.level() instanceof ServerLevel serverLevel && table != null) {
            AMISingularity.consume(serverLevel, table.getBlockPos());
        }
    }
}
