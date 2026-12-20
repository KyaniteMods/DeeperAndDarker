package com.kyanite.deeperdarker.client;

import com.google.common.collect.Sets;
import com.kyanite.deeperdarker.DeeperDarker;
import com.kyanite.deeperdarker.content.DDBlocks;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

import java.util.Set;

public class DDModelLayers {
    private static final String MAIN = "main";
    private static final Set<ModelLayerLocation> LAYERS = Sets.newHashSet();

    public static ModelLayerLocation HELMET_HORNS;
    public static ModelLayerLocation ECHO_BOAT;
    public static ModelLayerLocation ECHO_CHEST_BOAT;
    public static ModelLayerLocation BLOOM_BOAT;
    public static ModelLayerLocation BLOOM_CHEST_BOAT;
    public static ModelLayerLocation SCULK_SPRUCE_BOAT;
    public static ModelLayerLocation SCULK_SPRUCE_CHEST_BOAT;
    public static ModelLayerLocation ANGLER_FISH;
    public static ModelLayerLocation SCULK_SNAPPER;
    public static ModelLayerLocation SHATTERED;
    public static ModelLayerLocation SCULK_LEECH;
    public static ModelLayerLocation SHRIEK_WORM;
    public static ModelLayerLocation STALKER;
    public static ModelLayerLocation SLUDGE;
    public static ModelLayerLocation SLUDGE_OUTER;
    public static ModelLayerLocation SCULK_CENTIPEDE;
    public static ModelLayerLocation BLOOMING_GOLEM;
    public static ModelLayerLocation POTTY;
    public static ModelLayerLocation POT;
    public static ModelLayerLocation POTTER;
    public static ModelLayerLocation OVERCAST_VESSEL;
    public static ModelLayerLocation ACID_SPRITE;
    public static ModelLayerLocation BUBBLOX;
    public static ModelLayerLocation OVERSEER;
    public static ModelLayerLocation OVERSEER_CRYSTAL;
    public static ModelLayerLocation FLOATER;
    public static ModelLayerLocation SCULK_MILLIPEDE;
    public static ModelLayerLocation SHATTERED_HEAD;
    public static ModelLayerLocation SUNGLASSES;
    public static ModelLayerLocation DEAD_MANS_CHEST;
    public static ModelLayerLocation DOUBLE_DEAD_MANS_CHEST_LEFT;
    public static ModelLayerLocation DOUBLE_DEAD_MANS_CHEST_RIGHT;
    public static ModelLayerLocation CAPE_RACK;
    public static ModelLayerLocation CAPE_RACK_PLAYER;

    private static ModelLayerLocation registerMain(String id) {
        return register(id, "main");
    }

    private static ModelLayerLocation register(String id, String layer) {
        ModelLayerLocation entityModelLayer = create(id, layer);
        if (!LAYERS.add(entityModelLayer)) {
            throw new IllegalStateException("Duplicate registration for " + entityModelLayer);
        } else {
            return entityModelLayer;
        }
    }

    private static ModelLayerLocation create(String id, String layer) {
        return new ModelLayerLocation(DeeperDarker.id(id), layer);
    }

    public static ModelLayerLocation createBoat(String type) {
        return create("boat/" + type, MAIN);
    }

    public static ModelLayerLocation createChestBoat(String type) {
        return create("chest_boat/" + type, MAIN);
    }

    public static void init() {
        DeeperDarker.LOGGER.info("Initializing model layers");
        HELMET_HORNS = registerMain("helmet_horns");
        ECHO_BOAT = createBoat(ResourceLocation.parse(DDBlocks.ECHO.name()).getPath());
        ECHO_CHEST_BOAT = createChestBoat(ResourceLocation.parse(DDBlocks.ECHO.name()).getPath());
        BLOOM_BOAT = createBoat(ResourceLocation.parse(DDBlocks.BLOOM.name()).getPath());
        BLOOM_CHEST_BOAT = createChestBoat(ResourceLocation.parse(DDBlocks.BLOOM.name()).getPath());
        SCULK_SPRUCE_BOAT = createBoat(ResourceLocation.parse(DDBlocks.SCULK_SPRUCE.name()).getPath());
        SCULK_SPRUCE_CHEST_BOAT = createChestBoat(ResourceLocation.parse(DDBlocks.SCULK_SPRUCE.name()).getPath());
        ANGLER_FISH = registerMain("angler_fish");
        SCULK_SNAPPER = registerMain("sculk_snapper");
        SHATTERED = registerMain("shattered");
        SCULK_LEECH = registerMain("sculk_leech");
        SHRIEK_WORM = registerMain("shriek_worm");
        STALKER = registerMain("stalker");
        SLUDGE = registerMain("sludge");
        SLUDGE_OUTER = register("sludge", "outer");
        SCULK_CENTIPEDE = registerMain("sculk_centipede");
        BLOOMING_GOLEM = registerMain("blooming_golem");
        POTTY = register("overcast_pot", "potty");
        POT = register("overcast_pot", "pot");
        POTTER = register("overcast_pot", "potter");
        OVERCAST_VESSEL = registerMain("overcast_vessel");
        ACID_SPRITE = registerMain("acid_sprite");
        BUBBLOX = registerMain("bubblox");
        OVERSEER = registerMain("overseer");
        OVERSEER_CRYSTAL = registerMain("overseer_crystal");
        FLOATER = registerMain("floater");
        SCULK_MILLIPEDE = registerMain("sculk_millipede");
        SHATTERED_HEAD = registerMain("shattered_head");
        SUNGLASSES = registerMain("sunglasses");
        DEAD_MANS_CHEST = registerMain("dead_mans_chest");
        DOUBLE_DEAD_MANS_CHEST_LEFT = registerMain("double_dead_mans_chest_left");
        DOUBLE_DEAD_MANS_CHEST_RIGHT = registerMain("double_dead_mans_chest_right");
        CAPE_RACK = registerMain("cape_rack");
        CAPE_RACK_PLAYER = registerMain("cape_rack_player");
    }
}