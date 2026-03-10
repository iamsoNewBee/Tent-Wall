package com.CatFish.tentandwall.blocks.tents;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.CatFish.tentandwall.blocks.base.BlockTentPartBase;
import com.CatFish.tentandwall.tileentities.TileEntityTentPartBase;

public class Block001TentRender extends BlockTentPartBase {

    public static final Block001TentRender INSTANCE = new Block001TentRender();

    private Block001TentRender() {
        setBlockName("001tentrender");
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntityTentPartBase() {}; // 使用匿名子类或单独定义
    }
}
