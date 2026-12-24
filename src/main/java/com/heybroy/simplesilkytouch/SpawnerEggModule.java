package com.heybroy.simplesilkytouch;

import com.heybroy.simplesilkytouch.mixin.BaseSpawnerAccessor;
import com.heybroy.simplesilkytouch.mixin.CandleCakeBlockAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerStateData;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Optional;
import static com.heybroy.simplesilkytouch.HarvestSupport.*;

public final class SpawnerEggModule implements FeatureModule {
    @Override
    public String id() {
        return "module.spawner_egg_interactions";
    }

    @Override
    public String displayName() {
        return "Spawner egg interactions";
    }

public InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
            if (level.isClientSide() || !FeatureConfig.isEnabled(ModFeature.SPAWNERS)) {
                return InteractionResult.PASS;
            }
    
            ItemStack held = player.getItemInHand(hand);
            if (!(held.getItem() instanceof SpawnEggItem)) {
                return InteractionResult.PASS;
            }
    
            BlockPos pos = hit.getBlockPos();
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (!(blockEntity instanceof SpawnerBlockEntity) && !(blockEntity instanceof TrialSpawnerBlockEntity)) {
                return InteractionResult.PASS;
            }
    
            TypedEntityData<EntityType<?>> replacement = spawnEggData(held);
            if (replacement == null) {
                return InteractionResult.PASS;
            }
    
            ItemStack oldEgg = makeSpawnEgg(currentMobData(blockEntity, level));
            if (!oldEgg.isEmpty()) {
                spawnItem(level, pos, oldEgg);
            }
    
            if (blockEntity instanceof SpawnerBlockEntity spawner) {
                spawner.setEntityData(replacement, level.getRandom());
                BaseSpawnerAccessor spawnerAccessor = (BaseSpawnerAccessor) spawner.getSpawner();
                spawnerAccessor.simpleSilkyTouch$setDisplayEntity(null);
                spawner.setChanged();
                BlockState currentState = level.getBlockState(pos);
                level.sendBlockUpdated(pos, currentState, currentState, 3);
            } else if (blockEntity instanceof TrialSpawnerBlockEntity trialBlockEntity) {
                trialBlockEntity.setEntityData(replacement, level.getRandom());
                trialBlockEntity.setChanged();
                BlockState currentState = level.getBlockState(pos);
                level.sendBlockUpdated(pos, currentState, currentState, 3);
                TrialSpawner trial = trialBlockEntity.getTrialSpawner();
                TrialSpawnerStateData.Packed before = trial.getStateData().pack();
                TrialSpawnerStateData.Packed cooldown = new TrialSpawnerStateData.Packed(
                    before.detectedPlayers(),
                    before.currentMobs(),
                    level.getGameTime() + 2_400L,
                    before.nextMobSpawnsAt(),
                    before.totalMobsSpawned(),
                    before.nextSpawnData(),
                    before.ejectingLootTable()
                );
                trial.getStateData().apply(cooldown);
                trialBlockEntity.setState(level, TrialSpawnerState.COOLDOWN);
            }
    
            if (!player.isCreative()) {
                held.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
}
