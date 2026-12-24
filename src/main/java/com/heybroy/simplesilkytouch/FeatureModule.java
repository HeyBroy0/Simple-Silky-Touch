package com.heybroy.simplesilkytouch;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Pluggable block behavior. Return null from beforeBlockBreak when this module
 * does not handle the block; true allows vanilla processing and false cancels it.
 */
public interface FeatureModule {
    String id();

    String displayName();

    default boolean defaultEnabled() {
        return true;
    }

    default Boolean beforeBlockBreak(
        Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity
    ) {
        return null;
    }

    default InteractionResult onUseBlock(
        Player player, Level level, net.minecraft.world.InteractionHand hand, BlockHitResult hit
    ) {
        return InteractionResult.PASS;
    }
}
