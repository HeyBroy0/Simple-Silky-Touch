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

final class HarvestSupport {
    static final String CAKE_BITES_KEY = "simple_silky_touch_cake_bites";
    static final String VAULT_OMINOUS_KEY = "simple_silky_touch_vault_ominous";

    private HarvestSupport() {
    }

    static boolean hasSilkTouch(Level level, ItemStack stack) {
            if (stack.isEmpty()) {
                return false;
            }
            return EnchantmentHelper.getItemEnchantmentLevel(
                level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH),
                stack
            ) > 0;
        }

    static boolean isFlower(Block block) {
            return block instanceof FlowerBlock
                || block == Blocks.WILDFLOWERS
                || block == Blocks.PINK_PETALS
                || block == Blocks.SUNFLOWER
                || block == Blocks.LILAC
                || block == Blocks.ROSE_BUSH
                || block == Blocks.PEONY
                || block == Blocks.PITCHER_PLANT;
        }

    static int flowerCount(BlockState state) {
            return state.getValues()
                .filter(value -> value.property().getName().equals("flower_amount"))
                .map(value -> value.value())
                .filter(Integer.class::isInstance)
                .map(Integer.class::cast)
                .findFirst()
                .orElse(1);
        }

    static Block infestedHost(Block block) {
            if (block == Blocks.INFESTED_STONE) return Blocks.STONE;
            if (block == Blocks.INFESTED_COBBLESTONE) return Blocks.COBBLESTONE;
            if (block == Blocks.INFESTED_STONE_BRICKS) return Blocks.STONE_BRICKS;
            if (block == Blocks.INFESTED_MOSSY_STONE_BRICKS) return Blocks.MOSSY_STONE_BRICKS;
            if (block == Blocks.INFESTED_CRACKED_STONE_BRICKS) return Blocks.CRACKED_STONE_BRICKS;
            if (block == Blocks.INFESTED_CHISELED_STONE_BRICKS) return Blocks.CHISELED_STONE_BRICKS;
            if (block == Blocks.INFESTED_DEEPSLATE) return Blocks.DEEPSLATE;
            return null;
        }

    static TypedEntityData<EntityType<?>> currentMobData(BlockEntity blockEntity, Level level) {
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

    static TypedEntityData<EntityType<?>> entityDataFromSpawnData(SpawnData spawnData, Level level) {
            CompoundTag tag = spawnData.entityToSpawn().copy();
            stripTransientSpawnFields(tag);
            ValueInput input = TagValueInput.create(new ProblemReporter.Collector(), level.registryAccess(), tag);
            EntityType<?> entityType = EntityType.by(input).orElse(null);
            return entityType == null ? null : TypedEntityData.<EntityType<?>>of(entityType, tag);
        }

    static TypedEntityData<EntityType<?>> sanitizeSpawnEggData(TypedEntityData<EntityType<?>> data) {
            CompoundTag tag = data.copyTagWithoutId();
            stripTransientSpawnFields(tag);
            return TypedEntityData.of(data.type(), tag);
        }

    static void stripTransientSpawnFields(CompoundTag tag) {
            tag.remove("Pos");
            tag.remove("Motion");
            tag.remove("Rotation");
            tag.remove("UUID");
            tag.remove("UUIDMost");
            tag.remove("UUIDLeast");
        }

    static TypedEntityData<EntityType<?>> spawnEggData(ItemStack egg) {
            TypedEntityData<EntityType<?>> stored = egg.get(net.minecraft.core.component.DataComponents.ENTITY_DATA);
            if (stored != null) {
                return sanitizeSpawnEggData(stored);
            }
            EntityType<?> type = SpawnEggItem.getType(egg);
            return type == null ? null : TypedEntityData.of(type, new CompoundTag());
        }

    static ItemStack makeSpawnEgg(TypedEntityData<EntityType<?>> data) {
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

    static ItemStack cakeItem(Block cakeBlock, int bites) {
            ItemStack stack = new ItemStack(cakeBlock);
            CompoundTag tag = new CompoundTag();
            tag.putInt(CAKE_BITES_KEY, bites);
            stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, CustomData.of(tag));
            return stack;
        }

    static boolean breakAndDrop(Level level, Player player, BlockPos pos, BlockState state, ItemStack tool, ItemStack... drops) {
            for (ItemStack drop : drops) {
                if (drop != null && !drop.isEmpty()) {
                    spawnItem(level, pos, drop);
                }
            }
            removeBlockAndOtherHalf(level, pos, state);
            damageTool(player, tool);
            return false;
        }

    static boolean breakWithoutDrops(Level level, Player player, BlockPos pos, BlockState state, ItemStack tool) {
            removeBlockAndOtherHalf(level, pos, state);
            damageTool(player, tool);
            return false;
        }

    static void removeBlockAndOtherHalf(Level level, BlockPos pos, BlockState state) {
            if (state.getBlock() instanceof DoublePlantBlock && state.hasProperty(DoublePlantBlock.HALF)) {
                BlockPos other = state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
                level.setBlock(other, Blocks.AIR.defaultBlockState(), 3);
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }

    static void damageTool(Player player, ItemStack tool) {
            if (!tool.isEmpty()) {
                tool.hurtAndBreak(1, player, InteractionHand.MAIN_HAND);
            }
        }

    static void spawnItem(Level level, BlockPos pos, ItemStack stack) {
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
