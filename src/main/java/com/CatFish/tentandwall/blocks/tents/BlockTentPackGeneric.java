package com.CatFish.tentandwall.blocks.tents;

import java.util.ArrayList;

import com.CatFish.tentandwall.network.OpenTentParticleMessage;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.util.ChatComponentTranslation;

import com.CatFish.tentandwall.TentAndWallMod;
import com.CatFish.tentandwall.items.ItemTentGenerator;
import com.CatFish.tentandwall.items.ItemTentGenerator1;
import com.CatFish.tentandwall.items.ItemTentGenerator2;
import com.CatFish.tentandwall.tileentities.TileEntityTentPack;
import com.CatFish.tentandwall.tileentities.TileEntityTentPartBase;

public class BlockTentPackGeneric extends BlockTentPackBase {

    private final int textureIndex;
    private final float[] scale;
    private final float[] translation;

    // 四个帐篷部件的本地偏移（相对于帐篷包中心，未旋转）
    private static final int[][] PART_OFFSETS = {
        { -5, 0,  2 }, // 左前
        { -5, 0, -3 }, // 左后
        {  0, 0,  2 }, // 右前
        {  0, 0, -3 }  // 右后
    };

    // 所有结构方块的本地偏移及类型（type 0=BlockModelBlock, 1=BlockModelPane）
    private static final int[][] ALL_OFFSETS = generateAllOffsets();

    public BlockTentPackGeneric(String name, int textureIdx, float[] scale, float[] translation) {
        setBlockName(name);
        this.textureIndex = textureIdx;
        this.scale = scale.clone();
        this.translation = translation.clone();
    }

    public BlockTentPackGeneric(String name, int textureIdx) {
        this(name, textureIdx, new float[] { 1.0f, 1.0f, 1.0f }, new float[] { 0.0f, -0.5f, 0.0f });
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        super.onBlockPlacedBy(world, x, y, z, player, stack);
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityTentPack) {
            TileEntityTentPack pack = (TileEntityTentPack) tile;
            pack.setTextureIndex(textureIndex);
            pack.setOriginalTextureIndex(textureIndex);
            pack.setScale(scale[0], scale[1], scale[2]);
            pack.setTranslation(translation[0], translation[1], translation[2]);
            world.markBlockForUpdate(x, y, z);
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
                                    float hitY, float hitZ) {
        if (world.isRemote) {
            // 客户端直接返回 true 以触发服务端调用
            return true;
        }

        TileEntity te = world.getTileEntity(x, y, z);
        if (!(te instanceof TileEntityTentPack)) return false;

        TileEntityTentPack pack = (TileEntityTentPack) te;
        if (pack.isOpen()) return false;

        int meta = world.getBlockMetadata(x, y, z);

        if (!checkSpace(world, x, y, z, meta)) {
            player.addChatComponentMessage(new ChatComponentTranslation("message.tentandwall.noroom"));
            return false;
        }

        // 标记帐篷为打开状态，并将纹理切换为“打开”纹理（索引 3）
        pack.setOpen(true);
        pack.setTextureIndex(3);
        pack.markDirty();
        world.markBlockForUpdate(x, y, z);

        // 先生成结构方块，再放置部件（顺序无关，但需确保部件依赖的结构已存在）
        generateTentStructure(world, x, y, z, meta);
        placeTentParts(world, x, y, z, meta, pack.getOriginalTextureIndex());

        world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "dig.cloth", 1.0f, 1.0f);

        // 向所有客户端发送粒子效果消息
        TentAndWallMod.network.sendToAll(new OpenTentParticleMessage(x, y, z));

