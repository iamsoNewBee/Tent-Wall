package com.CatFish.tentandwall.blocks.doors;

import java.util.Random;

import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.CatFish.tentandwall.TentAndWallMod;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public abstract class BlockTentDoorBase extends BlockDoor {

    @SideOnly(Side.CLIENT)
    private IIcon doorIconBottom;
    @SideOnly(Side.CLIENT)
    private IIcon doorIconTop;

    public BlockTentDoorBase() {
        super(Material.wood);
        setHardness(0.8F);
        setResistance(0.0F);
        setStepSound(soundTypeWood);
        disableStats();
        setBlockName(getDoorName());
    }

    protected abstract String getDoorName();

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        String doorName = getDoorName(); // 例如 "tentdoor1"
        this.doorIconBottom = register.registerIcon(TentAndWallMod.MODID + ":" + doorName + "buttom"); // 注意拼写
        this.doorIconTop = register.registerIcon(TentAndWallMod.MODID + ":" + doorName + "up");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        boolean isUpper = (meta & 8) != 0;
        IIcon icon = isUpper ? doorIconTop : doorIconBottom;
        // 如果自定义纹理未加载（为null），使用原版木门图标
        if (icon == null) {
            icon = net.minecraft.init.Blocks.wooden_door.getIcon(side, meta);
        }
        return icon;
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        // 只有下半部分才掉落物品（meta & 8 == 0）
        if ((meta & 8) != 0) {
            return null; // 上半部分不掉落
        }
        // 根据门的具体类型返回对应物品（子类需提供抽象方法）
        return getDoorItem();
    }

    protected abstract Item getDoorItem(); // 由子类实现

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        int meta = world.getBlockMetadata(x, y, z);
        return getIcon(side, meta);
    }

    @Override
    public String getUnlocalizedName() {
        return "tile." + TentAndWallMod.MODID + "." + getDoorName();
    }
}
