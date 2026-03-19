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

    // 递归处理标志，防止无限循环
    private static boolean isProcessingDestroy = false;

    @SideOnly(Side.CLIENT)
    private IIcon sideIcon; // 可选的自定义侧面纹理

    public BlockPaneWallBase(Material material, String textureName) {
        super(textureName, textureName, material, false);
        setCreativeTab(ModCreativeTab.INSTANCE);
        setHardness(1.2f);
        setResistance(1.0f);
        setStepSound(soundTypeMetal);
        setHarvestLevel("pickaxe", 0);
        this.setLightOpacity(255);
        this.opaque = true;
        this.useNeighborBrightness = true;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        if (world.isRemote || player == null) return;

        if (!player.isSneaking()) {
            int side = getLookingSide(player);
            placeSurroundingBlocks(world, x, y, z, side);
        }
    }

    protected void placeSurroundingBlocks(World world, int x, int y, int z, int side) {
        if (side == 2 || side == 0) { // X方向组
            tryPlace(world, x + 1, y, z);
            tryPlace(world, x - 1, y, z);
            tryPlace(world, x, y + 1, z);
            tryPlace(world, x + 1, y + 1, z);
            tryPlace(world, x - 1, y + 1, z);
        } else if (side == 1 || side == 3) { // Z方向组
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
        return block instanceof net.minecraft.block.BlockSnow ||
            block instanceof net.minecraft.block.BlockTallGrass ||
            block.getUnlocalizedName().contains("foliage");
    }

    // 完全重写破坏逻辑：在 onBlockHarvested 中处理，不再使用 onBlockDestroyedByPlayer
    @Override
    public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
        if (world.isRemote || player == null) return;

        // 防止递归处理
        if (isProcessingDestroy) {
            return;
        }

        isProcessingDestroy = true;

        try {
            if (player.isSneaking()) {
                // 潜行：仅移除当前方块，无掉落
                world.setBlockToAir(x, y, z);
            } else {
                // 非潜行：判断是否构成完整结构
                boolean isXGroup = world.getBlock(x + 1, y, z) == this || world.getBlock(x - 1, y, z) == this;
                boolean isZGroup = world.getBlock(x, y, z + 1) == this || world.getBlock(x, y, z - 1) == this;

                if (isXGroup && !isZGroup) { // X方向结构
                    int[][] positions = {
                        {x, y, z}, {x + 1, y, z}, {x - 1, y, z},
                        {x, y + 1, z}, {x + 1, y + 1, z}, {x - 1, y + 1, z}
                    };
                    if (areAllBlocksPresent(world, positions)) {
                        // 完整结构：掉落一个物品，然后移除所有6个方块
                        dropBlockAsItem(world, x, y, z, meta, 0);
                        for (int[] pos : positions) {
                            world.setBlockToAir(pos[0], pos[1], pos[2]);
                        }
                    } else {
                        // 结构不完整：只移除当前方块，不掉落
                        world.setBlockToAir(x, y, z);
                    }
                } else if (isZGroup && !isXGroup) { // Z方向结构
                    int[][] positions = {
                        {x, y, z}, {x, y, z + 1}, {x, y, z - 1},
                        {x, y + 1, z}, {x, y + 1, z + 1}, {x, y + 1, z - 1}
                    };
                    if (areAllBlocksPresent(world, positions)) {
                        dropBlockAsItem(world, x, y, z, meta, 0);
                        for (int[] pos : positions) {
                            world.setBlockToAir(pos[0], pos[1], pos[2]);
                        }
                    } else {
                        world.setBlockToAir(x, y, z);
                    }
                } else {
                    // 无法确定方向或同时存在两个方向（异常情况），仅移除当前方块
                    world.setBlockToAir(x, y, z);
                }
            }
        } finally {
            isProcessingDestroy = false;
        }
    }

    // 检查所有指定位置是否都是本方块
    private boolean areAllBlocksPresent(World world, int[][] positions) {
        for (int[] pos : positions) {
            if (world.getBlock(pos[0], pos[1], pos[2]) != this) {
                return false;
            }
        }
        return true;
    }

    // 重写 harvestBlock：当正在处理自定义破坏时，阻止掉落（避免重复）
    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        if (isProcessingDestroy) {
            return; // 正在处理范围破坏，不执行默认掉落
        }
        super.harvestBlock(world, player, x, y, z, meta);
    }

    // 原 onBlockDestroyedByPlayer 不再使用，留空或删除
    @Override
    public void onBlockDestroyedByPlayer(World world, int x, int y, int z, int meta) {
        // 所有逻辑已移至 onBlockHarvested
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
        // 扩展逻辑留空
    }

    protected int getLookingSide(EntityLivingBase player) {
        int dir = MathHelper.floor_double((double) (player.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        return (dir == 0 || dir == 2) ? 2 : 1; // 2代表X方向组，1代表Z方向组
    }
}
