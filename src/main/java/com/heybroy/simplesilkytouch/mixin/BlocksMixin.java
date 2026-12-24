package com.heybroy.simplesilkytouch.mixin;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Blocks.class)
public abstract class BlocksMixin {
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void simpleSilkyTouch$applyHardnessAndToolRequirements(CallbackInfo ci) {
        configure(Blocks.REINFORCED_DEEPSLATE, 80.0F);
        configure(Blocks.TRIAL_SPAWNER, 65.0F);
        configure(Blocks.VAULT, 65.0F);

        configureInfestedBlock(Blocks.INFESTED_STONE, 1.25F);
        configureInfestedBlock(Blocks.INFESTED_COBBLESTONE, 1.25F);
        configureInfestedBlock(Blocks.INFESTED_STONE_BRICKS, 1.25F);
        configureInfestedBlock(Blocks.INFESTED_MOSSY_STONE_BRICKS, 1.25F);
        configureInfestedBlock(Blocks.INFESTED_CRACKED_STONE_BRICKS, 1.25F);
        configureInfestedBlock(Blocks.INFESTED_CHISELED_STONE_BRICKS, 1.25F);
        configureInfestedBlock(Blocks.INFESTED_DEEPSLATE, 1.25F);
    }

    private static void configureInfestedBlock(Block block, float hardness) {
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            BlockStateBaseAccessor accessor = (BlockStateBaseAccessor) state;
            accessor.simpleSilkyTouch$setDestroySpeed(hardness);
            accessor.simpleSilkyTouch$setRequiresCorrectToolForDrops(false);
        }
    }

    private static void configure(Block block, float hardness) {
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            BlockStateBaseAccessor accessor = (BlockStateBaseAccessor) state;
            accessor.simpleSilkyTouch$setDestroySpeed(hardness);
            accessor.simpleSilkyTouch$setRequiresCorrectToolForDrops(true);
        }
    }
}
