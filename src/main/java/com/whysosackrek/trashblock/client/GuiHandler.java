package com.whysosackrek.trashblock.client;

import com.whysosackrek.trashblock.TrashBlockMod;
import com.whysosackrek.trashblock.container.ContainerVoidBin;
import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class GuiHandler implements IGuiHandler {
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id != 0 || world.getTileEntity(x, y, z) == null) {
            return null;
        }
        return new ContainerVoidBin(player, x, y, z);
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return TrashBlockMod.proxy.getClientGuiElement(id, player, world, x, y, z);
    }
}
