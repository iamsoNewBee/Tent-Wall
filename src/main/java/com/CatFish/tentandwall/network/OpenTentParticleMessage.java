package com.CatFish.tentandwall.network;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class OpenTentParticleMessage implements IMessage {

    private int x, y, z;

    public OpenTentParticleMessage() {}

    public OpenTentParticleMessage(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
    }

    public static class Handler implements IMessageHandler<OpenTentParticleMessage, IMessage> {

        @Override
        public IMessage onMessage(final OpenTentParticleMessage msg, MessageContext ctx) {
            if (ctx.side.isClient()) {
                Minecraft.getMinecraft()
                    .func_152344_a(new Runnable() {

                        @Override
                        public void run() {
                            World world = Minecraft.getMinecraft().theWorld;
                            if (world != null) {
                                world.spawnParticle("cloud", msg.x + 0.5, msg.y + 1.0, msg.z + 0.5, 0, 0.1, 0);
                                world.spawnParticle("cloud", msg.x + 0.5, msg.y + 1.0, msg.z + 0.5, 0.05, 0.1, 0.05);
                                world.spawnParticle("cloud", msg.x + 0.5, msg.y + 1.0, msg.z + 0.5, -0.05, 0.1, -0.05);
                            }
                        }
                    });
            }
            return null;
        }
    }
}
