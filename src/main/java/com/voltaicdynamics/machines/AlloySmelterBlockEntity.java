package com.voltaicdynamics.machines;

import com.voltaicdynamics.VoltaicConfig;
import com.voltaicdynamics.machines.recipe.AlloyingInput;
import com.voltaicdynamics.machines.recipe.AlloyingRecipe;
import com.voltaicdynamics.machines.recipe.ModRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class AlloySmelterBlockEntity extends ProcessingMachineBlockEntity {
    public static final int INPUTS = 3;
    public static final int SLOT_OUTPUT = INPUTS;

    @Nullable
    private AlloyingRecipe cachedRecipe;

    public AlloySmelterBlockEntity(BlockPos pos, BlockState blockState) {
        super(VoltaicMachines.ALLOY_SMELTER_BE.get(), pos, blockState, INPUTS, VoltaicConfig.get(VoltaicConfig.ALLOY_CAPACITY));
    }

    @Override
    public int energyPerTick() {
        return VoltaicConfig.get(VoltaicConfig.ALLOY_ENERGY_PER_TICK);
    }

    @Override
    protected int defaultTicks() {
        return AlloyingRecipe.DEFAULT_TIME;
    }

    public static int scaledTime(int recipeTime) {
        return Math.max(1, (int) Math.round(recipeTime * VoltaicConfig.get(VoltaicConfig.ALLOY_TIME_MULTIPLIER)));
    }

    @Override
    protected void clearRecipeCache() {
        cachedRecipe = null;
    }

    private AlloyingInput input() {
        List<ItemStack> stacks = new ArrayList<>(INPUTS);
        for (int slot = 0; slot < INPUTS; slot++) stacks.add(itemHandler.getStackInSlot(slot));
        return new AlloyingInput(stacks);
    }

    @Override
    protected boolean isValidInput(ItemStack stack) {
        if (level == null || stack.isEmpty()) return false;
        for (AlloyingRecipe recipe : level.getRecipeManager().getAllRecipesFor(ModRecipes.ALLOYING.get())) {
            if (recipe.uses(stack)) return true;
        }
        return false;
    }

    @Nullable
    @Override
    protected Craft findCraft(Level level) {
        AlloyingInput input = input();
        if (input.isEmpty()) return null;
        AlloyingRecipe recipe = cachedRecipe;
        if (recipe == null || !recipe.matches(input, level)) {
            recipe = level.getRecipeManager().getRecipeFor(ModRecipes.ALLOYING.get(), input, level).orElse(null);
            if (recipe == null) return null;
            cachedRecipe = recipe;
        }
        int[] slots = recipe.match(input);
        if (slots == null) return null;
        int available = Integer.MAX_VALUE;
        for (int i = 0; i < slots.length; i++) {
            available = Math.min(available,
                    itemHandler.getStackInSlot(slots[i]).getCount() / Math.max(1, recipe.ingredients().get(i).count()));
        }
        AlloyingRecipe finalRecipe = recipe;
        return new Craft(recipe.getId(), recipe.assemble(input, level.registryAccess()), scaledTime(recipe.time()),
                recipe.experience(), times -> {
            for (int i = 0; i < slots.length; i++) {
                itemHandler.extractItem(slots[i], finalRecipe.ingredients().get(i).count() * times, false);
            }
        }, available == Integer.MAX_VALUE ? 1 : available);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.voltaicdynamics.alloy_smelter");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new AlloySmelterMenu(containerId, playerInventory, this);
    }
}
