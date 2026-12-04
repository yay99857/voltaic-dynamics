package com.voltaicdynamics.datagen;

import com.voltaicdynamics.VoltaicDynamics;
import com.voltaicdynamics.core.ModDataComponents;
import com.voltaicdynamics.generators.VoltaicGenerators;
import com.voltaicdynamics.logistics.VoltaicLogistics;
import com.voltaicdynamics.machines.VoltaicMachines;
import com.voltaicdynamics.power.VoltaicPower;

import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyNbtFunction;
import net.minecraft.world.level.storage.loot.providers.nbt.ContextNbtProvider;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;

public class ModBlockLootProvider extends BlockLootSubProvider {
    public ModBlockLootProvider() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {
        dropSelf(VoltaicGenerators.THERMOELECTRIC_GENERATOR.get());
        dropSelf(VoltaicGenerators.COMBUSTION_GENERATOR.get());
        add(VoltaicMachines.ELECTRIC_FURNACE.get(), block -> keeping(block, "Tier", ModDataComponents.TIER_KEY));
        dropSelf(VoltaicPower.VOLTAIC_CABLE.get());
        add(VoltaicMachines.ALLOY_SMELTER.get(), block -> keeping(block, "Tier", ModDataComponents.TIER_KEY));
        add(VoltaicMachines.PULVERIZER.get(), block -> keeping(block, "Tier", ModDataComponents.TIER_KEY));
        dropSelf(VoltaicGenerators.FLUID_GENERATOR.get());
        dropSelf(VoltaicLogistics.ITEM_CABLE.get());
        dropSelf(VoltaicLogistics.FLUID_CABLE.get());
        for (var tank : VoltaicLogistics.tanks()) {
            add(tank.get(), block -> keeping(block, "Tank", ModDataComponents.FLUID_KEY));
        }
        add(VoltaicPower.BASIC_ACCUMULATOR.get(), this::cellKeepingEnergy);
        add(VoltaicPower.ADVANCED_ACCUMULATOR.get(), this::cellKeepingEnergy);
        add(VoltaicPower.ELITE_ACCUMULATOR.get(), this::cellKeepingEnergy);
        add(VoltaicPower.ULTIMATE_ACCUMULATOR.get(), this::cellKeepingEnergy);
        dropSelf(VoltaicPower.CREATIVE_ACCUMULATOR.get());
    }

    private LootTable.Builder cellKeepingEnergy(Block block) {
        return keeping(block, "Energy", ModDataComponents.ENERGY_KEY);
    }

    private LootTable.Builder keeping(Block block, String sourceTag, String targetTag) {
        return LootTable.lootTable().withPool(applyExplosionCondition(block, LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(block)
                        .apply(CopyNbtFunction.copyData(ContextNbtProvider.BLOCK_ENTITY)
                                .copy(sourceTag, targetTag)))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ForgeRegistries.BLOCKS.getValues().stream()
                .filter(block -> {
                    var key = ForgeRegistries.BLOCKS.getKey(block);
                    return key != null && key.getNamespace().equals(VoltaicDynamics.MOD_ID);
                })
                .toList();
    }
}
