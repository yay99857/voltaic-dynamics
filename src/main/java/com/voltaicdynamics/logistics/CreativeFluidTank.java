package com.voltaicdynamics.logistics;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;

public class CreativeFluidTank extends FluidTank {
    private final Runnable onChanged;

    public CreativeFluidTank(Runnable onChanged) {
        super(Integer.MAX_VALUE);
        this.onChanged = onChanged;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !isFluidValid(resource)) return 0;
        if (fluid.isEmpty()) {
            if (action.execute()) {
                fluid = new FluidStack(resource, capacity);
                onContentsChanged();
            }
            return resource.getAmount();
        }
        return fluid.isFluidEqual(resource) ? resource.getAmount() : 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !fluid.isFluidEqual(resource)) return FluidStack.EMPTY;
        return drain(resource.getAmount(), action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (fluid.isEmpty() || maxDrain <= 0) return FluidStack.EMPTY;
        return new FluidStack(fluid, maxDrain);
    }

    @Override
    public void setFluid(FluidStack stack) {
        super.setFluid(stack.isEmpty() ? FluidStack.EMPTY : new FluidStack(stack, capacity));
        onContentsChanged();
    }

    public void clear() {
        setFluid(FluidStack.EMPTY);
    }

    @Override
    protected void onContentsChanged() {
        onChanged.run();
    }
}
