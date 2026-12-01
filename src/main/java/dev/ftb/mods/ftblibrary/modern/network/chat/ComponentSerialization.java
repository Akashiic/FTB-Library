package dev.ftb.mods.ftblibrary.modern.network.chat;

import java.util.List;
import java.util.Optional;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.ftb.mods.ftblibrary.modern.network.codec.ByteBufCodecs;
import dev.ftb.mods.ftblibrary.modern.network.codec.StreamCodec;
import io.netty.buffer.ByteBuf;

/**
 * The modern {@code ComponentSerialization} (MC 26.1): a component as a string (plain text) or an object with
 * {@code text} or {@code translate} (+ {@code fallback}, {@code with}), the style fields, {@code extra},
 * {@code click_event} and {@code hover_event}, close to the modern JSON format. The network codec sends the same
 * structure as NBT, as modern does.
 */
public final class ComponentSerialization {

    private ComponentSerialization() {}

    private static final MapCodec<ClickEvent> CLICK_EVENT = RecordCodecBuilder.mapCodec(
        i -> i.group(
            Codec.STRING.fieldOf("action")
                .forGetter(
                    e -> e.action()
                        .getSerializedName()),
            Codec.STRING.fieldOf("value")
                .forGetter(ClickEvent::valueString))
            .apply(i, (action, value) -> {
                ClickEvent.Action a = ClickEvent.Action.byName(action);
                return ClickEvent.of(a == null ? ClickEvent.Action.COPY_TO_CLIPBOARD : a, value);
            }));

    public static final MapCodec<Style> STYLE_MAP_CODEC = RecordCodecBuilder.<Style>mapCodec(
        i -> i.group(
            TextColor.CODEC.optionalFieldOf("color")
                .forGetter(s -> Optional.ofNullable(s.getColor())),
            Codec.BOOL.optionalFieldOf("bold")
                .forGetter(s -> Optional.ofNullable(s.boldRaw())),
            Codec.BOOL.optionalFieldOf("italic")
                .forGetter(s -> Optional.ofNullable(s.italicRaw())),
            Codec.BOOL.optionalFieldOf("underlined")
                .forGetter(s -> Optional.ofNullable(s.underlinedRaw())),
            Codec.BOOL.optionalFieldOf("strikethrough")
                .forGetter(s -> Optional.ofNullable(s.strikethroughRaw())),
            Codec.BOOL.optionalFieldOf("obfuscated")
                .forGetter(s -> Optional.ofNullable(s.obfuscatedRaw())),
            CLICK_EVENT.codec()
                .optionalFieldOf("click_event")
                .forGetter(s -> Optional.ofNullable(s.getClickEvent())),
            Codec.lazyInitialized(() -> ComponentSerialization.CODEC)
                .optionalFieldOf("hover_event")
                .forGetter(
                    s -> s.getHoverEvent() instanceof HoverEvent.ShowText show ? Optional.of(show.value())
                        : Optional.empty()),
            Codec.STRING.optionalFieldOf("insertion")
                .forGetter(s -> Optional.ofNullable(s.getInsertion())))
            .apply(
                i,
                (color, bold, italic, underlined, strikethrough, obfuscated, click, hover, insertion) -> Style.create(
                    color.orElse(null),
                    bold.orElse(null),
                    italic.orElse(null),
                    underlined.orElse(null),
                    strikethrough.orElse(null),
                    obfuscated.orElse(null),
                    click.orElse(null),
                    hover.<HoverEvent>map(HoverEvent.ShowText::new)
                        .orElse(null),
                    insertion.orElse(null))));

    public static final Codec<Style> STYLE_CODEC = STYLE_MAP_CODEC.codec();

    /** A translation argument: a component, or a plain value kept as text. */
    private static Codec<Object> argCodec(Codec<Component> component) {
        return Codec.either(Codec.STRING, component)
            .xmap(
                e -> e.map(s -> (Object) s, c -> c),
                o -> o instanceof Component c ? Either.right(c) : Either.left(String.valueOf(o)));
    }

    public static final Codec<Component> CODEC = Codec.recursive("Component", self -> {
        MapCodec<Component> object = RecordCodecBuilder.<Component>mapCodec(
            i -> i.group(
                Codec.STRING.optionalFieldOf("text")
                    .forGetter(
                        c -> c.getContents() instanceof PlainTextContents p ? Optional.of(p.text()) : Optional.empty()),
                Codec.STRING.optionalFieldOf("translate")
                    .forGetter(
                        c -> c.getContents() instanceof TranslatableContents t ? Optional.of(t.getKey())
                            : Optional.empty()),
                Codec.STRING.optionalFieldOf("fallback")
                    .forGetter(
                        c -> c.getContents() instanceof TranslatableContents t ? Optional.ofNullable(t.getFallback())
                            : Optional.empty()),
                argCodec(self).listOf()
                    .optionalFieldOf("with")
                    .forGetter(
                        c -> c.getContents() instanceof TranslatableContents t && t.getArgs().length > 0
                            ? Optional.of(List.of(t.getArgs()))
                            : Optional.empty()),
                STYLE_MAP_CODEC.forGetter(Component::getStyle),
                self.listOf()
                    .optionalFieldOf("extra", List.of())
                    .forGetter(Component::getSiblings))
                .apply(i, (text, translate, fallback, with, style, extra) -> {
                    MutableComponent out;
                    if (translate.isPresent()) {
                        Object[] args = with.map(List::toArray)
                            .orElse(TranslatableContents.NO_ARGS);
                        out = MutableComponent
                            .create(new TranslatableContents(translate.get(), fallback.orElse(null), args));
                    } else {
                        out = Component.literal(text.orElse(""));
                    }
                    out.setStyle(style);
                    for (Component sibling : extra) {
                        out.append(sibling);
                    }
                    return out;
                }));
        Codec<Component> objectCodec = object.codec();
        // Plain text with no style nor siblings is written as a string, as modern does.
        return Codec.either(Codec.STRING, objectCodec)
            .flatXmap(
                e -> DataResult.success(e.map(Component::literal, c -> c)),
                c -> DataResult
                    .success(isPlain(c) ? Either.left(((PlainTextContents) c.getContents()).text()) : Either.right(c)));
    });

    public static final StreamCodec<ByteBuf, Component> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    public static final StreamCodec<ByteBuf, Optional<Component>> OPTIONAL_STREAM_CODEC = ByteBufCodecs
        .optional(STREAM_CODEC);

    private static boolean isPlain(Component c) {
        return c.getContents() instanceof PlainTextContents && c.getStyle()
            .isEmpty()
            && c.getSiblings()
                .isEmpty();
    }
}
