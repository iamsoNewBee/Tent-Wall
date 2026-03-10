package com.CatFish.tentandwall.blocks.tents;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.CatFish.tentandwall.creative.ModCreativeTab;
import com.CatFish.tentandwall.tileentities.TileEntityTentPack;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public abstract class BlockTentPackBase extends Block {

    public BlockTentPackBase() {
        super(Material.ground);
        setHardness(0.8f);
        setResistance(0.0f);
        setStepSound(soundTypeStone);
        setCreativeTab(ModCreativeTab.INSTANCE);
        setLightOpacity(255);
        this.useNeighborBrightness = true;
    }

    @Override
    public boolean isOpaqueCube() {
        return false; // 如果方块是实心的，应返回 true
    }

    @Override
    public int getRenderBlockPass() {
        return 1; // 0 表示不透明渲染通道
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntityTentPack();
    }

    @Override
    public int damageDropped(int meta) {
        return meta; // 保留元数据
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        // 这些方块使用 TileEntity 渲染，不需要方块纹理
        this.blockIcon = reg.registerIcon("tentandwall:null");
    }
}
