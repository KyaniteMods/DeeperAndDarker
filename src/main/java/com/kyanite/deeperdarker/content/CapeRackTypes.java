package com.kyanite.deeperdarker.content;

import com.kyanite.deeperdarker.DeeperDarker;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

public class CapeRackTypes {
    public static final ResourceKey<CapeRackType> SCULK = create("sculk");

    public static void bootstrap(BootstrapContext<CapeRackType> context) {
        context.register(SCULK, CapeRackType.of(SCULK));
    }

    private static ResourceKey<CapeRackType> create(String name) {
        return ResourceKey.create(CapeRackType.RESOURCE_KEY, DeeperDarker.id(name));
    }
}
