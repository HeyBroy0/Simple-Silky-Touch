package com.heybroy.simplesilkytouch;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

public final class FeatureConfig {
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
        .getConfigDir()
        .resolve("simple_silky_touch.properties");
    private static final Map<ModFeature, Boolean> FEATURES = new EnumMap<>(ModFeature.class);
    private static boolean loaded;

    private FeatureConfig() {
    }

    public static synchronized void load() {
        if (loaded) {
            return;
        }

        Properties properties = new Properties();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            if (Files.exists(CONFIG_PATH)) {
                try (var input = Files.newInputStream(CONFIG_PATH)) {
                    properties.load(input);
                }
            }

            for (ModFeature feature : ModFeature.values()) {
                boolean enabled = Boolean.parseBoolean(
                    properties.getProperty(feature.configKey(), Boolean.toString(feature.defaultEnabled()))
                );
                FEATURES.put(feature, enabled);
                properties.setProperty(feature.configKey(), Boolean.toString(enabled));
            }

            loaded = true;
            save(properties);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load Simple Silky Touch configuration", exception);
        }
    }

    public static synchronized boolean isEnabled(ModFeature feature) {
        load();
        return FEATURES.getOrDefault(feature, feature.defaultEnabled());
    }

    public static synchronized void setEnabled(ModFeature feature, boolean enabled) {
        load();
        FEATURES.put(feature, enabled);
        save();
        BlockOverrides.apply();
    }

    private static synchronized void save() {
        Properties properties = new Properties();
        for (ModFeature feature : ModFeature.values()) {
            properties.setProperty(
                feature.configKey(),
                Boolean.toString(FEATURES.getOrDefault(feature, feature.defaultEnabled()))
            );
        }
        save(properties);
    }

    private static void save(Properties properties) {
        try (OutputStream output = Files.newOutputStream(CONFIG_PATH)) {
            properties.store(output, "Simple Silky Touch feature toggles");
        } catch (IOException exception) {
            SimpleSilkyTouch.LOGGER.error("Could not save Simple Silky Touch configuration", exception);
        }
    }
}
