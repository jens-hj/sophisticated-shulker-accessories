package dev.jensh.shulkeraccessories.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.jensh.shulkeraccessories.client.WornShulkerScreen;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTabControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A worn shulker box has no settings menu to open, so its screen gets no settings tab. */
@Mixin(value = UpgradeSettingsTabControl.class, remap = false)
abstract class UpgradeSettingsTabControlMixin {
    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE",
        target = "Lnet/p3pp3rf1y/sophisticatedcore/api/IStorageWrapper;supportsItemContents()Z"))
    private boolean shulkerAccessories$noSettingsTab(boolean original, @Local(argsOnly = true) StorageScreenBase<?> screen) {
        return original && !(screen instanceof WornShulkerScreen);
    }
}
