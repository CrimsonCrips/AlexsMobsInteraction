package com.crimsoncrips.alexsmobsinteraction.mixins.misc.transmutation;

import com.github.alexthe666.alexsmobs.inventory.MenuTransmutationTable;
import com.github.alexthe666.alexsmobs.tileentity.TileEntityTransmutationTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MenuTransmutationTable.class)
public interface AMITransmutationMenuAccessor {

    @Accessor(value = "table", remap = false)
    TileEntityTransmutationTable alexsMobsInteraction$getTable();
}
