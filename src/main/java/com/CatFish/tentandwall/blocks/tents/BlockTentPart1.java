package com.CatFish.tentandwall.blocks.tents;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.CatFish.tentandwall.blocks.base.BlockTentPartBase;
import com.CatFish.tentandwall.tileentities.TileEntityTentPart;

public class BlockTentPart1 extends BlockTentPartBase {

    public static final BlockTentPart1 INSTANCE = new BlockTentPart1();

    private BlockTentPart1() {
        setBlockName("tentPart1");
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntityTentPart(); // 返回通用 TileEntity
    }
}
