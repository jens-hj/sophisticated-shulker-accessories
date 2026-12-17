package dev.jensh.shulkeraccessories.mixin;

import dev.jensh.shulkeraccessories.ShulkerAccessories;
import me.pajic.accessorify.network.NetworkEvents;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Accessorify opens every worn shulker box as a vanilla one; Sophisticated Storage boxes get their own menu. */
@Mixin(value = NetworkEvents.class, remap = false)
abstract class NetworkEventsMixin {
    @Inject(method = "openShulkerBox", at = @At("HEAD"), cancellable = true)
    private static void shulkerAccessories$openSophisticated(ServerPlayer player, int index, CallbackInfo callback) {
        if (ShulkerAccessories.open(player, index)) callback.cancel();
    }
}
