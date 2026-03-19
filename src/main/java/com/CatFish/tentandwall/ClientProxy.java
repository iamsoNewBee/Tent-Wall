package com.CatFish.tentandwall;

import com.CatFish.tentandwall.client.renderer.RendererTentPack;
import com.CatFish.tentandwall.client.renderer.RendererTentPart;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        // 注册部件渲染器（只注册一次）
        RendererTentPart.register();
        // 注册帐篷包渲染器
        RendererTentPack.register();
    }
}
