package com.CatFish.tentandwall.tileentities;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityTentPartBase extends TileEntity {

    protected int rotation;
    protected int textureIndex;
    protected float transX = 0;
    protected float transY = 0;
    protected float transZ = 0;

    // Rotation
    public int getRotation() {
        return rotation;
    }

    public void setRotation(int rot) {
        this.rotation = rot;
        markDirty();
    }

    // TextureIndex
    public int getTextureIndex() {
        return textureIndex;
    }

    public void setTextureIndex(int idx) {
        this.textureIndex = idx;
        markDirty();
        if (worldObj != null) {
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }
    }

    // Translation
    public float getTransX() {
        return transX;
    }

    public float getTransY() {
        return transY;
    }

    public float getTransZ() {
        return transZ;
    }

    public void setTranslation(float x, float y, float z) {
        this.transX = x;
        this.transY = y;
        this.transZ = z;
        markDirty();
        if (worldObj != null) {
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        rotation = tag.getInteger("rotation");
        textureIndex = tag.getInteger("textureIndex");
        transX = tag.getFloat("transX");
        transY = tag.getFloat("transY");
        transZ = tag.getFloat("transZ");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("rotation", rotation);
        tag.setInteger("textureIndex", textureIndex);
        tag.setFloat("transX", transX);
        tag.setFloat("transY", transY);
        tag.setFloat("transZ", transZ);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        readFromNBT(pkt.func_148857_g());
        worldObj.markBlockRangeForRenderUpdate(xCoord, yCoord, zCoord, xCoord, yCoord, zCoord);
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        // 返回一个足够大的包围盒，确保模型无论平移多远都能被渲染
        // 以方块为中心，各方向延伸 3 格（可根据实际模型大小调整）
        return AxisAlignedBB.getBoundingBox(xCoord - 3, yCoord - 3, zCoord - 3, xCoord + 4, yCoord + 4, zCoord + 4);
    }

}
