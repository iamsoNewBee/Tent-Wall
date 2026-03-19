package com.CatFish.tentandwall.blocks.walls;

import net.minecraft.block.material.Material;

import com.CatFish.tentandwall.TentAndWallMod;
import com.CatFish.tentandwall.blocks.base.BlockPaneWallBase;

public class BlockPaneWO extends BlockPaneWallBase {

    public BlockPaneWO() {
        super(Material.wood, TentAndWallMod.MODID + ":tentdoor1buttom");
        setHardness(0.8f);
        setStepSound(soundTypeCloth); // 根据脚本，使用布声音（原版门声音为 wood，但脚本指定 cloth）
        setBlockName("paneWO");
    }
}
