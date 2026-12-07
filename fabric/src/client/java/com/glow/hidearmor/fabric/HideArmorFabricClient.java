package com.glow.hidearmor.fabric;

import com.glow.hidearmor.ClientScreens;
import com.glow.hidearmor.HideArmorMod;
import com.glow.hidearmor.HideArmorScreen;
import com.glow.hidearmor.LocalPlayerTracker;
import com.glow.hidearmor.PlayerConfigCache;
import com.glow.hidearmor.PlayerConfigPayload;
import com.glow.hidearmor.ShieldBlockingOverlay;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class HideArmorFabricClient implements ClientModInitializer {
    public static KeyMapping toggleKey;
    private static int pendingInitialSyncTicks = -1;

    @Override
    public void onInitializeClient() {
        HideArmorMod.setBroadcastCallback(HideArmorFabricClient::broadcastConfig);
        HideArmorMod.setBroadcastResetCallback(HideArmorFabricClient::broadcastReset);

        ClientPlayNetworking.registerGlobalReceiver(PlayerConfigPayload.ID, (payload, context) -> {
            PlayerConfigCache.set(payload.playerUuid(), payload.toConfig());
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            pendingInitialSyncTicks = 20;
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            PlayerConfigCache.clear();
            LocalPlayerTracker.clearLocalPlayer();
            ShieldBlockingOverlay.tick(false);
            HideArmorMod.HEAD_ITEM_OPACITIES.clear();
            pendingInitialSyncTicks = -1;
        });

        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.hidearmor.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("hidearmor", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ShieldBlockingOverlay.tick(client.player != null && client.player.isBlocking());

            while (toggleKey.consumeClick()) {
                if (client.player != null) {
                    Screen current = ClientScreens.get();
                    if (current instanceof HideArmorScreen screen) {
                        screen.onClose();
                    } else if (current == null) {
                        ClientScreens.open(new HideArmorScreen(null));
                    }
                }
            }

            if (client.player != null && client.level != null && pendingInitialSyncTicks >= 0) {
                if (pendingInitialSyncTicks-- == 0) {
                    broadcastConfig();
                }
            }
        });
    }

    public static void broadcastConfig() {
        if (HideArmorMod.getConfig() == null || !HideArmorMod.getConfig().enableMultiplayerSync)
            return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null)
            return;
        // Don't send to vanilla servers that don't have the channel
        if (!ClientPlayNetworking.canSend(PlayerConfigPayload.ID)) {
            return;
        }
        ClientPlayNetworking.send(PlayerConfigPayload.from(client.player.getUUID(), HideArmorMod.getConfig()));
    }

    public static void broadcastReset() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null)
            return;
        if (!ClientPlayNetworking.canSend(PlayerConfigPayload.ID)) {
            return;
        }
        ClientPlayNetworking.send(PlayerConfigPayload.fullyVisible(client.player.getUUID()));
    }
}
