package com.CatFish.tentandwall.items;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.CatFish.tentandwall.blocks.doors.BlockTentDoor3;
import com.CatFish.tentandwall.creative.ModCreativeTab;

public class ItemTentDoor3 extends Item {

    public static final ItemTentDoor3 INSTANCE = new ItemTentDoor3();

    private ItemTentDoor3() {
        setUnlocalizedName("tentdoor3");
        setTextureName("tentandwall:tentdoor3");
        setMaxStackSize(64);
        setCreativeTab(ModCreativeTab.INSTANCE);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;

        int placeX = x;
        int placeY = y + 1;
        int placeZ = z;

        if (!world.isAirBlock(placeX, placeY, placeZ) || !world.isAirBlock(placeX, placeY + 1, placeZ)) {
            return false;
        }

        int playerDir = MathHelper.floor_double((player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        int[] rotMap = { 3, 2, 1, 0 }; // 可根据测试调整
        int metadata = rotMap[playerDir];

        world.setBlock(placeX, placeY, placeZ, BlockTentDoor3.INSTANCE, metadata, 3);
        world.setBlock(placeX, placeY + 1, placeZ, BlockTentDoor3.INSTANCE, metadata | 8, 3);

        stack.stackSize--;
        return true;
    }
}
