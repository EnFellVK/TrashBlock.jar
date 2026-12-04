package com.whysosackrek.trashblock.tile;

import cpw.mods.fml.common.Optional;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import api.hbm.fluidmk2.IFluidReceiverMK2;

@Optional.Interface(iface = "api.hbm.fluidmk2.IFluidReceiverMK2", modid = "hbm")
public class TileEntityVoidBin extends TileEntity implements IFluidHandler, IFluidReceiverMK2 {
    public static final int MAX_MILLIBUCKETS_PER_TICK = 1000;
    private long lastFluidTick = Long.MIN_VALUE;
    private int acceptedThisTick;

    private int getRemainingCapacity() {
        if (worldObj == null || worldObj.isRemote) return 0;
        long tick = worldObj.getTotalWorldTime();
        if (lastFluidTick != tick) {
            lastFluidTick = tick;
            acceptedThisTick = 0;
        }
        return Math.max(0, MAX_MILLIBUCKETS_PER_TICK - acceptedThisTick);
    }

    private int acceptFluid(long amount, boolean commit) {
        int accepted = (int) Math.min(Math.max(0L, amount), (long) getRemainingCapacity());
        if (commit && accepted > 0) acceptedThisTick += accepted;
        return accepted;
    }

    @Override
    public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
        if (resource == null || resource.getFluid() == null || resource.amount <= 0) return 0;
        return acceptFluid(resource.amount, doFill);
    }

    @Override
    public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) { return null; }

    @Override
    public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) { return null; }

    @Override
    public boolean canFill(ForgeDirection from, Fluid fluid) { return fluid != null; }

    @Override
    public boolean canDrain(ForgeDirection from, Fluid fluid) { return false; }

    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection from) {
        return new FluidTankInfo[] { new FluidTankInfo((FluidStack) null, MAX_MILLIBUCKETS_PER_TICK) };
    }

    // HBM NTM 1.0.27_X5896 native FluidNetMK2 receiver API.
    @Optional.Method(modid = "hbm")
    @Override
    public FluidTank[] getAllTanks() {
        return FluidTank.EMPTY_ARRAY;
    }

    @Optional.Method(modid = "hbm")
    @Override
    public long getDemand(FluidType type, int pressure) {
        return getRemainingCapacity();
    }

    @Optional.Method(modid = "hbm")
    @Override
    public int[] getReceivingPressureRange(FluidType type) {
        return new int[] { 0, 5 };
    }

    @Optional.Method(modid = "hbm")
    @Override
    public long transferFluid(FluidType type, int pressure, long amount) {
        return acceptFluid(amount, true);
    }

    @Optional.Method(modid = "hbm")
    @Override
    public boolean canConnect(FluidType type, ForgeDirection direction) {
        return type != null && direction != null && direction != ForgeDirection.UNKNOWN;
    }

    @Optional.Method(modid = "hbm")
    @Override
    public boolean isLoaded() {
        return worldObj != null && !isInvalid();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        lastFluidTick = Long.MIN_VALUE;
        acceptedThisTick = 0;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
    }
}