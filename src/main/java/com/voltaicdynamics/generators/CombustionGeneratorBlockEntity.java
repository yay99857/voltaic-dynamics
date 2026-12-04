package com.voltaicdynamics.generators;

import com.voltaicdynamics.core.blockentity.VoltaicBlockEntity;
import com.voltaicdynamics.VoltaicConfig;
import com.voltaicdynamics.core.energy.VoltaicEnergyStorage;
import com.voltaicdynamics.core.sideconfig.IoMode;
import com.voltaicdynamics.core.sideconfig.SideConfig;
import com.voltaicdynamics.core.sideconfig.SideConfigHelper;
import com.voltaicdynamics.core.sideconfig.SideConfigurable;
import com.voltaicdynamics.core.sideconfig.SidedHandlers;
import com.voltaicdynamics.core.sideconfig.TransferType;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CombustionGeneratorBlockEntity extends VoltaicBlockEntity implements MenuProvider, SideConfigurable {
    /** FE/t pushed out to neighbours. */
    public static final int MAX_OUTPUT = 400;

    private final VoltaicEnergyStorage energyStorage;
    private final SideConfigHelper.Neighbors neighbors = new SideConfigHelper.Neighbors(this);
    private final SideConfig sideConfig = SideConfig.builder()
            .add(TransferType.ITEM, List.of(IoMode.BOTH, IoMode.INPUT, IoMode.OUTPUT, IoMode.NONE), IoMode.BOTH, true, false)
            .add(TransferType.ENERGY, List.of(IoMode.OUTPUT, IoMode.NONE), IoMode.OUTPUT, true, true)
            .build();
    private SidedHandlers sided;

    private final ItemStackHandler itemHandler = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            saveChanges();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return burnTimeOf(stack) > 0;
        }
    };

    /** Pipes may insert fuel, and may only take out what is not fuel (the empty bucket left by lava). */
    private final IItemHandler automationHandler = new IItemHandler() {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return itemHandler.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return itemHandler.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (burnTimeOf(itemHandler.getStackInSlot(slot)) > 0) return ItemStack.EMPTY;
            return itemHandler.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return itemHandler.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return itemHandler.isItemValid(slot, stack);
        }
    };

    private int burnTime = 0;
    private int maxBurnTime = 0;
    private int currentRate = 0;

    public CombustionGeneratorBlockEntity(BlockPos pos, BlockState blockState) {
        super(VoltaicGenerators.COMBUSTION_GENERATOR_BE.get(), pos, blockState);
        this.energyStorage = new VoltaicEnergyStorage(VoltaicConfig.get(VoltaicConfig.COMBUSTION_CAPACITY),
                0, MAX_OUTPUT, this::saveChanges);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CombustionGeneratorBlockEntity entity) {
        int rate = VoltaicConfig.get(VoltaicConfig.COMBUSTION_GENERATION);
        boolean hasRoom = entity.energyStorage.getSpace() >= rate;

        // Only start a new item when the buffer can take a full tick of output,
        // and pause (keeping the fuel's remaining time) while the buffer is full.
        if (entity.burnTime <= 0 && hasRoom) {
            entity.consumeFuel(level);
        }

        boolean generating = false;
        if (entity.burnTime > 0 && hasRoom) {
            entity.burnTime--;
            entity.energyStorage.generateEnergy(rate);
            generating = true;
        }
        entity.currentRate = generating ? rate : 0;

        if (state.getValue(BlockStateProperties.LIT) != generating) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, generating), 3);
        }

        int maxOut = Math.max(MAX_OUTPUT, rate * 4);
        entity.energyStorage.setMaxExtract(maxOut);
        if (entity.sideConfig.eject(TransferType.ENERGY)) {
            SideConfigHelper.ejectEnergy(entity, entity.neighbors, entity.energyStorage, maxOut, false);
        }
        if (entity.sideConfig.eject(TransferType.ITEM) && Math.floorMod(level.getGameTime() + pos.asLong(), 10) == 0) {
            SideConfigHelper.ejectItems(entity, entity.neighbors, entity.automationHandler, new int[]{0}, 16);
        }
    }

    private void consumeFuel(Level level) {
        ItemStack fuel = itemHandler.getStackInSlot(0);
        int fuelBurn = burnTimeOf(fuel);
        if (fuelBurn <= 0) return;

        ItemStack remainder = fuel.getCraftingRemainingItem();
        int scaled = Math.max(1, (int) Math.round(fuelBurn * VoltaicConfig.get(VoltaicConfig.COMBUSTION_BURN_TIME_MULTIPLIER)));
        maxBurnTime = scaled;
        burnTime = scaled;
        if (fuel.getCount() == 1) {
            // Lava bucket -> empty bucket stays in the slot, like a vanilla furnace.
            itemHandler.setStackInSlot(0, remainder);
        } else {
            itemHandler.extractItem(0, 1, false);
            if (!remainder.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                        worldPosition.getZ() + 0.5, remainder);
            }
        }
        saveChanges();
    }

    private static int burnTimeOf(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        return ForgeHooks.getBurnTime(stack, RecipeType.SMELTING);
    }

    public void drops() {
        if (level != null && !level.isClientSide) {
            SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
            for (int i = 0; i < itemHandler.getSlots(); i++) {
                inventory.setItem(i, itemHandler.getStackInSlot(i));
            }
            Containers.dropContents(level, worldPosition, inventory);
        }
    }

    private SidedHandlers sided() {
        if (sided == null) sided = new SidedHandlers(this, automationHandler, null, energyStorage);
        return sided;
    }

    @Nullable
    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        return sided().energy(side);
    }

    @Nullable
    public IItemHandler getItemHandler(@Nullable Direction side) {
        return sided().items(side);
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ENERGY) {
            IEnergyStorage h = getEnergyStorage(side);
            return h != null ? LazyOptional.of(() -> h).cast() : LazyOptional.empty();
        }
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            IItemHandler h = getItemHandler(side);
            return h != null ? LazyOptional.of(() -> h).cast() : LazyOptional.empty();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public SideConfig getSideConfig() {
        return sideConfig;
    }

    @Override
    public Direction getFacing() {
        return getBlockState().getValue(CombustionGeneratorBlock.FACING);
    }

    @Override
    public void onSideConfigChanged() {
        SideConfigHelper.applyChange(this, sided());
    }

    /** Unrestricted handler for the GUI slot, so players can take the empty bucket or fuel back. */
    public IItemHandler getMenuItemHandler() {
        return itemHandler;
    }

    public int getEnergyStored() {
        return energyStorage.getEnergyStored();
    }

    public int getBurnTime() {
        return burnTime;
    }

    public int getEnergyCapacity() {
        return energyStorage.getMaxEnergyStored();
    }

    public int getMaxBurnTime() {
        return maxBurnTime;
    }

    /** FE/t produced this tick (0 when idle or full). Shown by the Jade integration. */
    public int getCurrentRate() {
        return currentRate;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.voltaicdynamics.combustion_generator");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CombustionGeneratorMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", itemHandler.serializeNBT());
        tag.put("Energy", energyStorage.saveTag());
        tag.putInt("BurnTime", burnTime);
        tag.putInt("MaxBurnTime", maxBurnTime);
        tag.put("SideConfig", sideConfig.save());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Inventory")) itemHandler.deserializeNBT(tag.getCompound("Inventory"));
        if (tag.contains("Energy")) energyStorage.loadTag(tag.getCompound("Energy"));
        burnTime = tag.getInt("BurnTime");
        maxBurnTime = tag.getInt("MaxBurnTime");
        if (tag.contains("SideConfig")) sideConfig.load(tag.getCompound("SideConfig"));
        sided().invalidate();
    }
}
