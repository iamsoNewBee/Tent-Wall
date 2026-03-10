// BlockTentPart2.java
package com.CatFish.tentandwall.blocks.tents;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.CatFish.tentandwall.blocks.base.BlockTentPartBase;
import com.CatFish.tentandwall.tileentities.TileEntityTentPart;

public class BlockTentPart4 extends BlockTentPartBase {

    public static final BlockTentPart4 INSTANCE = new BlockTentPart4();

    private BlockTentPart4() {
        setBlockName("tentPart4");
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntityTentPart();
    }
}
