package com.CatFish.tentandwall.blocks.base;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.CatFish.tentandwall.TentAndWallMod;
import com.CatFish.tentandwall.blocks.tents.Block001TentRender;
import com.CatFish.tentandwall.creative.ModCreativeTab;
import com.CatFish.tentandwall.tileentities.TileEntityTentPartBase;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public abstract class BlockTentPartBase extends BlockDirectionalBase {

    public BlockTentPartBase() {
        super(Material.ground);
        setHardness(10.0f);
        setResistance(10.0f);
        setStepSound(soundTypeStone);
        setCreativeTab(ModCreativeTab.INSTANCE);
        setLightOpacity(0);
        this.useNeighborBrightness = true;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public int getRenderBlockPass() {
        return 1;
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    public abstract TileEntity createTileEntity(World world, int meta);

    // 使用 TileEntity 渲染，不产生默认方块渲染
    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        this.blockIcon = reg.registerIcon("tentandwall:null");
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        super.onBlockPlacedBy(world, x, y, z, player, stack);
        int meta = world.getBlockMetadata(x, y, z);
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityTentPartBase) {
            TileEntityTentPartBase part = (TileEntityTentPartBase) tile;
            int rot = 0;
            switch (meta) {
                case 0:
                    rot = 0;
                    break;
                case 1:
                    rot = 90;
                    break;
                case 2:
                    rot = 180;
                    break;
                case 3:
                    rot = 270;
                    break;
            }
            part.setRotation(rot);
            if (this instanceof Block001TentRender) {
                part.setTextureIndex(2);
            } else {
                part.setTextureIndex(0);
            }
        }
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        if (!world.isRemote) {
            TentAndWallMod.destroyTentPiece(world, x, y, z);
        }
        return false;
    }
}
