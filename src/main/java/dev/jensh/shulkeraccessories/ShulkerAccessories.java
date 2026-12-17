package dev.jensh.shulkeraccessories;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SophisticatedMenuProvider;
import net.p3pp3rf1y.sophisticatedstorage.item.ShulkerBoxItem;

import java.util.function.Supplier;

@Mod(ShulkerAccessories.ID)
public final class ShulkerAccessories {
    public static final String ID = "shulker_accessories";
    /** Accessorify's slot for worn shulker boxes. */
    public static final String SLOT = "shulker";

    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    public static final Supplier<MenuType<WornShulkerMenu>> MENU = MENUS.register("worn_shulker",
        () -> IMenuTypeExtension.create(WornShulkerMenu::fromBuffer));

    public ShulkerAccessories(IEventBus bus) {
        MENUS.register(bus);
    }

    /** The stack in the player's shulker slot, or empty when there is no such slot. */
    public static ItemStack worn(Player player, int index) {
        AccessoriesCapability capability = AccessoriesCapability.get(player);
        if (capability == null) return ItemStack.EMPTY;
        AccessoriesContainer container = capability.getContainers().get(SLOT);
        if (container == null || index < 0 || index >= container.getAccessories().getContainerSize()) return ItemStack.EMPTY;
        return container.getAccessories().getItem(index);
    }

    /**
     * Opens the Sophisticated Storage shulker box worn in the given shulker slot.
     *
     * @return false when the slot holds something else, which is left to Accessorify
     */
    public static boolean open(ServerPlayer player, int index) {
        ItemStack shulker = worn(player, index);
        if (!(shulker.getItem() instanceof ShulkerBoxItem)) return false;
        // The contents id has to be on the stack before it is sent, the client menu is built from that copy.
        WornShulkerMenu.wrapper(player, shulker);
        player.openMenu(new SophisticatedMenuProvider((id, inventory, opener) -> new WornShulkerMenu(id, opener, index, shulker),
            shulker.getHoverName()), buffer -> {
                buffer.writeVarInt(index);
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, shulker);
            });
        player.awardStat(Stats.OPEN_SHULKER_BOX);
        return true;
    }
}
