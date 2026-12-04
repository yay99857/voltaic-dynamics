package com.voltaicdynamics.client;

import com.voltaicdynamics.VoltaicDynamics;
import com.voltaicdynamics.core.client.layout.ScreenLayouts;
import com.voltaicdynamics.generators.VoltaicGenerators;
import com.voltaicdynamics.generators.client.CombustionGeneratorScreen;
import com.voltaicdynamics.generators.client.FluidGeneratorScreen;
import com.voltaicdynamics.logistics.VoltaicLogistics;
import com.voltaicdynamics.logistics.client.FluidTankItemRendering;
import com.voltaicdynamics.logistics.client.FluidTankRenderer;
import com.voltaicdynamics.logistics.client.FluidTankScreen;
import com.voltaicdynamics.machines.VoltaicMachines;
import com.voltaicdynamics.machines.client.AlloySmelterScreen;
import com.voltaicdynamics.machines.client.ElectricFurnaceScreen;
import com.voltaicdynamics.machines.client.PulverizerScreen;
import com.voltaicdynamics.power.VoltaicPower;
import com.voltaicdynamics.power.client.AccumulatorScreen;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = VoltaicDynamics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(VoltaicLogistics.FLUID_TANK_BE.get(), FluidTankRenderer::new);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(VoltaicGenerators.COMBUSTION_GENERATOR_MENU.get(), CombustionGeneratorScreen::new);
            MenuScreens.register(VoltaicGenerators.FLUID_GENERATOR_MENU.get(), FluidGeneratorScreen::new);
            MenuScreens.register(VoltaicPower.ACCUMULATOR_MENU.get(), AccumulatorScreen::new);
            MenuScreens.register(VoltaicMachines.ELECTRIC_FURNACE_MENU.get(), ElectricFurnaceScreen::new);
            MenuScreens.register(VoltaicMachines.ALLOY_SMELTER_MENU.get(), AlloySmelterScreen::new);
            MenuScreens.register(VoltaicMachines.PULVERIZER_MENU.get(), PulverizerScreen::new);
            MenuScreens.register(VoltaicLogistics.FLUID_TANK_MENU.get(), FluidTankScreen::new);
            FluidTankItemRendering.registerFillProperty();
        });
    }

    /** Screen layouts (assets/<mod>/screens/*.json), reloaded with F3+T. */
    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(ScreenLayouts.INSTANCE);
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        FluidTankItemRendering.registerColors(event);
    }
}
