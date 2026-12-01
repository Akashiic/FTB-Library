package dev.ftb.mods.ftblibrary.icon;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.Nullable;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.ftb.mods.ftblibrary.FTBLibrary;
import dev.ftb.mods.ftblibrary.modern.resources.Identifiers;
import dev.ftb.mods.ftblibrary.util.ModUtils;

/**
 * Map icons of entities ("faces"): {@code ftblibrary:textures/faces/<namespace>/<path>.png} or {@code .json}, keyed by
 * the modern entity id. 1.7.10 names entity types by class and by old names ("PigZombie", "Ozelot", mods'
 * "modid.Name"): {@link #modernId} turns those into modern ids, so upstream's face assets apply as they are.
 * Reloaded with client resources.
 */
public class EntityIconLoader implements IResourceManagerReloadListener {

    public static final Icon<?> NORMAL = Icon.getIcon("ftblibrary:textures/faces/normal.png");
    public static final Icon<?> HOSTILE = Icon.getIcon("ftblibrary:textures/faces/hostile.png");

    private static final Logger LOGGER = LogManager.getLogger("FTB Library entity icons");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting()
        .disableHtmlEscaping()
        .create();
    private static final Map<Class<? extends Entity>, Map<ResourceLocation, Icon<?>>> ICON_CACHE = new HashMap<>();
    private static final Map<Class<? extends Entity>, EntityIconSettings> ENTITY_SETTINGS = new HashMap<>();
    private static final Set<Class<? extends Entity>> DYNAMIC_JSON_TEXTURES = new HashSet<>();

    /** 1.7.10 vanilla entity names whose modern id is not just the lower-cased name. */
    private static final Map<String, String> VANILLA_RENAMES = Map.ofEntries(
        Map.entry("PigZombie", "zombified_piglin"),
        Map.entry("EntityHorse", "horse"),
        Map.entry("MushroomCow", "mooshroom"),
        Map.entry("Ozelot", "ocelot"),
        Map.entry("VillagerGolem", "iron_golem"),
        Map.entry("SnowMan", "snow_golem"),
        Map.entry("WitherBoss", "wither"),
        Map.entry("EnderDragon", "ender_dragon"),
        Map.entry("LavaSlime", "magma_cube"),
        Map.entry("CaveSpider", "cave_spider"),
        Map.entry("Giant", "giant"));

    public static final EntityIconLoader INSTANCE = new EntityIconLoader();

    private EntityIconLoader() {}

    /** The modern id of a 1.7.10 entity name: vanilla names, or {@code modid.Name} as FML registers mod entities. */
    public static ResourceLocation modernId(String entityName) {
        String renamed = VANILLA_RENAMES.get(entityName);
        if (renamed != null) {
            return new ResourceLocation("minecraft", renamed);
        }
        int dot = entityName.indexOf('.');
        if (dot > 0) {
            return new ResourceLocation(
                Identifiers.sanitizePath(entityName.substring(0, dot)),
                Identifiers.sanitizePath(toSnakeCase(entityName.substring(dot + 1))));
        }
        return new ResourceLocation("minecraft", Identifiers.sanitizePath(toSnakeCase(entityName)));
    }

    private static String toSnakeCase(String name) {
        return name.replaceAll("([a-z0-9])([A-Z])", "$1_$2");
    }

    @SuppressWarnings("unchecked")
    public static @Nullable ResourceLocation modernId(Class<? extends Entity> type) {
        Object name = EntityList.classToStringMapping.get(type);
        return name instanceof String s ? modernId(s) : null;
    }

