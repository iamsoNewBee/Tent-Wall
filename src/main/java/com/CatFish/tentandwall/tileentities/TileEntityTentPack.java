package com.CatFish.tentandwall.tileentities;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

public class TileEntityTentPack extends TileEntity {

    private float rotation = 0;
    private int textureIndex = 0;
    private int originalTextureIndex = 0;
    private float scaleX = 1.0f, scaleY = 1.0f, scaleZ = 1.0f;
    private float transX = 0, transY = 0, transZ = 0;
    private boolean isOpen = false;

    // Rotation
    public float getRotation() {
        return rotation;
    }

    public void setRotation(float rot) {
        this.rotation = rot;
        markDirty();
        if (worldObj != null) {
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }
    }

    // Texture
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

    // Original Texture (for drops)
    public int getOriginalTextureIndex() {
        return originalTextureIndex;
    }

    public void setOriginalTextureIndex(int idx) {
        this.originalTextureIndex = idx;
        markDirty();
        if (worldObj != null) {
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }
    }

    // Scale
    public float getScaleX() {
        return scaleX;
    }

    public float getScaleY() {
        return scaleY;
    }

    public float getScaleZ() {
        return scaleZ;
    }

    public void setScale(float x, float y, float z) {
        this.scaleX = x;
        this.scaleY = y;
        this.scaleZ = z;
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

    // Open state
    public boolean isOpen() {
        return isOpen;
    }

    public void setOpen(boolean open) {
        this.isOpen = open;
        markDirty();
        if (worldObj != null) {
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        rotation = tag.getFloat("rotation");
        textureIndex = tag.getInteger("textureIndex");
        originalTextureIndex = tag.getInteger("originalTextureIndex");
        scaleX = tag.getFloat("scaleX");
        scaleY = tag.getFloat("scaleY");
        scaleZ = tag.getFloat("scaleZ");
        transX = tag.getFloat("transX");
        transY = tag.getFloat("transY");
        transZ = tag.getFloat("transZ");
        isOpen = tag.getBoolean("isOpen");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setFloat("rotation", rotation);
        tag.setInteger("textureIndex", textureIndex);
        tag.setInteger("originalTextureIndex", originalTextureIndex);
        tag.setFloat("scaleX", scaleX);
        tag.setFloat("scaleY", scaleY);
        tag.setFloat("scaleZ", scaleZ);
        tag.setFloat("transX", transX);
        tag.setFloat("transY", transY);
        tag.setFloat("transZ", transZ);
        tag.setBoolean("isOpen", isOpen);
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
}
