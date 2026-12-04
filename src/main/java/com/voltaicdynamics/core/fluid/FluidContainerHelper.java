package com.voltaicdynamics.core.fluid;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Moves one fluid container at a time between an input slot and an output slot. Only one item is taken from the
 * input slot, so a stack of stackable containers from another mod is never deleted when a single one is emptied.
 */
public final class FluidContainerHelper {
    private FluidContainerHelper() {
    }

    /**
     * Empties the container in {@code inSlot} into {@code tank} (or fills it from the tank when {@code allowFill}
     * is set) and puts the resulting container in {@code outSlot}.
     */
    public static void processContainerSlot(ItemStackHandler items, int inSlot, int outSlot, IFluidHandler tank,
                                            boolean allowFill) {
        ItemStack input = items.getStackInSlot(inSlot);
        if (input.isEmpty()) return;
        ItemStack single = input.getCount() == 1 ? input : input.copyWithCount(1);

        FluidActionResult result = FluidUtil.tryEmptyContainer(single, tank, Integer.MAX_VALUE, null, false);
        boolean emptied = result.isSuccess();
        if (!emptied) {
            if (!allowFill) return;
            result = FluidUtil.tryFillContainer(single, tank, Integer.MAX_VALUE, null, false);
            if (!result.isSuccess()) return;
        }

        ItemStack after = result.getResult();
        ItemStack output = items.getStackInSlot(outSlot);
        int outLimit = Math.min(output.getMaxStackSize(), items.getSlotLimit(outSlot));
        if (!after.isEmpty() && !output.isEmpty()
                && (!ItemStack.isSameItemSameComponents(output, after)
                || output.getCount() + after.getCount() > outLimit)) {
            return;
        }

        // Run it for real now that the output slot can take the result.
        FluidActionResult real = emptied
                ? FluidUtil.tryEmptyContainer(single, tank, Integer.MAX_VALUE, null, true)
                : FluidUtil.tryFillContainer(single, tank, Integer.MAX_VALUE, null, true);
        if (!real.isSuccess()) return;

        items.extractItem(inSlot, 1, false);
        ItemStack produced = real.getResult();
        if (produced.isEmpty()) return;
        if (output.isEmpty()) {
            items.setStackInSlot(outSlot, produced.copy());
        } else {
            output.grow(produced.getCount());
            items.setStackInSlot(outSlot, output);
        }
    }
}
