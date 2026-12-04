package com.voltaicdynamics;

import com.voltaicdynamics.core.VoltaicCore;
import com.voltaicdynamics.gadgets.VoltaicGadgets;
import com.voltaicdynamics.generators.VoltaicGenerators;
import com.voltaicdynamics.logistics.VoltaicLogistics;
import com.voltaicdynamics.machines.VoltaicMachines;
import com.voltaicdynamics.power.VoltaicPower;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(VoltaicDynamics.MOD_ID)
public class VoltaicDynamics {
    public static final String MOD_ID = "voltaicdynamics";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public VoltaicDynamics() {
        LOGGER.info("Initializing Voltaic Dynamics");

        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, VoltaicConfig.SPEC);

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        // The order here is also the order of the creative tab.
        VoltaicCore.register(modEventBus);
        VoltaicGadgets.register(modEventBus);
        VoltaicGenerators.register(modEventBus);
        VoltaicMachines.register(modEventBus);
        VoltaicPower.register(modEventBus);
        VoltaicLogistics.register(modEventBus);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    /** Machine blocks need a pickaxe (see the mineable/pickaxe tag), otherwise they drop nothing. */
    public static BlockBehaviour.Properties machineProperties(float hardness, float resistance) {
        return BlockBehaviour.Properties.of()
                .strength(hardness, resistance)
                .sound(SoundType.METAL)
                .requiresCorrectToolForDrops();
    }
}
