package com.voltaicdynamics.core.energy;

import com.voltaicdynamics.core.ModDataComponents;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.energy.IEnergyStorage;

/** IEnergyStorage backed by an ItemStack's NBT "Energy" int (replaces 1.21.1 ComponentEnergyStorage). */
public class ItemEnergyStorage implements IEnergyStorage {
    private final ItemStack stack;
    private final int capacity;
    private final int maxReceive;
    private final int maxExtract;

    public ItemEnergyStorage(ItemStack stack, int capacity, int maxTransfer) {
        this(stack, capacity, maxTransfer, maxTransfer);
    }

    public ItemEnergyStorage(ItemStack stack, int capacity, int maxReceive, int maxExtract) {
        this.stack = stack;
        this.capacity = capacity;
        this.maxReceive = maxReceive;
        this.maxExtract = maxExtract;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        if (!canReceive() || maxReceive <= 0) return 0;
        int energy = getEnergyStored();
        int received = Math.min(capacity - energy, Math.min(this.maxReceive, maxReceive));
        if (!simulate && received > 0) {
            ModDataComponents.setEnergy(stack, energy + received);
        }
        return received;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        if (!canExtract() || maxExtract <= 0) return 0;
        int energy = getEnergyStored();
        int extracted = Math.min(energy, Math.min(this.maxExtract, maxExtract));
        if (!simulate && extracted > 0) {
            ModDataComponents.setEnergy(stack, energy - extracted);
        }
        return extracted;
    }

    @Override
    public int getEnergyStored() {
        return Math.min(ModDataComponents.getEnergy(stack), capacity);
    }

    @Override
    public int getMaxEnergyStored() {
        return capacity;
    }

    @Override
    public boolean canExtract() {
        return maxExtract > 0;
    }

    @Override
    public boolean canReceive() {
        return maxReceive > 0;
    }
}
