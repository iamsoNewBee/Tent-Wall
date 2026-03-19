package com.CatFish.tentandwall.items;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.CatFish.tentandwall.blocks.doors.BlockTentDoor2;
import com.CatFish.tentandwall.creative.ModCreativeTab;

public class ItemTentDoor2 extends Item {

    public static final ItemTentDoor2 INSTANCE = new ItemTentDoor2();

    private ItemTentDoor2() {
        setUnlocalizedName("tentdoor2");
        setTextureName("tentandwall:tentdoor2");
        setMaxStackSize(64);
        setCreativeTab(ModCreativeTab.INSTANCE);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;

        int placeX = x;
        int placeY = y + 1; // 点击方块的上方一格
        int placeZ = z;

        // 检查放置位置上方两格是否为空
        if (!world.isAirBlock(placeX, placeY, placeZ) || !world.isAirBlock(placeX, placeY + 1, placeZ)) {
            return false;
        }

        // 获取玩家朝向（0-3: 南、西、北、东）
        int playerDir = MathHelper.floor_double((player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        // 映射表：根据原版门的方向（0=西，1=北，2=东，3=南）调整
        int[] rotMap = { 3, 2, 1, 0 }; // 可根据测试调整
        int metadata = rotMap[playerDir];

        // 放置下部分
        world.setBlock(placeX, placeY, placeZ, BlockTentDoor2.INSTANCE, metadata, 3);
        // 放置上部分（加 8）
        world.setBlock(placeX, placeY + 1, placeZ, BlockTentDoor2.INSTANCE, metadata | 8, 3);

        stack.stackSize--;
        return true;
    }
}
