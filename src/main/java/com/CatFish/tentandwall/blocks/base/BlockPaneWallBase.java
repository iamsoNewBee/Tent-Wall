package com.CatFish.tentandwall.blocks.base;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPane;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.CatFish.tentandwall.creative.ModCreativeTab;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public abstract class BlockPaneWallBase extends BlockPane {

    // 用于记录需要破坏时额外移除的坐标（相对坐标）
    protected static final int[][] BREAK_OFFSETS = { { 1, 0, 0 }, { -1, 0, 0 }, { 0, 1, 0 }, { 1, 1, 0 }, { -1, 1, 0 },
        { 0, 0, 1 }, { 0, 0, -1 }, { 0, 1, 1 }, { 0, 1, -1 }, { 1, 0, 1 }, { 1, 0, -1 }, { 1, 1, 1 }, { -1, 1, -1 },
        { -1, 0, 1 }, { -1, 0, -1 }, { -1, 1, 1 }, { -1, 1, -1 } };

    @SideOnly(Side.CLIENT)
    private IIcon sideIcon; // 如果希望侧面纹理不同，可自定义

    public BlockPaneWallBase(Material material, String textureName) {
        super(textureName, textureName, material, false); // 侧面和顶面使用相同纹理，false表示不掉落自身
        setCreativeTab(ModCreativeTab.INSTANCE);
        setHardness(1.2f);
        setResistance(1.0f);
        setStepSound(soundTypeMetal);
        setHarvestLevel("pickaxe", 0);
        // 关键修复：确保方块不透明并接收光照
        this.setLightOpacity(255);
        this.opaque = true;
        this.useNeighborBrightness = true; // 重要：使方块侧面也能获得光照

    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        if (world.isRemote || player == null) return;

        boolean sneaking = player.isSneaking();
        if (!sneaking) {
            int side = getLookingSide(player);
            placeSurroundingBlocks(world, x, y, z, side);
        }
    }

    protected void placeSurroundingBlocks(World world, int x, int y, int z, int side) {
        if (side == 2 || side == 0) {
            tryPlace(world, x + 1, y, z);
            tryPlace(world, x - 1, y, z);
            tryPlace(world, x, y + 1, z);
            tryPlace(world, x + 1, y + 1, z);
            tryPlace(world, x - 1, y + 1, z);
        } else if (side == 1 || side == 3) {
            tryPlace(world, x, y, z + 1);
            tryPlace(world, x, y, z - 1);
            tryPlace(world, x, y + 1, z);
            tryPlace(world, x, y + 1, z + 1);
            tryPlace(world, x, y + 1, z - 1);
        }
    }

    protected void tryPlace(World world, int tx, int ty, int tz) {
        Block current = world.getBlock(tx, ty, tz);
        if (current.isAir(world, tx, ty, tz) || isReplaceableBlock(current)) {
            world.setBlock(tx, ty, tz, this, 0, 3);
        }
    }

    protected boolean isReplaceableBlock(Block block) {
        return block instanceof net.minecraft.block.BlockSnow || block instanceof net.minecraft.block.BlockTallGrass
            || block.getUnlocalizedName()
                .contains("foliage");
    }

    @Override
    public void onBlockDestroyedByPlayer(World world, int x, int y, int z, int meta) {
        if (!world.isRemote) {
            handleDestroy(world, x, y, z);
        }
    }

    protected void handleDestroy(World world, int x, int y, int z) {
        boolean condition1 = world.getBlock(x, y + 1, z) == this && world.getBlock(x + 1, y, z) == this
            && world.getBlock(x - 1, y, z) == this;
        boolean condition2 = world.getBlock(x, y + 1, z) == this && world.getBlock(x, y, z + 1) == this
            && world.getBlock(x, y, z - 1) == this;
        if (condition1 || condition2) {
            dropBlockAsItem(world, x, y, z, new ItemStack(this));
        }

        for (int[] offset : BREAK_OFFSETS) {
            int tx = x + offset[0];
            int ty = y + offset[1];
            int tz = z + offset[2];
            if (world.getBlock(tx, ty, tz) == this) {
                world.setBlockToAir(tx, ty, tz);
            }
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (world.isRemote) return true;
        if (player != null && player.isSneaking()) {
            handleActivated(world, x, y, z, player);
        }
        return true;
    }

    protected void handleActivated(World world, int x, int y, int z, EntityPlayer player) {
        // 可根据脚本实现扩展逻辑，暂时留空
    }

    protected int getLookingSide(EntityLivingBase player) {
        int dir = MathHelper.floor_double((double) (player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        if (dir == 0 || dir == 2) {
            return 2; // 代表 x 方向组
        } else {
            return 1; // 代表 z 方向组
        }
    }
}
