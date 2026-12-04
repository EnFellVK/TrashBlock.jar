package com.whysosackrek.trashblock.tile;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

public class TileEntityVoidBin extends TileEntity implements IFluidHandler {
    public static final int MAX_MILLIBUCKETS_PER_TICK = 1000;
    private long lastFluidTick = Long.MIN_VALUE;
    private int acceptedThisTick;

    @Override
    public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
        if (resource == null || resource.getFluid() == null || resource.amount <= 0
                || worldObj == null || worldObj.isRemote) {
            return 0;
        }

        long currentTick = worldObj.getTotalWorldTime();
        if (lastFluidTick != currentTick) {
            lastFluidTick = currentTick;
            acceptedThisTick = 0;
        }

        int remaining = MAX_MILLIBUCKETS_PER_TICK - acceptedThisTick;
        int accepted = Math.min(resource.amount, Math.max(0, remaining));
        if (doFill && accepted > 0) {
            acceptedThisTick += accepted;
        }
        return accepted;
    }

    @Override
    public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
        return null;
    }

    @Override
    public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
        return null;
    }

    @Override
    public boolean canFill(ForgeDirection from, Fluid fluid) {
        return fluid != null;
    }

    @Override
    public boolean canDrain(ForgeDirection from, Fluid fluid) {
        return false;
    }

    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection from) {
        return new FluidTankInfo[] { new FluidTankInfo((FluidStack) null, MAX_MILLIBUCKETS_PER_TICK) };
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
