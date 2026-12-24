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

public final class BlockEvents {
    private static final String CAKE_BITES_KEY = "simple_silky_touch_cake_bites";
    private static final String VAULT_OMINOUS_KEY = "simple_silky_touch_vault_ominous";

    private BlockEvents() {
    }

    public static boolean beforeBlockBreak(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (level.isClientSide() || player.isCreative()) {
            return true;
        }

        ItemStack tool = player.getMainHandItem();
        boolean silkTouch = hasSilkTouch(level, tool);
        boolean pickaxe = tool.is(ItemTags.PICKAXES);
        boolean shovel = tool.is(ItemTags.SHOVELS);
        boolean hoe = tool.is(ItemTags.HOES);
        boolean shears = tool.is(Items.SHEARS);
        Block block = state.getBlock();

        // Store mob data on the additional egg, never on the dropped spawner block item.
        if (FeatureConfig.isEnabled(ModFeature.SPAWNERS) && (state.is(Blocks.SPAWNER) || state.is(Blocks.TRIAL_SPAWNER))) {
            if (!silkTouch || !pickaxe) {
                return true;
            }
            if (blockEntity == null) {
                blockEntity = level.getBlockEntity(pos);
            }

            ItemStack spawnerItem = new ItemStack(block);
            ItemStack egg = makeSpawnEgg(currentMobData(blockEntity, level));
            if (!egg.isEmpty()) {
                return breakAndDrop(level, player, pos, state, tool, spawnerItem, egg);
            }
            return breakAndDrop(level, player, pos, state, tool, spawnerItem);
        }

        // The vault's server-side data includes its one-use / reward-claim state.
        if (FeatureConfig.isEnabled(ModFeature.VAULTS) && state.is(Blocks.VAULT)) {
            if (!silkTouch || !pickaxe) {
                return true;
            }
            if (blockEntity == null) {
                blockEntity = level.getBlockEntity(pos);
            }
            ItemStack vaultItem = new ItemStack(Blocks.VAULT);
            if (blockEntity instanceof VaultBlockEntity vault) {
                vaultItem.set(
                    net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA,
                    TypedEntityData.of(vault.getType(), vault.saveCustomOnly(level.registryAccess()))
                );
            }
            CompoundTag extra = new CompoundTag();
            extra.putBoolean(VAULT_OMINOUS_KEY, state.getValue(VaultBlock.OMINOUS));
            vaultItem.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, CustomData.of(extra));
            return breakAndDrop(level, player, pos, state, tool, vaultItem);
        }

        if (FeatureConfig.isEnabled(ModFeature.BUDDING_AMETHYST) && block == Blocks.BUDDING_AMETHYST) {
            if (silkTouch && pickaxe) {
                return breakAndDrop(level, player, pos, state, tool, new ItemStack(block));
            }
            return true;
        }

        if (FeatureConfig.isEnabled(ModFeature.FARMLAND_PATHS) && (block == Blocks.FARMLAND || block == Blocks.DIRT_PATH) && silkTouch) {
            return breakAndDrop(level, player, pos, state, tool, new ItemStack(block));
        }

        // Suspicious blocks always normalize to their ordinary block, with or without Silk Touch.
        if (FeatureConfig.isEnabled(ModFeature.SUSPICIOUS_BLOCKS) && block == Blocks.SUSPICIOUS_SAND) {
            return breakAndDrop(level, player, pos, state, tool, new ItemStack(Blocks.SAND));
        }
        if (FeatureConfig.isEnabled(ModFeature.SUSPICIOUS_BLOCKS) && block == Blocks.SUSPICIOUS_GRAVEL) {
            return breakAndDrop(level, player, pos, state, tool, new ItemStack(Blocks.GRAVEL));
        }

        Block infestedHost = FeatureConfig.isEnabled(ModFeature.INFESTED_BLOCKS) ? infestedHost(block) : null;
        if (infestedHost != null) {
            if (silkTouch) {
                return breakAndDrop(level, player, pos, state, tool, new ItemStack(block));
            }
            // Let vanilla release the silverfish; add the ordinary host block drop here.
            spawnItem(level, pos, new ItemStack(infestedHost));
            return true;
        }

