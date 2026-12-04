package com.voltaicdynamics.core.blockentity;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public final class DeferredSaves {
    private static final Set<BlockEntity> PENDING = Collections.newSetFromMap(new IdentityHashMap<>());

    private DeferredSaves() {
    }

    static void schedule(BlockEntity be) {
        PENDING.add(be);
    }

    public static void flush() {
        if (PENDING.isEmpty()) return;
        List<BlockEntity> batch = new ArrayList<>(PENDING);
        PENDING.clear();
        for (BlockEntity be : batch) {
            if (!be.isRemoved() && be.getLevel() != null) {
                be.setChanged();
            }
        }
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> flush());
        MinecraftForge.EVENT_BUS.addListener((ServerStoppingEvent event) -> flush());
    }
}
