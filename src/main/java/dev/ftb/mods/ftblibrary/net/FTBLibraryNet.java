package dev.ftb.mods.ftblibrary.net;

import dev.ftb.mods.ftblibrary.util.NetworkHelper;

/** The NBT editor, known-registries sync and test screen packets of upstream are not ported. */
public class FTBLibraryNet {

    public static void register() {
        NetworkHelper.registerS2C(EditConfigPacket.TYPE, EditConfigPacket.STREAM_CODEC, EditConfigPacket::handle);
        NetworkHelper.registerS2C(
            EditConfigChoicePacket.TYPE,
            EditConfigChoicePacket.STREAM_CODEC,
            EditConfigChoicePacket::handle);
        NetworkHelper.registerS2C(
            SyncConfigFromServerPacket.TYPE,
            SyncConfigFromServerPacket.STREAM_CODEC,
            SyncConfigFromServerPacket::handle);
        NetworkHelper.registerS2C(
            SidebarButtonVisibilityPacket.TYPE,
            SidebarButtonVisibilityPacket.STREAM_CODEC,
            SidebarButtonVisibilityPacket::handle);
        NetworkHelper.registerS2C(
            SyncClientPermissionPacket.TYPE,
            SyncClientPermissionPacket.STREAM_CODEC,
            SyncClientPermissionPacket::handle);
        NetworkHelper
            .registerS2C(OverlayMessagePacket.TYPE, OverlayMessagePacket.STREAM_CODEC, OverlayMessagePacket::handle);
        NetworkHelper
            .registerS2C(SyncGameStagesMessage.TYPE, SyncGameStagesMessage.STREAM_CODEC, SyncGameStagesMessage::handle);

        NetworkHelper.registerC2S(
            SyncConfigToServerPacket.TYPE,
            SyncConfigToServerPacket.STREAM_CODEC,
            SyncConfigToServerPacket::handle);
    }
}
