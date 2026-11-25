package com.crimsoncrips.alexsmobsinteraction.datagen;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.github.alexthe666.alexsmobs.entity.AMEntityRegistry;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public class AMIBiomeModifiers {

    public static final ResourceKey<BiomeModifier> WITHERED_SKELEWAG_SPAWNS = ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, AlexsMobsInteraction.prefix("withered_skelewag_spawns"));

    public static void bootstrap(BootstapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        context.register(WITHERED_SKELEWAG_SPAWNS, new ForgeBiomeModifiers.AddSpawnsBiomeModifier(biomes.getOrThrow(BiomeTags.IS_NETHER), List.of(new MobSpawnSettings.SpawnerData(AMEntityRegistry.SKELEWAG.get(), 10, 1, 2))));
    }
}
