package com.CatFish.tentandwall;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.CatFish.tentandwall.blocks.base.BlockTentPartBase;
import com.CatFish.tentandwall.blocks.doors.BlockTentDoor1;
import com.CatFish.tentandwall.blocks.doors.BlockTentDoor2;
import com.CatFish.tentandwall.blocks.doors.BlockTentDoor3;
import com.CatFish.tentandwall.blocks.tents.*;
import com.CatFish.tentandwall.blocks.walls.*;
import com.CatFish.tentandwall.items.*;
import com.CatFish.tentandwall.network.OpenTentParticleMessage;
import com.CatFish.tentandwall.network.ParticleMessage;
import com.CatFish.tentandwall.tileentities.TileEntityTentPack;
import com.CatFish.tentandwall.tileentities.TileEntityTentPart;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;

@Mod(modid = TentAndWallMod.MODID, version = Tags.VERSION, name = "Tent&Wall")
public class TentAndWallMod {

    public static final String MODID = "tentandwall";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @SidedProxy(clientSide = "com.CatFish.tentandwall.ClientProxy", serverSide = "com.CatFish.tentandwall.CommonProxy")
    public static CommonProxy proxy;

    // 网络
    public static SimpleNetworkWrapper network;
    public static final byte PARTICLE_MESSAGE_ID = 0;

    // 帐篷门方块
    private static final Block[] TENT_DOORS = { BlockTentDoor1.INSTANCE, BlockTentDoor2.INSTANCE,
        BlockTentDoor3.INSTANCE };
    private static final String[] TENT_DOOR_NAMES = { "tentdoor1", "tentdoor2", "tentdoor3" };

    // 墙体方块
    private static final Block[] WALLS = { new BlockPaneWall(), new BlockPaneGreen(), new BlockPaneBlue(),
        new BlockPaneWooden(), new BlockPaneWD1(), new BlockPaneWD2(), new BlockPaneWD3(), new BlockPaneWD4(),
        new BlockPaneWD5(), new BlockPaneWO(), new BlockPaneWO1(), new BlockPaneWO2() };
    private static final String[] WALL_NAMES = { "pane", "paneGreen", "paneBlue", "paneWooden", "paneWD1", "paneWD2",
        "paneWD3", "paneWD4", "paneWD5", "paneWO", "paneWO1", "paneWO2" };

    // 帐篷物品
    private static final Item[] ITEMS = { ItemTentGenerator.INSTANCE, ItemTentGenerator1.INSTANCE,
        ItemTentGenerator2.INSTANCE };
    private static final String[] ITEM_NAMES = { "tentGenerator", "tentGenerator1", "tentGenerator2" };

    // 辅助块
    private static final Block[] AUX_BLOCKS = { BlockModelPane.INSTANCE, BlockModelBlock.INSTANCE };
    private static final String[] AUX_NAMES = { "modelPane", "modelBlock" };

    // 帐篷部件
    private static final Block[] TENT_PARTS = { BlockTentPart1.INSTANCE, BlockTentPart2.INSTANCE,
        BlockTentPart3.INSTANCE, BlockTentPart4.INSTANCE };
    private static final String[] TENT_PART_NAMES = { "tentPart1", "tentPart2", "tentPart3", "tentPart4" };

    // 装饰包
    public static BlockTentPackGeneric tentPackNormal;
    public static BlockTentPackGeneric tentPackNormal1;
    public static BlockTentPackGeneric tentPackOpen;
    public static BlockTentPackGeneric tentPack001Render;
    public static BlockTentPackGeneric tentPack001Normal;

