package com.crimsoncrips.alexsmobsinteraction.datagen.recipe;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.server.item.AMIItemRegistry;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.google.gson.JsonObject;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class AMIRecipeGenerator extends AMIRecipeHelper {

	public AMIRecipeGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output);
	}

	@Override
	protected void buildRecipes(Consumer<FinishedRecipe> consumer) {
		ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AMIItemRegistry.ASMON_CROWN.get(), 1)
				.pattern("w w")
				.pattern("fwf")
				.pattern("fff")
				.define('w', Ingredient.of(AMItemRegistry.COCKROACH_WING.get()))
				.define('f', Ingredient.of(AMItemRegistry.COCKROACH_WING_FRAGMENT.get()))
				.unlockedBy("has_item", has(AMItemRegistry.COCKROACH_WING.get()))
				.save(consumer);
		pupaVariant(consumer, Items.SWEET_BERRIES, 1, "red");
		pupaVariant(consumer, Items.COAL, 2, "black");
	}

	private static void pupaVariant(Consumer<FinishedRecipe> consumer, ItemLike catalyst, int variant, String name) {
		CompoundTag tag = new CompoundTag();
		tag.putInt(AMIUtils.PUPA_VARIANT, variant);
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AMItemRegistry.LEAFCUTTER_ANT_PUPA.get())
				.requires(AMItemRegistry.LEAFCUTTER_ANT_PUPA.get())
				.requires(catalyst)
				.unlockedBy("has_item", has(AMItemRegistry.LEAFCUTTER_ANT_PUPA.get()))
				.save(recipe -> consumer.accept(withResultTag(recipe, tag)), AlexsMobsInteraction.prefix("leafcutter_ant_pupa_" + name));
	}

	private static FinishedRecipe withResultTag(FinishedRecipe recipe, CompoundTag tag) {
		return new FinishedRecipe() {
			@Override
			public void serializeRecipeData(JsonObject json) {
				recipe.serializeRecipeData(json);
				json.getAsJsonObject("result").addProperty("nbt", tag.toString());
			}

			@Override
			public ResourceLocation getId() {
				return recipe.getId();
			}

			@Override
			public RecipeSerializer<?> getType() {
				return recipe.getType();
			}

			@Nullable
			@Override
			public JsonObject serializeAdvancement() {
				return recipe.serializeAdvancement();
			}

			@Nullable
			@Override
			public ResourceLocation getAdvancementId() {
				return recipe.getAdvancementId();
			}
		};
	}
}