        if (FeatureConfig.isEnabled(ModFeature.CAKES) && block instanceof CakeBlock) {
            return breakAndDrop(level, player, pos, state, tool, cakeItem(Blocks.CAKE, state.getValue(CakeBlock.BITES)));
        }
        if (FeatureConfig.isEnabled(ModFeature.CAKES) && block instanceof CandleCakeBlock candleCake) {
            ItemStack cakeItem = cakeItem(Blocks.CAKE, 0);
            CandleBlock candle = ((CandleCakeBlockAccessor) candleCake).simpleSilkyTouch$getCandleBlock();
            if (candle != null) {
                return breakAndDrop(level, player, pos, state, tool, cakeItem, new ItemStack(candle));
            }
            return breakAndDrop(level, player, pos, state, tool, cakeItem);
        }

        if (FeatureConfig.isEnabled(ModFeature.LEAF_LITTER) && block == Blocks.LEAF_LITTER) {
            if (shovel || shears || silkTouch) {
                return true;
            }
            return breakWithoutDrops(level, player, pos, state, tool);
        }

        if (FeatureConfig.isEnabled(ModFeature.FLOWERS) && isFlower(block)) {
            if (shovel || shears || silkTouch) {
                return true;
            }
            int count = flowerCount(state);
            for (int i = 0; i < count; i++) {
                if (level.getRandom().nextInt(8) == 0) {
                    spawnItem(level, pos, new ItemStack(Items.WHEAT_SEEDS));
                }
            }
            return breakWithoutDrops(level, player, pos, state, tool);
        }

        if (FeatureConfig.isEnabled(ModFeature.TALL_FOLIAGE) && (block == Blocks.LARGE_FERN || block == Blocks.TALL_GRASS || block == Blocks.VINE)) {
            if (shears || silkTouch) {
                return breakAndDrop(level, player, pos, state, tool, new ItemStack(block));
            }
            return true;
        }

        if (FeatureConfig.isEnabled(ModFeature.NETHER_ROOTS) && (block == Blocks.CRIMSON_ROOTS || block == Blocks.WARPED_ROOTS || block == Blocks.NETHER_SPROUTS)) {
            if (hoe || shears || silkTouch) {
                return true;
            }
            return breakWithoutDrops(level, player, pos, state, tool);
        }

        if (FeatureConfig.isEnabled(ModFeature.SNOW) && block == Blocks.SNOW) {
            if (shovel || silkTouch) {
                return breakAndDrop(level, player, pos, state, tool, new ItemStack(Blocks.SNOW));
            }
            return breakAndDrop(level, player, pos, state, tool, new ItemStack(Items.SNOWBALL));
        }

        if (FeatureConfig.isEnabled(ModFeature.CHORUS_BLOCKS) && (block == Blocks.CHORUS_PLANT || block == Blocks.CHORUS_FLOWER)) {
            if (silkTouch) {
                return breakAndDrop(level, player, pos, state, tool, new ItemStack(block));
            }
            return true;
        }

