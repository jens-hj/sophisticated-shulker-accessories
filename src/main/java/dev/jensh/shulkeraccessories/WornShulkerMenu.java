package dev.jensh.shulkeraccessories;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeHandler;
import net.p3pp3rf1y.sophisticatedcore.util.NoopStorageWrapper;
import net.p3pp3rf1y.sophisticatedstorage.item.ShulkerBoxItem;
import net.p3pp3rf1y.sophisticatedstorage.item.StackStorageWrapper;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Sophisticated Storage's storage menu for a shulker box that is an item in an accessory slot instead of a placed block. */
public class WornShulkerMenu extends StorageContainerMenuBase<IStorageWrapper> {
    private final int index;
    private final UUID contents;

    public WornShulkerMenu(int id, Player player, int index, ItemStack shulker) {
        super(ShulkerAccessories.MENU.get(), id, player, wrapper(player, shulker), NoopStorageWrapper.INSTANCE, -1, false);
        this.index = index;
        this.contents = shulker.get(ModCoreDataComponents.STORAGE_UUID);
    }

    public static WornShulkerMenu fromBuffer(int id, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        int index = buffer.readVarInt();
        return new WornShulkerMenu(id, inventory.player, index, ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer));
    }

    /** The shulker's storage, with its contents id written to the stack on the server if it never had one. */
    static StackStorageWrapper wrapper(Player player, ItemStack shulker) {
        StackStorageWrapper wrapper = StackStorageWrapper.fromStack(player.level().registryAccess(), shulker);
        if (!player.level().isClientSide && wrapper.getContentsUuid().isEmpty()) {
            wrapper.ensureContentsUuid();
            wrapper = StackStorageWrapper.fromStack(player.level().registryAccess(), shulker);
        }
        return wrapper;
    }

    public int getAccessorySlot() {
        return index;
    }

    @Override
    public Optional<BlockPos> getBlockPosition() {
        return Optional.empty();
    }

    @Override
    public Optional<Entity> getEntity() {
        return Optional.of(player);
    }

    @Override
    protected StorageUpgradeSlot instantiateUpgradeSlot(UpgradeHandler upgradeHandler, int slotIndex) {
        return new StorageUpgradeSlot(upgradeHandler, slotIndex);
    }

    @Override
    public void openSettings() {
        // Sophisticated Storage's settings menu only exists for placed storage.
    }

    @Override
    protected boolean storageItemHasChanged() {
        ItemStack worn = ShulkerAccessories.worn(player, index);
        return !(worn.getItem() instanceof ShulkerBoxItem) || !Objects.equals(worn.get(ModCoreDataComponents.STORAGE_UUID), contents);
    }

    @Override
    public boolean detectSettingsChangeAndReload() {
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.level().isClientSide || !storageItemHasChanged();
    }
}
