package dev.ftb.mods.ftblibrary.modern.network.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import net.minecraft.nbt.NBTBase;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;

import dev.ftb.mods.ftblibrary.modern.ChatFormatting;
import dev.ftb.mods.ftblibrary.modern.locale.Language;
import dev.ftb.mods.ftblibrary.modern.nbt.NbtOps;
import dev.ftb.mods.ftblibrary.modern.network.FriendlyByteBuf;
import dev.ftb.mods.ftblibrary.modern.util.FormattedCharSequence;
import io.netty.buffer.Unpooled;

class ComponentTest {

    @Test
    void untranslatedKeysShowTheKeyOrTheFallback() {
        // No language is loaded in unit tests: every key is missing.
        assertEquals(
            "ftb.missing.key",
            Component.translatable("ftb.missing.key")
                .getString());
        assertEquals(
            "Fallback",
            Component.translatableWithFallback("ftb.missing.key", "Fallback")
                .getString());
    }

    @Test
    void translationArgumentsKeepTheirStyle() {
        Component name = Component.literal("Alex")
            .withStyle(ChatFormatting.GOLD);
        Component c = Component.translatableWithFallback("ftb.k", "Hello %s, %2$s%%!", name, 3)
            .withStyle(ChatFormatting.ITALIC);
        assertEquals("Hello Alex, 3%!", c.getString());
        FormattedCharSequence seq = Language.getInstance()
            .getVisualOrder(c);
        List<FormattedCharSequence.Segment> segments = seq.segments();
        assertEquals(
            "Alex",
            segments.get(1)
                .text());
        assertEquals(
            TextColor.fromLegacyFormat(ChatFormatting.GOLD),
            segments.get(1)
                .style()
                .getColor());
        assertTrue(
            segments.get(1)
                .style()
                .isItalic(),
            "the parent style is inherited");
        assertNull(
            segments.get(0)
                .style()
                .getColor());
    }

    @Test
    void badFormatsFallBackToTheRawString() {
        assertEquals(
            "100% sure",
            Component.translatableWithFallback("ftb.k", "100% sure")
                .getString());
    }

    @Test
    void siblingsAndGetStringWithLimit() {
        MutableComponent c = Component.literal("ab")
            .append("cd")
            .append(Component.literal("ef"));
        assertEquals("abcdef", c.getString());
        assertEquals("abcd", c.getString(4));
        assertEquals(c, c.copy());
    }

    @Test
    void styleInheritance() {
        Style parent = Style.EMPTY.withColor(ChatFormatting.RED)
            .withBold(true);
        Style child = Style.EMPTY.withBold(false)
            .withItalic(true);
        Style merged = child.applyTo(parent);
        assertEquals(TextColor.fromLegacyFormat(ChatFormatting.RED), merged.getColor());
        assertTrue(!merged.isBold() && merged.isItalic());
        assertEquals(Style.EMPTY, Style.EMPTY.withColor((TextColor) null));
    }

    @Test
    void codecRoundTripsThroughNbtAndJson() {
        Component c = Component.translatable(
            "ftb.k",
            Component.literal("x")
                .withColor(0x123456),
            "plain",
            5)
            .withStyle(
                s -> s.withClickEvent(new ClickEvent.RunCommand("ftbteams info"))
                    .withHoverEvent(new HoverEvent.ShowText(Component.literal("tip"))))
            .append(
                Component.literal("!")
                    .withStyle(ChatFormatting.BOLD));
        NBTBase tag = ComponentSerialization.CODEC.encodeStart(NbtOps.INSTANCE, c)
            .getOrThrow();
        Component fromNbt = ComponentSerialization.CODEC.parse(NbtOps.INSTANCE, tag)
            .getOrThrow();
        // Plain values come back as text, as with modern JSON.
        assertEquals(
            Component.translatable(
                "ftb.k",
                Component.literal("x")
                    .withColor(0x123456),
                "plain",
                "5")
                .withStyle(c.getStyle())
                .append(
                    c.getSiblings()
                        .get(0)),
            fromNbt);

        JsonElement json = ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, Component.literal("hi"))
            .getOrThrow();
        assertEquals("\"hi\"", json.toString(), "plain text is a JSON string");
        assertEquals(
            Component.literal("hi"),
            ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, json)
                .getOrThrow());
    }

    @Test
    void streamCodecRoundTrips() {
        Component c = Component.literal("net")
            .withColor(0xABCDEF);
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        ComponentSerialization.STREAM_CODEC.encode(buf, c);
        assertEquals(c, ComponentSerialization.STREAM_CODEC.decode(buf));
    }

    @Test
    void vanillaConversion() {
        Component c = Component.translatable(
            "commands.generic.usage",
            Component.literal("/x")
                .withColor(0xFF5555))
            .withStyle(ChatFormatting.BOLD);
        IChatComponent vanilla = VanillaComponents.toVanilla(c);
        ChatComponentTranslation t = assertInstanceOf(ChatComponentTranslation.class, vanilla);
        assertTrue(
            t.getChatStyle()
                .getBold());
        IChatComponent arg = (IChatComponent) t.getFormatArgs()[0];
        assertEquals(
            EnumChatFormatting.RED,
            arg.getChatStyle()
                .getColor(),
            "RGB becomes the nearest legacy colour");
        Component back = VanillaComponents.fromVanilla(new ChatComponentText("v"));
        assertEquals("v", back.getString());
    }

    @Test
    void chatFormattingMatchesVanillaCodes() {
        for (ChatFormatting f : ChatFormatting.values()) {
            assertEquals(
                f.toVanilla()
                    .getFormattingCode(),
                f.getChar());
            assertEquals(
                f.toVanilla()
                    .toString(),
                f.toString());
        }
        assertEquals(ChatFormatting.DARK_AQUA, ChatFormatting.getByName("dark_aqua"));
        assertEquals("ab", ChatFormatting.stripFormatting("§ca§lb"));
    }
}
