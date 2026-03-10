// BlockTentPart2.java
package com.CatFish.tentandwall.blocks.tents;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.CatFish.tentandwall.blocks.base.BlockTentPartBase;
import com.CatFish.tentandwall.tileentities.TileEntityTentPart;

public class BlockTentPart2 extends BlockTentPartBase {

    public static final BlockTentPart2 INSTANCE = new BlockTentPart2();

    private BlockTentPart2() {
        setBlockName("tentPart2");
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntityTentPart();
    }
}
