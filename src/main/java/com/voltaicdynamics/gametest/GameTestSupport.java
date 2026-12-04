package com.voltaicdynamics.gametest;

import com.voltaicdynamics.core.energy.VoltaicEnergyStorage;
import com.voltaicdynamics.machines.ProcessingMachineBlockEntity;
import com.voltaicdynamics.power.AccumulatorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Objects;

/** Helpers shared by the game test classes. */
final class GameTestSupport {
    private GameTestSupport() {
    }

    static final String EMPTY = "empty";

    @SuppressWarnings("unchecked")
    static <T extends BlockEntity> T be(GameTestHelper helper, BlockPos pos) {
        return (T) helper.getBlockEntity(pos);
    }

    static <T> void assertEq(GameTestHelper helper, T actual, T expected, String message) {
        helper.assertTrue(Objects.equals(actual, expected),
                message + ": expected " + expected + ", got " + actual);
    }

    static TransientCraftingContainer crafting(ItemStack... stacks) {
        TransientCraftingContainer container = new TransientCraftingContainer(new AbstractContainerMenu(null, -1) {
            @Override
            public ItemStack quickMoveStack(Player player, int index) {
                return ItemStack.EMPTY;
            }

            @Override
            public boolean stillValid(Player player) {
                return false;
            }
        }, 3, 1);
        for (int i = 0; i < stacks.length; i++) container.setItem(i, stacks[i]);
        return container;
    }

    static VoltaicEnergyStorage storageOf(AccumulatorBlockEntity cell) {
        return (VoltaicEnergyStorage) cell.getEnergyStorage(null);
    }

    static void power(ProcessingMachineBlockEntity machine, int amount) {
        ((VoltaicEnergyStorage) machine.getEnergyStorage(null)).setEnergy(amount);
    }
}
