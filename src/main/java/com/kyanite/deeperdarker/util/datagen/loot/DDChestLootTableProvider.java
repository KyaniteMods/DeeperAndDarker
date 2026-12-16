package com.kyanite.deeperdarker.util.datagen.loot;

import com.kyanite.deeperdarker.DeeperDarker;
import com.kyanite.deeperdarker.content.DDBlockItems;
import com.kyanite.deeperdarker.content.DDBlocks;
import com.kyanite.deeperdarker.content.DDEnchantments;
import com.kyanite.deeperdarker.content.DDItems;
import com.kyanite.deeperdarker.util.DDTags;
import com.kyanite.deeperdarker.util.SetPaintingVariantFunction;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.SimpleFabricLootTableProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.*;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.BiConsumer;

public class DDChestLootTableProvider extends SimpleFabricLootTableProvider {
    public static final ResourceKey<LootTable> ANCIENT_TEMPLE_BASEMENT = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/ancient_temple_basement"));
    public static final ResourceKey<LootTable> ANCIENT_TEMPLE_SECRET = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/ancient_temple_secret"));
    public static final ResourceKey<LootTable> ANCIENT_TEMPLE_STORAGE = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/ancient_temple_storage"));
    public static final ResourceKey<LootTable> ANCIENT_TEMPLE_APEX = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/ancient_temple_apex"));
    public static final ResourceKey<LootTable> ANCIENT_TEMPLE_FOUNTAIN = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/ancient_temple_fountain"));
    public static final ResourceKey<LootTable> CRYSTALLIZED_AMBER = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/crystallized_amber"));
    public static final ResourceKey<LootTable> BLOOMAZE_BASIC = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/bloomaze_basic"));
    public static final ResourceKey<LootTable> BLOOMAZE_ADVANCED = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/bloomaze_advanced"));
    public static final ResourceKey<LootTable> BLOOMAZE_SECRET = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/bloomaze_secret"));
    public static final ResourceKey<LootTable> GLOOMAZE_BASIC = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/gloomaze_basic"));
    public static final ResourceKey<LootTable> GLOOMAZE_ADVANCED = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/gloomaze_advanced"));
    public static final ResourceKey<LootTable> GLOOMAZE_SECRET = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/gloomaze_secret"));
    public static final ResourceKey<LootTable> CASTLE_BASIC = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/castle_basic"));
    public static final ResourceKey<LootTable> CASTLE_ROYAL = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/castle_royal"));
    public static final ResourceKey<LootTable> SCULK_RUINS = ResourceKey.create(Registries.LOOT_TABLE, DeeperDarker.id("chests/sculk_ruins"));

    private final HolderLookup.Provider provider;

