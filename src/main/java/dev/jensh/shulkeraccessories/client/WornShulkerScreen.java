package dev.jensh.shulkeraccessories.client;

import dev.jensh.shulkeraccessories.ShulkerAccessories;
import dev.jensh.shulkeraccessories.WornShulkerMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedstorage.client.gui.StorageTranslationHelper;

@EventBusSubscriber(modid = ShulkerAccessories.ID, value = Dist.CLIENT)
public class WornShulkerScreen extends StorageScreenBase<WornShulkerMenu> {
    public WornShulkerScreen(WornShulkerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @SubscribeEvent
    static void register(RegisterMenuScreensEvent event) {
        event.register(ShulkerAccessories.MENU.get(), WornShulkerScreen::new);
    }

    @Override
    protected String getStorageSettingsTabTooltip() {
        return StorageTranslationHelper.INSTANCE.translGui("settings.tooltip");
    }
}
