package com.crimsoncrips.alexsmobsinteraction.mixins.mobs.mantis_shrimp;

import com.github.alexthe666.alexsmobs.entity.ai.MantisShrimpAIBreakBlocks;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MantisShrimpAIBreakBlocks.class)
public interface AMIMantisBreakBlocksAccessor {

    @Accessor(value = "searchCooldown", remap = false)
    int alexsMobsInteraction$getSearchCooldown();

    @Accessor(value = "destinationBlock", remap = false)
    BlockPos alexsMobsInteraction$getDestinationBlock();
}
