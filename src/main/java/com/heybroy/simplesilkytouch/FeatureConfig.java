package com.heybroy.simplesilkytouch;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

public final class FeatureConfig {
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
        .getConfigDir()
        .resolve("simple_silky_touch.properties");
    private static final Map<String, Boolean> FEATURES = new LinkedHashMap<>();
    private static final Map<String, Boolean> DEFAULTS = new LinkedHashMap<>();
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
                DEFAULTS.putIfAbsent(feature.configKey(), feature.defaultEnabled());
            }

            for (String key : properties.stringPropertyNames()) {
                FEATURES.put(key, Boolean.parseBoolean(properties.getProperty(key)));
            }
            for (Map.Entry<String, Boolean> entry : DEFAULTS.entrySet()) {
                FEATURES.putIfAbsent(entry.getKey(), entry.getValue());
            }

            loaded = true;
            save();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not load Simple Silky Touch configuration", exception);
        }
    }

    public static synchronized void registerFeature(String id, boolean defaultEnabled) {
        load();
        DEFAULTS.putIfAbsent(id, defaultEnabled);
        if (!FEATURES.containsKey(id)) {
            FEATURES.put(id, defaultEnabled);
            save();
        }
    }

    public static synchronized boolean isEnabled(ModFeature feature) {
        return isEnabled(feature.configKey(), feature.defaultEnabled());
    }

    public static synchronized boolean isEnabled(String id, boolean defaultEnabled) {
        load();
        return FEATURES.getOrDefault(id, defaultEnabled);
    }

    public static synchronized void setEnabled(ModFeature feature, boolean enabled) {
        setEnabled(feature.configKey(), enabled);
    }

    public static synchronized void setEnabled(String id, boolean enabled) {
        load();
        DEFAULTS.putIfAbsent(id, true);
        FEATURES.put(id, enabled);
        save();
        BlockOverrides.apply();
    }

    private static synchronized void save() {
        Properties properties = new Properties();
        for (Map.Entry<String, Boolean> entry : FEATURES.entrySet()) {
            properties.setProperty(entry.getKey(), Boolean.toString(entry.getValue()));
        }
        try (OutputStream output = Files.newOutputStream(CONFIG_PATH)) {
            properties.store(output, "Simple Silky Touch feature and module toggles");
        } catch (IOException exception) {
            SimpleSilkyTouch.LOGGER.error("Could not save Simple Silky Touch configuration", exception);
        }
    }
}
