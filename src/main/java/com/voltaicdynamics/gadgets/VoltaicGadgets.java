package com.voltaicdynamics.gadgets;

import com.voltaicdynamics.VoltaicDynamics;
import com.voltaicdynamics.core.VoltaicCore;

import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Voltaic Gadgets: tools you carry (Pocket Accumulator, Voltaic Wrench). Depends only on Voltaic Core. */
public final class VoltaicGadgets {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, VoltaicDynamics.MOD_ID);

    public static final RegistryObject<PocketAccumulatorItem> POCKET_ACCUMULATOR = ITEMS.register("pocket_accumulator",
            () -> new PocketAccumulatorItem(new Item.Properties()));

    public static final RegistryObject<VoltaicWrenchItem> VOLTAIC_WRENCH = ITEMS.register("voltaic_wrench",
            () -> new VoltaicWrenchItem(new Item.Properties().stacksTo(1)));

    private VoltaicGadgets() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(VoltaicGadgets::addToCreativeTab);
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (VoltaicCore.VOLTAIC_TAB.getKey().equals(event.getTabKey())) {
            event.accept(POCKET_ACCUMULATOR.get());
            event.accept(VOLTAIC_WRENCH.get());
        }
    }
}
