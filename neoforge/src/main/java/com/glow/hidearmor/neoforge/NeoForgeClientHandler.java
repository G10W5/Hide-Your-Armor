package com.glow.hidearmor.neoforge;

import com.glow.hidearmor.ClientScreens;
import com.glow.hidearmor.HideArmorMod;
import com.glow.hidearmor.HideArmorScreen;
import com.glow.hidearmor.LocalPlayerTracker;
import com.glow.hidearmor.PlayerConfigCache;
import com.glow.hidearmor.PlayerConfigPayload;
import com.glow.hidearmor.ShieldBlockingOverlay;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.lwjgl.glfw.GLFW;

public class NeoForgeClientHandler {
    public static KeyMapping toggleKey;
    private static int pendingInitialSyncTicks = -1;

    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        toggleKey = new KeyMapping(
                "key.hidearmor.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("hidearmor", "main")));
        event.register(toggleKey);
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ShieldBlockingOverlay.tick(mc.player != null && mc.player.isBlocking());
        if (mc.player == null) return;

        while (toggleKey.consumeClick()) {
            Screen current = ClientScreens.get();
            if (current instanceof HideArmorScreen screen) {
                screen.onClose();
            } else if (current == null) {
                ClientScreens.open(new HideArmorScreen(null));
            }
        }

        if (mc.level != null && pendingInitialSyncTicks >= 0) {
            if (pendingInitialSyncTicks-- == 0) {
                broadcastConfig();
            }
        }
    }

    @SubscribeEvent
    public void onPlayerJoin(ClientPlayerNetworkEvent.LoggingIn event) {
        pendingInitialSyncTicks = 20;
    }

    @SubscribeEvent
    public void onPlayerDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        PlayerConfigCache.clear();
        LocalPlayerTracker.clearLocalPlayer();
        ShieldBlockingOverlay.tick(false);
        HideArmorMod.HEAD_ITEM_OPACITIES.clear();
        pendingInitialSyncTicks = -1;
    }

    public static void broadcastConfig() {
        if (HideArmorMod.getConfig() == null || !HideArmorMod.getConfig().enableMultiplayerSync)
            return;

        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener connection = mc.getConnection();
        if (mc.player == null || mc.level == null || connection == null) return;

        // Don't try to send to vanilla servers (e.g. Hypixel) that don't have the channel
        if (!connection.hasChannel(PlayerConfigPayload.ID)) {
            return;
        }

        try {
            ClientPacketDistributor.sendToServer(PlayerConfigPayload.from(mc.player.getUUID(), HideArmorMod.getConfig()));
        } catch (UnsupportedOperationException ignored) {
            // Vanilla / non-modded server – ignore
        }
    }

    public static void broadcastReset() {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener connection = mc.getConnection();
        if (mc.player == null || mc.level == null || connection == null) return;

        if (!connection.hasChannel(PlayerConfigPayload.ID)) {
            return;
        }

        try {
            ClientPacketDistributor.sendToServer(PlayerConfigPayload.fullyVisible(mc.player.getUUID()));
        } catch (UnsupportedOperationException ignored) {
            // Vanilla / non-modded server – ignore
        }
    }
}
