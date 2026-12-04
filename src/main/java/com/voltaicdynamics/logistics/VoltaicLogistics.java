package com.voltaicdynamics.logistics;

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

import java.util.List;

/** Voltaic Logistics: lag-free item and fluid cables, and the Fluid Tank. Depends only on Voltaic Core. */
public final class VoltaicLogistics {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, VoltaicDynamics.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, VoltaicDynamics.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, VoltaicDynamics.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, VoltaicDynamics.MOD_ID);

    // Blocks
    public static final RegistryObject<ItemCableBlock> ITEM_CABLE = BLOCKS.register(
            "item_cable",
            () -> new ItemCableBlock(cableProperties()));

    public static final RegistryObject<FluidCableBlock> FLUID_CABLE = BLOCKS.register(
            "fluid_cable",
            () -> new FluidCableBlock(cableProperties()));

    public static final RegistryObject<FluidTankBlock> FLUID_TANK = BLOCKS.register(
            "fluid_tank",
            () -> new FluidTankBlock(VoltaicDynamics.machineProperties(2.5F, 6.0F).noOcclusion(), FluidTankTier.BASIC));

    public static final RegistryObject<FluidTankBlock> ADVANCED_FLUID_TANK = BLOCKS.register(
            "advanced_fluid_tank",
            () -> new FluidTankBlock(VoltaicDynamics.machineProperties(3.0F, 8.0F).noOcclusion(), FluidTankTier.ADVANCED));

    public static final RegistryObject<FluidTankBlock> ELITE_FLUID_TANK = BLOCKS.register(
            "elite_fluid_tank",
            () -> new FluidTankBlock(VoltaicDynamics.machineProperties(3.5F, 12.0F).noOcclusion(), FluidTankTier.ELITE));

    public static final RegistryObject<FluidTankBlock> ULTIMATE_FLUID_TANK = BLOCKS.register(
            "ultimate_fluid_tank",
            () -> new FluidTankBlock(VoltaicDynamics.machineProperties(4.0F, 15.0F).noOcclusion(), FluidTankTier.ULTIMATE));

    public static final RegistryObject<FluidTankBlock> CREATIVE_FLUID_TANK = BLOCKS.register(
            "creative_fluid_tank",
            () -> new FluidTankBlock(VoltaicDynamics.machineProperties(4.0F, 3_600_000.0F).noOcclusion(), FluidTankTier.CREATIVE));

    public static List<RegistryObject<FluidTankBlock>> tanks() {
        return List.of(FLUID_TANK, ADVANCED_FLUID_TANK, ELITE_FLUID_TANK, ULTIMATE_FLUID_TANK, CREATIVE_FLUID_TANK);
    }

    // Items
    public static final RegistryObject<Item> ITEM_CABLE_ITEM = ITEMS.register(
            "item_cable", () -> new BlockItem(ITEM_CABLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> FLUID_CABLE_ITEM = ITEMS.register(
            "fluid_cable", () -> new BlockItem(FLUID_CABLE.get(), new Item.Properties()));

    public static final RegistryObject<FluidTankItem> FLUID_TANK_ITEM = ITEMS.register(
            "fluid_tank", () -> new FluidTankItem(FLUID_TANK.get(), new Item.Properties().stacksTo(1)));
    public static final RegistryObject<FluidTankItem> ADVANCED_FLUID_TANK_ITEM = ITEMS.register(
            "advanced_fluid_tank", () -> new FluidTankItem(ADVANCED_FLUID_TANK.get(), new Item.Properties().stacksTo(1)));
    public static final RegistryObject<FluidTankItem> ELITE_FLUID_TANK_ITEM = ITEMS.register(
            "elite_fluid_tank", () -> new FluidTankItem(ELITE_FLUID_TANK.get(), new Item.Properties().stacksTo(1)));
    public static final RegistryObject<FluidTankItem> ULTIMATE_FLUID_TANK_ITEM = ITEMS.register(
            "ultimate_fluid_tank", () -> new FluidTankItem(ULTIMATE_FLUID_TANK.get(), new Item.Properties().stacksTo(1).fireResistant()));
    public static final RegistryObject<FluidTankItem> CREATIVE_FLUID_TANK_ITEM = ITEMS.register(
            "creative_fluid_tank", () -> new FluidTankItem(CREATIVE_FLUID_TANK.get(), new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    // Block entities
    public static final RegistryObject<BlockEntityType<LogisticsCableBlockEntity>> LOGISTICS_CABLE_BE =
            BLOCK_ENTITIES.register("logistics_cable", () ->
                    BlockEntityType.Builder.of(LogisticsCableBlockEntity::new, ITEM_CABLE.get(), FLUID_CABLE.get()).build(null));

    public static final RegistryObject<BlockEntityType<FluidTankBlockEntity>> FLUID_TANK_BE =
            BLOCK_ENTITIES.register("fluid_tank", () ->
                    BlockEntityType.Builder.of(FluidTankBlockEntity::new, tanks().stream().map(RegistryObject::get)
                            .toArray(Block[]::new)).build(null));

    // Menus
    public static final RegistryObject<MenuType<FluidTankMenu>> FLUID_TANK_MENU =
            MENUS.register("fluid_tank_menu", () -> IForgeMenuType.create(FluidTankMenu::new));

    private VoltaicLogistics() {
    }

    private static BlockBehaviour.Properties cableProperties() {
        return BlockBehaviour.Properties.of()
                .strength(0.8F, 2.0F)
                .sound(SoundType.METAL)
                .noOcclusion();
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        MENUS.register(modEventBus);
        modEventBus.addListener(VoltaicLogistics::addToCreativeTab);

        MinecraftForge.EVENT_BUS.addListener((TickEvent.LevelTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level) {
                LogisticsNetworkManager.tickAll(level);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((LevelEvent.Unload event) -> {
            if (event.getLevel() instanceof ServerLevel level) {
                LogisticsNetworkManager.remove(level);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> LogisticsNetworkManager.clearAll());
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (VoltaicCore.VOLTAIC_TAB.getKey().equals(event.getTabKey())) {
            for (RegistryObject<FluidTankBlock> tank : tanks()) event.accept(tank.get());
            event.accept(ITEM_CABLE.get());
            event.accept(FLUID_CABLE.get());
        }
    }
}
