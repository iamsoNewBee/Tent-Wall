package com.CatFish.tentandwall.blocks.walls;

import com.CatFish.tentandwall.TentAndWallMod;
import com.CatFish.tentandwall.blocks.base.BlockPaneWallBase;
import net.minecraft.block.material.Material;

public class BlockPaneWO2 extends BlockPaneWallBase {
    public BlockPaneWO2() {
        super(Material.wood, TentAndWallMod.MODID + ":tentdoor3buttom");
        setHardness(0.8f);
        setStepSound(soundTypeCloth);
        setBlockName("paneWO2");
    }
}
