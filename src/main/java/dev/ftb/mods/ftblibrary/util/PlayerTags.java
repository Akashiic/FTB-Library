package dev.ftb.mods.ftblibrary.util;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

/**
 * Modern entity tags ({@code Entity#entityTags()}, {@code /tag}) for 1.7.10 players: a string set kept in the player's
 * persisted Forge data, so it survives death and relog. Upstream uses them as the fallback game stages.
 */
public final class PlayerTags {

    private static final String KEY = "ftblibrary:tags";

    private PlayerTags() {}

    private static NBTTagCompound persisted(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
            data.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        }
        return data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }

    public static Set<String> get(EntityPlayer player) {
        NBTTagList list = persisted(player).getTagList(KEY, 8);
        Set<String> tags = new LinkedHashSet<>();
        for (int i = 0; i < list.tagCount(); i++) {
            tags.add(list.getStringTagAt(i));
        }
        return tags;
    }

    public static boolean has(EntityPlayer player, String tag) {
        return get(player).contains(tag);
    }

    public static void set(EntityPlayer player, Collection<String> tags) {
        NBTTagList list = new NBTTagList();
        for (String tag : new LinkedHashSet<>(tags)) {
            list.appendTag(new NBTTagString(tag));
        }
        persisted(player).setTag(KEY, list);
    }

    public static boolean add(EntityPlayer player, String tag) {
        Set<String> tags = get(player);
        boolean added = tags.add(tag);
        if (added) {
            set(player, tags);
        }
        return added;
    }

    public static boolean remove(EntityPlayer player, String tag) {
        Set<String> tags = get(player);
        boolean removed = tags.remove(tag);
        if (removed) {
            set(player, tags);
        }
        return removed;
    }
}
