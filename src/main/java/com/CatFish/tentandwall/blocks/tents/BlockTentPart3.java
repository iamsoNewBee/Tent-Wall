// BlockTentPart2.java
package com.CatFish.tentandwall.blocks.tents;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.CatFish.tentandwall.blocks.base.BlockTentPartBase;
import com.CatFish.tentandwall.tileentities.TileEntityTentPart;

public class BlockTentPart3 extends BlockTentPartBase {

    public static final BlockTentPart3 INSTANCE = new BlockTentPart3();

    private BlockTentPart3() {
        setBlockName("tentPart3");
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntityTentPart();
    }
}
