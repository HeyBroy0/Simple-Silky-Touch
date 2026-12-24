package com.heybroy.simplesilkytouch.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    @Unique
    private static final String SIMPLE_SILKY_TOUCH_CAKE_BITES = "simple_silky_touch_cake_bites";

    @Unique
    private static final String SIMPLE_SILKY_TOUCH_VAULT_OMINOUS = "simple_silky_touch_vault_ominous";

    @Inject(method = "place", at = @At("RETURN"))
    private void simpleSilkyTouch$restoreBlockItemState(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue() == null || !cir.getReturnValue().consumesAction()) {
            return;
        }

        Level level = context.getLevel();
        if (level.isClientSide()) {
            return;
        }

        ItemStack stack = context.getItemInHand();
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return;
        }

        CompoundTag tag = customData.copyTag();
        BlockPos pos = context.getClickedPos();
        BlockState placed = level.getBlockState(pos);

        if (placed.getBlock() instanceof CakeBlock && tag.contains(SIMPLE_SILKY_TOUCH_CAKE_BITES)) {
            int bites = Math.max(0, Math.min(6, tag.getIntOr(SIMPLE_SILKY_TOUCH_CAKE_BITES, 0)));
            level.setBlock(pos, placed.setValue(CakeBlock.BITES, bites), 3);
        }

        if (placed.getBlock() instanceof VaultBlock && tag.getBooleanOr(SIMPLE_SILKY_TOUCH_VAULT_OMINOUS, false)) {
            level.setBlock(pos, placed.setValue(VaultBlock.OMINOUS, true), 3);
        }
    }
}
