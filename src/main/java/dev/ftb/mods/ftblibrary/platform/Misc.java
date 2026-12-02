package dev.ftb.mods.ftblibrary.platform;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;

import dev.ftb.mods.ftblibrary.modern.network.chat.Component;

/** Loader-specific helpers; 1.7.10 has blocks with metadata where upstream has block states. */
public interface Misc {

    Component componentWithLinks(String message);

    /** Clears the cached display name (Forge's {@code PlayerEvent.NameFormat} result). */
    void refreshDisplayName(EntityPlayer player);

    /** Millibuckets, as Forge counts fluids. */
    long bucketFluidAmount();

    boolean isFakePlayer(EntityPlayer player);

    boolean isRailBlock(Block block);

    boolean playerHasCorrectTool(EntityPlayer player, int x, int y, int z, Block block, int meta);

    /** No log stripping in 1.7.10. */
    boolean canAxeStrip(ItemStack stack);

    boolean canTillSoil(ItemStack stack);

    /** No path blocks in 1.7.10. */
    boolean canFlattenPath(ItemStack stack);

    /** The 1.7.10 equivalent of "has component changes": the stack has NBT. */
    boolean hasComponentPatch(ItemStack stack);

    MapColor getMapColor(Block block, int meta, IBlockAccess level, int x, int y, int z, MapColor defaultColor);
}
