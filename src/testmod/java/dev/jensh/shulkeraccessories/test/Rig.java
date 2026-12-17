package dev.jensh.shulkeraccessories.test;

import dev.jensh.shulkeraccessories.ShulkerAccessories;
import io.wispforest.accessories.api.AccessoriesCapability;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedstorage.item.StackStorageWrapper;

/** Shared set-up for the game tests and the client test. */
final class Rig {
    private Rig() {
    }

    static ItemStack item(String namespace, String path) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(namespace, path)));
    }

    /** A Sophisticated Storage shulker box item, e.g. "shulker_box" or "copper_shulker_box". */
    static ItemStack shulker(String tier) {
        return item("sophisticatedstorage", tier);
    }

    static StackStorageWrapper storage(ServerPlayer player, ItemStack shulker) {
        StackStorageWrapper wrapper = StackStorageWrapper.fromStack(player.level().registryAccess(), shulker);
        if (wrapper.getContentsUuid().isEmpty()) {
            wrapper.ensureContentsUuid();
            wrapper = StackStorageWrapper.fromStack(player.level().registryAccess(), shulker);
        }
        return wrapper;
    }

    static void wear(ServerPlayer player, int index, ItemStack stack) {
        AccessoriesCapability.get(player).getContainers().get(ShulkerAccessories.SLOT).getAccessories().setItem(index, stack);
    }
}