    public static final byte OPEN_TENT_PARTICLE_ID = 1;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);

        // 初始化网络
        network = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        network.registerMessage(ParticleMessage.Handler.class, ParticleMessage.class, PARTICLE_MESSAGE_ID, Side.CLIENT);
        network.registerMessage(
            OpenTentParticleMessage.Handler.class,
            OpenTentParticleMessage.class,
            OPEN_TENT_PARTICLE_ID,
            Side.CLIENT);
        // 注册墙体
        for (int i = 0; i < WALLS.length; i++) {
            registerBlock(WALLS[i], WALL_NAMES[i]);
        }

        // 注册门方块（不生成物品）
        for (int i = 0; i < TENT_DOORS.length; i++) {
            GameRegistry.registerBlock(TENT_DOORS[i], null, TENT_DOOR_NAMES[i]);
        }
        // 注册门物品
        GameRegistry.registerItem(ItemTentDoor1.INSTANCE, "tentdoor1");
        GameRegistry.registerItem(ItemTentDoor2.INSTANCE, "tentdoor2");
        GameRegistry.registerItem(ItemTentDoor3.INSTANCE, "tentdoor3");

        // 注册帐篷生成器物品
        for (int i = 0; i < ITEMS.length; i++) {
            GameRegistry.registerItem(ITEMS[i], ITEM_NAMES[i]);
        }

        // 注册辅助块（不生成物品）
        for (int i = 0; i < AUX_BLOCKS.length; i++) {
            GameRegistry.registerBlock(AUX_BLOCKS[i], null, AUX_NAMES[i]);
        }

        // 注册帐篷部件（不生成物品）
        for (int i = 0; i < TENT_PARTS.length; i++) {
            GameRegistry.registerBlock(TENT_PARTS[i], null, TENT_PART_NAMES[i]);
        }

        // 注册装饰包（不生成物品）
        tentPackNormal = new BlockTentPackGeneric("tentPackNormal", 0);
        tentPackNormal1 = new BlockTentPackGeneric("tentPackNormal1", 1);
        tentPackOpen = new BlockTentPackGeneric("tentPackOpen", 3);
        tentPack001Render = new BlockTentPackGeneric(
            "tentPack001Render",
            2,
            new float[] { 3.4f, 2.0f, 2.0f },
            new float[] { -5.0f, 1.4f, 0.0f });
        tentPack001Normal = new BlockTentPackGeneric("tentPack001Normal", 2);

        GameRegistry.registerBlock(tentPackNormal, null, "tentPackNormal");
        GameRegistry.registerBlock(tentPackNormal1, null, "tentPackNormal1");
        GameRegistry.registerBlock(tentPackOpen, null, "tentPackOpen");
        GameRegistry.registerBlock(tentPack001Render, null, "tentPack001Render");
        GameRegistry.registerBlock(tentPack001Normal, null, "tentPack001Normal");

        // 注册 TileEntity
        GameRegistry.registerTileEntity(TileEntityTentPack.class, "tentPack");
        GameRegistry.registerTileEntity(TileEntityTentPart.class, "tentPart");
    }

    private void registerBlock(Block block, String name) {
        GameRegistry.registerBlock(block, name);
    }

    // ---------- 递归破坏逻辑 ----------
    public static void destroyTentPiece(World world, int x, int y, int z, boolean sendParticles) {
        if (world.isRemote) return;

        List<int[]> toDestroy = new ArrayList<>();
        collectPieces(world, x, y, z, toDestroy);

        if (sendParticles && !toDestroy.isEmpty()) {
            ParticleMessage msg = new ParticleMessage(toDestroy);
            network.sendToAll(msg);
        }

        for (int[] pos : toDestroy) {
            Block block = world.getBlock(pos[0], pos[1], pos[2]);
            if (block instanceof BlockTentPackGeneric) {
                block.dropBlockAsItem(world, pos[0], pos[1], pos[2], world.getBlockMetadata(pos[0], pos[1], pos[2]), 0);
            }
            world.setBlockToAir(pos[0], pos[1], pos[2]);
        }
    }

    public static void destroyTentPiece(World world, int x, int y, int z) {
        destroyTentPiece(world, x, y, z, true);
    }

    private static void collectPieces(World world, int x, int y, int z, List<int[]> list) {
        Block block = world.getBlock(x, y, z);
        if (block == null || block.isAir(world, x, y, z)) return;

        if (!(block instanceof BlockModelBlock || block instanceof BlockModelPane
            || block instanceof BlockTentPackGeneric
            || block instanceof BlockTentPartBase
            || block instanceof com.CatFish.tentandwall.blocks.doors.BlockTentDoorBase)) {
            return;
        }

        for (int[] pos : list) {
            if (pos[0] == x && pos[1] == y && pos[2] == z) return;
        }

        list.add(new int[] { x, y, z });

        int[][] dirs = { { 1, 0, 0 }, { -1, 0, 0 }, { 0, 1, 0 }, { 0, -1, 0 }, { 0, 0, 1 }, { 0, 0, -1 } };
        for (int[] dir : dirs) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            int nz = z + dir[2];
            collectPieces(world, nx, ny, nz, list);
        }
    }
}
