package com.voltaicdynamics.generators;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.voltaicdynamics.VoltaicDynamics;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * What a fluid is worth in the Fluid Generator: {@code energy_per_mb} FE for each mB burned, produced at
 * {@code rate} FE/t. Built-in default: lava (200 FE/mB at 80 FE/t). Datapacks can add or override fuels in
 * {@code data/<namespace>/voltaic_fluid_fuels/*.json}.
 */
public record FluidFuel(int energyPerMb, int rate) {
    private static final Gson GSON = new GsonBuilder().create();
    private static volatile Map<Fluid, FluidFuel> FUELS = defaultFuels();

    private static Map<Fluid, FluidFuel> defaultFuels() {
        Map<Fluid, FluidFuel> map = new HashMap<>();
        map.put(Fluids.LAVA, new FluidFuel(200, 80));
        return map;
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent event) ->
                event.addListener(new SimpleJsonResourceReloadListener(GSON, "voltaic_fluid_fuels") {
                    @Override
                    protected void apply(Map<ResourceLocation, JsonElement> entries, ResourceManager manager, ProfilerFiller profiler) {
                        Map<Fluid, FluidFuel> loaded = defaultFuels();
                        for (Map.Entry<ResourceLocation, JsonElement> entry : entries.entrySet()) {
                            if (!entry.getValue().isJsonObject()) continue;
                            JsonObject obj = entry.getValue().getAsJsonObject();
                            ResourceLocation fluidId = ResourceLocation.tryParse(GsonHelper.getAsString(obj, "fluid", ""));
                            if (fluidId == null) continue;
                            Fluid fluid = ForgeRegistries.FLUIDS.getValue(fluidId);
                            if (fluid == null || fluid == Fluids.EMPTY) continue;
                            int energyPerMb = Math.max(1, GsonHelper.getAsInt(obj, "energy_per_mb", 1));
                            int rate = Math.max(1, GsonHelper.getAsInt(obj, "rate", 1));
                            loaded.put(fluid, new FluidFuel(energyPerMb, rate));
                        }
                        FUELS = loaded;
                    }
                }));
    }

    @Nullable
    public static FluidFuel of(Fluid fluid) {
        return FUELS.get(fluid);
    }

    @Nullable
    public static FluidFuel of(FluidStack stack) {
        return stack.isEmpty() ? null : of(stack.getFluid());
    }
}
