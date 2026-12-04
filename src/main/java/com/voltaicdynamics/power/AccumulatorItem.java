package com.voltaicdynamics.power;

import com.voltaicdynamics.core.energy.CreativeEnergyStorage;
import com.voltaicdynamics.core.energy.ItemEnergyStorage;
import com.voltaicdynamics.core.item.EnergyBarHelper;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Accumulator as an item: shows the charge it carries after being broken. */
public class AccumulatorItem extends BlockItem {
    private final AccumulatorBlock cell;

    public AccumulatorItem(AccumulatorBlock block, Properties properties) {
        super(block, properties.stacksTo(1));
        this.cell = block;
    }

    public int getCapacity() {
        return cell.getTier().capacity();
    }

    public int getTransfer() {
        return cell.getTier().transfer();
    }

    public AccumulatorTier getTier() {
        return cell.getTier();
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        LazyOptional<IEnergyStorage> cap = LazyOptional.of(() -> getTier().isCreative()
                ? new CreativeEnergyStorage(getTransfer())
                : new ItemEnergyStorage(stack, getCapacity(), getTransfer()));
        return new ICapabilityProvider() {
            @Override
            public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
                return capability == ForgeCapabilities.ENERGY ? cap.cast() : LazyOptional.empty();
            }
        };
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getTier().isCreative() || EnergyBarHelper.getEnergy(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return getTier().isCreative() ? 13 : EnergyBarHelper.barWidth(stack, getCapacity());
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return EnergyBarHelper.BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (!getTier().isCreative()) EnergyBarHelper.addTooltip(stack, getCapacity(), tooltip, cell.getTier().color());
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
