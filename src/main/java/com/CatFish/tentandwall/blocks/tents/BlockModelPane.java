package com.CatFish.tentandwall.blocks.tents;

import java.util.ArrayList;

import net.minecraft.block.BlockPane;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.CatFish.tentandwall.TentAndWallMod;

public class BlockModelPane extends BlockPane {

    public static final BlockModelPane INSTANCE = new BlockModelPane();

    private BlockModelPane() {
        super("tentandwall:null", "tentandwall:null", Material.cloth, false);
        setBlockName("modelPane");
        setHardness(0.8f);
        setResistance(0.0f);
        setStepSound(soundTypeCloth);
        setLightOpacity(0);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        return new ArrayList<>();
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        // 客户端立即生成本地粒子（直接破坏的即时反馈）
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
