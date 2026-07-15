package com.y271727uy.muifs;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

import java.util.List;

public final class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> FLAGS = BUILDER
            .comment(
                    "Modern UI flag emoji PNG names to enable.",
                    "Each value maps to assets/modernui/emoji/<value>.png in a resource pack.",
                    "Examples: \"1f1fa_1f1f8\", \"1f1ef_1f1f5.png\", \"U+1F1EF U+1F1F5\"."
            )
            .defineListAllowEmpty("flags", List.of(), value -> value instanceof String);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private Config() {
    }

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SPEC, "muifs-client.toml");
    }
}
