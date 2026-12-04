package com.whysosackrek.trashblock;

import com.whysosackrek.trashblock.block.BlockVoidBin;
import com.whysosackrek.trashblock.block.ItemBlockVoidBin;
import com.whysosackrek.trashblock.client.GuiHandler;
import com.whysosackrek.trashblock.proxy.CommonProxy;
import com.whysosackrek.trashblock.tile.TileEntityVoidBin;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

@Mod(modid = TrashBlockMod.MODID, name = TrashBlockMod.NAME, version = TrashBlockMod.VERSION,
        acceptedMinecraftVersions = "[1.7.10]")
public class TrashBlockMod {
    public static final String MODID = "trashblock";
    public static final String NAME = "TrashBlock";
    public static final String VERSION = "1.0.0";

    @Mod.Instance(MODID)
    public static TrashBlockMod instance;

    @SidedProxy(clientSide = "com.whysosackrek.trashblock.proxy.ClientProxy",
            serverSide = "com.whysosackrek.trashblock.proxy.CommonProxy")
    public static CommonProxy proxy;

    public static Block voidBin;

    public static final CreativeTabs TAB = new CreativeTabs("trashblock") {
        @Override
        public Item getTabIconItem() {
            return Item.getItemFromBlock(voidBin);
        }
    };

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        voidBin = new BlockVoidBin();
        GameRegistry.registerBlock(voidBin, ItemBlockVoidBin.class, "void_bin");
        GameRegistry.registerTileEntity(TileEntityVoidBin.class, "trashblock.VoidBin");
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
        GameRegistry.addRecipe(new ItemStack(voidBin),
                "ICI", "IHI", "IEI",
                'I', Items.iron_ingot,
                'C', Blocks.chest,
                'H', Blocks.hopper,
                'E', Items.ender_pearl);
    }
}
