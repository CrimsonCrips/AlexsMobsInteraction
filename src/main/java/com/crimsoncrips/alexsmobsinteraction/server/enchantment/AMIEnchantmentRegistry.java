package com.crimsoncrips.alexsmobsinteraction.server.enchantment;

import com.crimsoncrips.alexsmobsinteraction.AlexsMobsInteraction;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.github.alexthe666.alexsmobs.item.ItemTendonWhip;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class AMIEnchantmentRegistry {

    public static final DeferredRegister<Enchantment> DEF_REG = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, AlexsMobsInteraction.MODID);

    public static final EnchantmentCategory TENDON_WHIP = EnchantmentCategory.create("alexsmobsinteraction_tendon_whip", item -> item instanceof ItemTendonWhip);
    public static final EnchantmentCategory ROCKY_CHESTPLATE = EnchantmentCategory.create("alexsmobsinteraction_rocky_chestplate", item -> item == AMItemRegistry.ROCKY_CHESTPLATE.get());

    public static final RegistryObject<Enchantment> LIGHTWEIGHT = DEF_REG.register("lightweight", () -> new AMIBasicEnchantment(Enchantment.Rarity.UNCOMMON, EnchantmentCategory.ARMOR_CHEST, EquipmentSlot.CHEST));
    public static final RegistryObject<Enchantment> ROLLING_THUNDER = DEF_REG.register("rolling_thunder", () -> new AMIBasicEnchantment(Enchantment.Rarity.VERY_RARE, ROCKY_CHESTPLATE, EquipmentSlot.CHEST));
    public static final RegistryObject<Enchantment> STABILIZER = DEF_REG.register("stabilizer", () -> new AMIBasicEnchantment(Enchantment.Rarity.RARE, EnchantmentCategory.ARMOR_HEAD, EquipmentSlot.HEAD));
    public static final RegistryObject<Enchantment> STRETCHY_ACCUMULATION = DEF_REG.register("stretchy_accumulation", () -> new AMIBasicEnchantment(Enchantment.Rarity.VERY_RARE, TENDON_WHIP, EquipmentSlot.MAINHAND));

    public static int getLevel(Level level, ItemStack stack, RegistryObject<Enchantment> enchantment) {
        if (stack.isEmpty()) return 0;
        return EnchantmentHelper.getItemEnchantmentLevel(enchantment.get(), stack);
    }

    public static boolean has(Level level, ItemStack stack, RegistryObject<Enchantment> enchantment) {
        return getLevel(level, stack, enchantment) > 0;
    }
}