        return true;
    }

    /**
     * 放置四个可渲染的帐篷部件（TileEntityTentPartBase）
     */
    private void placeTentParts(World world, int x, int y, int z, int meta, int texIndex) {
        // 每个部件的基准旋转角度（对应默认朝南时的本地旋转）
        int[] baseRotations = { 270, 270, 270, 270 }; // 等价于 -90°
        Block[] partBlocks = {
            BlockTentPart4.INSTANCE, BlockTentPart3.INSTANCE,
            BlockTentPart1.INSTANCE, BlockTentPart2.INSTANCE
        };
        // 每个部件在默认朝南时的本地平移（相对于部件中心）
        float[][] baseTranslations = {
            {  1.0f, 0.5f, -1.0f },
            {  1.0f, 0.5f,  1.0f },
            { -1.0f, 0.5f, -1.0f },
            { -1.0f, 0.5f,  1.0f }
        };

        int directionAngle = getDirectionAngle(meta); // 根据朝向获取旋转角度

        for (int i = 0; i < PART_OFFSETS.length; i++) {
            int[] off = PART_OFFSETS[i];
            int[] rotatedOffset = rotateOffset(off[0], off[1], off[2], meta);
            int nx = x + rotatedOffset[0];
            int ny = y + rotatedOffset[1];
            int nz = z + rotatedOffset[2];

            world.setBlock(nx, ny, nz, partBlocks[i], 0, 3);

            TileEntity tile = world.getTileEntity(nx, ny, nz);
            if (tile instanceof TileEntityTentPartBase) {
                TileEntityTentPartBase part = (TileEntityTentPartBase) tile;

                // 计算部件最终旋转角度
                int actualRot = (baseRotations[i] + directionAngle) % 360;
                if (meta == 1 || meta == 3) { // 西或东方向需要额外旋转180°以对齐纹理
                    actualRot = (actualRot + 180) % 360;
                }
                part.setRotation(actualRot);
                part.setTextureIndex(texIndex);

                // 获取本地平移并应用微调（使所有部件在世界中向北移动 1/8 格，避免视觉错位）
                float[] trans = baseTranslations[i].clone();
                if (meta == 0 || meta == 2) { // 南或北方向
                    // 本地X轴调整：南向时本地X对应世界X，北向时本地X对应世界-Z
                    // 统一减去0.125可使部件在世界Z负方向（北）移动
                    trans[0] -= 0.125f;
                }

                float[] worldTrans = rotateTranslation(trans[0], trans[1], trans[2], meta);
                part.setTranslation(worldTrans[0], worldTrans[1], worldTrans[2]);
            }
        }
    }

    /**
     * 检查帐篷展开所需的所有位置是否可放置
     */
    private boolean checkSpace(World world, int x, int y, int z, int meta) {
        for (int[] off : ALL_OFFSETS) {
            int[] rot = rotateOffset(off[0], off[1], off[2], meta);
            if (!canPlaceBlockAt(world, x + rot[0], y + rot[1], z + rot[2])) return false;
        }
        for (int[] off : PART_OFFSETS) {
            int[] rot = rotateOffset(off[0], off[1], off[2], meta);
            if (!canPlaceBlockAt(world, x + rot[0], y + rot[1], z + rot[2])) return false;
        }
        return true;
    }

    /**
     * 生成帐篷的结构方块（不可互动的模型方块）
     */
    private void generateTentStructure(World world, int x, int y, int z, int meta) {
        for (int[] off : ALL_OFFSETS) {
            int[] rot = rotateOffset(off[0], off[1], off[2], meta);
            int nx = x + rot[0];
            int ny = y + rot[1];
            int nz = z + rot[2];
            if (canPlaceBlockAt(world, nx, ny, nz)) {
                Block block = (off[3] == 0) ? BlockModelBlock.INSTANCE : BlockModelPane.INSTANCE;
                world.setBlock(nx, ny, nz, block, 0, 3);
            }
        }
    }

    /**
     * 生成所有结构方块的偏移数组（静态常量，只计算一次）
     */
    private static int[][] generateAllOffsets() {
        // 固定偏移（无法用循环表示的）
        int[][] fixed = {
            { 0, 0, -3, 1 }, { 0, 0,  2, 1 }, { 0, 0,  1, 1 }, { 0, 0, -1, 1 }, { 0, 0, -2, 1 },
            { 0, 1,  0, 1 }, { 0, 1, -3, 1 }, { 0, 1, -2, 1 }, { 0, 1,  1, 1 }, { 0, 1,  2, 1 },
            { 0, 1, -1, 1 },
            { 0, 2,  1, 0 }, { 0, 2, -1, 0 }, { 0, 2, -2, 0 }, { 0, 2,  0, 0 },
            { -5, 0,  1, 1 }, { -5, 0, -1, 1 }, { -5, 0, -2, 1 },
            { -5, 1,  1, 1 }, { -5, 1,  2, 1 }, { -5, 1, -1, 1 }, { -5, 1, -2, 1 }
        };

        // 循环生成 i=1..5 的偏移
        int[][] loop = new int[8 * 5][];
        int idx = 0;
        for (int i = 1; i <= 5; i++) {
            loop[idx++] = new int[] { -i, 0, -3, 1 };
            loop[idx++] = new int[] { -i, 0,  2, 1 };
            loop[idx++] = new int[] { -i, 2,  0, 0 };
            loop[idx++] = new int[] { -i, 1, -3, 1 };
            loop[idx++] = new int[] { -i, 1,  2, 1 };
            loop[idx++] = new int[] { -i, 2,  1, 0 };
            loop[idx++] = new int[] { -i, 2, -1, 0 };
            loop[idx++] = new int[] { -i, 2, -2, 0 };
        }

        // 合并数组
        int[][] all = new int[fixed.length + loop.length][];
        System.arraycopy(fixed, 0, all, 0, fixed.length);
        System.arraycopy(loop, 0, all, fixed.length, loop.length);
        return all;
    }

    /**
     * 旋转整数偏移量
     * 映射关系：0=南, 1=西, 2=北, 3=东，顺时针旋转90°
     */
    private int[] rotateOffset(int dx, int dy, int dz, int meta) {
        float[] result = applyRotation(dx, dy, dz, meta);
        return new int[] { (int) result[0], (int) result[1], (int) result[2] };
    }

    /**
     * 旋转浮点平移向量
     */
    private float[] rotateTranslation(float dx, float dy, float dz, int meta) {
        return applyRotation(dx, dy, dz, meta);
    }

    /**
     * 通用的三维向量旋转（绕Y轴顺时针90° * meta）
     */
    private float[] applyRotation(float dx, float dy, float dz, int meta) {
        switch (meta) {
            case 0: return new float[] { -dz, dy,  dx }; // 南 → 西
            case 1: return new float[] { -dx, dy, -dz }; // 西 → 北
            case 2: return new float[] {  dz, dy, -dx }; // 北 → 东
            case 3: return new float[] {  dx, dy,  dz }; // 东 → 南
            default: return new float[] {  dx, dy,  dz };
        }
    }

    /**
     * 获取朝向对应的角度（用于模型旋转）
     */
    private int getDirectionAngle(int meta) {
        switch (meta) {
            case 0: return 0;   // 南
            case 1: return 90;  // 西
            case 2: return 180; // 北
            case 3: return 270; // 东
            default: return 0;
        }
    }

    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return block.isAir(world, x, y, z) || isReplaceableBlock(block);
    }

    private boolean isReplaceableBlock(Block block) {
        return block instanceof BlockSnow || block instanceof BlockTallGrass || block instanceof BlockFlower;
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileEntityTentPack) {
            int originalTex = ((TileEntityTentPack) te).getOriginalTextureIndex();
            if (originalTex == 0) drops.add(new ItemStack(ItemTentGenerator.INSTANCE));
            else if (originalTex == 1) drops.add(new ItemStack(ItemTentGenerator1.INSTANCE));
            else if (originalTex == 2) drops.add(new ItemStack(ItemTentGenerator2.INSTANCE));
        }
        return drops;
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        if (!world.isRemote) {
            TentAndWallMod.destroyTentPiece(world, x, y, z);
        }
        return false; // 阻止默认方块移除，由 destroyTentPiece 处理
    }
}
