package com.crimsoncrips.alexsmobsinteraction.server.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

public class AMIDataComponents {

    public static final String MIMICKED = "alexsmobsinteraction:mimicked";
    public static final String MAGGOT_BAITED = "alexsmobsinteraction:maggot_baited";

    public static boolean isMimicked(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(MIMICKED);
    }

    public static void setMimicked(ItemStack stack) {
        stack.getOrCreateTag().putBoolean(MIMICKED, true);
    }

    public static boolean hasMaggotBait(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(MAGGOT_BAITED, Tag.TAG_INT);
    }

    public static int getMaggotBait(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : tag.getInt(MAGGOT_BAITED);
    }

    public static void setMaggotBait(ItemStack stack, int baits) {
        stack.getOrCreateTag().putInt(MAGGOT_BAITED, baits);
    }

    public static void removeMaggotBait(ItemStack stack) {
        stack.removeTagKey(MAGGOT_BAITED);
    }
}
