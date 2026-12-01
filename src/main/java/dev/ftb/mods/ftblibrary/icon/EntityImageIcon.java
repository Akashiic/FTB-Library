package dev.ftb.mods.ftblibrary.icon;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import org.apache.commons.lang3.tuple.Pair;
import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.ftb.mods.ftblibrary.client.icon.EntityImageIconRenderer;
import dev.ftb.mods.ftblibrary.client.icon.IconRenderer;
import dev.ftb.mods.ftblibrary.modern.resources.Identifiers;

public class EntityImageIcon extends Icon<EntityImageIcon> {

    private final Icon<?> mainIcon;
    private final List<Icon<?>> childIcons;
    @Nullable
    private final Slice mainSlice;
    private final List<ChildIconData> children;
    private final Color4I color;

    public EntityImageIcon(ResourceLocation mainTexture, @Nullable Slice mainSlice, List<ChildIconData> children,
        EntityIconLoader.@Nullable WidthHeight defaultImageSize, Color4I color) {
        this.mainSlice = mainSlice;
        this.children = children;
        this.color = color;

        mainIcon = createIcon(mainTexture, mainSlice, defaultImageSize);
        childIcons = children.stream()
            .map(c -> createIcon(c.texture.orElse(mainTexture), c.slice, defaultImageSize))
            .collect(Collectors.toList());
    }

    public EntityImageIcon(ResourceLocation mainTexture, @Nullable Slice mainSlice, List<ChildIconData> children,
        EntityIconLoader.@Nullable WidthHeight defaultImageSize) {
        this(mainTexture, mainSlice, children, defaultImageSize, Color4I.WHITE);
    }

    private EntityImageIcon(Icon<?> mainIcon, List<Icon<?>> childIcons, @Nullable Slice mainSlice,
        List<ChildIconData> children, Color4I color) {
        this.mainSlice = mainSlice;
        this.children = children;
        this.color = color;
        this.mainIcon = mainIcon;
        this.childIcons = childIcons;
    }

    public int getDrawWidth(int defWidth) {
        return mainSlice == null ? defWidth : mainSlice.width;
    }

    public int getDrawHeight(int defHeight) {
        return mainSlice == null ? defHeight : mainSlice.height;
    }

    public Icon<?> getMainIcon() {
        return mainIcon;
    }

    public List<Icon<?>> getChildIcons() {
        return childIcons;
    }

    public Stream<Pair<Icon<?>, ChildIconData>> children() {
        return java.util.stream.IntStream.range(0, Math.min(childIcons.size(), children.size()))
            .mapToObj(i -> Pair.of(childIcons.get(i), children.get(i)));
    }

    public Color4I getColor() {
        return color;
    }

    @Override
    public Icon<EntityImageIcon> copy() {
        return new EntityImageIcon(mainIcon, childIcons, mainSlice, children, color);
    }

    @Override
    public Icon<EntityImageIcon> withColor(Color4I newColor) {
        return new EntityImageIcon(mainIcon, childIcons, mainSlice, children, newColor);
    }

    @Override
    public IconRenderer<EntityImageIcon> getRenderer() {
        return EntityImageIconRenderer.INSTANCE;
    }

    public record Offset(int x, int y) {

        public static final Codec<Offset> CODEC = RecordCodecBuilder.create(
            builder -> builder.group(
                Codec.INT.fieldOf("x")
                    .forGetter(o -> o.x),
                Codec.INT.fieldOf("y")
                    .forGetter(o -> o.y))
                .apply(builder, Offset::new));
    }

    public record Slice(int x, int y, int width, int height) {

        public static final Codec<Slice> CODEC = RecordCodecBuilder.create(
            builder -> builder.group(
                Codec.INT.fieldOf("x")
                    .forGetter(o -> o.x),
                Codec.INT.fieldOf("y")
                    .forGetter(o -> o.y),
                Codec.INT.fieldOf("width")
                    .forGetter(s -> s.width),
                Codec.INT.fieldOf("height")
                    .forGetter(s -> s.height))
                .apply(builder, Slice::new));
    }

    public record ChildIconData(Optional<ResourceLocation> texture, Slice slice, Optional<Offset> offset) {

        public static final Codec<ChildIconData> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                Identifiers.CODEC.optionalFieldOf("texture")
                    .forGetter(entityImageIcon -> entityImageIcon.texture),
                Slice.CODEC.fieldOf("slice")
                    .forGetter(ChildIconData::slice),
                Offset.CODEC.optionalFieldOf("offset")
                    .forGetter(ChildIconData::offset))
                .apply(instance, ChildIconData::new));
    }

    private Icon<?> createIcon(ResourceLocation texture, @Nullable Slice slice,
        EntityIconLoader.@Nullable WidthHeight defaultImageSize) {
        // The texture's real size, read from the resource (1.7.10 entity textures are often 64x32 where modern ones
        // are 64x64, and resource packs may scale them).
        try (java.io.InputStream in = Minecraft.getMinecraft()
            .getResourceManager()
            .getResource(texture)
            .getInputStream()) {
            java.awt.image.BufferedImage image = javax.imageio.ImageIO.read(in);
            ImageIcon imageIcon = new ImageIcon(texture);
            if (slice != null) {
                int textureWidth = image.getWidth();
                int textureHeight = image.getHeight();
                if (defaultImageSize != null) {
                    int defaultTextureWidth = defaultImageSize.width();
                    int defaultTextureHeight = defaultImageSize.height();

                    float scaleX = (float) textureWidth / defaultTextureWidth;
                    float scaleY = (float) textureHeight / defaultTextureHeight;
                    return imageIcon.withUV(
                        slice.x * scaleX,
                        slice.y * scaleY,
                        slice.width * scaleX,
                        slice.height * scaleY,
                        textureWidth,
                        textureHeight);
                } else {
                    return imageIcon.withUV(slice.x, slice.y, slice.width, slice.height, textureWidth, textureHeight);
                }
            }
            return imageIcon;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load image: " + texture, e);
        }
    }
}
