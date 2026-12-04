package com.voltaicdynamics.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.voltaicdynamics.VoltaicDynamics;
import com.voltaicdynamics.core.VoltaicCore;
import com.voltaicdynamics.gadgets.VoltaicGadgets;
import com.voltaicdynamics.generators.VoltaicGenerators;
import com.voltaicdynamics.logistics.VoltaicLogistics;
import com.voltaicdynamics.machines.VoltaicMachines;
import com.voltaicdynamics.machines.recipe.ModRecipes;
import com.voltaicdynamics.machines.recipe.SizedIngredient;
import com.voltaicdynamics.power.VoltaicPower;

import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.ConditionalRecipe;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.NotCondition;
import net.minecraftforge.common.crafting.conditions.TagEmptyCondition;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, VoltaicCore.VOLTAIC_DUST.get(), 2)
                .requires(ModTags.DUSTS_IRON)
                .requires(ModTags.DUSTS_COPPER)
                .requires(Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_copper_dust", has(ModTags.DUSTS_COPPER))
                .save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, VoltaicCore.VOLTAIC_DUST.get(), 1)
                .requires(Tags.Items.INGOTS_IRON)
                .requires(Tags.Items.INGOTS_COPPER)
                .requires(Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_copper_ingot", has(Tags.Items.INGOTS_COPPER))
                .save(output, id("voltaic_dust_from_ingots"));

        cook(output, ModTags.DUSTS_VOLTAIC, VoltaicCore.VOLTAIC_INGOT.get(), 0.7F, "voltaic_ingot");
        cook(output, ModTags.DUSTS_IRON, Items.IRON_INGOT, 0.7F, "iron_ingot_from_dust");
        cook(output, ModTags.DUSTS_COPPER, Items.COPPER_INGOT, 0.7F, "copper_ingot_from_dust");
        cook(output, ModTags.DUSTS_GOLD, Items.GOLD_INGOT, 1.0F, "gold_ingot_from_dust");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, VoltaicCore.THERMOPILE_CORE.get())
                .pattern(" C ").pattern("RIR").pattern(" C ")
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('I', ModTags.INGOTS_VOLTAIC)
                .unlockedBy("has_voltaic_ingot", has(ModTags.INGOTS_VOLTAIC))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, VoltaicGadgets.VOLTAIC_WRENCH.get())
                .pattern("I I").pattern(" V ").pattern(" I ")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('V', ModTags.INGOTS_VOLTAIC)
                .unlockedBy("has_voltaic_ingot", has(ModTags.INGOTS_VOLTAIC))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, VoltaicGadgets.POCKET_ACCUMULATOR.get())
                .pattern(" R ").pattern("CVC").pattern(" R ")
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('V', ModTags.INGOTS_VOLTAIC)
                .unlockedBy("has_voltaic_ingot", has(ModTags.INGOTS_VOLTAIC))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, VoltaicGenerators.THERMOELECTRIC_GENERATOR.get())
                .pattern("ICI").pattern("GTG").pattern("IBI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('G', ModTags.INGOTS_VOLTAIC)
                .define('T', VoltaicCore.THERMOPILE_CORE.get())
                .define('B', Items.BUCKET)
                .unlockedBy("has_thermopile_core", has(VoltaicCore.THERMOPILE_CORE.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, VoltaicGenerators.COMBUSTION_GENERATOR.get())
                .pattern("III").pattern("IFI").pattern("GVG")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('F', Items.FURNACE)
                .define('G', ModTags.INGOTS_VOLTAIC)
                .define('V', Tags.Items.INGOTS_COPPER)
                .unlockedBy("has_voltaic_ingot", has(ModTags.INGOTS_VOLTAIC))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, VoltaicGenerators.FLUID_GENERATOR.get())
                .pattern("IGI").pattern("VCV").pattern("IBI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('G', Tags.Items.GLASS)
                .define('V', ModTags.INGOTS_VOLTAIC)
                .define('C', VoltaicGenerators.COMBUSTION_GENERATOR.get())
                .define('B', Items.BUCKET)
                .unlockedBy("has_combustion_generator", has(VoltaicGenerators.COMBUSTION_GENERATOR.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, VoltaicMachines.ELECTRIC_FURNACE.get())
                .pattern("ICI").pattern("VFV").pattern("IRI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('C', ModTags.ALLOYS_GALVANIC)
                .define('V', ModTags.INGOTS_VOLTAIC)
                .define('F', Items.FURNACE)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_galvanic_alloy", has(ModTags.ALLOYS_GALVANIC))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, VoltaicMachines.ALLOY_SMELTER.get())
                .pattern("IVI").pattern("CFC").pattern("IRI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('V', ModTags.INGOTS_VOLTAIC)
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('F', Items.FURNACE)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_voltaic_ingot", has(ModTags.INGOTS_VOLTAIC))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, VoltaicMachines.PULVERIZER.get())
                .pattern("IFI").pattern("CPC").pattern("IRI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('F', Items.FLINT)
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('P', Items.PISTON)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_copper_ingot", has(Tags.Items.INGOTS_COPPER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, VoltaicMachines.SPEED_UPGRADE.get())
                .pattern(" R ").pattern("RAR").pattern(" Q ")
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('A', ModTags.ALLOYS_GALVANIC)
                .define('Q', Tags.Items.GEMS_QUARTZ)
                .unlockedBy("has_galvanic_alloy", has(ModTags.ALLOYS_GALVANIC))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, VoltaicMachines.ADVANCED_TIER_INSTALLER.get())
                .pattern("GAG").pattern("ARA").pattern("GAG")
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('A', ModTags.ALLOYS_GALVANIC)
                .define('R', Tags.Items.STORAGE_BLOCKS_REDSTONE)
                .unlockedBy("has_galvanic_alloy", has(ModTags.ALLOYS_GALVANIC))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, VoltaicMachines.ELITE_TIER_INSTALLER.get())
                .pattern("DAD").pattern("ARA").pattern("DAD")
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('A', ModTags.ALLOYS_GALVANIC)
                .define('R', Tags.Items.STORAGE_BLOCKS_REDSTONE)
                .unlockedBy("has_advanced_tier_installer", has(VoltaicMachines.ADVANCED_TIER_INSTALLER.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, VoltaicMachines.ULTIMATE_TIER_INSTALLER.get())
                .pattern("DND").pattern("ARA").pattern("DAD")
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('N', Tags.Items.INGOTS_NETHERITE)
                .define('A', ModTags.ALLOYS_GALVANIC)
                .define('R', Tags.Items.STORAGE_BLOCKS_REDSTONE)
                .unlockedBy("has_elite_tier_installer", has(VoltaicMachines.ELITE_TIER_INSTALLER.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, VoltaicMachines.EFFICIENCY_UPGRADE.get())
                .pattern(" L ").pattern("LAL").pattern(" G ")
                .define('L', Tags.Items.GEMS_LAPIS)
                .define('A', ModTags.ALLOYS_GALVANIC)
                .define('G', Tags.Items.INGOTS_GOLD)
                .unlockedBy("has_galvanic_alloy", has(ModTags.ALLOYS_GALVANIC))
                .save(output);

        alloying(output);
        crushing(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, VoltaicLogistics.FLUID_TANK.get())
                .pattern("CGC").pattern("GBG").pattern("CGC")
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('G', Tags.Items.GLASS)
                .define('B', Items.BUCKET)
                .unlockedBy("has_bucket", has(Items.BUCKET))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, VoltaicLogistics.ADVANCED_FLUID_TANK.get())
                .pattern("AGA").pattern("GTG").pattern("AGA")
                .define('A', ModTags.ALLOYS_GALVANIC)
                .define('G', Tags.Items.GLASS)
                .define('T', VoltaicLogistics.FLUID_TANK.get())
                .unlockedBy("has_fluid_tank", has(VoltaicLogistics.FLUID_TANK.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, VoltaicLogistics.ELITE_FLUID_TANK.get())
                .pattern("DGD").pattern("GTG").pattern("DGD")
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('G', Tags.Items.GLASS)
                .define('T', VoltaicLogistics.ADVANCED_FLUID_TANK.get())
                .unlockedBy("has_advanced_fluid_tank", has(VoltaicLogistics.ADVANCED_FLUID_TANK.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, VoltaicLogistics.ULTIMATE_FLUID_TANK.get())
                .pattern("OGO").pattern("GTG").pattern("ONO")
                .define('O', Tags.Items.OBSIDIAN)
                .define('G', Tags.Items.GLASS)
                .define('N', Tags.Items.INGOTS_NETHERITE)
                .define('T', VoltaicLogistics.ELITE_FLUID_TANK.get())
                .unlockedBy("has_elite_fluid_tank", has(VoltaicLogistics.ELITE_FLUID_TANK.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, VoltaicLogistics.ITEM_CABLE.get(), 8)
                .pattern("IGI").pattern("VHV").pattern("IGI")
                .define('I', Tags.Items.INGOTS_IRON)
                .define('G', Tags.Items.GLASS_PANES)
                .define('V', ModTags.INGOTS_VOLTAIC)
                .define('H', Items.HOPPER)
                .unlockedBy("has_voltaic_ingot", has(ModTags.INGOTS_VOLTAIC))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, VoltaicLogistics.FLUID_CABLE.get(), 8)
                .pattern("IGI").pattern("VBV").pattern("IGI")
                .define('I', Tags.Items.INGOTS_COPPER)
                .define('G', Tags.Items.GLASS_PANES)
                .define('V', ModTags.INGOTS_VOLTAIC)
                .define('B', Items.BUCKET)
                .unlockedBy("has_voltaic_ingot", has(ModTags.INGOTS_VOLTAIC))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, VoltaicPower.BASIC_ACCUMULATOR.get())
                .pattern("ICI").pattern("RPR").pattern("ICI")
                .define('I', ModTags.INGOTS_VOLTAIC)
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('P', VoltaicGadgets.POCKET_ACCUMULATOR.get())
                .unlockedBy("has_pocket_accumulator", has(VoltaicGadgets.POCKET_ACCUMULATOR.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, VoltaicPower.ADVANCED_ACCUMULATOR.get())
                .pattern("AGA").pattern("RBR").pattern("AGA")
                .define('A', ModTags.ALLOYS_GALVANIC)
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('B', VoltaicPower.BASIC_ACCUMULATOR.get())
                .unlockedBy("has_basic_accumulator", has(VoltaicPower.BASIC_ACCUMULATOR.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, VoltaicPower.ELITE_ACCUMULATOR.get())
                .pattern("DAD").pattern("RBR").pattern("DAD")
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('A', ModTags.ALLOYS_GALVANIC)
                .define('R', Tags.Items.STORAGE_BLOCKS_REDSTONE)
                .define('B', VoltaicPower.ADVANCED_ACCUMULATOR.get())
                .unlockedBy("has_advanced_accumulator", has(VoltaicPower.ADVANCED_ACCUMULATOR.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, VoltaicPower.ULTIMATE_ACCUMULATOR.get())
                .pattern("ANA").pattern("RBR").pattern("ANA")
                .define('N', Tags.Items.INGOTS_NETHERITE)
                .define('A', ModTags.ALLOYS_GALVANIC)
                .define('R', Tags.Items.STORAGE_BLOCKS_REDSTONE)
                .define('B', VoltaicPower.ELITE_ACCUMULATOR.get())
                .unlockedBy("has_elite_accumulator", has(VoltaicPower.ELITE_ACCUMULATOR.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, VoltaicPower.VOLTAIC_CABLE.get(), 8)
                .pattern("III").pattern("RRR").pattern("III")
                .define('I', ModTags.INGOTS_VOLTAIC)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .unlockedBy("has_voltaic_ingot", has(ModTags.INGOTS_VOLTAIC))
                .save(output);
    }

    private static void alloying(Consumer<FinishedRecipe> output) {
        alloy(output, "voltaic_ingot", List.of(
                        SizedIngredient.of(Tags.Items.INGOTS_IRON, 1),
                        SizedIngredient.of(Tags.Items.INGOTS_COPPER, 1),
                        SizedIngredient.of(Tags.Items.DUSTS_REDSTONE, 1)),
                new ItemStack(VoltaicCore.VOLTAIC_INGOT.get(), 2), 100, 0.5F);
        alloy(output, "voltaic_ingot_from_dusts", List.of(
                        SizedIngredient.of(ModTags.DUSTS_IRON, 1),
                        SizedIngredient.of(ModTags.DUSTS_COPPER, 1),
                        SizedIngredient.of(Tags.Items.DUSTS_REDSTONE, 1)),
                new ItemStack(VoltaicCore.VOLTAIC_INGOT.get(), 3), 80, 0.6F);
        alloy(output, "voltaic_ingot_from_voltaic_dust", List.of(
                        SizedIngredient.of(ModTags.DUSTS_VOLTAIC, 2)),
                new ItemStack(VoltaicCore.VOLTAIC_INGOT.get(), 3), 60, 0.4F);
        alloy(output, "galvanic_alloy", List.of(
                        SizedIngredient.of(ModTags.INGOTS_VOLTAIC, 1),
                        SizedIngredient.of(Tags.Items.INGOTS_GOLD, 1),
                        SizedIngredient.of(Tags.Items.DUSTS_REDSTONE, 1)),
                new ItemStack(VoltaicCore.GALVANIC_ALLOY.get(), 2), 120, 0.7F);
        alloy(output, "galvanic_alloy_from_dusts", List.of(
                        SizedIngredient.of(ModTags.DUSTS_VOLTAIC, 1),
                        SizedIngredient.of(ModTags.DUSTS_GOLD, 1),
                        SizedIngredient.of(Tags.Items.DUSTS_REDSTONE, 1)),
                new ItemStack(VoltaicCore.GALVANIC_ALLOY.get(), 3), 100, 0.8F);
    }

    private static void crushing(Consumer<FinishedRecipe> output) {
        metal(output, "iron", Tags.Items.ORES_IRON, Tags.Items.RAW_MATERIALS_IRON, Tags.Items.INGOTS_IRON, VoltaicCore.IRON_DUST.get());
        metal(output, "copper", Tags.Items.ORES_COPPER, Tags.Items.RAW_MATERIALS_COPPER, Tags.Items.INGOTS_COPPER, VoltaicCore.COPPER_DUST.get());
        metal(output, "gold", Tags.Items.ORES_GOLD, Tags.Items.RAW_MATERIALS_GOLD, Tags.Items.INGOTS_GOLD, VoltaicCore.GOLD_DUST.get());
        crush(output, "voltaic_dust_from_ingot", SizedIngredient.of(ModTags.INGOTS_VOLTAIC, 1),
                new ItemStack(VoltaicCore.VOLTAIC_DUST.get()), 0F, 80, 0F);
        crush(output, "gravel_from_cobblestone", SizedIngredient.of(Tags.Items.COBBLESTONE_NORMAL, 1),
                new ItemStack(Items.GRAVEL), 0F, 60, 0F);
        crush(output, "sand_from_gravel", SizedIngredient.of(Tags.Items.GRAVEL, 1),
                new ItemStack(Items.SAND), 0F, 60, 0F);
    }

    private static void metal(Consumer<FinishedRecipe> output, String metal, TagKey<Item> ores, TagKey<Item> raw,
                              TagKey<Item> ingots, Item dust) {
        crush(output, metal + "_dust_from_ore", SizedIngredient.of(ores, 1), new ItemStack(dust, 2), 0F, 120, 0.2F,
                new NotCondition(new TagEmptyCondition(ores.location())));
        crush(output, metal + "_dust_from_raw", SizedIngredient.of(raw, 1), new ItemStack(dust), 0.5F, 100, 0.1F,
                new NotCondition(new TagEmptyCondition(raw.location())));
        crush(output, metal + "_dust_from_ingot", SizedIngredient.of(ingots, 1), new ItemStack(dust), 0F, 80, 0F);
    }

    private static void crush(Consumer<FinishedRecipe> output, String name, SizedIngredient input, ItemStack result,
                              float bonus, int time, float xp, ICondition... conditions) {
        ResourceLocation recipeId = id("crushing/" + name);
        FinishedRecipe recipe = new CustomRecipe(recipeId, ModRecipes.CRUSHING_SERIALIZER.get(), json -> {
            json.add("ingredient", input.toJson());
            json.add("result", stackToJson(result));
            if (bonus > 0) json.addProperty("bonus_chance", bonus);
            json.addProperty("time", time);
            if (xp > 0) json.addProperty("experience", xp);
        });
        saveWithConditions(output, recipeId, recipe, conditions);
    }

    private static void alloy(Consumer<FinishedRecipe> output, String name, List<SizedIngredient> inputs, ItemStack result,
                              int time, float xp, ICondition... conditions) {
        ResourceLocation recipeId = id("alloying/" + name);
        FinishedRecipe recipe = new CustomRecipe(recipeId, ModRecipes.ALLOYING_SERIALIZER.get(), json -> {
            JsonArray arr = new JsonArray();
            for (SizedIngredient in : inputs) arr.add(in.toJson());
            json.add("ingredients", arr);
            json.add("result", stackToJson(result));
            json.addProperty("time", time);
            if (xp > 0) json.addProperty("experience", xp);
        });
        saveWithConditions(output, recipeId, recipe, conditions);
    }

    private static void saveWithConditions(Consumer<FinishedRecipe> output, ResourceLocation recipeId,
                                           FinishedRecipe recipe, ICondition... conditions) {
        if (conditions.length == 0) {
            output.accept(recipe);
            return;
        }
        ConditionalRecipe.Builder builder = ConditionalRecipe.builder();
        for (ICondition c : conditions) builder.addCondition(c);
        builder.addRecipe(recipe).build(output, recipeId);
    }

    private static JsonObject stackToJson(ItemStack stack) {
        JsonObject obj = new JsonObject();
        obj.addProperty("item", ForgeRegistries.ITEMS.getKey(stack.getItem()).toString());
        if (stack.getCount() != 1) obj.addProperty("count", stack.getCount());
        return obj;
    }

    private static void cook(Consumer<FinishedRecipe> output, TagKey<Item> input, ItemLike result, float xp, String name) {
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(input), RecipeCategory.MISC, result, xp, 200)
                .unlockedBy("has_dust", has(input))
                .save(output, id(name + "_from_smelting"));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(input), RecipeCategory.MISC, result, xp, 100)
                .unlockedBy("has_dust", has(input))
                .save(output, id(name + "_from_blasting"));
    }

    private static ResourceLocation id(String path) {
        return new ResourceLocation(VoltaicDynamics.MOD_ID, path);
    }

    private record CustomRecipe(ResourceLocation id, RecipeSerializer<?> serializer,
                                Consumer<JsonObject> writer) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            writer.accept(json);
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return serializer;
        }

        @Override
        public @Nullable JsonObject serializeAdvancement() {
            return null;
        }

        @Override
        public @Nullable ResourceLocation getAdvancementId() {
            return null;
        }
    }
}
