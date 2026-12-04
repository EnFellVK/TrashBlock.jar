package com.whysosackrek.trashblock.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ContainerVoidBin extends Container {
    private final IInventory trashInventory = new InventoryBasic("VoidBin", false, 1);
    private final World world;
    private final int x;
    private final int y;
    private final int z;

    public ContainerVoidBin(EntityPlayer player, int x, int y, int z) {
        this.world = player.worldObj;
        this.x = x;
        this.y = y;
        this.z = z;

        addSlotToContainer(new Slot(trashInventory, 0, 80, 27) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return true;
            }

            @Override
            public boolean canTakeStack(EntityPlayer player) {
                return false;
            }

            @Override
            public void putStack(ItemStack stack) {
                super.putStack(null);
            }
        });

        IInventory inventory = player.inventory;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(inventory, col + row * 9 + 9,
                        8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(inventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        if (world == null || world.getTileEntity(x, y, z) == null) {
            return false;
        }
        return player.getDistanceSq(x + 0.5D, y + 0.5D, z + 0.5D) <= 64.0D;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        if (index <= 0 || index >= inventorySlots.size()) {
            return null;
        }
        Slot slot = (Slot) inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) {
            return null;
        }
        ItemStack removed = slot.getStack().copy();
        slot.putStack(null);
        slot.onSlotChanged();
        return removed;
    }

    public void layoutSlots(int guiWidth, int guiHeight) {
        ((Slot) inventorySlots.get(0)).xDisplayPosition = guiWidth / 2 - 11;
        ((Slot) inventorySlots.get(0)).yDisplayPosition = 25;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                Slot slot = (Slot) inventorySlots.get(1 + col + row * 9);
                slot.xDisplayPosition = guiWidth / 2 - 81 + col * 18;
                slot.yDisplayPosition = guiHeight - 82 + row * 18;
            }
        }
        for (int col = 0; col < 9; col++) {
            Slot slot = (Slot) inventorySlots.get(28 + col);
            slot.xDisplayPosition = guiWidth / 2 - 81 + col * 18;
            slot.yDisplayPosition = guiHeight - 24;
        }
    }
}