    public DDChestLootTableProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup, LootContextParamSets.CHEST);
        try {
            this.provider = registryLookup.get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> consumer) {
        HolderLookup.RegistryLookup<Enchantment> enchantmentLookup = provider.lookupOrThrow(Registries.ENCHANTMENT);
        consumer.accept(ANCIENT_TEMPLE_BASEMENT, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(UniformGenerator.between(4, 6)).add(LootItem.lootTableItem(Blocks.SCULK).setWeight(32).apply(SetItemCountFunction.setCount(UniformGenerator.between(6, 8)))).add(LootItem.lootTableItem(Blocks.SOUL_SOIL).setWeight(31).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 7)))).add(LootItem.lootTableItem(DDItems.SOUL_DUST).setWeight(31).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 7)))).add(LootItem.lootTableItem(Items.ECHO_SHARD).setWeight(30).apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 7)))).add(LootItem.lootTableItem(DDItems.GRIME_BRICK).setWeight(28).apply(SetItemCountFunction.setCount(UniformGenerator.between(5, 13)))).add(LootItem.lootTableItem(Items.NAME_TAG).setWeight(26)).add(LootItem.lootTableItem(DDItems.SCULK_BONE).setWeight(25).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 7)))).add(LootItem.lootTableItem(Items.STRING).setWeight(20).apply(SetItemCountFunction.setCount(UniformGenerator.between(9, 16)))).add(LootItem.lootTableItem(DDBlocks.CRYSTALLIZED_AMBER).setWeight(18).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 5)))).add(LootItem.lootTableItem(Items.IRON_INGOT).setWeight(16).apply(SetItemCountFunction.setCount(UniformGenerator.between(7, 14)))).add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(13).apply(SetItemCountFunction.setCount(UniformGenerator.between(7, 12)))).add(LootItem.lootTableItem(Items.DIAMOND).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 7)))).add(LootItem.lootTableItem(Items.BOOK).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))).apply(EnchantRandomlyFunction.randomApplicableEnchantment(provider))).add(LootItem.lootTableItem(Items.ENCHANTED_GOLDEN_APPLE).setWeight(3).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))).add(LootItem.lootTableItem(Items.MUSIC_DISC_OTHERSIDE).setWeight(2)).add(LootItem.lootTableItem(Items.BOOK).setWeight(1).apply(EnchantRandomlyFunction.randomEnchantment().withEnchantment(enchantmentLookup.getOrThrow(DDEnchantments.CATALYSIS)))).add(LootItem.lootTableItem(DDItems.WARDEN_CARAPACE).setWeight(1).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))).withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(2)).add(LootItem.lootTableItem(Items.POTION).setWeight(10).apply(SetPotionFunction.setPotion(Potions.STRONG_STRENGTH))).add(LootItem.lootTableItem(Items.IRON_LEGGINGS).setWeight(7).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(25, 35))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.2f, 0.5f)))).add(LootItem.lootTableItem(Items.IRON_SHOVEL).setWeight(7).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(15, 30))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.3f, 0.9f)))).add(LootItem.lootTableItem(Items.DIAMOND_BOOTS).setWeight(5).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(25, 40))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.1f, 0.2f)))).add(LootItem.lootTableItem(Items.IRON_HOE).setWeight(5).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(20, 40)))).add(LootItem.lootTableItem(Items.DIAMOND_SWORD).setWeight(4).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(30, 40))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.4f, 0.8f)))).add(LootItem.lootTableItem(Items.DIAMOND_HELMET).setWeight(3).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(35, 50)))).add(LootItem.lootTableItem(Items.DIAMOND_HOE).setWeight(3).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(30, 50))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.5f, 0.9f)))).add(LootItem.lootTableItem(Items.DIAMOND_LEGGINGS).setWeight(3).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(40, 50))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.15f, 0.4f)))).add(LootItem.lootTableItem(Items.DIAMOND_AXE).setWeight(2).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(40, 50))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.5f, 0.7f)))).add(LootItem.lootTableItem(Items.DIAMOND_CHESTPLATE).setWeight(2).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(40, 50))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.3f, 0.7f))))));
        consumer.accept(ANCIENT_TEMPLE_SECRET, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 6)).add(LootItem.lootTableItem(Blocks.COBWEB).setWeight(97).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))).add(LootItem.lootTableItem(Items.ECHO_SHARD).setWeight(29).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 5)))).add(EmptyLootItem.emptyItem().setWeight(17)).add(LootItem.lootTableItem(Items.DIAMOND).setWeight(2).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 6)))).add(LootItem.lootTableItem(DDItems.WARDEN_UPGRADE_SMITHING_TEMPLATE).setWeight(1))).withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(DDItems.SCULK_TRANSMITTER))).withPool(LootPool.lootPool().setRolls(UniformGenerator.between(0, 1)).add(LootItem.lootTableItem(Items.PAINTING).apply(SetPaintingVariantFunction.withTag(DDTags.Paintings.ANCIENT)))));
        consumer.accept(ANCIENT_TEMPLE_STORAGE, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 5)).add(LootItem.lootTableItem(DDBlocks.SCULK_STONE).setWeight(16).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 6)))).add(LootItem.lootTableItem(Blocks.COBBLESTONE).setWeight(16).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 8)))).add(LootItem.lootTableItem(DDBlocks.ECHO_LOG).setWeight(13).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 8)))).add(LootItem.lootTableItem(Items.AMETHYST_SHARD).setWeight(11).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 6)))).add(LootItem.lootTableItem(Items.REDSTONE).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 6)))).add(LootItem.lootTableItem(Items.LAPIS_LAZULI).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 8)))).add(LootItem.lootTableItem(Items.RAW_IRON).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 10)))).add(LootItem.lootTableItem(Items.RAW_COPPER).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 10)))).add(LootItem.lootTableItem(Items.RAW_GOLD).setWeight(7).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 10)))).add(LootItem.lootTableItem(Items.EMERALD).setWeight(3).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 4)))).add(LootItem.lootTableItem(Items.DIAMOND).setWeight(3).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 4))))));
        consumer.accept(ANCIENT_TEMPLE_FOUNTAIN, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(UniformGenerator.between(4, 6)).add(LootItem.lootTableItem(Blocks.COBWEB).setWeight(33).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 6)))).add(LootItem.lootTableItem(Items.STRING).setWeight(31).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 10)))).add(LootItem.lootTableItem(Blocks.COBBLESTONE).setWeight(28).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 8)))).add(LootItem.lootTableItem(Blocks.SCULK).setWeight(25).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 10)))).add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(16).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 8)))).add(LootItem.lootTableItem(Items.IRON_INGOT).setWeight(16).apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 8)))).add(LootItem.lootTableItem(Items.REDSTONE).setWeight(14).apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 9)))).add(LootItem.lootTableItem(Items.RAW_COPPER).setWeight(13).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 10)))).add(LootItem.lootTableItem(DDItems.SOUL_DUST).setWeight(10).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 5)))).add(LootItem.lootTableItem(Items.GOLD_NUGGET).setWeight(9).apply(SetItemCountFunction.setCount(UniformGenerator.between(5, 17)))).add(LootItem.lootTableItem(Items.QUARTZ).setWeight(9).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 7)))).add(LootItem.lootTableItem(Items.DIAMOND).setWeight(8).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 6)))).add(LootItem.lootTableItem(Blocks.SCULK_SENSOR).setWeight(4).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))).add(LootItem.lootTableItem(Blocks.SCULK_CATALYST).setWeight(3).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))).add(LootItem.lootTableItem(Items.DIAMOND_SWORD).setWeight(1).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(20, 50)))).add(LootItem.lootTableItem(DDItems.SOUL_CRYSTAL).setWeight(1).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))));
        consumer.accept(ANCIENT_TEMPLE_APEX, LootTable.lootTable().withPool(LootPool.lootPool().setRolls(UniformGenerator.between(5, 6)).add(LootItem.lootTableItem(Blocks.SCULK).setWeight(41).apply(SetItemCountFunction.setCount(UniformGenerator.between(5, 8)))).add(LootItem.lootTableItem(DDItems.SCULK_BONE).setWeight(40).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 6)))).add(LootItem.lootTableItem(Items.ECHO_SHARD).setWeight(40).apply(SetItemCountFunction.setCount(UniformGenerator.between(5, 9)))).add(LootItem.lootTableItem(DDItems.GRIME_BRICK).setWeight(37).apply(SetItemCountFunction.setCount(UniformGenerator.between(7, 13)))).add(LootItem.lootTableItem(DDItems.GRIME_BALL).setWeight(34).apply(SetItemCountFunction.setCount(UniformGenerator.between(8, 18)))).add(LootItem.lootTableItem(Blocks.TNT).setWeight(30).apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 9)))).add(LootItem.lootTableItem(Items.FLINT).setWeight(30).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 6)))).add(LootItem.lootTableItem(Items.IRON_INGOT).setWeight(27).apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 10)))).add(LootItem.lootTableItem(Items.QUARTZ).setWeight(22).apply(SetItemCountFunction.setCount(UniformGenerator.between(5, 13)))).add(LootItem.lootTableItem(Items.REDSTONE).setWeight(18).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 12)))).add(LootItem.lootTableItem(Items.DISC_FRAGMENT_5).setWeight(17).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3)))).add(LootItem.lootTableItem(Items.LAPIS_LAZULI).setWeight(17).apply(SetItemCountFunction.setCount(UniformGenerator.between(7, 19)))).add(LootItem.lootTableItem(Items.DIAMOND).setWeight(17).apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 8)))).add(LootItem.lootTableItem(Items.EMERALD).setWeight(15).apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 9)))).add(LootItem.lootTableItem(DDBlocks.CRYSTALLIZED_AMBER).setWeight(15).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3)))).add(LootItem.lootTableItem(Blocks.SCULK_SENSOR).setWeight(12).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3)))).add(LootItem.lootTableItem(Blocks.SCULK_CATALYST).setWeight(12).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))).add(LootItem.lootTableItem(Items.IRON_HELMET).setWeight(5).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(30, 40))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.5f, 0.9f)))).add(LootItem.lootTableItem(Items.IRON_SWORD).setWeight(5).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(30, 40))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.3f, 0.6f)))).add(LootItem.lootTableItem(Items.DIAMOND_BOOTS).setWeight(4).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(30, 50))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.4f, 0.7f)))).add(LootItem.lootTableItem(Items.DIAMOND_HELMET).setWeight(4).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(30, 50))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.8f, 1f)))).add(LootItem.lootTableItem(Items.BOOK).setWeight(3).apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))).apply(EnchantRandomlyFunction.randomApplicableEnchantment(provider))).add(LootItem.lootTableItem(Items.DIAMOND_CHESTPLATE).setWeight(2).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(40, 50))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.6f, 0.9f)))).add(LootItem.lootTableItem(Items.DIAMOND_LEGGINGS).setWeight(2).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(40, 50))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.6f, 0.8f)))).add(LootItem.lootTableItem(Items.ENCHANTED_GOLDEN_APPLE).setWeight(1).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(30, 50))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.5f, 0.9f)))).add(LootItem.lootTableItem(DDItems.WARDEN_CARAPACE).setWeight(1).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(30, 50))).apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.5f, 0.9f))))));
        consumer.accept(CRYSTALLIZED_AMBER, LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(Items.GOLD_INGOT).setWeight(8)).add(LootItem.lootTableItem(DDItems.SCULK_BONE).setWeight(8)).add(LootItem.lootTableItem(DDItems.SOUL_DUST).setWeight(8)).add(LootItem.lootTableItem(Items.IRON_INGOT).setWeight(7)).add(LootItem.lootTableItem(Items.QUARTZ).setWeight(7)).add(LootItem.lootTableItem(Items.AMETHYST_SHARD).setWeight(5)).add(LootItem.lootTableItem(Items.DIAMOND).setWeight(4)).add(LootItem.lootTableItem(Items.IRON_BOOTS).setWeight(4)).add(LootItem.lootTableItem(Items.IRON_BOOTS).setWeight(3).apply(EnchantWithLevelsFunction.enchantWithLevels(provider, UniformGenerator.between(20, 30)))).add(LootItem.lootTableItem(Items.EMERALD).setWeight(2)).add(LootItem.lootTableItem(Items.DIAMOND_AXE))));
        consumer.accept(BLOOMAZE_BASIC, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(4, 6))
                        .add(LootItem.lootTableItem(Items.IRON_INGOT)
                                .setWeight(30)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.IRON_NUGGET)
                                .setWeight(25)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 10))))
                        .add(LootItem.lootTableItem(Items.IRON_SWORD)
                                .setWeight(5)
                                .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.2f, 0.4f))))
                        .add(LootItem.lootTableItem(DDBlockItems.SCULK_BERRY_SPROUT)
                                .setWeight(2))
                        .add(LootItem.lootTableItem(Items.DIAMOND)
                                .setWeight(1)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(DDBlocks.FRAGILE_SCULK_GRIME_BRICKS)
                                .setWeight(1))
                        .add(LootItem.lootTableItem(DDBlockItems.BLANK_SOUL)
                                .setWeight(1))
                ));
        consumer.accept(BLOOMAZE_ADVANCED, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(5, 8))
                        .add(LootItem.lootTableItem(Items.ENDER_PEARL)
                                .setWeight(25)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                        .add(LootItem.lootTableItem(DDItems.SHADOW_CRYSTAL)
                                .setWeight(25)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.IRON_BLOCK)
                                .setWeight(25)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.DIAMOND)
                                .setWeight(20))
                        .add(LootItem.lootTableItem(Items.ANCIENT_DEBRIS)
                                .setWeight(5))
                        .add(LootItem.lootTableItem(DDBlockItems.SCULK_BERRY_SPROUT)
                                .setWeight(2))
                        .add(LootItem.lootTableItem(DDBlocks.FRAGILE_SCULK_GRIME_BRICKS)
                                .setWeight(1)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 6))))
                        .add(LootItem.lootTableItem(DDBlockItems.BLANK_SOUL)
                                .setWeight(1))
                ));
        consumer.accept(BLOOMAZE_SECRET, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(4, 7))
                        .add(LootItem.lootTableItem(Items.IRON_INGOT)
                                .setWeight(30)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))))
                        .add(LootItem.lootTableItem(Items.IRON_NUGGET)
                                .setWeight(25)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 10))))
                        .add(LootItem.lootTableItem(Items.DIAMOND)
                                .setWeight(2))
                        .add(LootItem.lootTableItem(Items.DIAMOND_SWORD)
                                .setWeight(5)
                                .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.2f, 0.3f))))
                        .add(LootItem.lootTableItem(DDBlockItems.SCULK_BERRY_SPROUT)
                                .setWeight(2))
                        .add(LootItem.lootTableItem(DDBlocks.FRAGILE_SCULK_GRIME_BRICKS)
                                .setWeight(2))
                        .add(LootItem.lootTableItem(DDBlockItems.BLANK_SOUL)
                                .setWeight(2))
                )
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f))
                        .add(LootItem.lootTableItem(Items.DIAMOND)))
        );
        consumer.accept(GLOOMAZE_BASIC, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(4, 6))
                        .add(LootItem.lootTableItem(Items.IRON_INGOT)
                                .setWeight(30)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.IRON_NUGGET)
                                .setWeight(25)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 10))))
                        .add(LootItem.lootTableItem(Items.DIAMOND)
                                .setWeight(1)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.IRON_SWORD)
                                .setWeight(5)
                                .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.2f, 0.4f))))
                        .add(LootItem.lootTableItem(DDBlockItems.SCULK_BERRY_SPROUT)
                                .setWeight(2))
                        .add(LootItem.lootTableItem(DDBlocks.FRAGILE_GLOOMSLATE_BRICKS)
                                .setWeight(1))
                        .add(LootItem.lootTableItem(DDBlockItems.BLANK_SOUL)
                                .setWeight(1))
                ));
        consumer.accept(GLOOMAZE_ADVANCED, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(5, 8))
                        .add(LootItem.lootTableItem(Items.ENDER_PEARL)
                                .setWeight(25)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                        .add(LootItem.lootTableItem(DDItems.SHADOW_CRYSTAL)
                                .setWeight(25)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.IRON_BLOCK)
                                .setWeight(25)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.DIAMOND)
                                .setWeight(20))
                        .add(LootItem.lootTableItem(Items.ANCIENT_DEBRIS)
                                .setWeight(5))
                        .add(LootItem.lootTableItem(DDBlockItems.SCULK_BERRY_SPROUT)
                                .setWeight(2))
                        .add(LootItem.lootTableItem(DDBlocks.FRAGILE_GLOOMSLATE_BRICKS)
                                .setWeight(1)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 6))))
                        .add(LootItem.lootTableItem(DDBlockItems.BLANK_SOUL)
                                .setWeight(1))
                ));
        consumer.accept(GLOOMAZE_SECRET, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(4, 7))
                        .add(LootItem.lootTableItem(Items.IRON_INGOT)
                                .setWeight(30)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))))
                        .add(LootItem.lootTableItem(Items.IRON_NUGGET)
                                .setWeight(25)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 10))))
                        .add(LootItem.lootTableItem(Items.DIAMOND)
                                .setWeight(2))
                        .add(LootItem.lootTableItem(Items.DIAMOND_SWORD)
                                .setWeight(5)
                                .apply(SetItemDamageFunction.setDamage(UniformGenerator.between(0.2f, 0.3f))))
                        .add(LootItem.lootTableItem(DDBlockItems.SCULK_BERRY_SPROUT)
                                .setWeight(2))
                        .add(LootItem.lootTableItem(DDBlocks.FRAGILE_GLOOMSLATE_BRICKS)
                                .setWeight(2))
                        .add(LootItem.lootTableItem(DDBlockItems.BLANK_SOUL)
                                .setWeight(2))
                )
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f))
                        .add(LootItem.lootTableItem(Items.DIAMOND)))
        );
        consumer.accept(CASTLE_BASIC, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(4, 9))
                        .add(LootItem.lootTableItem(Items.COBWEB)
                                .setWeight(6)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 10))))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(5))
                        .add(LootItem.lootTableItem(Items.IRON_NUGGET)
                                .setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 6))))
                        .add(LootItem.lootTableItem(Items.APPLE).setWeight(3))
                        .add(LootItem.lootTableItem(Items.OAK_SAPLING).setWeight(3))
                        .add(LootItem.lootTableItem(Items.STICK)
                                .setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                        .add(LootItem.lootTableItem(Items.BRICK)
                                .setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.BUCKET).setWeight(2))
                        .add(LootItem.lootTableItem(Items.COPPER_INGOT).setWeight(2))
                        .add(LootItem.lootTableItem(Items.IRON_INGOT).setWeight(1))
                        .add(LootItem.lootTableItem(Items.ENDER_PEARL).setWeight(1))
                )
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f))
                        .add(EmptyLootItem.emptyItem().setWeight(99))
                        .add(LootItem.lootTableItem(DDItems.GUARDIAN_UPGRADE_SMITHING_TEMPLATE).setWeight(1)))
        );
        consumer.accept(CASTLE_ROYAL, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(6, 9))
                        .add(LootItem.lootTableItem(Items.BOOK).setWeight(18)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 5))))
                        .add(LootItem.lootTableItem(Items.GOLD_INGOT)
                                .setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(3, 6))))
                        .add(LootItem.lootTableItem(Items.MELON_SLICE).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 5))))
                        .add(LootItem.lootTableItem(Items.IRON_INGOT).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(6, 15))))
                        .add(LootItem.lootTableItem(Items.COPPER_INGOT).setWeight(3)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(29, 64))))
                        .add(LootItem.lootTableItem(Items.ENDER_PEARL).setWeight(1)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                        .add(LootItem.lootTableItem(Items.ENDER_EYE).setWeight(1)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))))
                        .add(LootItem.lootTableItem(Items.FERMENTED_SPIDER_EYE).setWeight(1)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                        .add(LootItem.lootTableItem(DDBlockItems.SCULK_BERRY_SPROUT).setWeight(1))
                )
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f))
                        .add(EmptyLootItem.emptyItem().setWeight(14))
                        .add(LootItem.lootTableItem(DDItems.DAINTY_KEY).setWeight(1)))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f))
                        .add(EmptyLootItem.emptyItem().setWeight(10))
                        .add(LootItem.lootTableItem(DDItems.ROYAL_SCEPTER).setWeight(1)))
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0f))
                        .add(EmptyLootItem.emptyItem().setWeight(23))
                        .add(LootItem.lootTableItem(DDItems.GUARDIAN_UPGRADE_SMITHING_TEMPLATE).setWeight(1)))
        );
        consumer.accept(SCULK_RUINS, LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(UniformGenerator.between(3, 7))
                        .add(LootItem.lootTableItem(Items.SCULK).setWeight(7)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                        .add(LootItem.lootTableItem(Items.FERMENTED_SPIDER_EYE).setWeight(7)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                        .add(LootItem.lootTableItem(DDItems.SCULK_BONE).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                        .add(LootItem.lootTableItem(DDBlockItems.SCULK_TORCH).setWeight(2)
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))))
                        .add(LootItem.lootTableItem(DDBlockItems.SCULK_BERRY_SPROUT).setWeight(1))
                )
        );
    }
}
