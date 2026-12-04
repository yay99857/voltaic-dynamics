package com.voltaicdynamics.machines.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

/** An {@link Ingredient} with a required stack count (1.20.1 replacement for NeoForge's SizedIngredient). */
public record SizedIngredient(Ingredient ingredient, int count) {
    public static SizedIngredient of(TagKey<Item> tag, int count) {
        return new SizedIngredient(Ingredient.of(tag), count);
    }

    public static SizedIngredient of(ItemLike item, int count) {
        return new SizedIngredient(Ingredient.of(item), count);
    }

    public ItemStack[] getItems() {
        ItemStack[] base = ingredient.getItems();
        ItemStack[] sized = new ItemStack[base.length];
        for (int i = 0; i < base.length; i++) {
            ItemStack copy = base[i].copy();
            copy.setCount(count);
            sized[i] = copy;
        }
        return sized;
    }

    public JsonObject toJson() {
        JsonElement el = ingredient.toJson();
        JsonObject obj = el.isJsonObject() ? el.getAsJsonObject() : new JsonObject();
        if (!el.isJsonObject()) {
            obj.add("ingredient", el);
        }
        if (count != 1) {
            obj.addProperty("count", count);
        }
        return obj;
    }

    public static SizedIngredient fromJson(JsonObject obj) {
        int count = Math.max(1, GsonHelper.getAsInt(obj, "count", 1));
        Ingredient ing = obj.has("ingredient") ? Ingredient.fromJson(obj.get("ingredient")) : Ingredient.fromJson(obj);
        return new SizedIngredient(ing, count);
    }

    public void toNetwork(FriendlyByteBuf buf) {
        ingredient.toNetwork(buf);
        buf.writeVarInt(count);
    }

    public static SizedIngredient fromNetwork(FriendlyByteBuf buf) {
        Ingredient ing = Ingredient.fromNetwork(buf);
        int count = buf.readVarInt();
        return new SizedIngredient(ing, count);
    }
}
