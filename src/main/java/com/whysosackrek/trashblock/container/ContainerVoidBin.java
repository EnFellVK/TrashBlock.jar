package com.whysosackrek.trashblock.container;

import com.whysosackrek.trashblock.tile.TileEntityVoidBin;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ContainerVoidBin extends Container {
    private final TileEntityVoidBin tile;
    private final World world;
    private final int x;
    private final int y;
    private final int z;

    public ContainerVoidBin(EntityPlayer player, int x, int y, int z) {
        this.world = player.worldObj;
        this.x = x;
        this.y = y;
        this.z = z;
        TileEntityVoidBin found = world.getTileEntity(x, y, z) instanceof TileEntityVoidBin
                ? (TileEntityVoidBin) world.getTileEntity(x, y, z) : null;
        this.tile = found;

        addSlotToContainer(new Slot(tile, 0, 80, 27) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return true;
            }

            @Override
            public boolean canTakeStack(EntityPlayer player) {
                return false;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(player.inventory, col + row * 9 + 9,
                        8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(player.inventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile != null && tile.isUseableByPlayer(player)
                && world.getTileEntity(x, y, z) == tile;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        if (index <= 0 || index >= inventorySlots.size()) {
            return null;
        }
        Slot source = (Slot) inventorySlots.get(index);
        if (source == null || !source.getHasStack()) {
            return null;
        }
        ItemStack stack = source.getStack();
        ItemStack original = stack.copy();
        if (!mergeItemStack(stack, 0, 1, false)) {
            return null;
        }
        if (stack.stackSize <= 0) {
            source.putStack(null);
        } else {
            source.onSlotChanged();
        }
        return original;
    }

    public void layoutSlots(int guiWidth, int guiHeight) {
        ((Slot) inventorySlots.get(0)).xDisplayPosition = guiWidth / 2 - 11;
        ((Slot) inventorySlots.get(0)).yDisplayPosition = 28;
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
