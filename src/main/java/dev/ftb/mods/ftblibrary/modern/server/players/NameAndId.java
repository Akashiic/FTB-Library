package dev.ftb.mods.ftblibrary.modern.server.players;

import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.ftb.mods.ftblibrary.modern.core.UUIDUtil;

/** The modern {@code NameAndId} (MC 26.1): a player's UUID and name. */
public record NameAndId(UUID id, String name) {

    public static final Codec<NameAndId> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            UUIDUtil.LENIENT_CODEC.fieldOf("id")
                .forGetter(NameAndId::id),
            Codec.STRING.fieldOf("name")
                .forGetter(NameAndId::name))
            .apply(i, NameAndId::new));

    public NameAndId(GameProfile profile) {
        this(profile.getId(), profile.getName());
    }

    public static NameAndId of(EntityPlayer player) {
        return new NameAndId(player.getGameProfile());
    }

    /** GameProfile-style getters, so code written for either type reads the same. */
    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public GameProfile toProfile() {
        return new GameProfile(id, name);
    }
}
