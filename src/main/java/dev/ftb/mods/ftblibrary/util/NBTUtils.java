package dev.ftb.mods.ftblibrary.util;

import java.io.DataOutputStream;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;

public class NBTUtils {

    public static long getSizeInBytes(NBTTagCompound nbt, boolean compressed) {
        try {
            var byteCounter = new ByteCounterOutputStream();

            if (compressed) {
                CompressedStreamTools.writeCompressed(nbt, byteCounter);
            } else {
                CompressedStreamTools.write(nbt, new DataOutputStream(byteCounter));
            }

            return byteCounter.getSize();
        } catch (Exception ex) {
            return -1L;
        }
    }
}
