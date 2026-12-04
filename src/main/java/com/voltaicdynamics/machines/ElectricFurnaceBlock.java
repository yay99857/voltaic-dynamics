package com.voltaicdynamics.machines;

import com.voltaicdynamics.VoltaicConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public class ElectricFurnaceBlock extends ProcessingMachineBlock {
    public ElectricFurnaceBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected Supplier<BlockEntityType<ElectricFurnaceBlockEntity>> blockEntityType() {
        return VoltaicMachines.ELECTRIC_FURNACE_BE;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.voltaicdynamics.electric_furnace.desc1",
                VoltaicConfig.get(VoltaicConfig.FURNACE_ENERGY_PER_TICK)).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.voltaicdynamics.electric_furnace.desc2",
                String.format("%.1f", VoltaicConfig.get(VoltaicConfig.FURNACE_TICKS_PER_ITEM) / 20.0)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.voltaicdynamics.side_config").withStyle(ChatFormatting.DARK_GRAY));
    }
}