        return true;
    }

    public static InteractionResult useBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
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

    private static boolean hasSilkTouch(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return EnchantmentHelper.getItemEnchantmentLevel(
            level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH),
            stack
        ) > 0;
    }

    private static boolean isFlower(Block block) {
        return block instanceof FlowerBlock
            || block == Blocks.WILDFLOWERS
            || block == Blocks.PINK_PETALS
            || block == Blocks.SUNFLOWER
            || block == Blocks.LILAC
            || block == Blocks.ROSE_BUSH
            || block == Blocks.PEONY
            || block == Blocks.PITCHER_PLANT;
    }

    private static int flowerCount(BlockState state) {
        return state.getValues()
            .filter(value -> value.property().getName().equals("flower_amount"))
            .map(value -> value.value())
            .filter(Integer.class::isInstance)
            .map(Integer.class::cast)
            .findFirst()
            .orElse(1);
    }

    private static Block infestedHost(Block block) {
        if (block == Blocks.INFESTED_STONE) return Blocks.STONE;
        if (block == Blocks.INFESTED_COBBLESTONE) return Blocks.COBBLESTONE;
        if (block == Blocks.INFESTED_STONE_BRICKS) return Blocks.STONE_BRICKS;
        if (block == Blocks.INFESTED_MOSSY_STONE_BRICKS) return Blocks.MOSSY_STONE_BRICKS;
        if (block == Blocks.INFESTED_CRACKED_STONE_BRICKS) return Blocks.CRACKED_STONE_BRICKS;
        if (block == Blocks.INFESTED_CHISELED_STONE_BRICKS) return Blocks.CHISELED_STONE_BRICKS;
        if (block == Blocks.INFESTED_DEEPSLATE) return Blocks.DEEPSLATE;
        return null;
    }

    private static TypedEntityData<EntityType<?>> currentMobData(BlockEntity blockEntity, Level level) {
        if (blockEntity instanceof SpawnerBlockEntity spawner) {
            SpawnData spawnData = ((BaseSpawnerAccessor) spawner.getSpawner()).simpleSilkyTouch$getNextSpawnData();
            return spawnData == null ? null : entityDataFromSpawnData(spawnData, level);
        }

        if (blockEntity instanceof TrialSpawnerBlockEntity trialBlockEntity) {
            TrialSpawner trial = trialBlockEntity.getTrialSpawner();
            Optional<SpawnData> spawnData = trial.getStateData().pack().nextSpawnData();
            if (spawnData.isPresent()) {
                return entityDataFromSpawnData(spawnData.get(), level);
            }

            // An untouched trial spawner may still be showing its configured default mob.
            Entity preview = trial.getStateData().getOrCreateDisplayEntity(trial, level, trialBlockEntity.getState());
            return preview == null ? null : TypedEntityData.of(preview.getType(), new CompoundTag());
        }

        return null;
    }

    private static TypedEntityData<EntityType<?>> entityDataFromSpawnData(SpawnData spawnData, Level level) {
        CompoundTag tag = spawnData.entityToSpawn().copy();
        stripTransientSpawnFields(tag);
        ValueInput input = TagValueInput.create(new ProblemReporter.Collector(), level.registryAccess(), tag);
        EntityType<?> entityType = EntityType.by(input).orElse(null);
        return entityType == null ? null : TypedEntityData.<EntityType<?>>of(entityType, tag);
    }

    private static TypedEntityData<EntityType<?>> sanitizeSpawnEggData(TypedEntityData<EntityType<?>> data) {
        CompoundTag tag = data.copyTagWithoutId();
        stripTransientSpawnFields(tag);
        return TypedEntityData.of(data.type(), tag);
    }

    private static void stripTransientSpawnFields(CompoundTag tag) {
        tag.remove("Pos");
        tag.remove("Motion");
        tag.remove("Rotation");
        tag.remove("UUID");
        tag.remove("UUIDMost");
        tag.remove("UUIDLeast");
    }

    private static TypedEntityData<EntityType<?>> spawnEggData(ItemStack egg) {
        TypedEntityData<EntityType<?>> stored = egg.get(net.minecraft.core.component.DataComponents.ENTITY_DATA);
        if (stored != null) {
            return sanitizeSpawnEggData(stored);
        }
        EntityType<?> type = SpawnEggItem.getType(egg);
        return type == null ? null : TypedEntityData.of(type, new CompoundTag());
    }

    private static ItemStack makeSpawnEgg(TypedEntityData<EntityType<?>> data) {
        if (data == null) {
            return ItemStack.EMPTY;
        }
        Optional<Holder<Item>> holder = SpawnEggItem.byId(data.type());
        if (holder.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack egg = new ItemStack(holder.get().value());
        egg.set(net.minecraft.core.component.DataComponents.ENTITY_DATA, data);
        return egg;
    }

    private static ItemStack cakeItem(Block cakeBlock, int bites) {
        ItemStack stack = new ItemStack(cakeBlock);
        CompoundTag tag = new CompoundTag();
        tag.putInt(CAKE_BITES_KEY, bites);
        stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    private static boolean breakAndDrop(Level level, Player player, BlockPos pos, BlockState state, ItemStack tool, ItemStack... drops) {
        for (ItemStack drop : drops) {
            if (drop != null && !drop.isEmpty()) {
                spawnItem(level, pos, drop);
            }
        }
        removeBlockAndOtherHalf(level, pos, state);
        damageTool(player, tool);
        return false;
    }

    private static boolean breakWithoutDrops(Level level, Player player, BlockPos pos, BlockState state, ItemStack tool) {
        removeBlockAndOtherHalf(level, pos, state);
        damageTool(player, tool);
        return false;
    }

    private static void removeBlockAndOtherHalf(Level level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof DoublePlantBlock && state.hasProperty(DoublePlantBlock.HALF)) {
            BlockPos other = state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
            level.setBlock(other, Blocks.AIR.defaultBlockState(), 3);
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    private static void damageTool(Player player, ItemStack tool) {
        if (!tool.isEmpty()) {
            tool.hurtAndBreak(1, player, InteractionHand.MAIN_HAND);
        }
    }

    private static void spawnItem(Level level, BlockPos pos, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        level.addFreshEntity(new ItemEntity(
            level,
            pos.getX() + 0.5,
            pos.getY() + 0.5,
            pos.getZ() + 0.5,
            stack
        ));
    }
}
