package com.crimsoncrips.alexsmobsinteraction.datagen.loottables.modifiers;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.datagen.loottables.AMILootTables;
import com.crimsoncrips.alexsmobsinteraction.server.AMIServerConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

public class AddEnchantmentModifier extends LootModifier {
	public static final Codec<AddEnchantmentModifier> CODEC = RecordCodecBuilder.create((instance) -> codecStart(instance).and(ResourceLocation.CODEC.fieldOf("table").forGetter(AddEnchantmentModifier::table)).apply(instance, AddEnchantmentModifier::new));
	private final ResourceLocation table;

	public AddEnchantmentModifier(LootItemCondition[] conditionsIn, ResourceLocation table) {
		super(conditionsIn);
		this.table = table;
	}

	public ResourceLocation table() {
		return this.table;
	}

	@Override
	protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
		if (featureEnabled() && context.getRandom().nextDouble() < 0.15) {
			LootTable lootTable = context.getResolver().getLootTable(this.table);
			lootTable.getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), generatedLoot::add));
		}
		return generatedLoot;
	}

	private boolean featureEnabled() {
		AMIServerConfig config = AlexsMobsInteraction.COMMON_CONFIG;
		if (this.table.equals(AMILootTables.ROLLING_ADDITION))
			return config.ROLLING_THUNDER_ENABLED.get();
		if (this.table.equals(AMILootTables.STRETCHY_ADDITION))
			return config.TENDON_GRAB_ENABLED.get();
		if (this.table.equals(AMILootTables.LIGHTWEIGHT_ADDITION))
			return config.COSMAW_WEAKENED_ENABLED.get() || config.GUSTING_ENABLED.get();
		if (this.table.equals(AMILootTables.STABILIZER_ADDITION))
			return config.FARSEER_ALTERING_ENABLED.get();
		return true;
	}

	@Override
	public Codec<? extends IGlobalLootModifier> codec() {
		return CODEC;
	}
}
