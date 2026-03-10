package com.CatFish.tentandwall.client.renderer;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;

import org.lwjgl.opengl.GL11;

import com.CatFish.tentandwall.tileentities.TileEntityTentPart;
import com.CatFish.tentandwall.tileentities.TileEntityTentPartBase;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RendererTentPart extends TileEntitySpecialRenderer {

    private static final Map<String, IModelCustom> MODEL_CACHE = new HashMap<>();
    private static final ResourceLocation TEXTURE0 = new ResourceLocation("tentandwall", "textures/blocks/texture.png");
    private static final ResourceLocation TEXTURE1 = new ResourceLocation(
        "tentandwall",
        "textures/blocks/texture2.png");
    private static final ResourceLocation TEXTURE2 = new ResourceLocation(
        "tentandwall",
        "textures/blocks/texture3.png");

    private IModelCustom getModel(String path) {
        if (!MODEL_CACHE.containsKey(path)) {
            MODEL_CACHE.put(path, AdvancedModelLoader.loadModel(new ResourceLocation("tentandwall", "models/" + path)));
        }
        return MODEL_CACHE.get(path);
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTick) {
        if (!(tile instanceof TileEntityTentPartBase)) return;

        TileEntityTentPartBase part = (TileEntityTentPartBase) tile;

        // 获取亮度并设置光照
        int brightness = tile.getBlockType()
            .getMixedBrightnessForBlock(tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord);
        int l = brightness >> 0x10 & 0xFFFF;
        int i1 = brightness & 0xFFFF;
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) l, (float) i1);

        String modelPath = getModelPath(
            tile.getBlockType()
                .getUnlocalizedName());
        if (modelPath == null) return;

        IModelCustom model = getModel(modelPath);

        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5, y, z + 0.5); // 移动到方块中心

        // 应用平移（向内移动）
        GL11.glTranslated(part.getTransX(), part.getTransY(), part.getTransZ());

        int rot = part.getRotation();
        GL11.glRotatef(rot, 0, 1, 0); // 绕 Y 轴旋转

        int texIdx = part.getTextureIndex();
        ResourceLocation tex;
        if (texIdx == 1) {
            tex = TEXTURE1;
        } else if (texIdx == 2) {
            tex = TEXTURE2;
        } else {
            tex = TEXTURE0;
        }
        bindTexture(tex);

        model.renderAll();
        GL11.glPopMatrix();
    }

    private String getModelPath(String blockName) {
        String name = blockName.replace("tile.", "");
        switch (name) {
            case "tentPart1":
                return "tentPart1.obj";
            case "tentPart2":
                return "tentPart2.obj";
            case "tentPart3":
                return "tentPart3.obj";
            case "tentPart4":
                return "tentPart4.obj";
            case "tentPart21":
                return "tentPart1.obj";
            case "tentPart22":
                return "tentPart2.obj";
            case "tentPart23":
                return "tentPart3.obj";
            case "tentPart24":
                return "tentPart4.obj";
            case "001tentrender":
                return "tentmodel1.obj";
            default:
                return null;
        }
    }

    public static void register() {
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTentPart.class, new RendererTentPart());
    }
}
