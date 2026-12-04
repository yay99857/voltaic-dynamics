package com.voltaicdynamics.gametest;

import static com.voltaicdynamics.gametest.GameTestSupport.*;

import com.voltaicdynamics.VoltaicConfig;
import com.voltaicdynamics.VoltaicDynamics;
import com.voltaicdynamics.logistics.FluidTankBlockEntity;
import com.voltaicdynamics.logistics.FluidTankTier;
import com.voltaicdynamics.logistics.VoltaicLogistics;
import com.voltaicdynamics.machines.ElectricFurnaceBlockEntity;
import com.voltaicdynamics.machines.MachineTier;
import com.voltaicdynamics.machines.VoltaicMachines;
import com.voltaicdynamics.power.AccumulatorBlockEntity;
import com.voltaicdynamics.power.VoltaicPower;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

import static com.voltaicdynamics.gametest.GameTestSupport.EMPTY;
import static com.voltaicdynamics.gametest.GameTestSupport.power;

/** Higher tiers: Elite/Ultimate/Creative Accumulators, tank tiers and the Creative tank, machine tiers and installers. */
@GameTestHolder(VoltaicDynamics.MOD_ID)
@PrefixGameTestTemplate(false)
public class TierGameTests {
    /** The new Accumulator and tank tiers hold what the config says. */
    @GameTest(template = EMPTY)
    public static void tierCapacities(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 1, 1), VoltaicPower.ELITE_ACCUMULATOR.get());
        helper.setBlock(new BlockPos(2, 1, 1), VoltaicPower.ULTIMATE_ACCUMULATOR.get());
        AccumulatorBlockEntity elite = be(helper, new BlockPos(1, 1, 1));
        AccumulatorBlockEntity ultimate = be(helper, new BlockPos(2, 1, 1));
        assertEq(helper, elite.getEnergyCapacity(), VoltaicConfig.get(VoltaicConfig.ELITE_CELL_CAPACITY), "elite capacity");
        assertEq(helper, ultimate.getEnergyCapacity(), VoltaicConfig.get(VoltaicConfig.ULTIMATE_CELL_CAPACITY), "ultimate capacity");

        int basic = VoltaicConfig.get(VoltaicConfig.TANK_CAPACITY);
        int[] multipliers = {2, 4, 8};
        var tanks = List.of(VoltaicLogistics.ADVANCED_FLUID_TANK, VoltaicLogistics.ELITE_FLUID_TANK, VoltaicLogistics.ULTIMATE_FLUID_TANK);
        for (int i = 0; i < tanks.size(); i++) {
            BlockPos pos = new BlockPos(1 + i, 1, 3);
            helper.setBlock(pos, tanks.get(i).get());
            FluidTankBlockEntity tank = be(helper, pos);
            assertEq(helper, tank.getTank().getCapacity(), basic * multipliers[i], tanks.get(i).getId().getPath());
        }
        helper.succeed();
    }

    /** The Creative Accumulator stays full while it runs a furnace and fills a Basic Accumulator next to it. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void creativeAccumulatorNeverRunsOut(GameTestHelper helper) {
        BlockPos creativePos = new BlockPos(2, 1, 2);
        helper.setBlock(creativePos, VoltaicPower.CREATIVE_ACCUMULATOR.get());
        helper.setBlock(creativePos.east(), VoltaicMachines.ELECTRIC_FURNACE.get());
        helper.setBlock(creativePos.west(), VoltaicPower.BASIC_ACCUMULATOR.get());
        ElectricFurnaceBlockEntity furnace = be(helper, creativePos.east());
        furnace.getItemHandler(null).insertItem(ElectricFurnaceBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON, 16), false);
        AccumulatorBlockEntity creative = be(helper, creativePos);
        AccumulatorBlockEntity basic = be(helper, creativePos.west());

        IEnergyStorage storage = creative.getEnergyStorage(null);
        assertEq(helper, storage.extractEnergy(5_000, false), 5_000, "gives energy");
        assertEq(helper, storage.getEnergyStored(), Integer.MAX_VALUE, "still full after giving");
        assertEq(helper, storage.receiveEnergy(5_000, false), 5_000, "swallows energy");

        helper.succeedWhen(() -> {
            helper.assertTrue(furnace.getProgress() > 0, "the furnace runs on it");
            helper.assertTrue(basic.getEnergyStored() > 0, "it fills the Basic Accumulator");
            assertEq(helper, creative.getEnergyStored(), Integer.MAX_VALUE, "still full");
        });
    }

    /** The Creative tank: the first fluid fills it forever, more of it is voided, other fluids are refused, a clear resets it. */
    @GameTest(template = EMPTY)
    public static void creativeTankIsBottomless(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, VoltaicLogistics.CREATIVE_FLUID_TANK.get());
        FluidTankBlockEntity tank = be(helper, pos);
        helper.assertTrue(tank.getTier() == FluidTankTier.CREATIVE, "creative tier");
        IFluidHandler handler = tank.getFluidHandler(null);

        assertEq(helper, handler.fill(new FluidStack(Fluids.WATER, 1_000), IFluidHandler.FluidAction.EXECUTE), 1_000, "takes water");
        for (int i = 0; i < 100; i++) {
            FluidStack out = handler.drain(1_000, IFluidHandler.FluidAction.EXECUTE);
            helper.assertTrue(out.getFluid() == Fluids.WATER && out.getAmount() == 1_000, "bucket " + i + " gave " + out.getAmount());
        }
        assertEq(helper, tank.getTank().getFluidAmount(), Integer.MAX_VALUE, "still full after 100 buckets");
        assertEq(helper, handler.fill(new FluidStack(Fluids.WATER, 5_000), IFluidHandler.FluidAction.EXECUTE), 5_000, "voids more water");
        assertEq(helper, handler.fill(new FluidStack(Fluids.LAVA, 1_000), IFluidHandler.FluidAction.EXECUTE), 0, "refuses lava");

        helper.assertTrue(tank.clearCreative(), "clears");
        helper.assertTrue(tank.getTank().isEmpty(), "empty after clearing");
        assertEq(helper, handler.fill(new FluidStack(Fluids.LAVA, 1_000), IFluidHandler.FluidAction.EXECUTE), 1_000, "then takes lava");
        helper.assertTrue(tank.getFluid().getFluid() == Fluids.LAVA, "now lava");
        helper.succeed();
    }

    /** An Ultimate furnace smelts 8 at once at 8x FE/t; with 3 items it does 3; a nearly full output slot limits it. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void machineTierProcessesInParallel(GameTestHelper helper) {
        BlockPos power = new BlockPos(2, 1, 2);
        helper.setBlock(power, VoltaicPower.CREATIVE_ACCUMULATOR.get());
        BlockPos[] at = {power.east(), power.west(), power.north()};
        ElectricFurnaceBlockEntity[] furnaces = new ElectricFurnaceBlockEntity[3];
        int[] inputs = {8, 3, 8};
        for (int i = 0; i < 3; i++) {
            helper.setBlock(at[i], VoltaicMachines.ELECTRIC_FURNACE.get());
            furnaces[i] = be(helper, at[i]);
            furnaces[i].setTier(MachineTier.ULTIMATE);
            furnaces[i].getItemHandler(null).insertItem(ElectricFurnaceBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON, inputs[i]), false);
        }
        // The third one has room for only 2 more ingots.
        ((net.minecraftforge.items.IItemHandlerModifiable) furnaces[2].getMenuItemHandler())
                .setStackInSlot(ElectricFurnaceBlockEntity.SLOT_OUTPUT, new ItemStack(Items.IRON_INGOT, 62));
        int ticks = furnaces[0].getMaxProgress();

        helper.runAfterDelay(5, () -> {
            assertEq(helper, furnaces[0].activeEnergyPerTick(), furnaces[0].currentEnergyPerTick() * 8, "8x FE/t");
            assertEq(helper, furnaces[1].activeEnergyPerTick(), furnaces[1].currentEnergyPerTick() * 3, "3x FE/t");
        });
        helper.runAfterDelay(ticks + 10, () -> {
            assertEq(helper, output(furnaces[0]), 8, "ultimate: 8 ingots in one operation");
            assertEq(helper, output(furnaces[1]), 3, "3 raw iron: 3 ingots");
            assertEq(helper, output(furnaces[2]), 64, "output room for 2: 2 made");
            assertEq(helper, furnaces[2].getItemHandler(null).getStackInSlot(ElectricFurnaceBlockEntity.SLOT_INPUT).getCount(), 6,
                    "the rest stays in the input");
            helper.succeed();
        });
    }

    private static int output(ElectricFurnaceBlockEntity furnace) {
        ItemStack out = furnace.getItemHandler(null).getStackInSlot(ElectricFurnaceBlockEntity.SLOT_OUTPUT);
        return out.is(Items.IRON_INGOT) ? out.getCount() : -1;
    }

    /** Installers go one step at a time, are used up, and the broken machine keeps its tier. */
    @GameTest(template = EMPTY)
    public static void tierInstallersStepAndTierIsKept(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, VoltaicMachines.PULVERIZER.get());
        Player player = helper.makeMockPlayer();
        ItemStack elite = new ItemStack(VoltaicMachines.ELITE_TIER_INSTALLER.get());
        ItemStack advanced = new ItemStack(VoltaicMachines.ADVANCED_TIER_INSTALLER.get(), 2);

        helper.assertTrue(use(helper, player, elite, pos) == InteractionResult.FAIL, "elite on a basic machine fails");
        assertEq(helper, elite.getCount(), 1, "a failed install keeps the installer");
        use(helper, player, advanced, pos);
        var machine = (com.voltaicdynamics.machines.ProcessingMachineBlockEntity) be(helper, pos);
        helper.assertTrue(machine.getTier() == MachineTier.ADVANCED, "advanced now, is " + machine.getTier());
        assertEq(helper, advanced.getCount(), 1, "the installer is used up");
        helper.assertTrue(use(helper, player, advanced, pos) == InteractionResult.FAIL, "advanced twice fails");
        use(helper, player, elite, pos);
        helper.assertTrue(machine.getTier() == MachineTier.ELITE, "elite now");

        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(pos);
        List<ItemStack> drops = Block.getDrops(level.getBlockState(abs), level, abs, machine, player, new ItemStack(Items.IRON_PICKAXE));
        helper.assertTrue(drops.size() == 1 && com.voltaicdynamics.core.ModDataComponents.getMachineTier(drops.get(0)) == MachineTier.ELITE,
                "the dropped machine keeps its tier: " + drops);
        helper.succeed();
    }

    private static InteractionResult use(GameTestHelper helper, Player player, ItemStack stack, BlockPos pos) {
        BlockPos abs = helper.absolutePos(pos);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        UseOnContext context = new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false));
        return stack.getItem().onItemUseFirst(stack, context);
    }

    /** Items inserted mid-craft wait for the next operation instead of joining the one that is almost done. */
    @GameTest(template = EMPTY, timeoutTicks = 500)
    public static void ultimateMachineLocksBatchMidCraft(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, VoltaicMachines.ELECTRIC_FURNACE.get());
        ElectricFurnaceBlockEntity furnace = be(helper, pos);
        furnace.setTier(MachineTier.ULTIMATE);
        var items = furnace.getItemHandler(null);
        items.insertItem(ElectricFurnaceBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON), false);
        power(furnace, 20_000);
        int ticks = furnace.getMaxProgress();

        helper.runAfterDelay(15, () -> {
            helper.assertTrue(furnace.getProgress() > 10, "furnace did not start: " + furnace.getProgress());
            helper.assertTrue(items.insertItem(ElectricFurnaceBlockEntity.SLOT_INPUT,
                    new ItemStack(Items.RAW_IRON, 7), false).isEmpty(), "the extra raw iron was not accepted");
        });

        helper.runAfterDelay(ticks + 10, () -> {
            assertEq(helper, output(furnace), 1, "the first operation only smelted the item it started with");
            assertEq(helper, items.getStackInSlot(ElectricFurnaceBlockEntity.SLOT_INPUT).getCount(), 7,
                    "the extra items must wait in the input slot");
            helper.succeedWhen(() -> {
                assertEq(helper, output(furnace), 8, "the second operation did not smelt the rest");
                helper.assertTrue(items.getStackInSlot(ElectricFurnaceBlockEntity.SLOT_INPUT).isEmpty(), "raw iron left");
            });
        });
    }
}