    private static boolean exists(IResourceManager manager, ResourceLocation location) {
        try {
            manager.getResource(location)
                .getInputStream()
                .close();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void onResourceManagerReload(IResourceManager resourceManager) {
        Map<Class<? extends Entity>, EntityIconSettings> map = new HashMap<>();
        DYNAMIC_JSON_TEXTURES.clear();

        for (Object o : EntityList.classToStringMapping.entrySet()) {
            Map.Entry<Class<? extends Entity>, String> entry = (Map.Entry<Class<? extends Entity>, String>) o;
            Class<? extends Entity> entityType = entry.getKey();
            ResourceLocation id = modernId(entry.getValue());
            String basePath = getBasePath(id);

            EntityIconSettings entityIconSettings = null;

            if (exists(resourceManager, FTBLibrary.id(basePath + ".invisible"))) {
                LOGGER
                    .error("Entity {} is using legacy invisible texture, please update it to use the new system!", id);
                entityIconSettings = EntityIconSettings.legacy();
            }

            ResourceLocation json = FTBLibrary.id(basePath + ".json");
            if (exists(resourceManager, json)) {
                entityIconSettings = loadEntitySetting(id, resourceManager, json);
                DYNAMIC_JSON_TEXTURES.add(entityType);
            } else {
                ResourceLocation imgLoc = FTBLibrary.id(basePath + ".png");
                if (exists(resourceManager, imgLoc)) {
                    entityIconSettings = EntityIconSettings.forImage(imgLoc);
                }
            }

            // Upstream gives every non-misc mob a default; in 1.7.10 that is every living entity.
            if (entityIconSettings == null && EntityLiving.class.isAssignableFrom(entityType)) {
                if (ModUtils.isDevMode()) {
                    LOGGER.debug("Missing entity icon settings for {}", id);
                }
                entityIconSettings = EntityIconSettings.legacy();
            }

            if (entityIconSettings != null) {
                map.put(entityType, entityIconSettings);
            }
        }

        ICON_CACHE.clear();
        ENTITY_SETTINGS.clear();
        ENTITY_SETTINGS.putAll(map);
        FTBLibrary.LOGGER.debug(
            "loaded {} entity face icons ({} using dynamic json textures)",
            map.size(),
            DYNAMIC_JSON_TEXTURES.size());
    }

    public static boolean isDynamicTexture(Class<? extends Entity> type) {
        return DYNAMIC_JSON_TEXTURES.contains(type);
    }

    private static String getBasePath(ResourceLocation id) {
        return "textures/faces/" + id.getResourceDomain() + "/" + id.getResourcePath();
    }

    @Nullable
    private EntityIconSettings loadEntitySetting(ResourceLocation id, IResourceManager manager, ResourceLocation json) {
        try (InputStreamReader reader = new InputStreamReader(
            manager.getResource(json)
                .getInputStream(),
            StandardCharsets.UTF_8)) {
            JsonElement jsonElement = GSON.fromJson(reader, JsonElement.class);
            DataResult<EntityIconSettings> settings = EntityIconSettings.CODEC.parse(JsonOps.INSTANCE, jsonElement);
            return settings.getOrThrow();
        } catch (IOException e) {
            LOGGER.error("Failed to load entity icon settings for {}", id, e);
        } catch (IllegalStateException e) {
            LOGGER.error("Failed to parse entity icon settings for {}", id, e);
        }
        return null;
    }

    private static Optional<Icon<?>> getIconCache(Entity entity) {
        Optional<EntityIconSettings> opt = getSettings(entity.getClass());
        if (opt.isPresent()) {
            EntityIconSettings settings = opt.get();
            return settings.useMobTexture ? getIconFromVanillaRenderer(entity, settings)
                : settings.texture.map(texture -> getOrCreateIcon(entity.getClass(), texture, settings));
        }
        return Optional.empty();
    }

    /**
     * {@code Render#getEntityTexture}, protected. Reflection, not an access transformer: making it public breaks the
     * dev recompile, as every renderer overrides it as protected.
     */
    private static final java.lang.reflect.Method GET_ENTITY_TEXTURE = cpw.mods.fml.relauncher.ReflectionHelper
        .findMethod(Render.class, null, new String[] { "func_110775_a", "getEntityTexture" }, Entity.class);

    /** The texture the entity's renderer uses. */
    private static Optional<Icon<?>> getIconFromVanillaRenderer(Entity entity, EntityIconSettings settings) {
        Render renderer = RenderManager.instance.getEntityRenderObject(entity);
        ResourceLocation texture = null;
        try {
            texture = renderer == null ? null : (ResourceLocation) GET_ENTITY_TEXTURE.invoke(renderer, entity);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.debug("No texture from the renderer of {}: {}", entity, e.toString());
        }
        return texture == null ? Optional.empty() : Optional.of(getOrCreateIcon(entity.getClass(), texture, settings));
    }

    public static Optional<EntityIconSettings> getSettings(Class<? extends Entity> entityType) {
        return Optional.ofNullable(ENTITY_SETTINGS.get(entityType));
    }

    private static Icon<?> getOrCreateIcon(Class<? extends Entity> entityType, ResourceLocation texture,
        EntityIconSettings settings) {
        return ICON_CACHE.computeIfAbsent(entityType, i -> new HashMap<>())
            .computeIfAbsent(
                texture,
                t -> new EntityImageIcon(
                    t,
                    settings.mainSlice.orElse(null),
                    settings.children,
                    settings.defaultImageSize.orElse(null)));
    }

    public static Icon<?> getIcon(Entity entity) {
        return getIconCache(entity)
            .orElseGet(() -> entity instanceof IMob ? EntityIconLoader.HOSTILE : EntityIconLoader.NORMAL);
    }

    @SuppressWarnings("unchecked")
    public static Icon<?> getIcon(Class<? extends Entity> entityType) {
        Object name = EntityList.classToStringMapping.get(entityType);
        Entity entity = name instanceof String s && Minecraft.getMinecraft().theWorld != null
            ? EntityList.createEntityByName(s, Minecraft.getMinecraft().theWorld)
            : null;
        return entity == null ? EntityIconLoader.NORMAL : getIcon(entity);
    }

    public record EntityIconSettings(boolean useMobTexture, Optional<ResourceLocation> texture,
        Optional<EntityImageIcon.Slice> mainSlice, List<EntityImageIcon.ChildIconData> children,
        WidthHeight widthHeight, Optional<WidthHeight> defaultImageSize, double scale, boolean defaultEnabled) {

        private static final EntityIconSettings OLD_HIDDEN = new EntityIconSettings(
            false,
            Optional.empty(),
            Optional.empty(),
            List.of(),
            WidthHeight.DEFAULT,
            Optional.empty(),
            1D,
            true);

        public static final Codec<EntityIconSettings> CODEC = RecordCodecBuilder
            .<EntityIconSettings>create(
                builder -> builder.group(
                    Codec.BOOL.optionalFieldOf("use_mob_texture", false)
                        .forGetter(s -> s.useMobTexture),
                    Identifiers.CODEC.optionalFieldOf("texture")
                        .forGetter(s -> s.texture),
                    EntityImageIcon.Slice.CODEC.optionalFieldOf("slice")
                        .forGetter(entityIconData -> entityIconData.mainSlice),
                    EntityImageIcon.ChildIconData.CODEC.listOf()
                        .optionalFieldOf("children", List.of())
                        .forGetter(entityIconData -> entityIconData.children),
                    WidthHeight.CODEC.optionalFieldOf("size", WidthHeight.DEFAULT)
                        .forGetter(s -> s.widthHeight),
                    WidthHeight.CODEC.optionalFieldOf("default_image_size")
                        .forGetter(s -> s.defaultImageSize),
                    Codec.DOUBLE.optionalFieldOf("scale", 1D)
                        .forGetter(s -> s.scale),
                    Codec.BOOL.optionalFieldOf("default_enabled", true)
                        .forGetter(s -> s.defaultEnabled))
                    .apply(builder, EntityIconSettings::new))
            .validate(
                settings -> settings.texture()
                    .isEmpty() && !settings.useMobTexture
                        ? DataResult.error(() -> "Texture is required if use_mob_texture is false")
                        : DataResult.success(settings));

        public static EntityIconSettings forImage(ResourceLocation imgLoc) {
            return new EntityIconSettings(
                false,
                Optional.of(imgLoc),
                Optional.empty(),
                List.of(),
                WidthHeight.DEFAULT,
                Optional.empty(),
                1D,
                true);
        }

        public static EntityIconSettings legacy() {
            return OLD_HIDDEN;
        }
    }

    public record WidthHeight(int width, int height) {

        public static final WidthHeight DEFAULT = new WidthHeight(16, 16);

        public static final Codec<WidthHeight> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                Codec.INT.fieldOf("width")
                    .forGetter(WidthHeight::width),
                Codec.INT.fieldOf("height")
                    .forGetter(WidthHeight::height))
                .apply(instance, WidthHeight::new));
    }
}
