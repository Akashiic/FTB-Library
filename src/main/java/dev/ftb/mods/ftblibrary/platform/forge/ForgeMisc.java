package dev.ftb.mods.ftblibrary.platform.forge;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.material.MapColor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.FakePlayer;

import dev.ftb.mods.ftblibrary.modern.network.chat.Component;
import dev.ftb.mods.ftblibrary.modern.network.chat.VanillaComponents;
import dev.ftb.mods.ftblibrary.platform.Misc;

final class ForgeMisc implements Misc {

    @Override
    public Component componentWithLinks(String message) {
        return VanillaComponents.fromVanilla(ForgeHooks.newChatWithLinks(message));
    }

    @Override
    public void refreshDisplayName(EntityPlayer player) {
        player.refreshDisplayName();
    }

    @Override
    public long bucketFluidAmount() {
        return 1_000;
    }

    /** Hybrid servers can subclass real players. Forge fakes may also install a dummy handler. */
    @Override
    public boolean isFakePlayer(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP serverPlayer)) {
            return false;
        }
        if (serverPlayer instanceof FakePlayer) {
            return true;
        }
        var handler = serverPlayer.playerNetServerHandler;
        return handler == null || handler.playerEntity != serverPlayer
            || handler.netManager == null
            || handler.netManager.channel() == null;
    }

    @Override
    public boolean isRailBlock(Block block) {
        return block instanceof BlockRailBase;
    }

    @Override
    public boolean playerHasCorrectTool(EntityPlayer player, int x, int y, int z, Block block, int meta) {
        return ForgeHooks.canHarvestBlock(block, player, meta);
    }

    @Override
    public boolean canAxeStrip(ItemStack stack) {
        return false;
    }

    @Override
    public boolean canTillSoil(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemHoe;
    }

    @Override
    public boolean canFlattenPath(ItemStack stack) {
        return false;
    }

    @Override
    public boolean hasComponentPatch(ItemStack stack) {
        return stack != null && stack.hasTagCompound();
    }

    @Override
    public MapColor getMapColor(Block block, int meta, IBlockAccess level, int x, int y, int z, MapColor defaultColor) {
        MapColor color = block.getMapColor(meta);
        return color != null ? color : defaultColor;
    }
}
