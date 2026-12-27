package de.fakeitem;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class FakeItemClient implements ClientModInitializer {
    // Rein lokal auf dem Client gespeichert: funktioniert auf Servern und Singleplayer, ohne Cheats.
    private static final Map<Integer, ItemStack> FAKE_SLOTS = new HashMap<>();

    public static ItemStack at(int slotIndex) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return null;
        return FAKE_SLOTS.get(slotIndex);
    }

    public static boolean hasFakeAt(int slotIndex) {
        return at(slotIndex) != null;
    }

    public static boolean isFakeSelected() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;
        return hasFakeAt(mc.player.getInventory().getSelectedSlot());
    }

    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
            Identifier.fromNamespaceAndPath("fakeitem", "hotbar"), (graphics, delta) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player == null) return;
                for (Map.Entry<Integer, ItemStack> entry : FAKE_SLOTS.entrySet()) {
                    int idx = entry.getKey();
                    if (idx < 0 || idx >= 9) continue;
                    ItemStack stack = entry.getValue();
                    if (stack != null && !stack.isEmpty()) {
                        graphics.item(stack,
                            graphics.guiWidth() / 2 - 88 + idx * 20, graphics.guiHeight() - 19);
                    }
                }
            });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
            ClientCommands.literal("fakeitem")
                .executes(c -> disable(c.getSource()))
                .then(ClientCommands.literal("disable").executes(c -> disable(c.getSource())))
                .then(ClientCommands.literal("off").executes(c -> disable(c.getSource())))
                .then(ClientCommands.argument("item", IdentifierArgument.id())
                    .suggests((c, b) -> SharedSuggestionProvider.suggestResource(BuiltInRegistries.ITEM.keySet(), b))
                    .executes(c -> enable(c.getSource(), c.getArgument("item", Identifier.class))))));
    }

    private static int disable(FabricClientCommandSource source) {
        FAKE_SLOTS.clear();
        source.sendFeedback(Component.literal("Alle Fake-Items entfernt."));
        return 1;
    }

    private static int enable(FabricClientCommandSource source, Identifier id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            source.sendError(Component.literal("Kein Spieler geladen."));
            return 0;
        }
        var item = BuiltInRegistries.ITEM.getOptional(id);
        if (item.isEmpty()) {
            source.sendError(Component.literal("Unbekanntes Item: " + id));
            return 0;
        }
        int freeSlot = -1;
        var inv = mc.player.getInventory();
        for (int i = 0; i < 36; i++) {
            if (inv.getItem(i).isEmpty() && !FAKE_SLOTS.containsKey(i)) {
                freeSlot = i;
                break;
            }
        }
        if (freeSlot == -1) {
            source.sendError(Component.literal("Kein freier Slot im Inventar!"));
            return 0;
        }
        FAKE_SLOTS.put(freeSlot, new ItemStack(item.get()));
        source.sendFeedback(Component.literal("Fake-Item (nur fuer dich sichtbar) in Slot " + freeSlot + ": " + id));
        return 1;
    }
}
