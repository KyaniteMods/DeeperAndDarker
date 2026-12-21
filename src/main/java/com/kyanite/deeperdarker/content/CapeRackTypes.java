package com.kyanite.deeperdarker.content;

import com.kyanite.deeperdarker.DeeperDarker;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

public class CapeRackTypes {
    public static final ResourceKey<CapeRackType> SCULK = create("sculk");
    public static final ResourceKey<CapeRackType> FIZZ = create("fizz");
    public static final ResourceKey<CapeRackType> BLOOMING_GOLEM = create("blooming_golem");
    public static final ResourceKey<CapeRackType> OVERCAST_VESSEL = create("overcast_vessel");
    public static final ResourceKey<CapeRackType> OVERSEER = create("overseer");
    public static final ResourceKey<CapeRackType> SCULK_MILLIPEDE = create("sculk_millipede");

    public static void bootstrap(BootstrapContext<CapeRackType> context) {
        context.register(SCULK, CapeRackType.of(SCULK));
        context.register(FIZZ, CapeRackType.of(FIZZ));
        context.register(BLOOMING_GOLEM, CapeRackType.of(BLOOMING_GOLEM));
        context.register(OVERCAST_VESSEL, CapeRackType.of(OVERCAST_VESSEL));
        context.register(OVERSEER, CapeRackType.of(OVERSEER));
        context.register(SCULK_MILLIPEDE, CapeRackType.of(SCULK_MILLIPEDE));
    }

    private static ResourceKey<CapeRackType> create(String name) {
        return ResourceKey.create(CapeRackType.RESOURCE_KEY, DeeperDarker.id(name));
    }
}
