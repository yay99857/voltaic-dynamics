package com.voltaicdynamics.core.sideconfig;

import com.voltaicdynamics.core.energy.EnergyBuffer;
import com.voltaicdynamics.core.energy.RecentInputFaces;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/** Shared server-side plumbing for side-configurable machines: applying changes and auto-eject. */
public final class SideConfigHelper {
    private SideConfigHelper() {
    }

    public static void applyChange(BlockEntity be, SidedHandlers handlers) {
        handlers.invalidate();
        be.setChanged();
        Level level = be.getLevel();
        if (level == null || level.isClientSide) return;
        BlockPos pos = be.getBlockPos();
        BlockState state = be.getBlockState();
        state.updateNeighbourShapes(level, pos, Block.UPDATE_ALL);
        level.updateNeighborsAt(pos, state.getBlock());
    }

    /** Neighbour capability lookups used for auto-eject. */
    public static final class Neighbors {
        private final BlockEntity owner;

        public Neighbors(BlockEntity owner) {
            this.owner = owner;
        }

        @Nullable
        public BlockEntity blockEntity(Direction dir) {
            Level level = owner.getLevel();
            return level == null ? null : level.getBlockEntity(owner.getBlockPos().relative(dir));
        }

        @Nullable
        public IItemHandler items(Direction dir) {
            BlockEntity be = blockEntity(dir);
            return be == null ? null : be.getCapability(ForgeCapabilities.ITEM_HANDLER, dir.getOpposite()).orElse(null);
        }

        @Nullable
        public IFluidHandler fluids(Direction dir) {
            BlockEntity be = blockEntity(dir);
            return be == null ? null : be.getCapability(ForgeCapabilities.FLUID_HANDLER, dir.getOpposite()).orElse(null);
        }

        @Nullable
        public IEnergyStorage energy(Direction dir) {
            BlockEntity be = blockEntity(dir);
            return be == null ? null : be.getCapability(ForgeCapabilities.ENERGY, dir.getOpposite()).orElse(null);
        }
    }

    public static int ejectItems(SideConfigurable machine, Neighbors neighbors, IItemHandler source, int[] slots, int maxItems) {
        int moved = 0;
        for (Direction dir : Direction.values()) {
            if (moved >= maxItems) break;
            if (!machine.getSideConfig().mode(TransferType.ITEM, dir, machine.getFacing()).canOutput()) continue;
            IItemHandler target = neighbors.items(dir);
            if (target == null) continue;
            for (int slot : slots) {
                if (moved >= maxItems) break;
                ItemStack stack = source.extractItem(slot, maxItems - moved, true);
                if (stack.isEmpty()) continue;
                ItemStack rest = ItemHandlerHelper.insertItemStacked(target, stack, true);
                int accepted = stack.getCount() - rest.getCount();
                if (accepted <= 0) continue;
                ItemStack taken = source.extractItem(slot, accepted, false);
                ItemStack leftover = ItemHandlerHelper.insertItemStacked(target, taken, false);
                if (!leftover.isEmpty()) source.insertItem(slot, leftover, false);
                moved += taken.getCount() - leftover.getCount();
            }
        }
        return moved;
    }

    public static int ejectFluid(SideConfigurable machine, Neighbors neighbors, IFluidHandler source, int maxAmount) {
        int moved = 0;
        for (Direction dir : Direction.values()) {
            if (moved >= maxAmount) break;
            if (!machine.getSideConfig().mode(TransferType.FLUID, dir, machine.getFacing()).canOutput()) continue;
            IFluidHandler target = neighbors.fluids(dir);
            if (target == null) continue;
            FluidStack available = source.drain(maxAmount - moved, IFluidHandler.FluidAction.SIMULATE);
            if (available.isEmpty()) break;
            int accepted = target.fill(available, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0) continue;
            FluidStack drained = source.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
            moved += target.fill(drained, IFluidHandler.FluidAction.EXECUTE);
        }
        return moved;
    }

    public static int ejectEnergy(SideConfigurable machine, Neighbors neighbors, IEnergyStorage source, int maxTotal,
                                  boolean skipBuffers) {
        return ejectEnergy(machine, neighbors, source, maxTotal, skipBuffers, null);
    }

    public static int ejectEnergy(SideConfigurable machine, Neighbors neighbors, IEnergyStorage source, int maxTotal,
                                  boolean skipBuffers, @Nullable RecentInputFaces inputFaces) {
        int budget = source.extractEnergy(maxTotal, true);
        if (budget <= 0) return 0;
        int moved = 0;
        for (Direction dir : Direction.values()) {
            if (!machine.getSideConfig().mode(TransferType.ENERGY, dir, machine.getFacing()).canOutput()) continue;
            IEnergyStorage target = neighbors.energy(dir);
            if (target == null || target == source || !target.canReceive()) continue;
            if (inputFaces != null && inputFaces.receivedRecently(dir)) continue;
            if (skipBuffers && neighbors.blockEntity(dir) instanceof EnergyBuffer) continue;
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
