package com.voltaicdynamics.datagen;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModTags {
    public static final TagKey<Item> INGOTS_VOLTAIC = common("ingots/voltaic");
    public static final TagKey<Item> ALLOYS_GALVANIC = ItemTags.create(
            new ResourceLocation("voltaicdynamics", "alloys/galvanic"));
    public static final TagKey<Item> DUSTS_VOLTAIC = common("dusts/voltaic");
    public static final TagKey<Item> DUSTS_IRON = common("dusts/iron");
    public static final TagKey<Item> DUSTS_COPPER = common("dusts/copper");
    public static final TagKey<Item> DUSTS_GOLD = common("dusts/gold");
    public static final TagKey<Item> TOOLS_WRENCH = common("tools/wrench");

    private ModTags() {
    }

    private static TagKey<Item> common(String path) {
        return ItemTags.create(new ResourceLocation("forge", path));
    }
}
