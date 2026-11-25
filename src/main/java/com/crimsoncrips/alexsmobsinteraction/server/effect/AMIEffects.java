package com.crimsoncrips.alexsmobsinteraction.server.effect;

import com.crimsoncrips.alexsmobsinteraction.misc.AMIUtils;
import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AMIEffects {

    public static final DeferredRegister<MobEffect> EFFECT_REGISTER = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, AlexsMobsInteraction.MODID);
    public static final DeferredRegister<Potion> POTION_REGISTER = DeferredRegister.create(ForgeRegistries.POTIONS, AlexsMobsInteraction.MODID);

    public static final RegistryObject<MobEffect> FARSEER_ICON = EFFECT_REGISTER.register("farseer_icon", AMIFarseerIcon::new);
    public static final RegistryObject<MobEffect> SKREECHING = EFFECT_REGISTER.register("skreeching", AMISkreeching::new);
    public static final RegistryObject<MobEffect> BLOODED = EFFECT_REGISTER.register("blooded", AMIBlooded::new);
    public static final RegistryObject<MobEffect> GUSTING = EFFECT_REGISTER.register("gusting", AMIGusting::new);

    public static final RegistryObject<Potion> SKREECHING_POTION = POTION_REGISTER.register("skreeching", () -> new Potion(new MobEffectInstance(SKREECHING.get(), AMIUtils.seconds(3600))));
    public static final RegistryObject<Potion> GUSTING_POTION = POTION_REGISTER.register("gusting", () -> new Potion(new MobEffectInstance(GUSTING.get(), AMIUtils.seconds(40))));
    public static final RegistryObject<Potion> LONGER_GUSTING_POTION = POTION_REGISTER.register("long_gusting", () -> new Potion("gusting", new MobEffectInstance(GUSTING.get(), AMIUtils.seconds(80))));
    public static final RegistryObject<Potion> HEALTH_BOOST_POTION = POTION_REGISTER.register("health_boost", () -> new Potion(new MobEffectInstance(MobEffects.HEALTH_BOOST, AMIUtils.seconds(80), 1)));

    public static void registerBrewingRecipes() {
        addMix(Potions.AWKWARD, AMItemRegistry.SKREECHER_SOUL.get(), SKREECHING_POTION.get());
        addMix(Potions.AWKWARD, AMItemRegistry.GUSTER_EYE.get(), GUSTING_POTION.get());
        addMix(GUSTING_POTION.get(), Items.REDSTONE, LONGER_GUSTING_POTION.get());
        addMix(Potions.AWKWARD, AMItemRegistry.GONGYLIDIA.get(), HEALTH_BOOST_POTION.get());
    }

    private static void addMix(Potion from, ItemLike ingredient, Potion to) {
        for (Item container : new Item[]{Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION}) {
            BrewingRecipeRegistry.addRecipe(new AMIBrewingRecipes(Ingredient.of(potion(container, from)), Ingredient.of(ingredient), potion(container, to)));
        }
    }

    private static ItemStack potion(Item container, Potion potion) {
        return PotionUtils.setPotion(new ItemStack(container), potion);
    }
}
