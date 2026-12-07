package com.glow.hidearmor.neoforge;

import com.glow.hidearmor.HideArmorMod;
import com.glow.hidearmor.PlayerConfigCache;
import com.glow.hidearmor.PlayerConfigPayload;
import com.glow.hidearmor.ServerConfigRelay;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod("hidearmor")
public class HideArmorNeoForge {
    public HideArmorNeoForge(IEventBus modEventBus) {
        HideArmorMod.init(FMLPaths.CONFIGDIR.get());

        modEventBus.addListener(this::onRegisterPayloads);
        NeoForge.EVENT_BUS.addListener(this::onPlayerJoin);
        NeoForge.EVENT_BUS.addListener(this::onPlayerLogout);
        NeoForge.EVENT_BUS.addListener(this::onServerStopped);

        // Client-only init — guarded via FMLEnvironment.getDist() so dedicated servers
        // never load client classes (NeoForgeClientHandler references Minecraft/Screen).
        if (FMLEnvironment.getDist().isClient()) {
            try {
                Class<?> cl = Class.forName("com.glow.hidearmor.neoforge.HideArmorNeoForgeClient");
                cl.getMethod("init", IEventBus.class).invoke(null, modEventBus);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        // Channel must be optional so clients can join vanilla servers and
        // dedicated servers can run without the mod. Use bidirectional so the
        // same ID isn't registered twice (would throw "already registered").
        PayloadRegistrar registrar = event.registrar("1").optional();
        registrar.playBidirectional(PlayerConfigPayload.ID, PlayerConfigPayload.CODEC,
                this::handlePayload, this::handleClientPayload);
    }

    private void handleClientPayload(PlayerConfigPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> PlayerConfigCache.set(payload.playerUuid(), payload.toConfig()));
    }

    private void handlePayload(PlayerConfigPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            MinecraftServer server = context.player().level().getServer();
            if (server == null) return;
            ServerConfigRelay.onReceive(context.player().getUUID(), payload, sanitized -> {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.getUUID().equals(sanitized.playerUuid())) {
                        sendIfHasChannel(player, sanitized);
                    }
                }
            });
        });
    }

    private void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            ServerConfigRelay.onPlayerJoin(sp.getUUID(), cached -> sendIfHasChannel(sp, cached));
        }
    }

    private void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ServerConfigRelay.onPlayerDisconnect(event.getEntity().getUUID());
    }

    private void onServerStopped(ServerStoppedEvent event) {
        ServerConfigRelay.clear();
    }

    private static void sendIfHasChannel(ServerPlayer player, PlayerConfigPayload payload) {
        if (player.connection.hasChannel(PlayerConfigPayload.ID)) {
            player.connection.send(payload);
        }
    }
}
