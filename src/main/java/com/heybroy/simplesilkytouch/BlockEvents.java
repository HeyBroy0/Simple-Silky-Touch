package com.heybroy.simplesilkytouch;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Fabric callback facade. Behavior is delegated to the registered feature modules.
 */
public final class BlockEvents {
    private BlockEvents() {
    }

    public static boolean beforeBlockBreak(
        Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity
    ) {
        return FeatureModuleRegistry.beforeBlockBreak(level, player, pos, state, blockEntity);
    }

    public static InteractionResult useBlock(
        Player player, Level level, InteractionHand hand, BlockHitResult hit
    ) {
        return FeatureModuleRegistry.useBlock(player, level, hand, hit);
    }
}
