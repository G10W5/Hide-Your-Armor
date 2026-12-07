package com.glow.hidearmor;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Shared server-side config cache and relay helper.
 * Prevents UUID spoofing by stamping the authoritative sender UUID, caches the
 * latest config per connected player, and replays cached configs to late joiners.
 */
public final class ServerConfigRelay {
    private static final Map<UUID, PlayerConfigPayload> CACHE = new ConcurrentHashMap<>();

    private ServerConfigRelay() {}

    /** Store and relay a client's config under its authoritative server-verified UUID. */
    public static void onReceive(UUID senderUuid, PlayerConfigPayload raw,
            Consumer<PlayerConfigPayload> relayToOthers) {
        if (senderUuid == null || raw == null) return;
        PlayerConfigPayload sanitized = raw.withPlayerUuid(senderUuid);
        CACHE.put(senderUuid, sanitized);
        if (relayToOthers != null) {
            relayToOthers.accept(sanitized);
        }
    }

    /** Send all cached configs from other players to a newly joined client. */
    public static void onPlayerJoin(UUID joiningUuid, Consumer<PlayerConfigPayload> sendToJoining) {
        if (joiningUuid == null || sendToJoining == null) return;
        for (Map.Entry<UUID, PlayerConfigPayload> entry : CACHE.entrySet()) {
            if (!entry.getKey().equals(joiningUuid)) {
                sendToJoining.accept(entry.getValue());
            }
        }
    }

    /** Remove a disconnecting player's cached config. */
    public static void onPlayerDisconnect(UUID uuid) {
        if (uuid != null) {
            CACHE.remove(uuid);
        }
    }

    /** Clear all cached configs when the server stops. */
    public static void clear() {
        CACHE.clear();
    }
}
