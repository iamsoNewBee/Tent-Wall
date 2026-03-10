package com.CatFish.tentandwall.blocks.base;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * 支持方向元数据的方块基类，meta 0-3 对应东、南、西、北（可根据需要调整）
 */
public abstract class BlockDirectionalBase extends Block {

    public BlockDirectionalBase(Material material) {
        super(material);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        int meta = determineOrientation(player);
        world.setBlockMetadataWithNotify(x, y, z, meta, 2);
    }

    /**
     * 根据玩家视线方向确定元数据
     */
    protected int determineOrientation(EntityLivingBase player) {
        int dir = MathHelper.floor_double((double) (player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        // 返回 0-3 对应方向：0: 南, 1: 西, 2: 北, 3: 东
        return dir;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < 4; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public int damageDropped(int meta) {
        return meta; // 掉落时保留元数据
    }
}
