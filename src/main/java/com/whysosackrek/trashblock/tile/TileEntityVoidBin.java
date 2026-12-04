package com.whysosackrek.trashblock.tile;

import api.hbm.fluidmk2.IFluidReceiverMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;
import cpw.mods.fml.common.Optional;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

@Optional.Interface(iface = "api.hbm.fluidmk2.IFluidReceiverMK2", modid = "hbm")
public class TileEntityVoidBin extends TileEntity implements ISidedInventory, IFluidHandler, IFluidReceiverMK2 {
    public static final int INVENTORY_SIZE = 8;
    public static final int FLUID_CAPACITY = 16 * 1000;
    private static final String NBT_ITEMS = "VoidBinItems";
    private static final String NBT_SLOT = "Slot";

    private final ItemStack[] inventory = new ItemStack[INVENTORY_SIZE];
    private final net.minecraftforge.fluids.FluidTank forgeTank =
            new net.minecraftforge.fluids.FluidTank(FLUID_CAPACITY);

    // Kept as Object so the TileEntity can still be loaded when HBM is absent.
    // These values are only accessed by @Optional methods while HBM is installed.
    private Object hbmFluidType;
    private int hbmFluidAmount;

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (worldObj == null || worldObj.isRemote) {
            return;
        }

        boolean changed = false;
        for (int i = 0; i < inventory.length; i++) {
            if (inventory[i] != null) {
                inventory[i] = null;
                changed = true;
            }
        }

        if (forgeTank.getFluidAmount() > 0) {
            forgeTank.setFluid(null);
            changed = true;
        }

        if (hbmFluidAmount > 0) {
            hbmFluidAmount = 0;
            changed = true;
        }

        if (changed) {
            markDirty();
        }
    }

    // Forge fluid API: a real 16-bucket buffer is filled by pipes and emptied each tick.
    @Override
    public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
        if (resource == null || resource.getFluid() == null || resource.amount <= 0) {
            return 0;
        }
        return forgeTank.fill(resource, doFill);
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
        return new FluidTankInfo[] { forgeTank.getInfo() };
    }

    // HBM NTM 1.0.27_X5896 FluidNetMK2 API.
    @Optional.Method(modid = "hbm")
    @Override
    public FluidTank[] getAllTanks() {
        FluidType type = (FluidType) hbmFluidType;
        if (type == null) {
            return FluidTank.EMPTY_ARRAY;
        }
        FluidTank tank = new FluidTank(type, FLUID_CAPACITY);
        tank.setFill(hbmFluidAmount);
        return new FluidTank[] { tank };
    }

    @Optional.Method(modid = "hbm")
    @Override
    public long getDemand(FluidType type, int pressure) {
        if (type == null || (hbmFluidType != null && hbmFluidType != type)) {
            return 0L;
        }
        return Math.max(0, FLUID_CAPACITY - hbmFluidAmount);
    }

    @Optional.Method(modid = "hbm")
    @Override
    public int[] getReceivingPressureRange(FluidType type) {
        return new int[] { 0, 5 };
    }

    @Optional.Method(modid = "hbm")
    @Override
    public long transferFluid(FluidType type, int pressure, long amount) {
        if (type == null || amount <= 0 || (hbmFluidType != null && hbmFluidType != type)) {
            return 0L;
        }
        hbmFluidType = type;
        int accepted = (int) Math.min(amount, Math.max(0, FLUID_CAPACITY - hbmFluidAmount));
        hbmFluidAmount += accepted;
        if (accepted > 0) {
            markDirty();
        }
        // HBM FluidNetMK2 expects the amount that could NOT be accepted.
        return amount - accepted;
    }

    @Optional.Method(modid = "hbm")
    @Override
    public boolean canConnect(FluidType type, ForgeDirection direction) {
        if (type == null || direction == null || direction == ForgeDirection.UNKNOWN) {
            return false;
        }
        if (hbmFluidType != null && hbmFluidType != type) {
            hbmFluidAmount = 0;
        }
        hbmFluidType = type;
        return true;
    }

    @Optional.Method(modid = "hbm")
    @Override
    public boolean isLoaded() {
        return worldObj != null && !isInvalid();
    }

    @Override
    public int getSizeInventory() {
        return inventory.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return slot >= 0 && slot < inventory.length ? inventory[slot] : null;
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        if (slot < 0 || slot >= inventory.length || inventory[slot] == null || amount <= 0) {
            return null;
        }
        ItemStack stack;
        if (inventory[slot].stackSize <= amount) {
            stack = inventory[slot];
            inventory[slot] = null;
        } else {
            stack = inventory[slot].splitStack(amount);
            if (inventory[slot].stackSize <= 0) {
                inventory[slot] = null;
            }
        }
        markDirty();
        return stack;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        if (slot < 0 || slot >= inventory.length) {
            return null;
        }
        ItemStack stack = inventory[slot];
        inventory[slot] = null;
        return stack;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (slot < 0 || slot >= inventory.length) {
            return;
        }
        inventory[slot] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) {
            stack.stackSize = getInventoryStackLimit();
        }
        markDirty();
    }

    @Override
    public String getInventoryName() {
        return "VoidBin";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {
        super.markDirty();
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return worldObj != null && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
                && player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public void openInventory() { }

    @Override
    public void closeInventory() { }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot >= 0 && slot < inventory.length && stack != null;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        int[] slots = new int[INVENTORY_SIZE];
        for (int i = 0; i < slots.length; i++) {
            slots[i] = i;
        }
        return slots;
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return false;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        for (int i = 0; i < inventory.length; i++) {
            inventory[i] = null;
        }
        NBTTagList items = tag.getTagList(NBT_ITEMS, 10);
        for (int i = 0; i < items.tagCount(); i++) {
            NBTTagCompound itemTag = items.getCompoundTagAt(i);
            int slot = itemTag.getByte(NBT_SLOT) & 255;
            if (slot >= 0 && slot < inventory.length) {
                inventory[slot] = ItemStack.loadItemStackFromNBT(itemTag);
            }
        }
        if (tag.hasKey("ForgeFluid")) {
            forgeTank.readFromNBT(tag.getCompoundTag("ForgeFluid"));
        } else {
            forgeTank.setFluid(null);
        }
        // The Cyclic-style buffer is intentionally emptied every server tick.
        hbmFluidAmount = 0;
        hbmFluidType = null;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagList items = new NBTTagList();
        for (int i = 0; i < inventory.length; i++) {
            if (inventory[i] != null) {
                NBTTagCompound itemTag = new NBTTagCompound();
                itemTag.setByte(NBT_SLOT, (byte) i);
                inventory[i].writeToNBT(itemTag);
                items.appendTag(itemTag);
            }
        }
        tag.setTag(NBT_ITEMS, items);
        NBTTagCompound fluidTag = new NBTTagCompound();
        forgeTank.writeToNBT(fluidTag);
        tag.setTag("ForgeFluid", fluidTag);
    }
}
