package com.voltaicdynamics.core;

import com.voltaicdynamics.VoltaicDynamics;
import com.voltaicdynamics.core.blockentity.DeferredSaves;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class VoltaicCore {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, VoltaicDynamics.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, VoltaicDynamics.MOD_ID);

    // Ingots
    public static final RegistryObject<Item> VOLTAIC_INGOT = ITEMS.register("voltaic_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GALVANIC_ALLOY = ITEMS.register("galvanic_alloy", () -> new Item(new Item.Properties()));

    // Dusts (for ore processing, crushing and blending)
    public static final RegistryObject<Item> VOLTAIC_DUST = ITEMS.register("voltaic_dust", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> IRON_DUST = ITEMS.register("iron_dust", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> COPPER_DUST = ITEMS.register("copper_dust", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GOLD_DUST = ITEMS.register("gold_dust", () -> new Item(new Item.Properties()));

    // Components
    public static final RegistryObject<Item> THERMOPILE_CORE = ITEMS.register("thermopile_core", () -> new Item(new Item.Properties()));

    public static final RegistryObject<CreativeModeTab> VOLTAIC_TAB = CREATIVE_MODE_TABS.register("voltaic_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaicdynamics"))
                    .icon(VoltaicCore::tabIcon)
                    .displayItems((parameters, output) -> {
                        output.accept(VOLTAIC_INGOT.get());
                        output.accept(GALVANIC_ALLOY.get());
                        output.accept(VOLTAIC_DUST.get());
                        output.accept(IRON_DUST.get());
                        output.accept(COPPER_DUST.get());
                        output.accept(GOLD_DUST.get());
                        output.accept(THERMOPILE_CORE.get());
                    })
                    .build());

    private VoltaicCore() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        DeferredSaves.register();
    }

    private static ItemStack tabIcon() {
        Item icon = BuiltInRegistries.ITEM.get(VoltaicDynamics.id("basic_accumulator"));
        return new ItemStack(icon == Items.AIR ? VOLTAIC_INGOT.get() : icon);
    }
}
