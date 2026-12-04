package com.voltaicdynamics.logistics;

import com.voltaicdynamics.VoltaicConfig;
import com.voltaicdynamics.core.blockentity.VoltaicBlockEntity;
import com.voltaicdynamics.core.fluid.FluidContainerHelper;
import com.voltaicdynamics.core.sideconfig.IoMode;
import com.voltaicdynamics.core.sideconfig.SideConfig;
import com.voltaicdynamics.core.sideconfig.SideConfigHelper;
import com.voltaicdynamics.core.sideconfig.SideConfigurable;
import com.voltaicdynamics.core.sideconfig.SidedHandlers;
import com.voltaicdynamics.core.sideconfig.TransferType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Single-fluid tank. Keeps its fluid when broken, fills and empties buckets and other containers (right-click
 * or the GUI slots), shows the fluid level through the glass and can auto-eject from configured faces.
 */
public class FluidTankBlockEntity extends VoltaicBlockEntity implements MenuProvider, SideConfigurable {
    public static final int SLOT_IN = 0;
    public static final int SLOT_OUT = 1;
    private static final int SYNC_INTERVAL = 4;

    private final FluidTankTier tier;
    private final FluidTank tank;
    private final ItemStackHandler itemHandler = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            saveChanges();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == SLOT_IN && stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent();
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == SLOT_IN ? 1 : 64;
        }
    };
    /** Pipes: insert containers into the in slot, take them from the out slot. */
    private final IItemHandler automationHandler = new IItemHandler() {
        public int getSlots() {
            return 2;
        }

        public ItemStack getStackInSlot(int slot) {
            return itemHandler.getStackInSlot(slot);
        }

        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == SLOT_IN ? itemHandler.insertItem(slot, stack, simulate) : stack;
        }

        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == SLOT_OUT ? itemHandler.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        public int getSlotLimit(int slot) {
            return itemHandler.getSlotLimit(slot);
        }

        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == SLOT_IN && itemHandler.isItemValid(slot, stack);
        }
    };
    private final SideConfig sideConfig = SideConfig.builder()
            .add(TransferType.FLUID, List.of(IoMode.BOTH, IoMode.INPUT, IoMode.OUTPUT, IoMode.NONE), IoMode.BOTH, true, false)
            .add(TransferType.ITEM, List.of(IoMode.BOTH, IoMode.INPUT, IoMode.OUTPUT, IoMode.NONE), IoMode.BOTH, false, false)
            .build();
    private final SidedHandlers sided;
    private final SideConfigHelper.Neighbors neighbors = new SideConfigHelper.Neighbors(this);
    private boolean needsSync;
    private int lastComparator = -1;

    public FluidTankBlockEntity(BlockPos pos, BlockState state) {
        super(VoltaicLogistics.FLUID_TANK_BE.get(), pos, state);
        this.tier = state.getBlock() instanceof FluidTankBlock block ? block.getTier() : FluidTankTier.BASIC;
        this.tank = tier.isCreative() ? new CreativeFluidTank(this::tankChanged) : new FluidTank(tier.capacity()) {
            @Override
            protected void onContentsChanged() {
                tankChanged();
            }
        };
        this.sided = new SidedHandlers(this, automationHandler, tank, null);
    }

    /** Capacity of the basic tank in mB. */
    public static int capacity() {
        return FluidTankTier.BASIC.capacity();
    }

    private void tankChanged() {
        saveChanges();
        needsSync = true;
    }

    public FluidTankTier getTier() {
        return tier;
    }

    /** Empties a Creative tank so it can take another fluid; other tanks keep their fluid. */
    public boolean clearCreative() {
        if (!(tank instanceof CreativeFluidTank creative) || creative.isEmpty()) return false;
        creative.clear();
        return true;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, FluidTankBlockEntity tank) {
        tank.processContainers();
        if (tank.sideConfig.eject(TransferType.FLUID)) {
            SideConfigHelper.ejectFluid(tank, tank.neighbors, tank.tank, VoltaicConfig.get(VoltaicConfig.TANK_EJECT_RATE));
        }
        if (tank.needsSync && level.getGameTime() % SYNC_INTERVAL == 0) {
            tank.needsSync = false;
            level.sendBlockUpdated(pos, state, state, 2);
            int comparator = tank.getComparatorSignal();
            if (comparator != tank.lastComparator) {
                tank.lastComparator = comparator;
                level.updateNeighbourForOutputSignal(pos, state.getBlock());
            }
        }
    }

    /** Container in the in slot: empty it into the tank, or fill it from the tank when it is empty. */
    private void processContainers() {
        FluidContainerHelper.processContainerSlot(itemHandler, SLOT_IN, SLOT_OUT, tank, true);
    }

    public FluidStack getFluid() {
        return tank.getFluid();
    }

    public FluidTank getTank() {
        return tank;
    }

    public int getComparatorSignal() {
        if (tank.isEmpty()) return 0;
        return 1 + (int) ((long) tank.getFluidAmount() * 14 / Math.max(1, tank.getCapacity()));
    }

    @Nullable
    public IFluidHandler getFluidHandler(@Nullable Direction side) {
        return sided.fluids(side);
    }

    @Nullable
    public IItemHandler getItemHandler(@Nullable Direction side) {
        return sided.items(side);
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            IFluidHandler h = getFluidHandler(side);
            return h != null ? LazyOptional.of(() -> h).cast() : LazyOptional.empty();
        }
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            IItemHandler h = getItemHandler(side);
            return h != null ? LazyOptional.of(() -> h).cast() : LazyOptional.empty();
        }
        return super.getCapability(cap, side);
    }

    public IItemHandler getMenuItemHandler() {
        return itemHandler;
    }

    public void drops() {
        if (level != null && !level.isClientSide) {
            SimpleContainer inventory = new SimpleContainer(itemHandler.getSlots());
            for (int i = 0; i < itemHandler.getSlots(); i++) inventory.setItem(i, itemHandler.getStackInSlot(i));
            Containers.dropContents(level, worldPosition, inventory);
        }
    }

    @Override
    public SideConfig getSideConfig() {
        return sideConfig;
    }

    @Override
    public Direction getFacing() {
        return Direction.NORTH;
    }

    @Override
    public boolean hasFront() {
        return false;
    }

    @Override
    public void onSideConfigChanged() {
        SideConfigHelper.applyChange(this, sided);
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FluidTankMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Tank", tank.writeToNBT(new CompoundTag()));
        tag.put("Inventory", itemHandler.serializeNBT());
        tag.put("SideConfig", sideConfig.save());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Tank")) tank.readFromNBT(tag.getCompound("Tank"));
        if (tag.contains("Inventory")) itemHandler.deserializeNBT(tag.getCompound("Inventory"));
        if (tag.contains("SideConfig")) sideConfig.load(tag.getCompound("SideConfig"));
        sided.invalidate();
    }

    /** Only the fluid goes to clients (for the renderer). */
    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        tag.put("Tank", tank.writeToNBT(new CompoundTag()));
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
