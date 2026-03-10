package com.CatFish.tentandwall.client.renderer;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;

import org.lwjgl.opengl.GL11;

import com.CatFish.tentandwall.tileentities.TileEntityTentPack;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RendererTentPack extends TileEntitySpecialRenderer {

    private static final Map<String, IModelCustom> MODEL_CACHE = new HashMap<>();
    private static final ResourceLocation[] TEXTURES = {
        new ResourceLocation("tentandwall", "textures/blocks/tentPack.png"),
        new ResourceLocation("tentandwall", "textures/blocks/tentPack1.png"),
        new ResourceLocation("tentandwall", "textures/blocks/tentPack2.png"),
        new ResourceLocation("tentandwall", "textures/blocks/tentPack_open.png") };

    private IModelCustom getModel(String path) {
        if (!MODEL_CACHE.containsKey(path)) {
            MODEL_CACHE.put(path, AdvancedModelLoader.loadModel(new ResourceLocation("tentandwall", "models/" + path)));
        }
        return MODEL_CACHE.get(path);
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTick) {
        if (!(tile instanceof TileEntityTentPack)) return;
        TileEntityTentPack pack = (TileEntityTentPack) tile;

        // 根据状态选择模型路径
        String modelPath = getModelPath(
            tile.getBlockType()
                .getUnlocalizedName(),
            pack.isOpen());
        if (modelPath == null) return;

        IModelCustom model = getModel(modelPath);

        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5, y, z + 0.5);

        GL11.glTranslated(pack.getTransX(), pack.getTransY(), pack.getTransZ());
        GL11.glScalef(pack.getScaleX(), pack.getScaleY(), pack.getScaleZ());
        GL11.glRotatef(pack.getRotation(), 0, 1, 0);

        int texIdx = pack.getTextureIndex();
        if (texIdx >= 0 && texIdx < TEXTURES.length) {
            bindTexture(TEXTURES[texIdx]);
        } else {
            bindTexture(TEXTURES[0]);
        }

        model.renderAll();
        GL11.glPopMatrix();
    }

    private String getModelPath(String blockName, boolean isOpen) {
        String name = blockName.replace("tile.", "");
        // 打开状态使用 open 模型
        if (isOpen) {
            switch (name) {
                case "tentPackNormal":
                case "tentPackNormal1":
                case "tentPack001Normal":
                    return "tentPack_open.obj";
                case "tentPack001Render":
                    return "tentmodel1.obj";
                default:
                    return null;
            }
        } else {
            // 闭合状态保持原样
            switch (name) {
                case "tentPackNormal":
                case "tentPackNormal1":
                case "tentPack001Normal":
                    return "tentPack.obj";
                case "tentPackOpen":
                    return "tentPack_open.obj";
                case "tentPack001Render":
                    return "tentmodel1.obj";
                default:
                    return null;
            }
        }
    }

    public static void register() {
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTentPack.class, new RendererTentPack());
    }
}
