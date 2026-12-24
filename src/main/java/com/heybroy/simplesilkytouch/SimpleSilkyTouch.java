package com.heybroy.simplesilkytouch;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SimpleSilkyTouch implements ModInitializer {
    public static final String MOD_ID = "simple_silky_touch";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        FeatureConfig.load();
        FeatureModuleRegistry.registerBuiltIns();
        BlockOverrides.apply();
        PlayerBlockBreakEvents.BEFORE.register(BlockEvents::beforeBlockBreak);
        UseBlockCallback.EVENT.register(BlockEvents::useBlock);
        LOGGER.info("Simple Silky Touch initialized with {} feature modules.", FeatureModuleRegistry.modules().size());
    }
}
