package com.voltaicdynamics.core;

import com.voltaicdynamics.machines.MachineTier;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;

/**
 * 1.20.1 NBT helpers replacing 1.21.1 DataComponents for Energy, Fluid, and MachineTier on ItemStacks.
 */
public final class ModDataComponents {
    public static final String ENERGY_KEY = "Energy";
    public static final String FLUID_KEY = FluidHandlerItemStack.FLUID_NBT_KEY; // "Fluid"
    public static final String TIER_KEY = "Tier";

    private ModDataComponents() {
    }

    public static int getEnergy(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : Math.max(0, tag.getInt(ENERGY_KEY));
    }

    public static void setEnergy(ItemStack stack, int energy) {
        int clamped = Math.max(0, energy);
        if (clamped == 0) {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove(ENERGY_KEY);
                if (tag.isEmpty()) stack.setTag(null);
            }
        } else {
            stack.getOrCreateTag().putInt(ENERGY_KEY, clamped);
        }
    }

    public static FluidStack getFluid(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(FLUID_KEY)) return FluidStack.EMPTY;
        return FluidStack.loadFluidStackFromNBT(tag.getCompound(FLUID_KEY));
    }

    public static void setFluid(ItemStack stack, FluidStack fluid) {
        if (fluid.isEmpty()) {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove(FLUID_KEY);
                if (tag.isEmpty()) stack.setTag(null);
            }
        } else {
            stack.getOrCreateTag().put(FLUID_KEY, fluid.writeToNBT(new CompoundTag()));
        }
    }

    public static MachineTier getMachineTier(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TIER_KEY)) return MachineTier.BASIC;
        return MachineTier.byName(tag.getString(TIER_KEY));
    }

    public static void setMachineTier(ItemStack stack, MachineTier tier) {
        if (tier == null || tier == MachineTier.BASIC) {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove(TIER_KEY);
                if (tag.isEmpty()) stack.setTag(null);
            }
        } else {
            stack.getOrCreateTag().putString(TIER_KEY, tier.getSerializedName());
        }
    }
}
