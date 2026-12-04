package com.voltaicdynamics.machines;

import com.voltaicdynamics.VoltaicConfig;
import com.voltaicdynamics.machines.recipe.CrushingRecipe;
import com.voltaicdynamics.machines.recipe.ModRecipes;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PulverizerBlockEntity extends ProcessingMachineBlockEntity {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;

    @Nullable
    private CrushingRecipe cachedRecipe;

    public PulverizerBlockEntity(BlockPos pos, BlockState blockState) {
        super(VoltaicMachines.PULVERIZER_BE.get(), pos, blockState, 1, VoltaicConfig.get(VoltaicConfig.PULVERIZER_CAPACITY));
    }

    @Override
    public int energyPerTick() {
        return VoltaicConfig.get(VoltaicConfig.PULVERIZER_ENERGY_PER_TICK);
    }

    @Override
    protected int defaultTicks() {
        return CrushingRecipe.DEFAULT_TIME;
    }

    public static int scaledTime(int recipeTime) {
        return Math.max(1, (int) Math.round(recipeTime * VoltaicConfig.get(VoltaicConfig.PULVERIZER_TIME_MULTIPLIER)));
    }

    @Override
    protected void clearRecipeCache() {
        cachedRecipe = null;
    }

    @Override
    protected boolean isValidInput(ItemStack stack) {
        if (level == null || stack.isEmpty()) return false;
        for (CrushingRecipe recipe : level.getRecipeManager().getAllRecipesFor(ModRecipes.CRUSHING.get())) {
            if (recipe.uses(stack)) return true;
        }
        return false;
    }

    @Nullable
    @Override
    protected Craft findCraft(Level level) {
        ItemStack stack = itemHandler.getStackInSlot(SLOT_INPUT);
        if (stack.isEmpty()) return null;
        SimpleContainer input = new SimpleContainer(stack);
        CrushingRecipe recipe = cachedRecipe;
        if (recipe == null || !recipe.matches(input, level)) {
            recipe = level.getRecipeManager().getRecipeFor(ModRecipes.CRUSHING.get(), input, level).orElse(null);
            if (recipe == null) return null;
            cachedRecipe = recipe;
        }
        int count = recipe.ingredient().count();
        return new Craft(recipe.getId(), recipe.assemble(input, level.registryAccess()), scaledTime(recipe.time()),
                recipe.experience(), times -> itemHandler.extractItem(SLOT_INPUT, count * times, false),
                recipe.bonusChance(), stack.getCount() / Math.max(1, count));
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.voltaicdynamics.pulverizer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new PulverizerMenu(containerId, playerInventory, this);
    }
}
