package com.y271727uy.muifs.compat.modernui;

import com.mojang.logging.LogUtils;
import icyllis.modernui.graphics.text.EmojiFont;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public final class ModernUIFlagEmojiCompat {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<String> LOGGED_LOOKUPS = ConcurrentHashMap.newKeySet();
    private static final Set<String> LOGGED_LOADS = ConcurrentHashMap.newKeySet();
    private static volatile ResourceManager resourceManager;
    private static volatile Map<String, FlagEmojiDefinition> flagsByCachePath = Map.of();
    private static volatile List<FlagEmojiDefinition> flags = List.of();

    private ModernUIFlagEmojiCompat() {
    }

    public static void registerFlagEmojis(ResourceManager manager, EmojiFont emojiFont) {
        resourceManager = manager;
        flags = FlagEmojiDefinitionLoader.load();
        flagsByCachePath = flags.stream().collect(Collectors.toUnmodifiableMap(FlagEmojiDefinition::cachePath, flag -> flag, (first, second) -> second));
        LOGGED_LOOKUPS.clear();
        LOGGED_LOADS.clear();

        if (!((Object) emojiFont instanceof EmojiFontExtension extension)) {
            LOGGER.debug("Modern UI EmojiFont extension is unavailable");
            return;
        }

        int registered = 0;
        for (FlagEmojiDefinition flag : flags) {
            if (!hasEmojiImage(flag)) {
                LOGGER.warn("Skipping Modern UI flag emoji {} because image is missing", flag.id());
                continue;
            }
            extension.muifs$registerEmoji(flag.sequence(), flag.fileName(), flag.codePoints());
            registered++;
            LOGGER.debug("Registered Modern UI flag emoji {}", flag.fileName());
        }
        LOGGER.info("Registered {} Modern UI flag emoji definition(s)", registered);
    }

    public static InputStream openFlagEmoji(String path) throws IOException {
        FlagEmojiDefinition flag = flagsByCachePath.get(path);
        if (flag == null) {
            return null;
        }
        ResourceManager manager = resourceManager;
        if (manager == null) {
            return null;
        }
        ResourceLocation location = new ResourceLocation("modernui", path);
        return manager.getResource(location)
                .map(resource -> {
                    try {
                        logLoad(path, location.toString());
                        return resource.open();
                    } catch (IOException e) {
                        throw new ResourceOpenException(e);
                    }
                })
                .orElse(null);
    }

    public static void recordFlagLookup(char[] text, int start, int limit, int glyphId) {
        if (glyphId == 0) {
            return;
        }
        String sequence = new String(text, start, limit - start);
        for (FlagEmojiDefinition flag : flags) {
            if (flag.sequence().contentEquals(sequence) && LOGGED_LOOKUPS.add(flag.id())) {
                LOGGER.debug("Modern UI flag emoji lookup {} -> glyph {}", flag.id(), glyphId);
                return;
            }
        }
    }

    private static boolean hasEmojiImage(FlagEmojiDefinition flag) {
        try (InputStream stream = openFlagEmoji(flag.cachePath())) {
            return stream != null;
        } catch (ResourceOpenException e) {
            LOGGER.warn("Failed to open Modern UI flag emoji image {}", flag.id(), e.getCause());
            return false;
        } catch (IOException e) {
            LOGGER.warn("Failed to check Modern UI flag emoji image {}", flag.id(), e);
            return false;
        }
    }

    private static void logLoad(String path, String source) {
        if (LOGGED_LOADS.add(path)) {
            LOGGER.debug("Modern UI flag emoji image {} loaded from {}", path, source);
        }
    }

    private static final class ResourceOpenException extends RuntimeException {
        private ResourceOpenException(IOException cause) {
            super(cause);
        }
    }
}
