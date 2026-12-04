package com.voltaicdynamics.power;

import com.voltaicdynamics.VoltaicDynamics;
import com.voltaicdynamics.core.VoltaicCore;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Storing and moving FE: Accumulators and the Voltaic Cable network. */
public final class VoltaicPower {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, VoltaicDynamics.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, VoltaicDynamics.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, VoltaicDynamics.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, VoltaicDynamics.MOD_ID);

    // Blocks
    public static final RegistryObject<AccumulatorBlock> BASIC_ACCUMULATOR = BLOCKS.register(
            "basic_accumulator",
            () -> new AccumulatorBlock(VoltaicDynamics.machineProperties(4.0F, 8.0F), AccumulatorTier.BASIC));

    public static final RegistryObject<AccumulatorBlock> ADVANCED_ACCUMULATOR = BLOCKS.register(
            "advanced_accumulator",
            () -> new AccumulatorBlock(VoltaicDynamics.machineProperties(5.0F, 10.0F), AccumulatorTier.ADVANCED));

    public static final RegistryObject<AccumulatorBlock> ELITE_ACCUMULATOR = BLOCKS.register(
            "elite_accumulator",
            () -> new AccumulatorBlock(VoltaicDynamics.machineProperties(5.0F, 12.0F), AccumulatorTier.ELITE));

    public static final RegistryObject<AccumulatorBlock> ULTIMATE_ACCUMULATOR = BLOCKS.register(
            "ultimate_accumulator",
            () -> new AccumulatorBlock(VoltaicDynamics.machineProperties(5.0F, 15.0F), AccumulatorTier.ULTIMATE));

    public static final RegistryObject<AccumulatorBlock> CREATIVE_ACCUMULATOR = BLOCKS.register(
            "creative_accumulator",
            () -> new AccumulatorBlock(VoltaicDynamics.machineProperties(5.0F, 3_600_000.0F), AccumulatorTier.CREATIVE));

    public static final RegistryObject<VoltaicCableBlock> VOLTAIC_CABLE = BLOCKS.register(
            "voltaic_cable",
            () -> new VoltaicCableBlock(BlockBehaviour.Properties.of()
                    .strength(0.8F, 2.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    // Items
    public static final RegistryObject<AccumulatorItem> BASIC_ACCUMULATOR_ITEM = ITEMS.register(
            "basic_accumulator", () -> new AccumulatorItem(BASIC_ACCUMULATOR.get(), new Item.Properties()));
    public static final RegistryObject<AccumulatorItem> ADVANCED_ACCUMULATOR_ITEM = ITEMS.register(
            "advanced_accumulator", () -> new AccumulatorItem(ADVANCED_ACCUMULATOR.get(), new Item.Properties()));
    public static final RegistryObject<AccumulatorItem> ELITE_ACCUMULATOR_ITEM = ITEMS.register(
            "elite_accumulator", () -> new AccumulatorItem(ELITE_ACCUMULATOR.get(), new Item.Properties()));
    public static final RegistryObject<AccumulatorItem> ULTIMATE_ACCUMULATOR_ITEM = ITEMS.register(
            "ultimate_accumulator", () -> new AccumulatorItem(ULTIMATE_ACCUMULATOR.get(), new Item.Properties().fireResistant()));
    public static final RegistryObject<AccumulatorItem> CREATIVE_ACCUMULATOR_ITEM = ITEMS.register(
            "creative_accumulator", () -> new AccumulatorItem(CREATIVE_ACCUMULATOR.get(), new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> VOLTAIC_CABLE_ITEM = ITEMS.register(
            "voltaic_cable", () -> new BlockItem(VOLTAIC_CABLE.get(), new Item.Properties()));

    // Block entities
    public static final RegistryObject<BlockEntityType<AccumulatorBlockEntity>> BASIC_ACCUMULATOR_BE =
            BLOCK_ENTITIES.register("basic_accumulator", () ->
                    BlockEntityType.Builder.of(AccumulatorBlockEntity::new, BASIC_ACCUMULATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<AccumulatorBlockEntity>> ADVANCED_ACCUMULATOR_BE =
            BLOCK_ENTITIES.register("advanced_accumulator", () ->
                    BlockEntityType.Builder.of(AccumulatorBlockEntity::new, ADVANCED_ACCUMULATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<AccumulatorBlockEntity>> ELITE_ACCUMULATOR_BE =
            BLOCK_ENTITIES.register("elite_accumulator", () ->
                    BlockEntityType.Builder.of(AccumulatorBlockEntity::new, ELITE_ACCUMULATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<AccumulatorBlockEntity>> ULTIMATE_ACCUMULATOR_BE =
            BLOCK_ENTITIES.register("ultimate_accumulator", () ->
                    BlockEntityType.Builder.of(AccumulatorBlockEntity::new, ULTIMATE_ACCUMULATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<AccumulatorBlockEntity>> CREATIVE_ACCUMULATOR_BE =
            BLOCK_ENTITIES.register("creative_accumulator", () ->
                    BlockEntityType.Builder.of(AccumulatorBlockEntity::new, CREATIVE_ACCUMULATOR.get()).build(null));

    public static final RegistryObject<BlockEntityType<VoltaicCableBlockEntity>> VOLTAIC_CABLE_BE =
            BLOCK_ENTITIES.register("voltaic_cable", () ->
                    BlockEntityType.Builder.of(VoltaicCableBlockEntity::new, VOLTAIC_CABLE.get()).build(null));

    // Menus
    public static final RegistryObject<MenuType<AccumulatorMenu>> ACCUMULATOR_MENU =
            MENUS.register("accumulator_menu", () -> IForgeMenuType.create(AccumulatorMenu::new));

    private VoltaicPower() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        MENUS.register(modEventBus);
        modEventBus.addListener(VoltaicPower::addToCreativeTab);

        MinecraftForge.EVENT_BUS.addListener((TickEvent.LevelTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level) {
                CableNetworkManager.get(level).tick();
            }
        });
        MinecraftForge.EVENT_BUS.addListener((LevelEvent.Unload event) -> {
            if (event.getLevel() instanceof ServerLevel level) {
                CableNetworkManager.remove(level);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> CableNetworkManager.clearAll());
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (VoltaicCore.VOLTAIC_TAB.getKey().equals(event.getTabKey())) {
            event.accept(BASIC_ACCUMULATOR.get());
            event.accept(ADVANCED_ACCUMULATOR.get());
            event.accept(ELITE_ACCUMULATOR.get());
            event.accept(ULTIMATE_ACCUMULATOR.get());
            event.accept(CREATIVE_ACCUMULATOR.get());
            event.accept(VOLTAIC_CABLE.get());
        }
    }
}
