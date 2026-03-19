package com.CatFish.tentandwall.blocks.doors;

import net.minecraft.item.Item;

public class BlockTentDoor3 extends BlockTentDoorBase {

    public static final BlockTentDoor3 INSTANCE = new BlockTentDoor3();

    public BlockTentDoor3() {
        super();
    }

    @Override
    protected String getDoorName() {
        return "tentdoor3";
    }

    @Override
    protected Item getDoorItem() {
        return com.CatFish.tentandwall.items.ItemTentDoor3.INSTANCE; // 修正为门3的物品
    }
}
