package com.voltaicdynamics.generators;

import com.voltaicdynamics.VoltaicDynamics;
import com.voltaicdynamics.core.VoltaicCore;

import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Voltaic Generators: the blocks that make FE. Depends only on Voltaic Core. */
public final class VoltaicGenerators {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, VoltaicDynamics.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, VoltaicDynamics.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, VoltaicDynamics.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, VoltaicDynamics.MOD_ID);

    // Blocks
    public static final RegistryObject<ThermoelectricGeneratorBlock> THERMOELECTRIC_GENERATOR = BLOCKS.register(
            "thermoelectric_generator",
            () -> new ThermoelectricGeneratorBlock(VoltaicDynamics.machineProperties(3.5F, 6.0F)));

    public static final RegistryObject<CombustionGeneratorBlock> COMBUSTION_GENERATOR = BLOCKS.register(
            "combustion_generator",
            () -> new CombustionGeneratorBlock(VoltaicDynamics.machineProperties(3.5F, 6.0F)
                    .lightLevel(state -> state.getValue(CombustionGeneratorBlock.LIT) ? 13 : 0)));

    public static final RegistryObject<FluidGeneratorBlock> FLUID_GENERATOR = BLOCKS.register(
            "fluid_generator",
            () -> new FluidGeneratorBlock(VoltaicDynamics.machineProperties(3.5F, 6.0F)
                    .lightLevel(state -> state.getValue(FluidGeneratorBlock.LIT) ? 10 : 0)));

    // Block items
    public static final RegistryObject<Item> THERMOELECTRIC_GENERATOR_ITEM = ITEMS.register(
            "thermoelectric_generator", () -> new BlockItem(THERMOELECTRIC_GENERATOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> COMBUSTION_GENERATOR_ITEM = ITEMS.register(
            "combustion_generator", () -> new BlockItem(COMBUSTION_GENERATOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> FLUID_GENERATOR_ITEM = ITEMS.register(
            "fluid_generator", () -> new BlockItem(FLUID_GENERATOR.get(), new Item.Properties()));

    // Block entities
    public static final RegistryObject<BlockEntityType<ThermoelectricGeneratorBlockEntity>> THERMOELECTRIC_GENERATOR_BE =
            BLOCK_ENTITIES.register("thermoelectric_generator", () ->
                    BlockEntityType.Builder.of(ThermoelectricGeneratorBlockEntity::new, THERMOELECTRIC_GENERATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<CombustionGeneratorBlockEntity>> COMBUSTION_GENERATOR_BE =
            BLOCK_ENTITIES.register("combustion_generator", () ->
                    BlockEntityType.Builder.of(CombustionGeneratorBlockEntity::new, COMBUSTION_GENERATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<FluidGeneratorBlockEntity>> FLUID_GENERATOR_BE =
            BLOCK_ENTITIES.register("fluid_generator", () ->
                    BlockEntityType.Builder.of(FluidGeneratorBlockEntity::new, FLUID_GENERATOR.get()).build(null));

    // Menus
    public static final RegistryObject<MenuType<CombustionGeneratorMenu>> COMBUSTION_GENERATOR_MENU =
            MENUS.register("combustion_generator_menu", () -> IForgeMenuType.create(CombustionGeneratorMenu::new));

    public static final RegistryObject<MenuType<FluidGeneratorMenu>> FLUID_GENERATOR_MENU =
            MENUS.register("fluid_generator_menu", () -> IForgeMenuType.create(FluidGeneratorMenu::new));

    private VoltaicGenerators() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        MENUS.register(modEventBus);
        modEventBus.addListener(VoltaicGenerators::addToCreativeTab);
        FluidFuel.register();
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (VoltaicCore.VOLTAIC_TAB.getKey().equals(event.getTabKey())) {
            event.accept(THERMOELECTRIC_GENERATOR.get());
            event.accept(COMBUSTION_GENERATOR.get());
            event.accept(FLUID_GENERATOR.get());
        }
    }
}
