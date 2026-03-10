package com.CatFish.tentandwall.blocks.tents;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.CatFish.tentandwall.TentAndWallMod;

public class BlockModelBlock extends Block {

    public static final BlockModelBlock INSTANCE = new BlockModelBlock();

    private BlockModelBlock() {
        super(Material.cloth);
        setBlockName("modelBlock");
        setHardness(0.8f);
        setResistance(0.0f);
        setStepSound(soundTypeCloth);
        setBlockTextureName("tentandwall:null");
        setLightOpacity(255);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        return new ArrayList<>();
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        // 客户端立即生成本地粒子
        if (world.isRemote) {
            for (int i = 0; i < 8; ++i) {
                double d0 = x + world.rand.nextDouble();
                double d1 = y + world.rand.nextDouble() * 0.5;
                double d2 = z + world.rand.nextDouble();
                world.spawnParticle("cloud", d0, d1, d2, 0.0D, 0.05D, 0.0D);
            }
        }

        // 服务端执行递归破坏并发送网络粒子包
        if (!world.isRemote) {
            TentAndWallMod.destroyTentPiece(world, x, y, z, true);
        }
        return false;
    }
}
