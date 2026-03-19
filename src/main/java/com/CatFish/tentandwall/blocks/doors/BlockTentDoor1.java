package com.CatFish.tentandwall.blocks.doors;

import net.minecraft.item.Item;

public class BlockTentDoor1 extends BlockTentDoorBase {

    public static final BlockTentDoor1 INSTANCE = new BlockTentDoor1();

    public BlockTentDoor1() {
        super();
    }

    @Override
    protected String getDoorName() {
        return "tentdoor1"; // 必须与纹理文件前缀一致
    }

    @Override
    protected Item getDoorItem() {
        return com.CatFish.tentandwall.items.ItemTentDoor1.INSTANCE;
    }
}
