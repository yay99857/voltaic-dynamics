package com.voltaicdynamics.machines.recipe;

import com.google.gson.JsonObject;
import com.voltaicdynamics.machines.VoltaicMachines;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public record CrushingRecipe(ResourceLocation id, SizedIngredient ingredient, ItemStack result, float bonusChance, int time, float experience)
        implements Recipe<Container> {
    public static final int DEFAULT_TIME = 100;

    @Override
    public boolean matches(Container input, Level level) {
        ItemStack stack = input.getItem(0);
        return ingredient.ingredient().test(stack) && stack.getCount() >= ingredient.count();
    }

    public boolean uses(ItemStack stack) {
        return ingredient.ingredient().test(stack);
    }

    @Override
    public ItemStack assemble(Container input, RegistryAccess registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient.ingredient());
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(VoltaicMachines.PULVERIZER.get());
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.CRUSHING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.CRUSHING.get();
    }

    public static final class Serializer implements RecipeSerializer<CrushingRecipe> {
        @Override
        public CrushingRecipe fromJson(ResourceLocation id, JsonObject json) {
            SizedIngredient ingredient = SizedIngredient.fromJson(GsonHelper.getAsJsonObject(json, "ingredient"));
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            float bonusChance = Math.max(0.0F, Math.min(1.0F, GsonHelper.getAsFloat(json, "bonus_chance", 0.0F)));
            int time = Math.max(1, GsonHelper.getAsInt(json, "time", DEFAULT_TIME));
            float experience = Math.max(0.0F, GsonHelper.getAsFloat(json, "experience", 0.0F));
            return new CrushingRecipe(id, ingredient, result, bonusChance, time, experience);
        }

        @Override
        public @Nullable CrushingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            SizedIngredient ingredient = SizedIngredient.fromNetwork(buf);
            ItemStack result = buf.readItem();
            float bonusChance = buf.readFloat();
            int time = buf.readVarInt();
            float experience = buf.readFloat();
            return new CrushingRecipe(id, ingredient, result, bonusChance, time, experience);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, CrushingRecipe recipe) {
            recipe.ingredient.toNetwork(buf);
            buf.writeItem(recipe.result);
            buf.writeFloat(recipe.bonusChance);
            buf.writeVarInt(recipe.time);
            buf.writeFloat(recipe.experience);
        }
    }
}
