package com.voltaicdynamics.core.item;

import com.voltaicdynamics.core.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Shared energy bar and tooltip for items that store FE in NBT. */
public final class EnergyBarHelper {
    public static final int BAR_COLOR = Mth.color(0.0F, 0.85F, 0.95F); // electric cyan

    private EnergyBarHelper() {
    }

    public static int getEnergy(ItemStack stack) {
        return ModDataComponents.getEnergy(stack);
    }

    public static int barWidth(ItemStack stack, int capacity) {
        if (capacity <= 0) return 0;
        return Math.round(13.0F * Math.min(getEnergy(stack), capacity) / (float) capacity);
    }

    public static void addTooltip(ItemStack stack, int capacity, List<Component> tooltip, ChatFormatting color) {
        tooltip.add(Component.translatable("tooltip.voltaicdynamics.energy",
                String.format("%,d", getEnergy(stack)), String.format("%,d", capacity)).withStyle(color));
    }
}
