package com.voltaicdynamics.machines;

import com.voltaicdynamics.VoltaicDynamics;
import com.voltaicdynamics.core.VoltaicCore;
import com.voltaicdynamics.machines.recipe.ModRecipes;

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

/** Machines that turn FE into processing: Electric Furnace, Alloy Smelter, Pulverizer and their recipe types. */
public final class VoltaicMachines {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, VoltaicDynamics.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, VoltaicDynamics.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, VoltaicDynamics.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, VoltaicDynamics.MOD_ID);

    // Blocks
    public static final RegistryObject<ElectricFurnaceBlock> ELECTRIC_FURNACE = BLOCKS.register(
            "electric_furnace",
            () -> new ElectricFurnaceBlock(VoltaicDynamics.machineProperties(3.5F, 6.0F)
                    .lightLevel(state -> state.getValue(ElectricFurnaceBlock.LIT) ? 10 : 0)));

    public static final RegistryObject<AlloySmelterBlock> ALLOY_SMELTER = BLOCKS.register(
            "alloy_smelter",
            () -> new AlloySmelterBlock(VoltaicDynamics.machineProperties(3.5F, 6.0F)
                    .lightLevel(state -> state.getValue(AlloySmelterBlock.LIT) ? 10 : 0)));

    public static final RegistryObject<PulverizerBlock> PULVERIZER = BLOCKS.register(
            "pulverizer",
            () -> new PulverizerBlock(VoltaicDynamics.machineProperties(3.5F, 6.0F)
                    .lightLevel(state -> state.getValue(PulverizerBlock.LIT) ? 6 : 0)));

    // Block items
    public static final RegistryObject<Item> ELECTRIC_FURNACE_ITEM = ITEMS.register(
            "electric_furnace", () -> new BlockItem(ELECTRIC_FURNACE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ALLOY_SMELTER_ITEM = ITEMS.register(
            "alloy_smelter", () -> new BlockItem(ALLOY_SMELTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> PULVERIZER_ITEM = ITEMS.register(
            "pulverizer", () -> new BlockItem(PULVERIZER.get(), new Item.Properties()));

    // Upgrades
    public static final RegistryObject<UpgradeItem> SPEED_UPGRADE = ITEMS.register("speed_upgrade",
            () -> new UpgradeItem(UpgradeItem.Type.SPEED, new Item.Properties()));
    public static final RegistryObject<UpgradeItem> EFFICIENCY_UPGRADE = ITEMS.register("efficiency_upgrade",
            () -> new UpgradeItem(UpgradeItem.Type.EFFICIENCY, new Item.Properties()));

    // Tier Installers: raise a machine one tier in place
    public static final RegistryObject<TierInstallerItem> ADVANCED_TIER_INSTALLER = ITEMS.register("advanced_tier_installer",
            () -> new TierInstallerItem(MachineTier.ADVANCED, new Item.Properties()));
    public static final RegistryObject<TierInstallerItem> ELITE_TIER_INSTALLER = ITEMS.register("elite_tier_installer",
            () -> new TierInstallerItem(MachineTier.ELITE, new Item.Properties()));
    public static final RegistryObject<TierInstallerItem> ULTIMATE_TIER_INSTALLER = ITEMS.register("ultimate_tier_installer",
            () -> new TierInstallerItem(MachineTier.ULTIMATE, new Item.Properties().fireResistant()));

    // Block entities
    public static final RegistryObject<BlockEntityType<ElectricFurnaceBlockEntity>> ELECTRIC_FURNACE_BE =
            BLOCK_ENTITIES.register("electric_furnace", () ->
                    BlockEntityType.Builder.of(ElectricFurnaceBlockEntity::new, ELECTRIC_FURNACE.get()).build(null));

    public static final RegistryObject<BlockEntityType<AlloySmelterBlockEntity>> ALLOY_SMELTER_BE =
            BLOCK_ENTITIES.register("alloy_smelter", () ->
                    BlockEntityType.Builder.of(AlloySmelterBlockEntity::new, ALLOY_SMELTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<PulverizerBlockEntity>> PULVERIZER_BE =
            BLOCK_ENTITIES.register("pulverizer", () ->
                    BlockEntityType.Builder.of(PulverizerBlockEntity::new, PULVERIZER.get()).build(null));

    // Menus
    public static final RegistryObject<MenuType<ElectricFurnaceMenu>> ELECTRIC_FURNACE_MENU =
            MENUS.register("electric_furnace_menu", () -> IForgeMenuType.create(ElectricFurnaceMenu::new));

    public static final RegistryObject<MenuType<AlloySmelterMenu>> ALLOY_SMELTER_MENU =
            MENUS.register("alloy_smelter_menu", () -> IForgeMenuType.create(AlloySmelterMenu::new));

    public static final RegistryObject<MenuType<PulverizerMenu>> PULVERIZER_MENU =
            MENUS.register("pulverizer_menu", () -> IForgeMenuType.create(PulverizerMenu::new));

    private VoltaicMachines() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        MENUS.register(modEventBus);
        ModRecipes.TYPES.register(modEventBus);
        ModRecipes.SERIALIZERS.register(modEventBus);
        modEventBus.addListener(VoltaicMachines::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (VoltaicCore.VOLTAIC_TAB.getKey().equals(event.getTabKey())) {
            event.accept(ELECTRIC_FURNACE.get());
            event.accept(ALLOY_SMELTER.get());
            event.accept(PULVERIZER.get());
            event.accept(SPEED_UPGRADE.get());
            event.accept(EFFICIENCY_UPGRADE.get());
            event.accept(ADVANCED_TIER_INSTALLER.get());
            event.accept(ELITE_TIER_INSTALLER.get());
            event.accept(ULTIMATE_TIER_INSTALLER.get());
        }
    }
}
