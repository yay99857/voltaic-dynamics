package com.voltaicdynamics.gadgets;

import com.voltaicdynamics.VoltaicConfig;
import com.voltaicdynamics.core.energy.ItemEnergyStorage;
import com.voltaicdynamics.core.item.EnergyBarHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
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

public class PocketAccumulatorItem extends Item {
    private static final EquipmentSlot[] CHARGED_SLOTS = {
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public PocketAccumulatorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static int capacity() {
        return VoltaicConfig.get(VoltaicConfig.CAPACITOR_CAPACITY);
    }

    public static int transfer() {
        return VoltaicConfig.get(VoltaicConfig.CAPACITOR_TRANSFER);
    }

    @Override
    public @Nullable ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        LazyOptional<IEnergyStorage> cap = LazyOptional.of(() -> new ItemEnergyStorage(stack, capacity(), transfer()));
        return new ICapabilityProvider() {
            @Override
            public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
                return capability == ForgeCapabilities.ENERGY ? cap.cast() : LazyOptional.empty();
            }
        };
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return EnergyBarHelper.barWidth(stack, capacity());
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return EnergyBarHelper.BAR_COLOR;
    }

    /** Charges the held items and worn armor; the per-tick transfer limit is shared between them. */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !(entity instanceof Player player)) return;

        IEnergyStorage self = stack.getCapability(ForgeCapabilities.ENERGY).orElse(null);
        if (self == null) return;
        int budget = self.extractEnergy(transfer(), true);
        if (budget <= 0) return;

        for (EquipmentSlot slot : CHARGED_SLOTS) {
            ItemStack target = player.getItemBySlot(slot);
            if (target.isEmpty() || target == stack || target.getItem() instanceof PocketAccumulatorItem) continue;
            IEnergyStorage targetEnergy = target.getCapability(ForgeCapabilities.ENERGY).orElse(null);
            if (targetEnergy == null || !targetEnergy.canReceive()) continue;
            int accepted = targetEnergy.receiveEnergy(budget, false);
            if (accepted > 0) {
                self.extractEnergy(accepted, false);
                budget -= accepted;
                if (budget <= 0) return;
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        EnergyBarHelper.addTooltip(stack, capacity(), tooltip, ChatFormatting.AQUA);
        tooltip.add(Component.translatable("tooltip.voltaicdynamics.pocket_accumulator.desc").withStyle(ChatFormatting.GRAY));
    }
}
