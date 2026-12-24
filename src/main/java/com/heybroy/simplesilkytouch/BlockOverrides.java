package com.heybroy.simplesilkytouch;

import com.heybroy.simplesilkytouch.mixin.BlockStateBaseAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.IdentityHashMap;
import java.util.Map;

public final class BlockOverrides {
    private record OriginalProperties(float destroySpeed, boolean requiresCorrectTool) {
    }

    private static final Map<BlockState, OriginalProperties> ORIGINALS = new IdentityHashMap<>();
    private static boolean captured;

    private BlockOverrides() {
    }

    public static synchronized void apply() {
        captureOriginals();

        apply(Blocks.REINFORCED_DEEPSLATE, ModFeature.REINFORCED_DEEPSLATE, 80.0F, true);
        apply(Blocks.TRIAL_SPAWNER, ModFeature.SPAWNERS, 65.0F, true);
        apply(Blocks.VAULT, ModFeature.VAULTS, 65.0F, true);

        apply(Blocks.INFESTED_STONE, ModFeature.INFESTED_BLOCKS, 1.25F, false);
        apply(Blocks.INFESTED_COBBLESTONE, ModFeature.INFESTED_BLOCKS, 1.25F, false);
        apply(Blocks.INFESTED_STONE_BRICKS, ModFeature.INFESTED_BLOCKS, 1.25F, false);
        apply(Blocks.INFESTED_MOSSY_STONE_BRICKS, ModFeature.INFESTED_BLOCKS, 1.25F, false);
        apply(Blocks.INFESTED_CRACKED_STONE_BRICKS, ModFeature.INFESTED_BLOCKS, 1.25F, false);
        apply(Blocks.INFESTED_CHISELED_STONE_BRICKS, ModFeature.INFESTED_BLOCKS, 1.25F, false);
        apply(Blocks.INFESTED_DEEPSLATE, ModFeature.INFESTED_BLOCKS, 1.25F, false);
    }

    private static void captureOriginals() {
        if (captured) {
            return;
        }
        capture(Blocks.REINFORCED_DEEPSLATE);
        capture(Blocks.TRIAL_SPAWNER);
        capture(Blocks.VAULT);
        capture(Blocks.INFESTED_STONE);
        capture(Blocks.INFESTED_COBBLESTONE);
        capture(Blocks.INFESTED_STONE_BRICKS);
        capture(Blocks.INFESTED_MOSSY_STONE_BRICKS);
        capture(Blocks.INFESTED_CRACKED_STONE_BRICKS);
        capture(Blocks.INFESTED_CHISELED_STONE_BRICKS);
        capture(Blocks.INFESTED_DEEPSLATE);
        captured = true;
    }

    private static void capture(Block block) {
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            BlockStateBaseAccessor accessor = (BlockStateBaseAccessor) state;
            ORIGINALS.put(
                state,
                new OriginalProperties(
                    accessor.simpleSilkyTouch$getDestroySpeed(),
                    accessor.simpleSilkyTouch$requiresCorrectToolForDrops()
                )
            );
        }
    }

    private static void apply(Block block, ModFeature feature, float enabledHardness, boolean enabledToolRequirement) {
        boolean enabled = FeatureConfig.isEnabled(feature);
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            OriginalProperties original = ORIGINALS.get(state);
            if (original == null) {
                continue;
            }

            BlockStateBaseAccessor accessor = (BlockStateBaseAccessor) state;
            accessor.simpleSilkyTouch$setDestroySpeed(enabled ? enabledHardness : original.destroySpeed());
            accessor.simpleSilkyTouch$setRequiresCorrectToolForDrops(
                enabled ? enabledToolRequirement : original.requiresCorrectTool()
            );
        }
    }
}
