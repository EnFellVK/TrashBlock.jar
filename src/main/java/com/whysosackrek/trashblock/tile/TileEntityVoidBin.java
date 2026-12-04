package com.whysosackrek.trashblock.tile;

import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import cpw.mods.fml.common.Loader;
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

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Optional.Interface(iface = "api.hbm.fluidmk2.IFluidStandardReceiverMK2", modid = "hbm")
public class TileEntityVoidBin extends TileEntity implements ISidedInventory, IFluidHandler, IFluidStandardReceiverMK2 {
    public static final int INVENTORY_SIZE = 8;
    public static final int FLUID_CAPACITY = 16 * 1000;
    private static final String NBT_ITEMS = "VoidBinItems";
    private static final String NBT_SLOT = "Slot";

    private final ItemStack[] inventory = new ItemStack[INVENTORY_SIZE];
    private final net.minecraftforge.fluids.FluidTank forgeTank =
            new net.minecraftforge.fluids.FluidTank(FLUID_CAPACITY);

    // One native HBM tank per fluid type: HBM networks are separated by FluidType.
    private FluidTank[] hbmTanks = new FluidTank[0];
    private final List<Object> hbmPorts = new ArrayList<Object>();
    private boolean hbmPortsInitialized;
    private boolean hbmPortsFailed;
    private boolean hbmLoaded = true;
    private Method hbmPortUpdate;
    private Method hbmPortSubscribe;
    private Method hbmPortDisable;

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (worldObj == null || worldObj.isRemote) {
            return;
        }

        if (Loader.isModLoaded("hbm")) {
            updateHbmCompatibility();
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

        for (FluidTank tank : hbmTanks) {
            if (tank.getFill() > 0) {
                tank.setFill(0);
                changed = true;
            }
        }

        if (changed) {
            markDirty();
        }
    }

    /*
     * HBM 1.7.10 uses TilePort/UNINOS ports in addition to IFluidReceiverMK2.
     * We create one input port for every registered HBM fluid type. Reflection
     * keeps HBM optional: the base VoidBin tile still loads without the mod.
     */
    @Optional.Method(modid = "hbm")
    private void updateHbmCompatibility() {
        if (!hbmPortsInitialized && !hbmPortsFailed) {
            initializeHbmPorts();
        }
        if (hbmPorts.isEmpty() || hbmPortUpdate == null || hbmPortSubscribe == null) {
            return;
        }
        try {
            for (Object port : hbmPorts) {
                hbmPortUpdate.invoke(port, worldObj);
                hbmPortSubscribe.invoke(port, worldObj);
            }
        } catch (Exception exception) {
            hbmPortsFailed = true;
            exception.printStackTrace();
            disableHbmPorts();
        }
    }

