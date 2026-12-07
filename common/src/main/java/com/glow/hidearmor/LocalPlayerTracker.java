package com.glow.hidearmor;

import java.util.UUID;

/**
 * Tracks which player entity is currently being rendered.
 * Extended to also track UUID so opacity configs can be fetched
 * from PlayerConfigCache for non-local players in multiplayer.
 */
public class LocalPlayerTracker {
    private static volatile int localPlayerId = -1;
    private static volatile UUID localPlayerUuid = null;
    private static volatile int currentlyRenderingId = -999;
    private static volatile UUID currentlyRenderingUUID = null;

    /**
     * Called on each client frame/render to update the local player's entity ID and UUID.
     */
    public static void setLocalPlayer(int id, UUID uuid) {
        localPlayerId = id;
        localPlayerUuid = uuid;
    }

    /** Called on client disconnect to reset tracked player state. */
    public static void clearLocalPlayer() {
        localPlayerId = -1;
        localPlayerUuid = null;
        endRender();
    }

    /** Called by PlayerRendererMixin before rendering a player entity. */
    public static void beginRender(int entityId, UUID uuid) {
        currentlyRenderingId = entityId;
        currentlyRenderingUUID = uuid;
    }

    /** Called by PlayerRendererMixin after rendering a player entity. */
    public static void endRender() {
        currentlyRenderingId = -999;
        currentlyRenderingUUID = null;
    }

    /** Returns true if the currently rendering player is the local player. */
    public static boolean isRenderingLocalPlayer() {
        if (localPlayerId != -1 && currentlyRenderingId == localPlayerId) {
            return true;
        }
        return localPlayerUuid != null && localPlayerUuid.equals(currentlyRenderingUUID);
    }

    /**
     * Resolves the effective ModConfig for a given player UUID/locality.
     */
    public static ModConfig getConfigForPlayer(UUID uuid, boolean isLocal) {
        if (isLocal) {
            return HideArmorMod.getConfig();
        }
        if (uuid != null) {
            // Global preset: force our current preset onto every other player.
            // Mobs and armor stands never reach this branch (no UUID), so they
            // are unaffected.
            ModConfig local = HideArmorMod.getConfig();
            if (local != null && local.globalPresetEnabled) {
                return local;
            }
            ModConfig cached = PlayerConfigCache.get(uuid);
            if (cached != null) {
                return cached;
            }
        }
        // No config received for this player — show them fully
        return null;
    }

    /**
     * Returns the correct ModConfig for the player currently being rendered.
     * - Local player -> our own saved config
     * - Other player -> global preset (if enabled) or their config from the network cache (or null)
     */
    public static ModConfig getConfigForCurrentPlayer() {
        return getConfigForPlayer(currentlyRenderingUUID, isRenderingLocalPlayer());
    }
}
