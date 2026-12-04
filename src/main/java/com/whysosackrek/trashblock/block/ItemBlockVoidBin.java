package com.whysosackrek.trashblock.block;

import net.minecraft.item.ItemBlock;

public class ItemBlockVoidBin extends ItemBlock {
    public ItemBlockVoidBin(net.minecraft.block.Block block) {
        super(block);
        setHasSubtypes(true);
    }

    @Override
    public int getMetadata(int damage) {
        return damage & 3;
    }
}
