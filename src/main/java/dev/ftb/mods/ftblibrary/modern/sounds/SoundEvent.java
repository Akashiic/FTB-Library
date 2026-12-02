package dev.ftb.mods.ftblibrary.modern.sounds;

import net.minecraft.util.ResourceLocation;

/** The modern {@code SoundEvent} (MC 26.1): in 1.7.10 a sound is named by its sounds.json entry. */
public record SoundEvent(ResourceLocation location) {

    public static SoundEvent of(String id) {
        return new SoundEvent(new ResourceLocation(id));
    }
}