    @Optional.Method(modid = "hbm")
    private void initializeHbmPorts() {
        hbmPortsInitialized = true;
        try {
            Set<FluidType> types = new LinkedHashSet<FluidType>();
            addFluidTypes(types, Fluids.metaOrder);
            addFluidTypes(types, Fluids.customFluids);
            addFluidTypes(types, Fluids.foreignFluids);
            types.remove(Fluids.NONE);

            List<FluidTank> tanks = new ArrayList<FluidTank>();
            for (FluidType type : types) {
                if (type != null) {
                    tanks.add(new FluidTank(type, FLUID_CAPACITY));
                }
            }
            hbmTanks = tanks.toArray(new FluidTank[tanks.size()]);

            Class<?> portClass = Class.forName("com.hbm.tileentity.TilePort");
            Class<?> blockPosClass = Class.forName("com.hbm.util.fauxpointtwelve.BlockPos");
            Class<?> dirPosClass = Class.forName("com.hbm.util.fauxpointtwelve.DirPos");
            Constructor<?> blockPosConstructor = blockPosClass.getConstructor(
                    Integer.TYPE, Integer.TYPE, Integer.TYPE);
            Constructor<?> dirPosConstructor = dirPosClass.getConstructor(
                    Integer.TYPE, Integer.TYPE, Integer.TYPE, ForgeDirection.class);

            Object blockPos = blockPosConstructor.newInstance(xCoord, yCoord, zCoord);
            Object blockPosArray = Array.newInstance(blockPosClass, 1);
            Array.set(blockPosArray, 0, blockPos);

            ForgeDirection[] directions = ForgeDirection.VALID_DIRECTIONS;
            Object dirPosArray = Array.newInstance(dirPosClass, directions.length);
            for (int i = 0; i < directions.length; i++) {
                ForgeDirection direction = directions[i];
                Object connection = dirPosConstructor.newInstance(
                        xCoord + direction.offsetX,
                        yCoord + direction.offsetY,
                        zCoord + direction.offsetZ,
                        direction);
                Array.set(dirPosArray, i, connection);
            }

            Method setupOwner = portClass.getMethod("setupOwner", Object.class);
            Method setupPositions = portClass.getMethod("setupPositions", blockPosArray.getClass());
            Method setupConnections = portClass.getMethod("setupConnections", dirPosArray.getClass());
            Class<?> worldClass = Class.forName("net.minecraft.world.World");
            hbmPortUpdate = portClass.getMethod("update", worldClass);
            hbmPortSubscribe = portClass.getMethod("checkSubscribe", worldClass);
            hbmPortDisable = portClass.getMethod("disableIfPresent", worldClass);

            Method setupType = null;
            for (Method method : portClass.getMethods()) {
                if ("setupType".equals(method.getName()) && method.getParameterTypes().length == 1) {
                    setupType = method;
                    break;
                }
            }
            if (setupType == null) {
                throw new NoSuchMethodException("TilePort.setupType");
            }

            for (FluidTank tank : hbmTanks) {
                Object provider = tank.getTankType().getClass()
                        .getMethod("getNetworkProvider").invoke(tank.getTankType());
                if (provider == null) {
                    continue;
                }
                Object port = portClass.newInstance();
                setupOwner.invoke(port, this);
                setupType.invoke(port, provider);
                setupPositions.invoke(port, blockPosArray);
                setupConnections.invoke(port, dirPosArray);
                hbmPorts.add(port);
            }
        } catch (Exception exception) {
            hbmPortsFailed = true;
            exception.printStackTrace();
            disableHbmPorts();
        }
    }

    @Optional.Method(modid = "hbm")
    private void addFluidTypes(Set<FluidType> target, List<FluidType> source) {
        if (source != null) {
            target.addAll(source);
        }
    }

    @Optional.Method(modid = "hbm")
    private void disableHbmPorts() {
        if (hbmPortDisable == null || worldObj == null) {
            return;
        }
        for (Object port : hbmPorts) {
            try {
                hbmPortDisable.invoke(port, worldObj);
            } catch (Exception ignored) {
                // Continue disabling the remaining ports.
            }
        }
        hbmPorts.clear();
    }

    @Override
    public void invalidate() {
        hbmLoaded = false;
        if (Loader.isModLoaded("hbm")) {
            disableHbmPorts();
        }
        super.invalidate();
    }

    @Override
    public void onChunkUnload() {
        hbmLoaded = false;
        if (Loader.isModLoaded("hbm")) {
            disableHbmPorts();
        }
        super.onChunkUnload();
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

    @Optional.Method(modid = "hbm")
    @Override
    public FluidTank[] getAllTanks() {
        return hbmTanks;
    }

    @Optional.Method(modid = "hbm")
    @Override
    public FluidTank[] getReceivingTanks() {
        return hbmTanks;
    }

    @Optional.Method(modid = "hbm")
    @Override
    public boolean isLoaded() {
        return worldObj != null && !isInvalid() && hbmLoaded;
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
        for (FluidTank tank : hbmTanks) {
            tank.setFill(0);
        }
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
