package com.glow.hidearmor;

import java.io.File;
import java.nio.file.Path;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Common mod class — no Fabric or NeoForge imports.
 * Platform-specific config directory is injected via init().
 */
public class HideArmorMod {
    private static ModConfig config;
    private static File configDir;

    public static final String MOD_ID = "hidearmor";

    public static void init(Path configDirPath) {
        configDir = configDirPath.toFile();
        config = ModConfig.load(configDir);
    }

    public static ModConfig getConfig() {
        return config;
    }

    public static File getConfigDir() {
        return configDir;
    }

    public static float getHelmetOpacity() {
        return config != null ? config.helmetOpacity : 1.0f;
    }

    public static float getChestplateOpacity() {
        return config != null ? config.chestplateOpacity : 1.0f;
    }

    public static float getLeggingsOpacity() {
        return config != null ? config.leggingsOpacity : 1.0f;
    }

    public static float getBootsOpacity() {
        return config != null ? config.bootsOpacity : 1.0f;
    }

    public static float getShieldOpacity() {
        return config != null ? config.shieldOpacity : 1.0f;
    }

    public static float getElytraOpacity() {
        return config != null ? config.elytraOpacity : 1.0f;
    }

    public static float getSkullsAndBlocksOpacity() {
        return config != null ? config.skullsAndBlocksOpacity : 1.0f;
    }

    public static float getCapeOpacity() {
        return config != null ? config.capeOpacity : 1.0f;
    }

    public static float getTrimOpacity() {
        return config != null ? config.trimOpacity : 1.0f;
    }

    private static Runnable broadcastCallback;
    private static Runnable broadcastResetCallback;

    public static void setBroadcastCallback(Runnable callback) {
        broadcastCallback = callback;
    }

    public static void setBroadcastResetCallback(Runnable callback) {
        broadcastResetCallback = callback;
    }

    public static void broadcastConfig() {
        if (broadcastCallback != null) {
            broadcastCallback.run();
        }
    }

    public static void broadcastReset() {
        if (broadcastResetCallback != null) {
            broadcastResetCallback.run();
        }
    }

    public static volatile ModConfig activeShieldConfig = null;
    public static volatile boolean isFirstPersonShield = false;
    public static volatile ModConfig activeHeadConfig = null;
    public static final Map<Object, Float> HEAD_ITEM_OPACITIES =
            Collections.synchronizedMap(new IdentityHashMap<>());
}
