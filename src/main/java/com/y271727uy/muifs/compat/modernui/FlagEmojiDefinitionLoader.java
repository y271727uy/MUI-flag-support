package com.y271727uy.muifs.compat.modernui;

import com.mojang.logging.LogUtils;
import com.y271727uy.muifs.Config;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class FlagEmojiDefinitionLoader {
    private static final Logger LOGGER = LogUtils.getLogger();

    private FlagEmojiDefinitionLoader() {
    }

    public static List<FlagEmojiDefinition> load() {
        Map<String, FlagEmojiDefinition> definitions = new LinkedHashMap<>();
        for (String entry : Config.FLAGS.get()) {
            try {
                FlagEmojiDefinition definition = parse(entry);
                definitions.put(definition.id(), definition);
            } catch (IllegalArgumentException e) {
                LOGGER.warn("Invalid Modern UI flag emoji config entry {}", entry, e);
            }
        }
        return List.copyOf(definitions.values());
    }

    private static FlagEmojiDefinition parse(String value) {
        String fileName = value.trim().toLowerCase(Locale.ROOT);
        if (fileName.endsWith(".png")) {
            fileName = fileName.substring(0, fileName.length() - ".png".length());
        }
        fileName = fileName.replace('\\', '/');
        int slash = fileName.lastIndexOf('/');
        if (slash >= 0) {
            fileName = fileName.substring(slash + 1);
        }

        int[] codePoints = parseCodePoints(fileName);
        return FlagEmojiDefinition.of(fileName, codePoints);
    }

    private static int[] parseCodePoints(String value) {
        String[] parts = value.split("[,\\s_+-]+");
        List<Integer> codePoints = new ArrayList<>();
        for (String part : parts) {
            if (!part.isBlank()) {
                codePoints.add(parseCodePoint(part));
            }
        }
        if (codePoints.isEmpty()) {
            throw new IllegalArgumentException("missing code points");
        }
        return codePoints.stream().mapToInt(Integer::intValue).toArray();
    }

    private static int parseCodePoint(String value) {
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if (normalized.startsWith("u+")) {
            normalized = normalized.substring(2);
        } else if (normalized.startsWith("0x")) {
            normalized = normalized.substring(2);
        }
        return Integer.parseInt(normalized, 16);
    }
}
