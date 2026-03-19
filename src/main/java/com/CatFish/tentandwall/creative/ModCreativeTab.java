package com.CatFish.tentandwall.creative;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import com.CatFish.tentandwall.items.ItemTentGenerator;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ModCreativeTab extends CreativeTabs {

    public static final ModCreativeTab INSTANCE = new ModCreativeTab();

    private ModCreativeTab() {
        super("paneWall");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getTabIconItem() {
        return ItemTentGenerator.INSTANCE; // 使用白色帐篷包生成器作为图标
    }
}
