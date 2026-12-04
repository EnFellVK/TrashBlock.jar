package com.whysosackrek.trashblock.proxy;

import com.whysosackrek.trashblock.client.GuiVoidBin;
import com.whysosackrek.trashblock.container.ContainerVoidBin;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class ClientProxy extends CommonProxy {
    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id != 0 || world.getTileEntity(x, y, z) == null) {
            return null;
        }
        return new GuiVoidBin(new ContainerVoidBin(player, x, y, z));
    }
}
