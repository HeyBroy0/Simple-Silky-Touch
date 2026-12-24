package com.heybroy.simplesilkytouch.mixin;

import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockBehaviour.BlockStateBase.class)
public interface BlockStateBaseAccessor {
    @Accessor("destroySpeed")
    float simpleSilkyTouch$getDestroySpeed();

    @Accessor("requiresCorrectToolForDrops")
    boolean simpleSilkyTouch$requiresCorrectToolForDrops();

    @Mutable
    @Accessor("destroySpeed")
    void simpleSilkyTouch$setDestroySpeed(float hardness);

    @Mutable
    @Accessor("requiresCorrectToolForDrops")
    void simpleSilkyTouch$setRequiresCorrectToolForDrops(boolean required);
}
