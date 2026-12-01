package dev.ftb.mods.ftblibrary.integration.stages;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

import dev.ftb.mods.ftblibrary.net.SyncGameStagesMessage;
import dev.ftb.mods.ftblibrary.platform.network.Server2PlayNetworking;
import dev.ftb.mods.ftblibrary.util.PlayerTags;

/** Game stages as player tags ({@link PlayerTags}), as upstream does with entity tags. */
public class EntityTagStageProvider implements StageProvider {

    @Override
    public boolean has(EntityPlayer player, String stage) {
        return PlayerTags.has(player, stage);
    }

    @Override
    public void add(EntityPlayerMP player, String stage) {
        PlayerTags.add(player, stage);
        Server2PlayNetworking.send(player, SyncGameStagesMessage.add(stage));
    }

    @Override
    public void remove(EntityPlayerMP player, String stage) {
        PlayerTags.remove(player, stage);
        Server2PlayNetworking.send(player, SyncGameStagesMessage.remove(stage));
    }

    @Override
    public void sync(EntityPlayerMP player) {
        Server2PlayNetworking.send(player, SyncGameStagesMessage.fullSync(player));
    }

    @Override
    public String getName() {
        return "Entity Tags";
    }
}
