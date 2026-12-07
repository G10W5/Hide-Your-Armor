package com.glow.hidearmor.fabric;

import com.glow.hidearmor.HideArmorMod;
import com.glow.hidearmor.PlayerConfigPayload;
import com.glow.hidearmor.ServerConfigRelay;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;

public class HideArmorFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        HideArmorMod.init(FabricLoader.getInstance().getConfigDir());

        PayloadTypeRegistry.serverboundPlay().register(PlayerConfigPayload.ID, PlayerConfigPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PlayerConfigPayload.ID, PlayerConfigPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(PlayerConfigPayload.ID, (payload, context) -> {
            ServerPlayer sender = context.player();
            ServerConfigRelay.onReceive(sender.getUUID(), payload, sanitized -> {
                for (ServerPlayer player : context.server().getPlayerList().getPlayers()) {
                    if (!player.getUUID().equals(sanitized.playerUuid())
                            && ServerPlayNetworking.canSend(player, PlayerConfigPayload.ID)) {
                        ServerPlayNetworking.send(player, sanitized);
                    }
                }
            });
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer joining = handler.player;
            ServerConfigRelay.onPlayerJoin(joining.getUUID(), cached -> {
                if (ServerPlayNetworking.canSend(joining, PlayerConfigPayload.ID)) {
                    ServerPlayNetworking.send(joining, cached);
                }
            });
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerConfigRelay.onPlayerDisconnect(handler.player.getUUID());
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerConfigRelay.clear());
    }
}
