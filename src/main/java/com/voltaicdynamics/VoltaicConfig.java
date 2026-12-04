package com.voltaicdynamics;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Server config (per world, synced to clients). Every value has a safe default that is
 * returned while the config is not loaded yet (main menu, creative tab search, datagen).
 */
public final class VoltaicConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue THERMO_MAX_GENERATION;
    public static final ForgeConfigSpec.IntValue THERMO_CAPACITY;
    public static final ForgeConfigSpec.DoubleValue THERMO_WEAR_CHANCE;

    public static final ForgeConfigSpec.IntValue COMBUSTION_GENERATION;
    public static final ForgeConfigSpec.IntValue COMBUSTION_CAPACITY;
    public static final ForgeConfigSpec.DoubleValue COMBUSTION_BURN_TIME_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue FLUID_GEN_CAPACITY;
    public static final ForgeConfigSpec.IntValue FLUID_GEN_TANK;

    public static final ForgeConfigSpec.IntValue FURNACE_ENERGY_PER_TICK;
    public static final ForgeConfigSpec.IntValue FURNACE_TICKS_PER_ITEM;
    public static final ForgeConfigSpec.IntValue FURNACE_CAPACITY;

    public static final ForgeConfigSpec.IntValue ALLOY_ENERGY_PER_TICK;
    public static final ForgeConfigSpec.DoubleValue ALLOY_TIME_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue ALLOY_CAPACITY;
    public static final ForgeConfigSpec.IntValue PULVERIZER_ENERGY_PER_TICK;
    public static final ForgeConfigSpec.DoubleValue PULVERIZER_TIME_MULTIPLIER;
    public static final ForgeConfigSpec.IntValue PULVERIZER_CAPACITY;

    public static final ForgeConfigSpec.IntValue TANK_CAPACITY;
    public static final ForgeConfigSpec.IntValue TANK_EJECT_RATE;

    public static final ForgeConfigSpec.IntValue ITEM_CABLE_ITEMS;
    public static final ForgeConfigSpec.IntValue ITEM_CABLE_INTERVAL;
    public static final ForgeConfigSpec.IntValue FLUID_CABLE_RATE;

    public static final ForgeConfigSpec.IntValue BASIC_CELL_CAPACITY;
    public static final ForgeConfigSpec.IntValue BASIC_CELL_TRANSFER;
    public static final ForgeConfigSpec.IntValue ADVANCED_CELL_CAPACITY;
    public static final ForgeConfigSpec.IntValue ADVANCED_CELL_TRANSFER;
    public static final ForgeConfigSpec.IntValue ELITE_CELL_CAPACITY;
    public static final ForgeConfigSpec.IntValue ELITE_CELL_TRANSFER;
    public static final ForgeConfigSpec.IntValue ULTIMATE_CELL_CAPACITY;
    public static final ForgeConfigSpec.IntValue ULTIMATE_CELL_TRANSFER;
    public static final ForgeConfigSpec.IntValue CREATIVE_CELL_TRANSFER;

    public static final ForgeConfigSpec.IntValue ADVANCED_MACHINE_PARALLEL;
    public static final ForgeConfigSpec.IntValue ELITE_MACHINE_PARALLEL;
    public static final ForgeConfigSpec.IntValue ULTIMATE_MACHINE_PARALLEL;

    public static final ForgeConfigSpec.IntValue CABLE_TRANSFER;

    public static final ForgeConfigSpec.IntValue CAPACITOR_CAPACITY;
    public static final ForgeConfigSpec.IntValue CAPACITOR_TRANSFER;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.push("thermoelectric_generator");
        THERMO_MAX_GENERATION = b.comment("Maximum FE/t a single Thermoelectric Generator can produce.")
                .defineInRange("maxGeneration", 100, 1, 1_000_000);
        THERMO_CAPACITY = b.comment("Internal buffer in FE.")
                .defineInRange("capacity", 50_000, 1, Integer.MAX_VALUE);
        THERMO_WEAR_CHANCE = b.comment(
                        "Chance, checked once per second for every adjacent heat/cold block, that the block degrades",
                        "(lava -> obsidian, magma -> netherrack, blue ice -> packed ice -> ice -> water, snow melts).",
                        "Default 0.0003 means roughly one hour per block. Set to 0 for infinite free power.")
                .defineInRange("wearChance", 0.0003, 0.0, 1.0);
        b.pop();

        b.push("combustion_generator");
        COMBUSTION_GENERATION = b.comment("FE/t produced while burning fuel.")
                .defineInRange("generation", 40, 1, 32_000);
        COMBUSTION_CAPACITY = b.comment("Internal buffer in FE.")
                .defineInRange("capacity", 100_000, 1, Integer.MAX_VALUE);
        COMBUSTION_BURN_TIME_MULTIPLIER = b.comment("Multiplies each fuel's furnace burn time. With 0.5 a coal burns 800 ticks",
                        "at 40 FE/t = 32,000 FE, close to Thermal's Stirling Dynamo; 1.0 doubles every fuel.")
                .defineInRange("burnTimeMultiplier", 0.5, 0.01, 100.0);
        b.pop();

        b.push("fluid_generator");
        FLUID_GEN_CAPACITY = b.comment("Internal buffer in FE. The fuels and their FE/mB and FE/t are in the",
                        "voltaicdynamics:fluid_fuels data map (datapack), not here.")
                .defineInRange("capacity", 100_000, 1, Integer.MAX_VALUE);
        FLUID_GEN_TANK = b.comment("Fuel tank in mB.")
                .defineInRange("tankCapacity", 8_000, 1_000, Integer.MAX_VALUE);
        b.pop();

        b.push("electric_furnace");
        FURNACE_ENERGY_PER_TICK = b.comment("FE/t consumed while smelting.")
                .defineInRange("energyPerTick", 20, 0, 32_000);
        FURNACE_TICKS_PER_ITEM = b.comment("Ticks to smelt one item (a vanilla furnace takes 200).")
                .defineInRange("ticksPerItem", 100, 1, 32_000);
        FURNACE_CAPACITY = b.comment("Internal buffer in FE.")
                .defineInRange("capacity", 20_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("alloy_smelter");
        ALLOY_ENERGY_PER_TICK = b.comment("FE/t consumed while alloying.")
                .defineInRange("energyPerTick", 30, 0, 32_000);
        ALLOY_TIME_MULTIPLIER = b.comment("Multiplies the time of every alloying recipe (0.5 = twice as fast).")
                .defineInRange("timeMultiplier", 1.0, 0.01, 100.0);
        ALLOY_CAPACITY = b.comment("Internal buffer in FE.")
                .defineInRange("capacity", 20_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("pulverizer");
        PULVERIZER_ENERGY_PER_TICK = b.comment("FE/t consumed while crushing.")
                .defineInRange("energyPerTick", 20, 0, 32_000);
        PULVERIZER_TIME_MULTIPLIER = b.comment("Multiplies the time of every crushing recipe (0.5 = twice as fast).")
                .defineInRange("timeMultiplier", 1.0, 0.01, 100.0);
        PULVERIZER_CAPACITY = b.comment("Internal buffer in FE.")
                .defineInRange("capacity", 20_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("fluid_tank");
        TANK_CAPACITY = b.comment("Capacity of the basic Fluid Tank in mB (1 bucket = 1,000 mB).",
                        "Advanced, Elite and Ultimate tanks hold 2, 4 and 8 times as much.")
                .defineInRange("capacity", 32_000, 1_000, Integer.MAX_VALUE);
        TANK_EJECT_RATE = b.comment("mB/t pushed out of output faces when auto-eject is on.")
                .defineInRange("ejectRate", 1_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("item_cable");
        ITEM_CABLE_ITEMS = b.comment("Items each pulling connector moves per operation.")
                .defineInRange("itemsPerOperation", 16, 1, 64);
        ITEM_CABLE_INTERVAL = b.comment("Ticks between operations (10 = twice a second). Higher is lighter on the server.")
                .defineInRange("ticksPerOperation", 10, 1, 200);
        b.pop();

        b.push("fluid_cable");
        FLUID_CABLE_RATE = b.comment("mB/t each pulling connector moves.")
                .defineInRange("transferPerConnection", 1_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("energy_cells");
        BASIC_CELL_CAPACITY = b.defineInRange("basicCapacity", 1_000_000, 1, Integer.MAX_VALUE);
        BASIC_CELL_TRANSFER = b.defineInRange("basicTransfer", 2_000, 1, Integer.MAX_VALUE);
        ADVANCED_CELL_CAPACITY = b.defineInRange("advancedCapacity", 8_000_000, 1, Integer.MAX_VALUE);
        ADVANCED_CELL_TRANSFER = b.defineInRange("advancedTransfer", 10_000, 1, Integer.MAX_VALUE);
        ELITE_CELL_CAPACITY = b.defineInRange("eliteCapacity", 32_000_000, 1, Integer.MAX_VALUE);
        ELITE_CELL_TRANSFER = b.defineInRange("eliteTransfer", 32_000, 1, Integer.MAX_VALUE);
        ULTIMATE_CELL_CAPACITY = b.defineInRange("ultimateCapacity", 128_000_000, 1, Integer.MAX_VALUE);
        ULTIMATE_CELL_TRANSFER = b.defineInRange("ultimateTransfer", 128_000, 1, Integer.MAX_VALUE);
        CREATIVE_CELL_TRANSFER = b.comment("FE/t the Creative Accumulator gives out of each face (it never runs out).")
                .defineInRange("creativeTransfer", 1_000_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.comment("Items an Electric Furnace, Alloy Smelter or Pulverizer processes at once after a Tier Installer.",
                "FE/t rises by the same factor, so the energy per item stays the same.").push("machine_tiers");
        ADVANCED_MACHINE_PARALLEL = b.defineInRange("advancedParallel", 2, 1, 64);
        ELITE_MACHINE_PARALLEL = b.defineInRange("eliteParallel", 4, 1, 64);
        ULTIMATE_MACHINE_PARALLEL = b.defineInRange("ultimateParallel", 8, 1, 64);
        b.pop();

        b.push("energy_cable");
        CABLE_TRANSFER = b.comment("Max FE/t through each connection between the cable network and a block.")
                .defineInRange("transferPerConnection", 2_000, 1, Integer.MAX_VALUE);
        b.pop();

        b.push("pocket_capacitor");
        CAPACITOR_CAPACITY = b.defineInRange("capacity", 100_000, 1, Integer.MAX_VALUE);
        CAPACITOR_TRANSFER = b.comment("Max FE/t in and out, shared between all items it charges.")
                .defineInRange("transfer", 500, 1, Integer.MAX_VALUE);
        b.pop();

        SPEC = b.build();
    }

    private VoltaicConfig() {
    }

    public static int get(ForgeConfigSpec.IntValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static double get(ForgeConfigSpec.DoubleValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }
}
