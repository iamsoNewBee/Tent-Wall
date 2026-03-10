package com.CatFish.tentandwall.blocks.walls;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.CatFish.tentandwall.blocks.base.BlockPaneWallBase;

public class BlockPaneWD5 extends BlockPaneWallBase {

    public BlockPaneWD5() {
        super(Material.wood, "tentandwall:paneWD5");
        setBlockName("paneWD5");
        setStepSound(soundTypeWood);
        setHarvestLevel("axe", 0);
    }

    @Override
    protected boolean isReplaceableBlock(Block block) {
        return block == Blocks.tallgrass || block == Blocks.snow_layer || super.isReplaceableBlock(block);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(this, 1, 0));
        return drops;
    }
}
