package dev.jensh.shulkeraccessories.test;

import dev.jensh.shulkeraccessories.ShulkerAccessories;
import dev.jensh.shulkeraccessories.WornShulkerMenu;
import com.mojang.authlib.GameProfile;
import io.wispforest.accessories.api.AccessoriesCapability;
import me.pajic.accessorify.network.NetworkEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;
import java.util.function.Consumer;

@GameTestHolder("shulker_accessories")
@PrefixGameTestTemplate(false)
public final class WornShulkerTests {
    private static final TagKey<Item> SLOT_ITEMS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("accessories", "shulker"));
    private static final String[] TIERS = {"shulker_box", "copper_shulker_box", "iron_shulker_box", "gold_shulker_box",
        "diamond_shulker_box", "netherite_shulker_box"};

    /**
     * A server player without a client behind it; one per test so they share nothing. NeoForge's fake player refuses to
     * open menus, so this is a normal player that only borrows its connection, which drops every packet.
     */
    private static void withPlayer(GameTestHelper test, Consumer<ServerPlayer> body) {
        GameProfile profile = new GameProfile(UUID.randomUUID(), "shulker_test");
        ServerPlayer player = new ServerPlayer(test.getLevel().getServer(), test.getLevel(), profile, ClientInformation.createDefault());
        player.connection = FakePlayerFactory.get(test.getLevel(), profile).connection;
        try {
            test.assertTrue(AccessoriesCapability.get(player).getContainers().containsKey(ShulkerAccessories.SLOT),
                "player has no shulker slot: " + AccessoriesCapability.get(player).getContainers().keySet());
            body.accept(player);
        } finally {
            player.closeContainer();
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void everyTierFitsTheSlot(GameTestHelper test) {
        for (String tier : TIERS) {
            ItemStack shulker = Rig.shulker(tier);
            test.assertFalse(shulker.isEmpty(), tier + " is not an item");
            test.assertTrue(shulker.is(SLOT_ITEMS), tier + " is not accepted by the shulker slot");
        }
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void opensWithItsOwnContents(GameTestHelper test) {
        withPlayer(test, player -> {
            ItemStack shulker = Rig.shulker("shulker_box");
            Rig.storage(player, shulker).getInventoryHandler().setStackInSlot(3, new ItemStack(Items.DIAMOND, 40));
            Rig.wear(player, 0, shulker);
            NetworkEvents.openShulkerBox(player, 0);

            test.assertTrue(player.containerMenu instanceof WornShulkerMenu, "menu is " + player.containerMenu.getClass().getName());
            WornShulkerMenu menu = (WornShulkerMenu) player.containerMenu;
            test.assertTrue(menu.getNumberOfStorageInventorySlots() == 27, "slots: " + menu.getNumberOfStorageInventorySlots());
            test.assertTrue(menu.getSlot(3).getItem().is(Items.DIAMOND) && menu.getSlot(3).getItem().getCount() == 40,
                "slot 3 holds " + menu.getSlot(3).getItem());

            // Shift-click the diamonds out, put dirt in, and the box itself has to end up with exactly that.
            menu.quickMoveStack(player, 3);
            test.assertTrue(player.getInventory().countItem(Items.DIAMOND) == 40, "diamonds taken: " + player.getInventory().countItem(Items.DIAMOND));
            menu.getSlot(0).set(new ItemStack(Items.DIRT, 12));
            menu.broadcastChanges();
            test.assertTrue(player.containerMenu == menu, "menu closed by itself");
            player.closeContainer();

            var contents = Rig.storage(player, shulker).getInventoryHandler();
            test.assertTrue(contents.getStackInSlot(3).isEmpty(), "diamonds still in the box");
            test.assertTrue(contents.getStackInSlot(0).is(Items.DIRT) && contents.getStackInSlot(0).getCount() == 12,
                "box slot 0 holds " + contents.getStackInSlot(0));
        });
    }

    /** A box that was never placed has no stored contents yet. */
    @GameTest(template = "empty")
    public static void freshBoxOpensAndKeepsItems(GameTestHelper test) {
        withPlayer(test, player -> {
            ItemStack shulker = Rig.shulker("copper_shulker_box");
            Rig.wear(player, 1, shulker);
            NetworkEvents.openShulkerBox(player, 1);
            test.assertTrue(player.containerMenu instanceof WornShulkerMenu, "menu is " + player.containerMenu.getClass().getName());
            WornShulkerMenu menu = (WornShulkerMenu) player.containerMenu;
            test.assertTrue(menu.getNumberOfStorageInventorySlots() == 45, "copper slots: " + menu.getNumberOfStorageInventorySlots());
            menu.getSlot(44).set(new ItemStack(Items.EMERALD, 7));
            menu.broadcastChanges();
            player.closeContainer();

            NetworkEvents.openShulkerBox(player, 1);
            ItemStack kept = player.containerMenu.getSlot(44).getItem();
            test.assertTrue(kept.is(Items.EMERALD) && kept.getCount() == 7, "after reopening slot 44 holds " + kept);
        });
    }

    @GameTest(template = "empty")
    public static void upgradesCanBeChangedWhileWorn(GameTestHelper test) {
        withPlayer(test, player -> {
            ItemStack shulker = Rig.shulker("shulker_box");
            Rig.wear(player, 0, shulker);
            NetworkEvents.openShulkerBox(player, 0);
            WornShulkerMenu menu = (WornShulkerMenu) player.containerMenu;
            test.assertTrue(menu.getNumberOfUpgradeSlots() > 0, "no upgrade slots");
            ItemStack upgrade = Rig.item("sophisticatedstorage", "pickup_upgrade");
            test.assertFalse(upgrade.isEmpty(), "pickup upgrade is not an item");
            Item pickup = upgrade.getItem();
            menu.setCarried(upgrade);
            menu.clicked(menu.getFirstUpgradeSlot(), 0, ClickType.PICKUP, player);
            menu.broadcastChanges();
            test.assertTrue(menu.getCarried().isEmpty(), "upgrade was not accepted: " + menu.getCarried());
            test.assertTrue(player.containerMenu == menu, "menu closed after adding an upgrade");
            player.closeContainer();

            ItemStack stored = Rig.storage(player, shulker).getUpgradeHandler().getStackInSlot(0);
            test.assertTrue(stored.is(pickup), "box upgrade slot holds " + stored);
            NetworkEvents.openShulkerBox(player, 0);
            ItemStack shown = player.containerMenu.getSlot(((WornShulkerMenu) player.containerMenu).getFirstUpgradeSlot()).getItem();
            test.assertTrue(shown.is(pickup), "after reopening the upgrade slot shows " + shown);
        });
    }

    @GameTest(template = "empty")
    public static void closesWhenTheBoxLeavesTheSlot(GameTestHelper test) {
        withPlayer(test, player -> {
            Rig.wear(player, 0, Rig.shulker("iron_shulker_box"));
            NetworkEvents.openShulkerBox(player, 0);
            test.assertTrue(player.containerMenu instanceof WornShulkerMenu, "menu is " + player.containerMenu.getClass().getName());
            Rig.wear(player, 0, ItemStack.EMPTY);
            player.containerMenu.broadcastChanges();
            test.assertFalse(player.containerMenu instanceof WornShulkerMenu, "menu stayed open without its box");
        });
    }

    @GameTest(template = "empty")
    public static void vanillaBoxesAreLeftToAccessorify(GameTestHelper test) {
        withPlayer(test, player -> {
            Rig.wear(player, 0, new ItemStack(Items.SHULKER_BOX));
            NetworkEvents.openShulkerBox(player, 0);
            test.assertTrue(player.containerMenu instanceof ShulkerBoxMenu, "menu is " + player.containerMenu.getClass().getName());
        });
    }
}
