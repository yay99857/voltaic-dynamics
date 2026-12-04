package com.voltaicdynamics.machines.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.voltaicdynamics.machines.VoltaicMachines;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public record AlloyingRecipe(ResourceLocation id, List<SizedIngredient> ingredients, ItemStack result, int time, float experience)
        implements Recipe<AlloyingInput> {
    public static final int MAX_INGREDIENTS = 3;
    public static final int DEFAULT_TIME = 100;

    @Nullable
    public int[] match(AlloyingInput input) {
        int[] assignment = new int[ingredients.size()];
        boolean[] used = new boolean[input.size()];
        if (!assign(input, 0, assignment, used)) return null;
        for (int slot = 0; slot < input.size(); slot++) {
            if (!used[slot] && !input.getItem(slot).isEmpty()) return null;
        }
        return assignment;
    }

    private boolean assign(AlloyingInput input, int index, int[] assignment, boolean[] used) {
        if (index == ingredients.size()) return true;
        SizedIngredient ingredient = ingredients.get(index);
        for (int slot = 0; slot < input.size(); slot++) {
            if (used[slot]) continue;
            ItemStack stack = input.getItem(slot);
            if (stack.isEmpty() || !ingredient.ingredient().test(stack)) continue;
            if (stack.getCount() < ingredient.count()) continue;
            used[slot] = true;
            assignment[index] = slot;
            if (assign(input, index + 1, assignment, used)) return true;
            used[slot] = false;
        }
        return false;
    }

    public boolean uses(ItemStack stack) {
        for (SizedIngredient ingredient : ingredients) {
            if (ingredient.ingredient().test(stack)) return true;
        }
        return false;
    }

    @Override
    public boolean matches(AlloyingInput input, Level level) {
        return match(input) != null;
    }

    @Override
    public ItemStack assemble(AlloyingInput input, RegistryAccess registries) {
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
        NonNullList<Ingredient> list = NonNullList.create();
        for (SizedIngredient ingredient : ingredients) list.add(ingredient.ingredient());
        return list;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(VoltaicMachines.ALLOY_SMELTER.get());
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
        return ModRecipes.ALLOYING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.ALLOYING.get();
    }

    public static final class Serializer implements RecipeSerializer<AlloyingRecipe> {
        @Override
        public AlloyingRecipe fromJson(ResourceLocation id, JsonObject json) {
            JsonArray arr = GsonHelper.getAsJsonArray(json, "ingredients");
            List<SizedIngredient> ingredients = new ArrayList<>();
            for (JsonElement el : arr) {
                ingredients.add(SizedIngredient.fromJson(el.getAsJsonObject()));
            }
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            int time = Math.max(1, GsonHelper.getAsInt(json, "time", DEFAULT_TIME));
            float experience = Math.max(0.0F, GsonHelper.getAsFloat(json, "experience", 0.0F));
            return new AlloyingRecipe(id, List.copyOf(ingredients), result, time, experience);
        }

        @Override
        public @Nullable AlloyingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            int count = buf.readVarInt();
            List<SizedIngredient> ingredients = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                ingredients.add(SizedIngredient.fromNetwork(buf));
            }
            ItemStack result = buf.readItem();
            int time = buf.readVarInt();
            float experience = buf.readFloat();
            return new AlloyingRecipe(id, List.copyOf(ingredients), result, time, experience);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, AlloyingRecipe recipe) {
            buf.writeVarInt(recipe.ingredients.size());
            for (SizedIngredient ing : recipe.ingredients) {
                ing.toNetwork(buf);
            }
            buf.writeItem(recipe.result);
            buf.writeVarInt(recipe.time);
            buf.writeFloat(recipe.experience);
        }
    }
}
