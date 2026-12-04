package com.whysosackrek.trashblock.block;

import com.whysosackrek.trashblock.TrashBlockMod;
import com.whysosackrek.trashblock.tile.TileEntityVoidBin;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockVoidBin extends BlockContainer {
    private static final Block.SoundType SILENT_SOUND = new Block.SoundType("random.click", 0.0F, 0.0F);

    public BlockVoidBin() {
        super(Material.iron);
        setBlockName("void_bin");
        setBlockTextureName(TrashBlockMod.MODID + ":void_bin");
        setHardness(3.5F);
        setResistance(10.0F);
        setStepSound(SILENT_SOUND);
        setCreativeTab(TrashBlockMod.TAB);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityVoidBin();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    int side, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            player.openGui(TrashBlockMod.instance, 0, world, x, y, z);
        }
        return true;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z,
                                EntityLivingBase placer, ItemStack stack) {
        world.setBlockMetadataWithNotify(x, y, z, stack.getItemDamage() & 3, 2);
    }

    @Override
    public int damageDropped(int metadata) {
        return metadata & 3;
    }

    @Override
    public boolean rotateBlock(World world, int x, int y, int z, ForgeDirection axis) {
        int meta = (world.getBlockMetadata(x, y, z) + 1) & 3;
        world.setBlockMetadataWithNotify(x, y, z, meta, 3);
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderType() {
        return 0;
    }
}
