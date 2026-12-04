package com.voltaicdynamics.compat.jei;

import com.voltaicdynamics.VoltaicConfig;
import com.voltaicdynamics.VoltaicDynamics;
import com.voltaicdynamics.machines.PulverizerBlockEntity;
import com.voltaicdynamics.machines.VoltaicMachines;
import com.voltaicdynamics.machines.recipe.CrushingRecipe;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class CrushingCategory implements IRecipeCategory<CrushingRecipe> {
    public static final RecipeType<CrushingRecipe> TYPE =
            RecipeType.create(VoltaicDynamics.MOD_ID, "crushing", CrushingRecipe.class);
    private static final int WIDTH = 100;
    private static final int HEIGHT = 40;

    private final IGuiHelper guiHelper;
    private final IDrawable icon;
    private final Map<Integer, IDrawableAnimated> arrows = new HashMap<>();

    public CrushingCategory(IGuiHelper guiHelper) {
        this.guiHelper = guiHelper;
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(VoltaicMachines.PULVERIZER.get()));
    }

    @Override
    public RecipeType<CrushingRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.voltaicdynamics.crushing");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CrushingRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 4).setStandardSlotBackground()
                .addItemStacks(Arrays.asList(recipe.ingredient().getItems()));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 61, 4).setOutputSlotBackground().addItemStack(recipe.result());
    }

    @Override
    public void draw(CrushingRecipe recipe, IRecipeSlotsView slots, GuiGraphics g, double mouseX, double mouseY) {
        int ticks = PulverizerBlockEntity.scaledTime(recipe.time());
        arrows.computeIfAbsent(ticks, t -> guiHelper.createAnimatedRecipeArrow(t)).draw(g, 26, 4);
        var font = Minecraft.getInstance().font;
        if (recipe.bonusChance() > 0) {
            g.drawString(font, Component.translatable("jei.voltaicdynamics.crushing.bonus",
                    Math.round(recipe.bonusChance() * 100)), 80, 9, 0xFF606060, false);
        }
        int energy = ticks * VoltaicConfig.get(VoltaicConfig.PULVERIZER_ENERGY_PER_TICK);
        g.drawString(font, Component.translatable("jei.voltaicdynamics.alloying.info",
                String.format("%.1f", ticks / 20.0), String.format("%,d", energy)), 0, HEIGHT - 10, 0xFF606060, false);
    }
}
