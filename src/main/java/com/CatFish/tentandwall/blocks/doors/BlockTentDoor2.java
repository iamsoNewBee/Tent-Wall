package com.CatFish.tentandwall.blocks.doors;

import net.minecraft.item.Item;

public class BlockTentDoor2 extends BlockTentDoorBase {

    public static final BlockTentDoor2 INSTANCE = new BlockTentDoor2();

    public BlockTentDoor2() {
        super();
    }

    @Override
    protected String getDoorName() {
        return "tentdoor2";
    }

    @Override
    protected Item getDoorItem() {
        return com.CatFish.tentandwall.items.ItemTentDoor2.INSTANCE; // 修正为门2的物品
    }
}
