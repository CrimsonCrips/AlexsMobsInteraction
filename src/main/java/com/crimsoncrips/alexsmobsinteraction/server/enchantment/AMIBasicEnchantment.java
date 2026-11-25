package com.crimsoncrips.alexsmobsinteraction.server.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public class AMIBasicEnchantment extends Enchantment {

    public AMIBasicEnchantment(Rarity rarity, EnchantmentCategory category, EquipmentSlot... slots) {
        super(rarity, category, slots);
    }

    @Override
    public int getMinCost(int level) {
        return 13 + 3 * (level - 1);
    }

    @Override
    public int getMaxCost(int level) {
        return 24 + 10 * (level - 1);
    }

    @Override
    public boolean isAllowedOnBooks() {
        return true;
    }
}
