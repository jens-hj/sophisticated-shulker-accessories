package dev.jensh.shulkeraccessories.test;

import dev.jensh.shulkeraccessories.WornShulkerMenu;
import dev.jensh.shulkeraccessories.client.WornShulkerScreen;
import me.pajic.accessorify.network.Payloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Wears a shulker box in a fresh world and opens it the way Accessorify's key does, to check the screen and the item
 * sync on a real client. Enabled with -Dshulkeraccessories.clientTest=<output dir>; run through scripts/headless.py.
 */
public final class ClientTest {
    private final Path out = Path.of(System.getProperty("shulkeraccessories.clientTest"));
    private final Deque<Step> steps = new ArrayDeque<>();
    private final List<String> report = new ArrayList<>();
    private boolean started, planned, done;
    private int ticks, wait;

    private interface Step {
        boolean run(Minecraft mc, MinecraftServer server) throws Exception;
    }

    public static void register() {
        ClientTest test = new ClientTest();
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> test.tick());
    }

    private void tick() {
        if (done) return;
        Minecraft mc = Minecraft.getInstance();
        try {
            if (++ticks > 20 * 60 * 10) throw new IllegalStateException("Client test timed out");
            if (!started) {
                if (!(mc.screen instanceof TitleScreen)) return;
                started = true;
                mc.createWorldOpenFlows().createFreshLevel("clienttest",
                    new LevelSettings("Client test", GameType.SURVIVAL, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                    new WorldOptions(20261217L, false, false),
                    registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                    new TitleScreen());
                return;
            }
            MinecraftServer server = mc.getSingleplayerServer();
            if (mc.level == null || mc.player == null || server == null) return;
            if (!planned) {
                planned = true;
                plan();
            }
            if (wait > 0) {
                wait--;
                return;
            }
            while (!steps.isEmpty() && steps.peek().run(mc, server)) {
                steps.poll();
                if (wait > 0) return;
            }
            if (steps.isEmpty()) finish(mc, "ok\n" + String.join("\n", report));
        } catch (Throwable error) {
            error.printStackTrace();
            finish(mc, error + "\n" + String.join("\n", report));
        }
    }

    private void finish(Minecraft mc, String message) {
        done = true;
        try {
            Files.createDirectories(out);
            Files.writeString(out.resolve("result.txt"), message);
        } catch (Exception ignored) {
        }
        mc.stop();
    }

    private void plan() {
        ItemStack[] worn = new ItemStack[1];
        pause(60);
        steps.add(onServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            worn[0] = Rig.shulker("gold_shulker_box");
            var contents = Rig.storage(player, worn[0]).getInventoryHandler();
            contents.setStackInSlot(0, new ItemStack(Items.DIAMOND, 33));
            contents.setStackInSlot(80, new ItemStack(Items.OAK_LOG, 64));
            Rig.wear(player, 0, worn[0]);
        }));
        pause(40);
        steps.add((mc, server) -> {
            PacketDistributor.sendToServer(new Payloads.C2SOpenShulkerBoxPayload(0));
            return true;
        });
        pause(40);
        steps.add((mc, server) -> {
            if (!(mc.screen instanceof WornShulkerScreen screen)) throw new IllegalStateException("screen is " + mc.screen);
            WornShulkerMenu menu = screen.getMenu();
            report.add("storage slots=" + menu.getNumberOfStorageInventorySlots() + " upgrade slots=" + menu.getNumberOfUpgradeSlots()
                + " slot0=" + menu.getSlot(0).getItem() + " slot80=" + menu.getSlot(80).getItem());
            if (menu.getNumberOfStorageInventorySlots() != 81) throw new IllegalStateException("gold box should show 81 slots");
            if (!menu.getSlot(0).getItem().is(Items.DIAMOND) || menu.getSlot(0).getItem().getCount() != 33
                || !menu.getSlot(80).getItem().is(Items.OAK_LOG)) throw new IllegalStateException("contents did not reach the client");
            return true;
        });
        shot("open");
        steps.add((mc, server) -> {
            mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId, 0, 0, ClickType.QUICK_MOVE, mc.player);
            return true;
        });
        pause(20);
        steps.add(onServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().get(0);
            int taken = player.getInventory().countItem(Items.DIAMOND);
            ItemStack left = Rig.storage(player, worn[0]).getInventoryHandler().getStackInSlot(0);
            report.add("after shift-click: inventory diamonds=" + taken + " box slot0=" + left);
            if (taken != 33 || !left.isEmpty()) throw new IllegalStateException("shift-click did not move the diamonds out of the box");
        }));
        steps.add((mc, server) -> {
            mc.player.closeContainer();
            return true;
        });
        pause(20);
        steps.add((mc, server) -> {
            PacketDistributor.sendToServer(new Payloads.C2SOpenShulkerBoxPayload(0));
            return true;
        });
        pause(40);
        steps.add((mc, server) -> {
            if (!(mc.screen instanceof WornShulkerScreen screen)) throw new IllegalStateException("screen after reopening is " + mc.screen);
            report.add("reopened: slot0=" + screen.getMenu().getSlot(0).getItem() + " slot80=" + screen.getMenu().getSlot(80).getItem());
            if (!screen.getMenu().getSlot(0).getItem().isEmpty() || !screen.getMenu().getSlot(80).getItem().is(Items.OAK_LOG))
                throw new IllegalStateException("contents changed between openings");
            return true;
        });
        shot("reopened");
    }

    private void pause(int ticks) {
        steps.add((mc, server) -> {
            wait = ticks;
            return true;
        });
    }

    private void shot(String name) {
        pause(10);
        steps.add((mc, server) -> {
            Files.createDirectories(out);
            Screenshot.grab(out.toFile(), name + ".png", mc.getMainRenderTarget(), message -> {});
            wait = 5;
            return true;
        });
    }

    private Step onServer(Consumer<MinecraftServer> action) {
        return (mc, server) -> {
            CompletableFuture.runAsync(() -> action.accept(server), server).join();
            return true;
        };
    }
}
