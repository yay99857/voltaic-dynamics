package com.voltaicdynamics.logistics;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

/** Item cables and fluid cables share all network code; only the capability differs. */
public enum LogisticsKind {
    ITEM(ForgeCapabilities.ITEM_HANDLER),
    FLUID(ForgeCapabilities.FLUID_HANDLER);

    private final Capability<?> capability;

    LogisticsKind(Capability<?> capability) {
        this.capability = capability;
    }

    public Capability<?> capability() {
        return capability;
    }

    public boolean hasTarget(Level level, BlockPos target, Direction faceTowardsCable) {
        BlockEntity be = level.getBlockEntity(target);
        return be != null && be.getCapability(capability, faceTowardsCable).isPresent();
    }
}
