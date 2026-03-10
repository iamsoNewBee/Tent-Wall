package com.CatFish.tentandwall.blocks.walls;

import com.CatFish.tentandwall.TentAndWallMod;
import com.CatFish.tentandwall.blocks.base.BlockPaneWallBase;
import net.minecraft.block.material.Material;

public class BlockPaneWO1 extends BlockPaneWallBase {
    public BlockPaneWO1() {
        super(Material.wood, TentAndWallMod.MODID + ":tentdoor2buttom");
        setHardness(0.8f);
        setStepSound(soundTypeCloth);
        setBlockName("paneWO1");
    }
}
