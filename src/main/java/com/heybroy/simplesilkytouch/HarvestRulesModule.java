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

public final class HarvestRulesModule implements FeatureModule {
    @Override
    public String id() {
        return "module.harvest_rules";
    }

    @Override
    public String displayName() {
        return "Built-in harvest rules";
    }

public Boolean beforeBlockBreak(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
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
    
            return null;
        }
}
