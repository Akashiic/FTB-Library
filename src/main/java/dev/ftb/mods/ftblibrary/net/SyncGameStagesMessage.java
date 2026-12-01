package dev.ftb.mods.ftblibrary.net;

import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.platform.network.PacketContext;
import dev.ftb.mods.ftblibrary.util.NetworkHelper;
import dev.ftb.mods.ftblibrary.modern.network.FriendlyByteBuf;
import dev.ftb.mods.ftblibrary.modern.network.codec.ByteBufCodecs;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import dev.ftb.mods.ftblibrary.modern.network.protocol.CustomPacketPayload;
import net.minecraft.entity.player.EntityPlayer;

import dev.ftb.mods.ftblibrary.util.PlayerTags;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

public record SyncGameStagesMessage(Collection<String> stages, Operation op) implements CustomPacketPayload {
    public static final Type<SyncGameStagesMessage> TYPE = new Type<>(FTBLibrary.id("sync_game_stage"));
    public static final StreamCodec<FriendlyByteBuf, SyncGameStagesMessage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.collection(ArrayList::new)), SyncGameStagesMessage::stages,
            NetworkHelper.enumStreamCodec(Operation.class), SyncGameStagesMessage::op,
            SyncGameStagesMessage::new
    );

    public SyncGameStagesMessage(Collection<String> stages, Operation op) {
        this.stages = Set.copyOf(stages);
        this.op = op;
    }

    public static SyncGameStagesMessage add(String tag) {
        return new SyncGameStagesMessage(List.of(tag), Operation.ADD);
    }

    public static SyncGameStagesMessage add(Collection<String> tags) {
        return new SyncGameStagesMessage(tags, Operation.ADD);
    }

    public static SyncGameStagesMessage remove(String tag) {
        return new SyncGameStagesMessage(List.of(tag), Operation.REMOVE);
    }

    public static SyncGameStagesMessage fullSync(EntityPlayer player) {
        return new SyncGameStagesMessage(PlayerTags.get(player), Operation.REPLACE);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncGameStagesMessage message, PacketContext context) {
        context.enqueue(() -> {
            switch (message.op) {
                case ADD -> message.stages.forEach(s -> PlayerTags.add(context.player(), s));
                case REMOVE -> message.stages.forEach(s -> PlayerTags.remove(context.player(), s));
                case REPLACE -> PlayerTags.set(context.player(), message.stages);
            }
        });
    }

    public enum Operation {
        ADD,
        REMOVE,
        REPLACE
    }
}
