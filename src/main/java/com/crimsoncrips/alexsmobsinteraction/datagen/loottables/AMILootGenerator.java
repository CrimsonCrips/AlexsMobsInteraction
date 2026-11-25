package com.crimsoncrips.alexsmobsinteraction.datagen.loottables;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import java.util.concurrent.CompletableFuture;

public class AMILootGenerator extends LootTableProvider {
    //Props to Drull and TF for assistance//
    public AMILootGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, AMILootTables.allBuiltin(), List.of(
                new SubProviderEntry(AMILoot::new, LootContextParamSets.EMPTY)
        ));
    }

    @Override
    protected void validate(Map<ResourceLocation, LootTable> map, ValidationContext validationcontext) {
    }
}
