package com.CatFish.tentandwall.items;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.CatFish.tentandwall.TentAndWallMod;
import com.CatFish.tentandwall.creative.ModCreativeTab;
import com.CatFish.tentandwall.tileentities.TileEntityTentPack;

public class ItemTentGenerator2 extends Item {

    public static final ItemTentGenerator2 INSTANCE = new ItemTentGenerator2();

    private ItemTentGenerator2() {
        setUnlocalizedName("tentGenerator2");
        setTextureName("tentandwall:tentpack3");
        setMaxStackSize(1);
        setCreativeTab(ModCreativeTab.INSTANCE);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;

        int dir = MathHelper.floor_double((double) (player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        int placeY = y + 1;

        // 放置绿色帐篷包（纹理索引2）
        world.setBlock(x, placeY, z, TentAndWallMod.tentPack001Normal, dir, 3);

        TileEntity te = world.getTileEntity(x, placeY, z);
        if (te instanceof TileEntityTentPack) {
            TileEntityTentPack pack = (TileEntityTentPack) te;
            int[] rotMap = { 270, 180, 90, 0 };
            pack.setRotation(rotMap[dir]);
            // 显式设置纹理索引为2（绿色）
            pack.setTextureIndex(2);
            // 同时设置原始纹理索引（用于掉落）
            pack.setOriginalTextureIndex(2);
        }

        stack.stackSize = 0;
        return true;
    }
}
