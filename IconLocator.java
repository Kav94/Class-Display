// Class Display - Kav94
package com.kav94.class_display.icon;

import com.kav94.class_display.ClassDisplayClient;
import com.kav94.class_display.book.ClassKey;
import com.kav94.class_display.config.DisplaySettings;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.Sprite;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

import java.io.Reader;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// icon lookup order: config override > resource pack file > book model texture > item sprite
public final class IconLocator {
    public record Icon(Identifier texture, float u0, float u1, float v0, float v1) {
        public static Icon whole(Identifier texture) {
            return new Icon(texture, 0f, 1f, 0f, 1f);
        }
    }

    private static final Identifier FALLBACK_NO_CLASS = Identifier.of(ClassDisplayClient.ID, "textures/badge/no_class.png");
    private static final Map<Identifier, Optional<Identifier>> TEXTURES = new ConcurrentHashMap<>();

    private IconLocator() {
    }

    public static void hookResourceReload() {
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return Identifier.of(ClassDisplayClient.ID, "badge_textures");
            }

            @Override
            public void reload(ResourceManager manager) {
                TEXTURES.clear();
            }
        });
    }

    public static Icon forNoClass() {
        Identifier configured = Identifier.tryParse(String.valueOf(DisplaySettings.get().no_class_icon).trim());
        return Icon.whole(configured != null ? configured : FALLBACK_NO_CLASS);
    }

    public static Icon forClass(ClassKey key, ItemStack book) {
        String override = DisplaySettings.get().icon_overrides.get(key.id().toString());
        Identifier overrideId = override == null ? null : Identifier.tryParse(override.trim());
        if (overrideId != null) {
            return Icon.whole(overrideId);
        }
        Identifier found = TEXTURES.computeIfAbsent(key.id(), IconLocator::search).orElse(null);
        if (found != null) {
            return Icon.whole(found);
        }
        Sprite sprite = MinecraftClient.getInstance().getItemRenderer().getModels().getModel(book).getParticleSprite();
        return sprite == null ? null : new Icon(sprite.getAtlasId(), sprite.getMinU(), sprite.getMaxU(), sprite.getMinV(), sprite.getMaxV());
    }

    private static Optional<Identifier> search(Identifier classId) {
        ResourceManager resources = MinecraftClient.getInstance().getResourceManager();
        ClassKey key = new ClassKey(classId);
        Identifier packFile = Identifier.of(ClassDisplayClient.ID, "textures/badge/" + classId.getNamespace() + "/" + key.shortName() + ".png");
        if (resources.getResource(packFile).isPresent()) {
            return Optional.of(packFile);
        }
        return Optional.ofNullable(textureOfItemModel(resources, classId));
    }

    private static Identifier textureOfItemModel(ResourceManager resources, Identifier classId) {
        Optional<Resource> model = resources.getResource(Identifier.of(classId.getNamespace(), "models/item/" + classId.getPath() + ".json"));
        if (model.isEmpty()) {
            return null;
        }
        try (Reader reader = model.get().getReader()) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            JsonObject textures = root.has("textures") && root.get("textures").isJsonObject() ? root.getAsJsonObject("textures") : null;
            Identifier layer = textures != null && textures.has("layer0") ? Identifier.tryParse(textures.get("layer0").getAsString()) : null;
            if (layer == null) {
                return null;
            }
            Identifier png = Identifier.of(layer.getNamespace(), "textures/" + layer.getPath() + ".png");
            return resources.getResource(png).isPresent() ? png : null;
        } catch (Exception e) {
            return null;
        }
    }
}
