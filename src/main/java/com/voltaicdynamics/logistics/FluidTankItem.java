package com.voltaicdynamics.logistics;

import com.voltaicdynamics.core.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Tank item: shows and keeps the stored fluid (also exposed as an item fluid handler). */
public class FluidTankItem extends BlockItem {
    private final FluidTankTier tier;

    public FluidTankItem(FluidTankBlock block, Properties properties) {
        super(block, properties);
        this.tier = block.getTier();
    }

    public FluidTankTier getTier() {
        return tier;
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        if (tier.isCreative()) return super.initCapabilities(stack, nbt);
        return new FluidHandlerItemStack(stack, tier.capacity());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        FluidStack fluid = ModDataComponents.getFluid(stack);
        String capacity = String.format("%,d", tier.capacity());
        if (tier.isCreative()) {
            tooltip.add(fluid.isEmpty()
                    ? Component.translatable("tooltip.voltaicdynamics.fluid_tank.empty").withStyle(ChatFormatting.GRAY)
                    : Component.translatable("tooltip.voltaicdynamics.creative_tank.contents", fluid.getDisplayName())
                    .withStyle(tier.color()));
            tooltip.add(Component.translatable("tooltip.voltaicdynamics.creative_tank.desc").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.voltaicdynamics.side_config").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        if (fluid.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.voltaicdynamics.fluid_tank.empty").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.voltaicdynamics.fluid_tank.contents", fluid.getDisplayName(),
                    String.format("%,d", fluid.getAmount()), capacity)
                    .withStyle(tier.color()));
        }
        tooltip.add(Component.translatable("tooltip.voltaicdynamics.fluid_tank.desc", capacity)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.voltaicdynamics.side_config").withStyle(ChatFormatting.DARK_GRAY));
    }
}
