package com.CatFish.tentandwall.network;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class ParticleMessage implements IMessage {

    private List<int[]> positions = new ArrayList<>();

    public ParticleMessage() {}

    public ParticleMessage(List<int[]> positions) {
        this.positions = positions;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        int count = buf.readInt();
        for (int i = 0; i < count; i++) {
            int x = buf.readInt();
            int y = buf.readInt();
            int z = buf.readInt();
            positions.add(new int[] { x, y, z });
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(positions.size());
        for (int[] pos : positions) {
            buf.writeInt(pos[0]);
            buf.writeInt(pos[1]);
            buf.writeInt(pos[2]);
        }
    }

    public static class Handler implements IMessageHandler<ParticleMessage, IMessage> {

        @Override
        public IMessage onMessage(final ParticleMessage message, MessageContext ctx) {
            if (ctx.side.isClient()) {
                // 使用 func_152344_a 调度到主线程执行粒子生成（1.7.10 MCP 映射名）
                Minecraft.getMinecraft()
                    .func_152344_a(new Runnable() {

                        @Override
                        public void run() {
                            World world = Minecraft.getMinecraft().theWorld;
                            if (world != null) {
                                for (int[] pos : message.positions) {
                                    for (int i = 0; i < 6; i++) {
                                        double d0 = pos[0] + world.rand.nextDouble();
                                        double d1 = pos[1] + world.rand.nextDouble() * 0.5;
                                        double d2 = pos[2] + world.rand.nextDouble();
                                        world.spawnParticle("cloud", d0, d1, d2, 0.0, 0.05, 0.0);
                                    }
                                }
                            }
                        }
                    });
            }
            return null;
        }
    }
}
