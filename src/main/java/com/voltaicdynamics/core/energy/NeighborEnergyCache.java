package com.voltaicdynamics.core.energy;

import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/** Neighbour FE capability lookups and push helper for block entities. */
public final class NeighborEnergyCache {
    private final BlockEntity owner;

    public NeighborEnergyCache(BlockEntity owner) {
        this.owner = owner;
    }

    @Nullable
    public IEnergyStorage get(Direction direction) {
        Level level = owner.getLevel();
        if (level == null || level.isClientSide) return null;
        BlockEntity neighbor = level.getBlockEntity(owner.getBlockPos().relative(direction));
        if (neighbor == null) return null;
        return neighbor.getCapability(ForgeCapabilities.ENERGY, direction.getOpposite()).orElse(null);
    }

    public int push(IEnergyStorage source, int maxTotal, boolean consumersOnly) {
        int budget = source.extractEnergy(maxTotal, true);
        if (budget <= 0) return 0;
        int moved = 0;
        for (Direction direction : Direction.values()) {
            IEnergyStorage target = get(direction);
            if (target == null || target == source || !target.canReceive()) continue;
            if (consumersOnly && target.canExtract()) continue;
            int accepted = target.receiveEnergy(budget - moved, false);
            if (accepted > 0) {
                source.extractEnergy(accepted, false);
                moved += accepted;
                if (moved >= budget) break;
            }
        }
        return moved;
    }
}
