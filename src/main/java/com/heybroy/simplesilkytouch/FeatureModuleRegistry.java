package com.heybroy.simplesilkytouch;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Registry for built-in and add-on harvesting modules.
 *
 * Third-party mods can register a FeatureModule during their initializer. Each
 * module receives its own persisted enable switch under its id in the config.
 */
public final class FeatureModuleRegistry {
    private static final Map<String, FeatureModule> MODULES = new LinkedHashMap<>();
    private static boolean builtInsRegistered;

    private FeatureModuleRegistry() {
    }

    public static synchronized void register(FeatureModule module) {
        Objects.requireNonNull(module, "module");
        String id = Objects.requireNonNull(module.id(), "module id");
        if (!id.matches("[a-z0-9_.-]+")) {
            throw new IllegalArgumentException("Invalid feature module id: " + id);
        }
        if (MODULES.containsKey(id)) {
            throw new IllegalArgumentException("A feature module is already registered with id: " + id);
        }

        FeatureConfig.registerFeature(id, module.defaultEnabled());
        MODULES.put(id, module);
        SimpleSilkyTouch.LOGGER.info("Registered harvesting module '{}'.", id);
    }

    public static synchronized void unregister(String id) {
        MODULES.remove(id);
    }

    public static synchronized List<FeatureModule> modules() {
        return List.copyOf(MODULES.values());
    }

    public static synchronized void registerBuiltIns() {
        if (builtInsRegistered) {
            return;
        }
        register(new HarvestRulesModule());
        register(new SpawnerEggModule());
        builtInsRegistered = true;
    }

    public static boolean beforeBlockBreak(
        Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity
    ) {
        for (FeatureModule module : modules()) {
            if (!FeatureConfig.isEnabled(module.id(), module.defaultEnabled())) {
                continue;
            }
            Boolean handled = module.beforeBlockBreak(level, player, pos, state, blockEntity);
            if (handled != null) {
                return handled;
            }
        }
        return true;
    }

    public static InteractionResult useBlock(
        Player player, Level level, InteractionHand hand, BlockHitResult hit
    ) {
        for (FeatureModule module : modules()) {
            if (!FeatureConfig.isEnabled(module.id(), module.defaultEnabled())) {
                continue;
            }
            InteractionResult result = module.onUseBlock(player, level, hand, hit);
            if (result != null && result != InteractionResult.PASS) {
                return result;
            }
        }
        return InteractionResult.PASS;
    }
}
