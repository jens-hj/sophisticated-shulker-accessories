package dev.jensh.shulkeraccessories.test;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("shulker_accessories_test")
public final class ShulkerAccessoriesTest {
    public ShulkerAccessoriesTest() {
        if (FMLEnvironment.dist.isClient() && System.getProperty("shulkeraccessories.clientTest") != null) ClientTest.register();
    }
}
